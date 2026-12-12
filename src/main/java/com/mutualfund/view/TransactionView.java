package com.mutualfund.view;

import com.mutualfund.controller.FundController;
import com.mutualfund.controller.InvestmentController;
import com.mutualfund.controller.InvestorController;
import com.mutualfund.model.Fund;
import com.mutualfund.model.Investment;
import com.mutualfund.model.Investor;
import com.mutualfund.model.User;
import com.mutualfund.util.DateUtil;
import com.mutualfund.view.components.CustomButton;
import com.mutualfund.view.components.CustomPanel;
import com.mutualfund.view.components.CustomTable;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Screen listing transactions, with status filter, new-transaction entry
 * and status changes (complete / cancel) for pending transactions.
 */
public class TransactionView extends CustomPanel {
    private static final String[] COLUMNS = {
            "ID", "Date", "Investor", "Fund", "Type", "Amount", "Units", "NAV", "Payment", "Reference", "Status"};
    private static final String[] TYPES = {"PURCHASE", "REDEMPTION", "SWITCH_IN", "SWITCH_OUT", "DIVIDEND"};
    private static final String[] PAYMENT_MODES = {"UPI", "NETBANKING", "DEBIT_CARD", "CHEQUE", "NEFT", "RTGS", "AUTO_DEBIT"};

    private final InvestmentController investmentController = new InvestmentController();
    private final User currentUser;
    private final CustomTable table = new CustomTable(COLUMNS);
    private final JComboBox<String> statusFilter =
            new JComboBox<>(new String[]{"All statuses", "PENDING", "COMPLETED", "FAILED", "CANCELLED"});

    public TransactionView(User user) {
        super("Transactions", "Purchases, redemptions, switches and dividends");
        this.currentUser = user;
        boolean canTransact = !"VIEWER".equals(user.getRole());

        statusFilter.addActionListener(e -> loadTransactions());
        addToolbarComponent(statusFilter);

        if (canTransact) {
            CustomButton newButton = new CustomButton("New Transaction");
            newButton.addActionListener(e -> {
                if (showNewTransactionDialog(this, currentUser)) loadTransactions();
            });
            CustomButton completeButton = new CustomButton("Mark Completed");
            completeButton.setColors(new Color(39, 174, 96), new Color(30, 132, 73), Color.WHITE);
            completeButton.addActionListener(e -> changeStatus("COMPLETED"));
            CustomButton cancelButton = new CustomButton("Cancel");
            cancelButton.setColors(new Color(231, 76, 60), new Color(192, 57, 43), Color.WHITE);
            cancelButton.addActionListener(e -> changeStatus("CANCELLED"));
            addToolbarComponent(newButton);
            addToolbarComponent(completeButton);
            addToolbarComponent(cancelButton);
        }

        table.getColumnModel().getColumn(0).setMaxWidth(50);
        setContent(table.inScrollPane());
        loadTransactions();
    }

    private void loadTransactions() {
        try {
            String status = (String) statusFilter.getSelectedItem();
            List<Object[]> rows = new ArrayList<>();
            for (Investment t : investmentController.getAllInvestments()) {
                if (status != null && !status.startsWith("All") && !status.equals(t.getStatus())) continue;
                rows.add(new Object[]{
                        t.getTransactionId(), DateUtil.formatDateTime(t.getTransactionDate()), t.getInvestorName(),
                        t.getFundName(), t.getTransactionType(), t.getAmount(), t.getUnits(), t.getNav(),
                        t.getPaymentMode(), t.getPaymentReference(), t.getStatus()});
            }
            table.setRows(rows);
            setSubtitle(rows.size() + " transactions");
        } catch (Exception e) {
            showError(this, e);
        }
    }

    private void changeStatus(String newStatus) {
        try {
            Object id = table.getSelectedValue(0);
            if (id == null) {
                throw new IllegalArgumentException("Select a transaction first");
            }
            Investment t = investmentController.getInvestmentById((Integer) id);
            if (!"PENDING".equals(t.getStatus())) {
                throw new IllegalArgumentException("Only PENDING transactions can be changed (this one is " + t.getStatus() + ")");
            }
            if ("COMPLETED".equals(newStatus)
                    && ("REDEMPTION".equals(t.getTransactionType()) || "SWITCH_OUT".equals(t.getTransactionType()))) {
                double held = investmentController.getUnitsHeld(t.getInvestorId(), t.getFundId());
                if (t.getUnits() > held + 1e-6) {
                    throw new IllegalArgumentException(String.format(
                            "Cannot complete: investor now holds only %.4f units", held));
                }
            }
            investmentController.updateTransactionStatus(t.getTransactionId(), newStatus);
            loadTransactions();
        } catch (Exception e) {
            showError(this, e);
        }
    }

    /**
     * Dialog to record a new transaction. Units are calculated from amount / NAV.
     * Returns true if a transaction was saved.
     */
    public static boolean showNewTransactionDialog(Component parent, User user) {
        try {
            List<Investor> investors = new ArrayList<>();
            for (Investor i : new InvestorController().getAllInvestors()) {
                if (i.isActive()) investors.add(i);
            }
            List<Fund> funds = new FundController().getAllFunds();
            if (investors.isEmpty() || funds.isEmpty()) {
                throw new IllegalArgumentException("Add at least one investor and one fund first");
            }

            JComboBox<Investor> investorBox = new JComboBox<>(investors.toArray(new Investor[0]));
            JComboBox<Fund> fundBox = new JComboBox<>(funds.toArray(new Fund[0]));
            JComboBox<String> typeBox = new JComboBox<>(TYPES);
            JTextField amountField = new JTextField(15);
            JTextField navField = new JTextField();
            JLabel unitsLabel = new JLabel("0.0000");
            JComboBox<String> paymentBox = new JComboBox<>(PAYMENT_MODES);
            JTextField referenceField = new JTextField();
            JTextField chargesField = new JTextField("0");
            JCheckBox completedBox = new JCheckBox("Payment received - mark as COMPLETED");

            Runnable recalc = () -> {
                try {
                    double amount = Double.parseDouble(amountField.getText().trim());
                    double nav = Double.parseDouble(navField.getText().trim());
                    unitsLabel.setText(nav > 0 ? String.format("%.4f", amount / nav) : "0.0000");
                } catch (NumberFormatException ex) {
                    unitsLabel.setText("0.0000");
                }
            };
            Runnable fillNav = () -> {
                Fund f = (Fund) fundBox.getSelectedItem();
                if (f != null) navField.setText(String.valueOf(f.getNav()));
                recalc.run();
            };
            fundBox.addActionListener(e -> fillNav.run());
            DocumentListener listener = new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { recalc.run(); }
                public void removeUpdate(DocumentEvent e) { recalc.run(); }
                public void changedUpdate(DocumentEvent e) { recalc.run(); }
            };
            amountField.getDocument().addDocumentListener(listener);
            navField.getDocument().addDocumentListener(listener);
            fillNav.run();

            JPanel form = createForm(
                    new String[]{"Investor*", "Fund*", "Type*", "Amount (INR)*", "NAV*", "Units", "Payment mode*",
                            "Payment reference", "Charges (INR)", ""},
                    new JComponent[]{investorBox, fundBox, typeBox, amountField, navField, unitsLabel, paymentBox,
                            referenceField, chargesField, completedBox});

            InvestmentController controller = new InvestmentController();
            while (true) {
                int result = JOptionPane.showConfirmDialog(parent, form, "New Transaction",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (result != JOptionPane.OK_OPTION) return false;
                try {
                    Investor investor = (Investor) investorBox.getSelectedItem();
                    Fund fund = (Fund) fundBox.getSelectedItem();
                    double amount = FundView.parse(amountField, "Amount");
                    double nav = FundView.parse(navField, "NAV");
                    if (nav <= 0) throw new IllegalArgumentException("NAV must be greater than zero");
                    String type = (String) typeBox.getSelectedItem();
                    if ("PURCHASE".equals(type) && amount < fund.getMinInvestment()) {
                        throw new IllegalArgumentException(String.format(
                                "Minimum investment for this fund is %.2f", fund.getMinInvestment()));
                    }
                    double units = Math.round(amount / nav * 10000.0) / 10000.0;
                    double charges = FundView.parse(chargesField, "Charges");

                    Investment t = new Investment(investor.getInvestorId(), fund.getFundId(), type, amount, units, nav,
                            (String) paymentBox.getSelectedItem(), referenceField.getText().trim());
                    t.setTransactionDate(new Date());
                    t.setTransactionCharges(charges);
                    t.setGst(Math.round(charges * 0.18 * 100.0) / 100.0); // 18% GST on charges
                    t.setStatus(completedBox.isSelected() ? "COMPLETED" : "PENDING");
                    t.setCreatedBy(user.getUserId());

                    int id = controller.addInvestment(t);
                    JOptionPane.showMessageDialog(parent,
                            String.format("Transaction #%d saved: %s %.4f units of %s", id, type, units, fund.getFundName()),
                            "Saved", JOptionPane.INFORMATION_MESSAGE);
                    return true;
                } catch (Exception ex) {
                    showError(parent, ex);
                }
            }
        } catch (Exception e) {
            showError(parent, e);
            return false;
        }
    }
}
