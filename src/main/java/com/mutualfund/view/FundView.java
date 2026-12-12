package com.mutualfund.view;

import com.mutualfund.controller.FundController;
import com.mutualfund.model.Fund;
import com.mutualfund.model.User;
import com.mutualfund.view.components.CustomButton;
import com.mutualfund.view.components.CustomPanel;
import com.mutualfund.view.components.CustomTable;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Screen listing all mutual funds with search, type filter, add/edit and NAV update.
 * Only ADMIN and MANAGER users can change fund data.
 */
public class FundView extends CustomPanel {
    private static final String[] COLUMNS = {
            "ID", "Fund", "AMC", "Category", "Type", "NAV", "1Y %", "3Y %", "5Y %", "Expense %", "AUM (Cr)"};

    private final FundController fundController = new FundController();
    private final boolean canEdit;
    private final CustomTable table = new CustomTable(COLUMNS);
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> typeFilter;

    public FundView(User user) {
        super("Mutual Funds", "All active schemes with trailing returns");
        this.canEdit = "ADMIN".equals(user.getRole()) || "MANAGER".equals(user.getRole());

        String[] types = FundController.getFundTypes();
        String[] filterOptions = new String[types.length + 1];
        filterOptions[0] = "All types";
        System.arraycopy(types, 0, filterOptions, 1, types.length);
        typeFilter = new JComboBox<>(filterOptions);

        searchField.setToolTipText("Search by fund or AMC name");
        searchField.addActionListener(e -> loadFunds());
        typeFilter.addActionListener(e -> loadFunds());
        addToolbarComponent(new JLabel("Search:"));
        addToolbarComponent(searchField);
        addToolbarComponent(typeFilter);

        if (canEdit) {
            CustomButton addButton = new CustomButton("Add Fund");
            addButton.addActionListener(e -> showFundDialog(null));
            CustomButton editButton = new CustomButton("Edit");
            editButton.addActionListener(e -> editSelected());
            CustomButton navButton = new CustomButton("Update NAV");
            navButton.addActionListener(e -> updateNavForSelected());
            addToolbarComponent(addButton);
            addToolbarComponent(editButton);
            addToolbarComponent(navButton);
        }

        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(240);
        setContent(table.inScrollPane());
        loadFunds();
    }

    private void loadFunds() {
        try {
            List<Fund> funds;
            String type = (String) typeFilter.getSelectedItem();
            if (type != null && !type.startsWith("All")) {
                funds = fundController.getFundsByType(type);
            } else {
                funds = fundController.searchFunds(searchField.getText());
            }
            String term = searchField.getText().trim().toLowerCase();
            List<Object[]> rows = new ArrayList<>();
            for (Fund f : funds) {
                if (!term.isEmpty() && !(f.getFundName() + " " + f.getAmcName()).toLowerCase().contains(term)) {
                    continue;
                }
                rows.add(new Object[]{
                        f.getFundId(), f.getFundName(), f.getAmcName(), f.getCategoryName(), f.getFundType(),
                        f.getNav(), f.getOneYearReturn(), f.getThreeYearReturn(), f.getFiveYearReturn(),
                        f.getExpenseRatio(), Math.round(f.getFundSize() / 1e5) / 100.0});
            }
            table.setRows(rows);
            setSubtitle(rows.size() + " funds");
        } catch (Exception e) {
            showError(this, e);
        }
    }

    private Fund selectedFund() throws Exception {
        Object id = table.getSelectedValue(0);
        if (id == null) {
            throw new IllegalArgumentException("Select a fund in the table first");
        }
        return fundController.getFundById((Integer) id);
    }

    private void editSelected() {
        try {
            showFundDialog(selectedFund());
        } catch (Exception e) {
            showError(this, e);
        }
    }

    private void updateNavForSelected() {
        try {
            Fund fund = selectedFund();
            String input = JOptionPane.showInputDialog(this,
                    "New NAV for " + fund.getFundName() + " (current " + fund.getNav() + "):",
                    "Update NAV", JOptionPane.QUESTION_MESSAGE);
            if (input == null) return;
            double nav;
            try {
                nav = Double.parseDouble(input.trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("NAV must be a number");
            }
            fundController.updateNav(fund.getFundId(), nav);
            loadFunds();
        } catch (Exception e) {
            showError(this, e);
        }
    }

    /**
     * Add (existing == null) or edit a fund
     */
    private void showFundDialog(Fund existing) {
        try {
            List<Fund.Option> amcs = fundController.getAmcOptions();
            List<Fund.Option> categories = fundController.getCategoryOptions();

            JTextField name = new JTextField(25);
            JComboBox<Fund.Option> amc = new JComboBox<>(amcs.toArray(new Fund.Option[0]));
            JComboBox<Fund.Option> category = new JComboBox<>(categories.toArray(new Fund.Option[0]));
            JComboBox<String> type = new JComboBox<>(FundController.getFundTypes());
            JTextField nav = new JTextField();
            JTextField minInvestment = new JTextField("500");
            JTextField expense = new JTextField();
            JSpinner launch = createDateSpinner(new Date());
            JTextField manager = new JTextField();
            JTextField benchmark = new JTextField();
            JTextField exitLoad = new JTextField("Nil");
            JTextField lockIn = new JTextField("0");
            JTextField aumCr = new JTextField("0");
            JTextArea objective = new JTextArea(3, 25);
            objective.setLineWrap(true);
            objective.setWrapStyleWord(true);

            if (existing != null) {
                name.setText(existing.getFundName());
                selectOption(amc, existing.getAmcId());
                selectOption(category, existing.getCategoryId());
                type.setSelectedItem(existing.getFundType());
                nav.setText(String.valueOf(existing.getNav()));
                minInvestment.setText(String.valueOf(existing.getMinInvestment()));
                expense.setText(String.valueOf(existing.getExpenseRatio()));
                if (existing.getLaunchDate() != null) launch.setValue(existing.getLaunchDate());
                launch.setEnabled(false); // launch date is not editable after creation
                manager.setText(existing.getFundManager());
                benchmark.setText(existing.getBenchmark());
                exitLoad.setText(existing.getExitLoad());
                lockIn.setText(String.valueOf(existing.getLockInPeriod()));
                aumCr.setText(String.valueOf(existing.getFundSize() / 1e7));
                objective.setText(existing.getInvestmentObjective());
            }

            JPanel form = createForm(
                    new String[]{"Fund name*", "AMC*", "Category*", "Type*", "NAV*", "Min. investment",
                            "Expense ratio %*", "Launch date", "Fund manager", "Benchmark", "Exit load",
                            "Lock-in (months)", "AUM (Crore)", "Objective"},
                    new JComponent[]{name, amc, category, type, nav, minInvestment, expense, launch, manager,
                            benchmark, exitLoad, lockIn, aumCr, new JScrollPane(objective)});

            while (true) {
                int result = JOptionPane.showConfirmDialog(this, form,
                        existing == null ? "Add Fund" : "Edit Fund", JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE);
                if (result != JOptionPane.OK_OPTION) return;
                try {
                    Fund f = existing == null ? new Fund() : existing;
                    f.setFundName(name.getText().trim());
                    f.setAmcId(amc.getSelectedItem() == null ? 0 : ((Fund.Option) amc.getSelectedItem()).getId());
                    f.setCategoryId(category.getSelectedItem() == null ? 0 : ((Fund.Option) category.getSelectedItem()).getId());
                    f.setFundType((String) type.getSelectedItem());
                    f.setNav(parse(nav, "NAV"));
                    f.setMinInvestment(parse(minInvestment, "Minimum investment"));
                    f.setExpenseRatio(parse(expense, "Expense ratio"));
                    f.setLaunchDate((Date) launch.getValue());
                    f.setFundManager(manager.getText().trim());
                    f.setBenchmark(benchmark.getText().trim());
                    f.setExitLoad(exitLoad.getText().trim());
                    f.setLockInPeriod((int) parse(lockIn, "Lock-in"));
                    f.setFundSize(parse(aumCr, "AUM") * 1e7);
                    f.setInvestmentObjective(objective.getText().trim());

                    if (existing == null) {
                        fundController.addFund(f);
                    } else {
                        fundController.updateFund(f);
                    }
                    loadFunds();
                    return;
                } catch (Exception ex) {
                    showError(this, ex); // keep the dialog open so the user can fix the input
                }
            }
        } catch (Exception e) {
            showError(this, e);
        }
    }

    private static void selectOption(JComboBox<Fund.Option> box, int id) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).getId() == id) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    static double parse(JTextField field, String label) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(label + " is required");
        }
        try {
            return Double.parseDouble(text.replace(",", ""));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a number");
        }
    }
}
