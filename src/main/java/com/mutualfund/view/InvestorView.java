package com.mutualfund.view;

import com.mutualfund.controller.InvestorController;
import com.mutualfund.controller.ReportController;
import com.mutualfund.model.Investor;
import com.mutualfund.model.Report;
import com.mutualfund.model.User;
import com.mutualfund.view.components.CustomButton;
import com.mutualfund.view.components.CustomPanel;
import com.mutualfund.view.components.CustomTable;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Screen for managing investors: search, add, edit, deactivate and view portfolio.
 * VIEWER users get a read-only list.
 */
public class InvestorView extends CustomPanel {
    private static final String[] COLUMNS = {
            "ID", "Name", "PAN", "Phone", "Email", "City", "Risk Profile", "KYC", "Status"};

    private final InvestorController investorController = new InvestorController();
    private final boolean canEdit;
    private final CustomTable table = new CustomTable(COLUMNS);
    private final JTextField searchField = new JTextField(18);

    public InvestorView(User user) {
        super("Investors", "Registered investors and their KYC status");
        this.canEdit = !"VIEWER".equals(user.getRole());

        searchField.setToolTipText("Search by name, PAN, email or phone");
        searchField.addActionListener(e -> loadInvestors());
        addToolbarComponent(new JLabel("Search:"));
        addToolbarComponent(searchField);

        CustomButton portfolioButton = new CustomButton("View Portfolio");
        portfolioButton.addActionListener(e -> showPortfolio());
        addToolbarComponent(portfolioButton);

        if (canEdit) {
            CustomButton addButton = new CustomButton("Add Investor");
            addButton.addActionListener(e -> {
                if (showInvestorDialog(this, null)) loadInvestors();
            });
            CustomButton editButton = new CustomButton("Edit");
            editButton.addActionListener(e -> editSelected());
            CustomButton deactivateButton = new CustomButton("Deactivate");
            deactivateButton.setColors(new Color(231, 76, 60), new Color(192, 57, 43), Color.WHITE);
            deactivateButton.addActionListener(e -> deactivateSelected());
            addToolbarComponent(addButton);
            addToolbarComponent(editButton);
            addToolbarComponent(deactivateButton);
        }

        table.getColumnModel().getColumn(0).setMaxWidth(50);
        setContent(table.inScrollPane());
        loadInvestors();
    }

    private void loadInvestors() {
        try {
            String term = searchField.getText().trim();
            List<Investor> investors = term.isEmpty()
                    ? investorController.getAllInvestors()
                    : investorController.searchInvestors(term);
            List<Object[]> rows = new ArrayList<>();
            for (Investor i : investors) {
                rows.add(new Object[]{
                        i.getInvestorId(), i.getFullName().trim(), i.getPanNumber(), i.getPhone(), i.getEmail(),
                        i.getCity(), i.getRiskProfile(), i.getKycStatus(), i.isActive() ? "Active" : "Inactive"});
            }
            table.setRows(rows);
            setSubtitle(rows.size() + " investors");
        } catch (Exception e) {
            showError(this, e);
        }
    }

    private Investor selectedInvestor() throws Exception {
        Object id = table.getSelectedValue(0);
        if (id == null) {
            throw new IllegalArgumentException("Select an investor in the table first");
        }
        return investorController.getInvestorById((Integer) id);
    }

    private void editSelected() {
        try {
            if (showInvestorDialog(this, selectedInvestor())) loadInvestors();
        } catch (Exception e) {
            showError(this, e);
        }
    }

    private void deactivateSelected() {
        try {
            Investor investor = selectedInvestor();
            int choice = JOptionPane.showConfirmDialog(this,
                    "Deactivate " + investor.getFullName().trim() + "? Their history is kept.",
                    "Confirm", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                investorController.deleteInvestor(investor.getInvestorId());
                loadInvestors();
            }
        } catch (Exception e) {
            showError(this, e);
        }
    }

    private void showPortfolio() {
        try {
            Investor investor = selectedInvestor();
            Report report = new ReportController().getInvestorPortfolio(investor);
            ReportView.showReportDialog(this, report);
        } catch (Exception e) {
            showError(this, e);
        }
    }

    /**
     * Add (existing == null) or edit an investor. Returns true if something was saved.
     * Public so the dashboard's "Add New Investor" quick action can reuse it.
     */
    public static boolean showInvestorDialog(Component parent, Investor existing) {
        InvestorController controller = new InvestorController();

        JTextField firstName = new JTextField(20);
        JTextField lastName = new JTextField();
        Calendar defaultDob = Calendar.getInstance();
        defaultDob.add(Calendar.YEAR, -25);
        JSpinner dob = createDateSpinner(defaultDob.getTime());
        JComboBox<String> gender = new JComboBox<>(new String[]{"MALE", "FEMALE", "OTHER"});
        JTextField pan = new JTextField();
        JTextField aadhar = new JTextField();
        JTextField email = new JTextField();
        JTextField phone = new JTextField();
        JTextField address1 = new JTextField();
        JTextField address2 = new JTextField();
        JTextField city = new JTextField();
        JTextField state = new JTextField();
        JTextField postalCode = new JTextField();
        JTextField occupation = new JTextField();
        JTextField income = new JTextField("0");
        JComboBox<String> risk = new JComboBox<>(new String[]{"CONSERVATIVE", "MODERATE", "AGGRESSIVE"});
        JComboBox<String> kyc = new JComboBox<>(new String[]{"PENDING", "VERIFIED", "REJECTED"});
        risk.setSelectedItem("MODERATE");

        if (existing != null) {
            firstName.setText(existing.getFirstName());
            lastName.setText(existing.getLastName());
            if (existing.getDateOfBirth() != null) dob.setValue(existing.getDateOfBirth());
            gender.setSelectedItem(existing.getGender());
            pan.setText(existing.getPanNumber());
            pan.setEditable(false); // PAN identifies the investor and is not updated
            aadhar.setText(existing.getAadharNumber());
            email.setText(existing.getEmail());
            phone.setText(existing.getPhone());
            address1.setText(existing.getAddressLine1());
            address2.setText(existing.getAddressLine2());
            city.setText(existing.getCity());
            state.setText(existing.getState());
            postalCode.setText(existing.getPostalCode());
            occupation.setText(existing.getOccupation());
            income.setText(String.valueOf(existing.getAnnualIncome()));
            risk.setSelectedItem(existing.getRiskProfile());
            kyc.setSelectedItem(existing.getKycStatus());
        }

        JPanel form = createForm(
                new String[]{"First name*", "Last name*", "Date of birth*", "Gender*", "PAN*", "Aadhaar",
                        "Email", "Phone (10 digits)*", "Address line 1", "Address line 2", "City", "State",
                        "Postal code", "Occupation", "Annual income", "Risk profile", "KYC status"},
                new JComponent[]{firstName, lastName, dob, gender, pan, aadhar, email, phone, address1,
                        address2, city, state, postalCode, occupation, income, risk, kyc});

        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, new JScrollPane(form),
                    existing == null ? "Add Investor" : "Edit Investor",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return false;
            try {
                Investor inv = existing == null ? new Investor() : existing;
                inv.setFirstName(firstName.getText().trim());
                inv.setLastName(lastName.getText().trim());
                inv.setDateOfBirth((Date) dob.getValue());
                inv.setGender((String) gender.getSelectedItem());
                inv.setPanNumber(pan.getText().trim().toUpperCase());
                inv.setAadharNumber(emptyToNull(aadhar.getText()));
                inv.setEmail(emptyToNull(email.getText()));
                inv.setPhone(phone.getText().trim());
                inv.setAddressLine1(address1.getText().trim());
                inv.setAddressLine2(address2.getText().trim());
                inv.setCity(city.getText().trim());
                inv.setState(state.getText().trim());
                inv.setPostalCode(postalCode.getText().trim());
                inv.setOccupation(occupation.getText().trim());
                inv.setAnnualIncome(FundView.parse(income, "Annual income"));
                inv.setRiskProfile((String) risk.getSelectedItem());
                inv.setKycStatus((String) kyc.getSelectedItem());

                if (existing == null) {
                    if (controller.getInvestorByPan(inv.getPanNumber()) != null) {
                        throw new IllegalArgumentException("An investor with PAN " + inv.getPanNumber() + " already exists");
                    }
                    controller.addInvestor(inv);
                } else {
                    controller.updateInvestor(inv);
                }
                return true;
            } catch (Exception ex) {
                showError(parent, ex);
            }
        }
    }

    private static String emptyToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}
