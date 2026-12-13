package parksmart;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicArrowButton;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;
import static parksmart.MainFrame.*;

public class VehiclePanel extends JPanel {

    private ParkingManager manager;

    private JTextField ownerField = new JTextField();
    private JTextField numberField = new JTextField();
    private JTextField searchField = new JTextField(18);

    private JComboBox<String> typeBox = new JComboBox<>(
            new String[]{"Car", "Motorcycle"});

    private JTable table;
    private DefaultTableModel tableModel;

    private JLabel statusLabel =
            label("", 12, Font.PLAIN, MUTED);

    private JLabel recordCount =
            label("", 12, Font.PLAIN, MUTED);

    public VehiclePanel(ParkingManager manager) {

        this.manager = manager;

        setLayout(new BorderLayout(0, 16));
        setBackground(BG);

        setBorder(BorderFactory.createEmptyBorder(
                20, 24, 20, 24));

        // Page heading
        JPanel top = new JPanel(new BorderLayout(0, 16));

        top.setOpaque(false);

        JPanel heading = new JPanel(
                new GridLayout(2, 1, 0, 4));

        heading.setOpaque(false);

        heading.add(label(
                "Vehicle management", 28, Font.BOLD, TEXT));

        heading.add(label(
                "Register, manage and check out parked vehicles.",
                13, Font.PLAIN, MUTED));

        top.add(heading, BorderLayout.NORTH);

        // Registration form
        JPanel form = card(new BorderLayout(0, 16));

        form.add(label(
                "Register a vehicle", 17, Font.BOLD, TEXT),
                BorderLayout.NORTH);

        JPanel fields = new JPanel(
                new GridLayout(1, 3, 12, 0));

        fields.setOpaque(false);

        styleField(ownerField);
        styleField(numberField);
        styleDropdown();

        fields.add(fieldPanel("Owner name", ownerField));

        fields.add(fieldPanel("Vehicle number", numberField));

        fields.add(fieldPanel("Vehicle type", typeBox));

        form.add(fields, BorderLayout.CENTER);

        // Form buttons
        JPanel formActions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));

        formActions.setOpaque(false);

        JButton addButton = button(
                "+ Register vehicle", BLUE);

        JButton updateButton = button(
                "Update", SECONDARY);

        JButton clearButton = button(
                "Clear", SECONDARY);

        formActions.add(addButton);
        formActions.add(updateButton);
        formActions.add(clearButton);

        form.add(formActions, BorderLayout.SOUTH);

        top.add(form, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);

        // Active vehicles section
        JPanel records = card(new BorderLayout(0, 14));

        JPanel recordsTop = new JPanel(
                new BorderLayout(0, 12));

        recordsTop.setOpaque(false);

        JPanel tableTitle = new JPanel(
                new BorderLayout());

        tableTitle.setOpaque(false);

        tableTitle.add(label(
                "Active vehicles", 17, Font.BOLD, TEXT),
                BorderLayout.WEST);

        tableTitle.add(recordCount, BorderLayout.EAST);

        recordsTop.add(tableTitle, BorderLayout.NORTH);

        // Search controls
        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));

        searchPanel.setOpaque(false);

        styleField(searchField);

        JButton searchButton = button("Search", BLUE);

        JButton showAllButton = button(
                "Show all", SECONDARY);

        searchPanel.add(label(
                "Search", 13, Font.PLAIN, MUTED));

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        recordsTop.add(searchPanel, BorderLayout.SOUTH);

        records.add(recordsTop, BorderLayout.NORTH);

        // Vehicle table
        String[] columns = {
            "Vehicle number",
            "Owner",
            "Type",
            "Slot",
            "Entry time"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {

                return false;
            }
        };

        table = new JTable(tableModel);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane tableScroll = styleTable(table);

        table.getColumnModel()
                .getColumn(0).setPreferredWidth(165);

        table.getColumnModel()
                .getColumn(3).setPreferredWidth(55);

        table.getColumnModel()
                .getColumn(4).setPreferredWidth(145);

        records.add(tableScroll, BorderLayout.CENTER);

        // Checkout and delete buttons
        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0));

        actions.setOpaque(false);

        JButton checkoutButton = button(
                "Checkout vehicle", GREEN);

        JButton deleteButton = button(
                "Delete vehicle", RED);

        actions.add(checkoutButton);
        actions.add(deleteButton);

        records.add(actions, BorderLayout.SOUTH);

        add(records, BorderLayout.CENTER);

        // Footer
        add(statusLabel, BorderLayout.SOUTH);

        // Button actions
        addButton.addActionListener(e -> registerVehicle());

        updateButton.addActionListener(e -> updateVehicle());

        clearButton.addActionListener(e -> clearForm());

        searchButton.addActionListener(e -> refreshTable());

        searchField.addActionListener(e -> refreshTable());

        checkoutButton.addActionListener(e -> checkoutVehicle());

        deleteButton.addActionListener(e -> deleteVehicle());

        showAllButton.addActionListener(e -> {

            searchField.setText("");

            refreshTable();
        });

        // Load selected vehicle into the form
        table.getSelectionModel().addListSelectionListener(e -> {

            int row = table.getSelectedRow();

            if (!e.getValueIsAdjusting() && row != -1) {

                numberField.setText(
                        table.getValueAt(row, 0).toString());

                ownerField.setText(
                        table.getValueAt(row, 1).toString());

                typeBox.setSelectedItem(
                        table.getValueAt(row, 2).toString());
            }
        });

        refreshTable();
    }

    // Create input section
    private JPanel fieldPanel(String title, JComponent field) {

        JPanel panel = new JPanel(
                new BorderLayout(0, 8));

        panel.setOpaque(false);

        panel.add(label(
                title, 13, Font.PLAIN, MUTED),
                BorderLayout.NORTH);

        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    // Customize vehicle type dropdown
    private void styleDropdown() {

        typeBox.setUI(new BasicComboBoxUI() {

            @Override
            protected JButton createArrowButton() {

                return new BasicArrowButton(
                        SwingConstants.SOUTH,
                        SECONDARY,
                        BORDER,
                        TEXT,
                        BORDER);
            }
        });

        typeBox.setBackground(FIELD);
        typeBox.setForeground(TEXT);

        typeBox.setFont(
                new Font("SansSerif", Font.PLAIN, 14));

        typeBox.setPreferredSize(new Dimension(120, 40));

        typeBox.setBorder(
                BorderFactory.createLineBorder(BORDER));

        typeBox.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focus);

                setForeground(TEXT);

                if (selected) {

                    setBackground(BLUE);

                } else {

                    setBackground(FIELD);
                }

                setBorder(BorderFactory.createEmptyBorder(
                        6, 10, 6, 10));

                return this;
            }
        });
    }

    // Register a vehicle
    private void registerVehicle() {

        try {

            Vehicle vehicle = manager.addVehicle(
                    ownerField.getText(),
                    numberField.getText(),
                    typeBox.getSelectedItem().toString());

            resetView();

            message(this,
                    "Registration successful",
                    "Vehicle registered successfully.\n"
                    + "Assigned parking slot: "
                    + String.format("P%02d",
                            vehicle.getParkingSlot()));

        } catch (IllegalArgumentException e) {

            message(this,
                    "Registration error",
                    e.getMessage());
        }
    }

    // Update vehicle information
    private void updateVehicle() {

        int row = table.getSelectedRow();

        if (row == -1) {

            message(this,
                    "No vehicle selected",
                    "Please select a vehicle from the table.");

            return;
        }

        String oldNumber =
                table.getValueAt(row, 0).toString();

        String oldType =
                table.getValueAt(row, 2).toString();

        if (!oldType.equals(
                typeBox.getSelectedItem().toString())) {

            message(this,
                    "Invalid update",
                    "Vehicle type cannot be changed.");

            return;
        }

        try {

            manager.updateVehicle(
                    oldNumber,
                    ownerField.getText(),
                    numberField.getText());

            resetView();

            message(this,
                    "Update successful",
                    "Vehicle information has been updated.");

        } catch (IllegalArgumentException e) {

            message(this, "Update error", e.getMessage());
        }
    }

    // Checkout vehicle
    private void checkoutVehicle() {

        int row = table.getSelectedRow();

        if (row == -1) {

            message(this,
                    "No vehicle selected",
                    "Please select a vehicle to check out.");

            return;
        }

        String number =
                table.getValueAt(row, 0).toString();

        boolean confirmed = confirm(
                this,
                "Confirm checkout",
                "Check out vehicle " + number
                + " and collect its parking fee?",
                "Checkout",
                GREEN);

        if (confirmed) {

            try {

                String receipt =
                        manager.checkoutVehicle(number);

                resetView();

                showReceipt(receipt);

            } catch (IllegalArgumentException e) {

                message(this,
                        "Checkout error",
                        e.getMessage());
            }
        }
    }

    // Professional parking receipt
    private void showReceipt(String receipt) {

        String[] lines = receipt.split("\n");

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "ParkSmart - Parking Receipt",
                Dialog.ModalityType.APPLICATION_MODAL);

        dialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE);

        JPanel body = card(new BorderLayout(0, 18));

        // Receipt header
        JPanel header = new JPanel(
                new GridLayout(0, 1, 0, 6));

        header.setOpaque(false);

        header.add(label(
                "ParkSmart", 28, Font.BOLD, TEXT));

        header.add(label(
                "VEHICLE CHECKOUT RECEIPT",
                11, Font.BOLD, MUTED));

        header.add(label(
                "Checkout successful",
                14, Font.BOLD, TEAL));

        body.add(header, BorderLayout.NORTH);

        // Receipt information
        JPanel details = new JPanel(
                new GridLayout(0, 2, 16, 12));

        details.setOpaque(false);

        details.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                        1, 0, 1, 0, BORDER),
                BorderFactory.createEmptyBorder(
                        16, 4, 16, 4)));

        for (int i = 1; i < lines.length - 1; i++) {

            String[] parts = lines[i].split(": ", 2);

            if (parts.length == 2) {

                String value = parts[1];

                if (parts[0].equals("Slot")) {

                    value = String.format(
                            "P%02d", Integer.parseInt(value));
                }

                JLabel nameLabel = label(
                        parts[0], 13, Font.PLAIN, MUTED);

                JLabel valueLabel = label(
                        value, 13, Font.BOLD, TEXT);

                valueLabel.setHorizontalAlignment(
                        SwingConstants.RIGHT);

                details.add(nameLabel);
                details.add(valueLabel);
            }
        }

        body.add(details, BorderLayout.CENTER);

        // Payment summary
        JPanel bottom = new JPanel(
                new BorderLayout(0, 14));

        bottom.setOpaque(false);

        JPanel payment = new JPanel(
                new GridLayout(0, 1, 0, 8));

        payment.setBackground(new Color(19, 52, 49));

        payment.setBorder(BorderFactory.createEmptyBorder(
                16, 16, 16, 16));

        payment.add(label(
                "PARKING FEE", 11, Font.BOLD, TEAL));

        String amount = lines[lines.length - 1]
                .replace("Total Fee: ", "");

        payment.add(label(
                amount, 30, Font.BOLD, TEAL));

        payment.add(label(
                "Thank you for using ParkSmart.",
                12, Font.PLAIN, TEXT));

        bottom.add(payment, BorderLayout.CENTER);

        JButton doneButton = button("Done", BLUE);

        doneButton.addActionListener(e -> dialog.dispose());

        bottom.add(doneButton, BorderLayout.SOUTH);

        body.add(bottom, BorderLayout.SOUTH);

        // Automatically size the receipt
        dialog.setContentPane(body);

        dialog.setMinimumSize(new Dimension(410, 0));

        dialog.getRootPane().setDefaultButton(doneButton);

        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(
                        KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.pack();

        dialog.setLocationRelativeTo(this);

        dialog.setVisible(true);
    }

    // Delete vehicle
    private void deleteVehicle() {

        int row = table.getSelectedRow();

        if (row == -1) {

            message(this,
                    "No vehicle selected",
                    "Please select a vehicle to delete.");

            return;
        }

        String number =
                table.getValueAt(row, 0).toString();

        boolean confirmed = confirm(
                this,
                "Delete vehicle",
                "Remove " + number
                + " without collecting a parking fee?",
                "Delete",
                RED);

        if (confirmed) {

            try {

                manager.removeVehicle(number);

                resetView();

                message(this,
                        "Vehicle deleted",
                        "The vehicle has been removed.");

            } catch (IllegalArgumentException e) {

                message(this,
                        "Delete error",
                        e.getMessage());
            }
        }
    }

    // Clear registration form
    private void clearForm() {

        table.clearSelection();

        ownerField.setText("");
        numberField.setText("");

        typeBox.setSelectedIndex(0);
    }

    // Reset search and form
    private void resetView() {

        searchField.setText("");

        refreshTable();
    }

    // Refresh vehicle table
    public void refreshTable() {

        clearForm();

        tableModel.setRowCount(0);

        String search = searchField.getText()
                .trim().toLowerCase();

        ArrayList<Vehicle> vehicles = manager.getVehicles();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd MMM, hh:mm a");

        int count = 0;

        for (Vehicle vehicle : vehicles) {

            String number =
                    vehicle.getVehicleNumber().toLowerCase();

            String owner =
                    vehicle.getOwnerName().toLowerCase();

            if (number.contains(search) || owner.contains(search)) {

                tableModel.addRow(new Object[]{

                    vehicle.getVehicleNumber(),

                    vehicle.getOwnerName(),

                    vehicle.getVehicleType(),

                    String.format("P%02d",
                            vehicle.getParkingSlot()),

                    vehicle.getEntryTime().format(formatter)
                });

                count++;
            }
        }

        recordCount.setText(
                count + " of " + vehicles.size() + " vehicles");

        statusLabel.setText(
                "Parked: " + manager.getTotalVehicles()
                + "     |     Available: "
                + manager.getAvailableSlots()
                + "     |     Capacity: "
                + manager.getCapacity());
    }
}