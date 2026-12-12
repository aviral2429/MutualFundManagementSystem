package com.mutualfund.view.components;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;

/**
 * Read-only, sortable table with striped rows, right-aligned numbers
 * and coloured gain/loss values.
 */
public class CustomTable extends JTable {
    private static final Color STRIPE = new Color(242, 246, 250);
    private static final Color GAIN = new Color(39, 174, 96);
    private static final Color LOSS = new Color(192, 57, 43);
    private static final DecimalFormat NUMBER = new DecimalFormat("#,##0.00##");

    private final DefaultTableModel model;

    public CustomTable(String[] columns) {
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                for (int r = 0; r < getRowCount(); r++) {
                    Object v = getValueAt(r, columnIndex);
                    if (v != null) return v.getClass();
                }
                return Object.class;
            }
        };
        setModel(model);
        setRowSorter(new TableRowSorter<>(model));
        setRowHeight(26);
        setFont(new Font("Arial", Font.PLAIN, 13));
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFillsViewportHeight(true);
        setShowVerticalLines(false);
        setGridColor(new Color(222, 226, 230));
        getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        getTableHeader().setReorderingAllowed(false);
        setDefaultRenderer(Object.class, new Renderer());
        setDefaultRenderer(Number.class, new Renderer());
        setDefaultRenderer(Double.class, new Renderer());
        setDefaultRenderer(Integer.class, new Renderer());
    }

    public void setRows(List<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
        }
    }

    public void setColumns(String[] columns) {
        model.setColumnIdentifiers(columns);
    }

    public void addRow(Object[] row) {
        model.addRow(row);
    }

    public void clear() {
        model.setRowCount(0);
    }

    /**
     * Value of a column in the selected row (in model order), or null if nothing is selected
     */
    public Object getSelectedValue(int column) {
        int viewRow = getSelectedRow();
        if (viewRow < 0) return null;
        return model.getValueAt(convertRowIndexToModel(viewRow), column);
    }

    public DefaultTableModel getTableModel() {
        return model;
    }

    public JScrollPane inScrollPane() {
        JScrollPane sp = new JScrollPane(this);
        sp.setBorder(BorderFactory.createLineBorder(new Color(222, 226, 230)));
        return sp;
    }

    private class Renderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Object display = value instanceof Double ? NUMBER.format(value) : value;
            Component c = super.getTableCellRendererComponent(table, display, isSelected, hasFocus, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            setHorizontalAlignment(value instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);

            if (!isSelected) {
                c.setBackground(row % 2 == 0 ? Color.WHITE : STRIPE);
                c.setForeground(Color.DARK_GRAY);
                String header = table.getColumnName(column).toLowerCase();
                if (value instanceof Number && header.startsWith("gain")) {
                    double v = ((Number) value).doubleValue();
                    c.setForeground(v > 0 ? GAIN : v < 0 ? LOSS : Color.DARK_GRAY);
                }
            }
            return c;
        }
    }
}
