package parksmart;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;

public class MainFrame extends JFrame {

    // Shared colors
    static final Color BG = new Color(12, 19, 30);
    static final Color SIDEBAR = new Color(16, 25, 39);
    static final Color SURFACE = new Color(24, 35, 51);
    static final Color FIELD = new Color(14, 23, 36);
    static final Color BORDER = new Color(48, 64, 83);
    static final Color TEXT = new Color(239, 245, 251);
    static final Color MUTED = new Color(166, 184, 204);
    static final Color BLUE = new Color(37, 99, 235);
    static final Color TEAL = new Color(94, 234, 212);
    static final Color GREEN = new Color(21, 128, 91);
    static final Color RED = new Color(171, 47, 67);
    static final Color SECONDARY = new Color(45, 60, 79);

    private ParkingManager manager = new ParkingManager();
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    public MainFrame() {

        // Dropdown colors
        UIManager.put("ComboBox.background", FIELD);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", BLUE);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("ComboBox.disabledBackground", FIELD);
        UIManager.put("ComboBox.disabledForeground", MUTED);

        setTitle("ParkSmart | Parking Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 680));

        Rectangle screen = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();

        setSize(
                Math.min(1160, screen.width),
                Math.min(800, screen.height));

        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar navigation
        JPanel sidebar = new JPanel(new BorderLayout(0, 24));

        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(204, 0));

        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER),
                BorderFactory.createEmptyBorder(24, 16, 20, 16)));

        // Brand section
        JPanel brand = new JPanel(new BorderLayout(0, 12));

        brand.setOpaque(false);

        JLabel logo = label("P", 25, Font.BOLD, BG);

        logo.setHorizontalAlignment(SwingConstants.CENTER);
        logo.setOpaque(true);
        logo.setBackground(TEAL);
        logo.setPreferredSize(new Dimension(42, 42));

        JPanel logoRow = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0));

        logoRow.setOpaque(false);
        logoRow.add(logo);

        brand.add(logoRow, BorderLayout.NORTH);

        JPanel brandText = new JPanel(
                new GridLayout(2, 1, 0, 4));

        brandText.setOpaque(false);

        brandText.add(label(
                "ParkSmart", 23, Font.BOLD, TEXT));

        brandText.add(label(
                "PARKING WORKSPACE", 10, Font.BOLD, MUTED));

        brand.add(brandText, BorderLayout.CENTER);

        sidebar.add(brand, BorderLayout.NORTH);

        // Navigation menu
        JPanel menu = new JPanel();

        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        JLabel menuTitle = label(
                "WORKSPACE", 11, Font.BOLD, MUTED);

        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        menu.add(menuTitle);
        menu.add(Box.createVerticalStrut(12));

        JButton dashboardButton = button("Dashboard", BLUE);

        JButton vehicleButton = button(
                "Manage Vehicles", SECONDARY);

        dashboardButton.setHorizontalAlignment(
                SwingConstants.LEFT);

        vehicleButton.setHorizontalAlignment(
                SwingConstants.LEFT);

        dashboardButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        vehicleButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        dashboardButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 43));

        vehicleButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 43));

        menu.add(dashboardButton);
        menu.add(Box.createVerticalStrut(8));
        menu.add(vehicleButton);

        sidebar.add(menu, BorderLayout.CENTER);

        // Sidebar footer
        JPanel footer = new JPanel(
                new GridLayout(0, 1, 0, 7));

        footer.setOpaque(false);

        footer.setBorder(BorderFactory.createMatteBorder(
                1, 0, 0, 0, BORDER));

        footer.add(label(
                "PARKING RATES", 11, Font.BOLD, TEAL));

        footer.add(label(
                "Car   BDT 30 / hr", 12, Font.PLAIN, TEXT));

        footer.add(label(
                "Bike  BDT 10 / hr", 12, Font.PLAIN, TEXT));

        footer.add(label(
                "Automatic data saving", 11, Font.PLAIN, MUTED));

        sidebar.add(footer, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);

        // Create both application screens
        DashboardPanel dashboard = new DashboardPanel(manager);

        VehiclePanel vehicles = new VehiclePanel(manager);

        mainPanel.add(dashboard, "Dashboard");
        mainPanel.add(vehicles, "Vehicles");

        add(mainPanel, BorderLayout.CENTER);

        // Dashboard navigation
        dashboardButton.addActionListener(e -> {

            dashboard.refreshDashboard();

            cardLayout.show(mainPanel, "Dashboard");

            dashboardButton.setBackground(BLUE);
            vehicleButton.setBackground(SECONDARY);
        });

        // Vehicle management navigation
        vehicleButton.addActionListener(e -> {

            vehicles.refreshTable();

            cardLayout.show(mainPanel, "Vehicles");

            vehicleButton.setBackground(BLUE);
            dashboardButton.setBackground(SECONDARY);
        });
    }

    // Styled label
    static JLabel label(String text, int size,
                        int style, Color color) {

        JLabel label = new JLabel(text);

        label.putClientProperty("html.disable", Boolean.TRUE);
        label.setFont(new Font("SansSerif", style, size));
        label.setForeground(color);

        return label;
    }

    // Styled card
    static JPanel card(LayoutManager layout) {

        JPanel panel = new JPanel(layout);

        panel.setBackground(SURFACE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        return panel;
    }

    // Styled button
    static JButton button(String text, Color color) {

        JButton button = new JButton(text);

        button.setUI(new BasicButtonUI());

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));

        button.setOpaque(true);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setBorder(buttonBorder(BORDER));

        button.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {
                button.setBorder(buttonBorder(TEAL));
            }

            @Override
            public void focusLost(FocusEvent e) {
                button.setBorder(buttonBorder(BORDER));
            }
        });

        return button;
    }

    // Button border
    private static javax.swing.border.Border buttonBorder(
            Color color) {

        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color),
                BorderFactory.createEmptyBorder(10, 13, 10, 13));
    }

    // Styled text field
    static void styleField(JTextField field) {

        field.setBackground(FIELD);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);

        field.setSelectionColor(BLUE);
        field.setSelectedTextColor(Color.WHITE);

        field.setFont(new Font("SansSerif", Font.PLAIN, 14));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(9, 10, 9, 10)));
    }

    // Styled table
    static JScrollPane styleTable(JTable table) {

        table.setBackground(FIELD);
        table.setForeground(TEXT);

        table.setFont(new Font("SansSerif", Font.PLAIN, 13));

        table.setRowHeight(34);
        table.setShowGrid(false);

        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        table.setSelectionBackground(BLUE);
        table.setSelectionForeground(Color.WHITE);

        table.getTableHeader().setReorderingAllowed(false);

        table.getTableHeader().setPreferredSize(
                new Dimension(0, 35));

        // Alternating table rows
        table.setDefaultRenderer(
                Object.class, new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value,
                    boolean selected, boolean focus,
                    int row, int column) {

                super.getTableCellRendererComponent(
                        t, value, selected, focus, row, column);

                putClientProperty("html.disable", Boolean.TRUE);

                setBorder(BorderFactory.createEmptyBorder(
                        0, 10, 0, 10));

                setForeground(TEXT);

                if (selected) {

                    setBackground(BLUE);

                } else if (row % 2 == 0) {

                    setBackground(FIELD);

                } else {

                    setBackground(SURFACE);
                }

                return this;
            }
        });

        // Table header
        table.getTableHeader().setDefaultRenderer(
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value,
                    boolean selected, boolean focus,
                    int row, int column) {

                super.getTableCellRendererComponent(
                        t, value, false, false, row, column);

                setBackground(SECONDARY);
                setForeground(TEXT);

                setFont(new Font("SansSerif", Font.BOLD, 12));

                setBorder(BorderFactory.createEmptyBorder(
                        0, 10, 0, 10));

                return this;
            }
        });

        JScrollPane pane = new JScrollPane(table);

        pane.getViewport().setBackground(FIELD);

        pane.setBorder(BorderFactory.createLineBorder(BORDER));

        styleScrollPane(pane);

        return pane;
    }

    // Styled scrollbar
    static void styleScrollPane(JScrollPane pane) {

        JScrollBar bar = pane.getVerticalScrollBar();

        bar.setPreferredSize(new Dimension(10, 0));

        bar.setUI(new BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {

                thumbColor = new Color(75, 94, 115);
                trackColor = FIELD;

                thumbDarkShadowColor = thumbColor;
                thumbHighlightColor = thumbColor;
                thumbLightShadowColor = thumbColor;

                trackHighlightColor = FIELD;
            }

            @Override
            protected JButton createDecreaseButton(
                    int orientation) {

                JButton button = new JButton();

                button.setPreferredSize(new Dimension(0, 0));

                return button;
            }

            @Override
            protected JButton createIncreaseButton(
                    int orientation) {

                JButton button = new JButton();

                button.setPreferredSize(new Dimension(0, 0));

                return button;
            }
        });
    }

    // Message dialog
    static void message(Component parent,
                        String title, String text) {

        showDialog(parent, title, text, "OK", BLUE, false);
    }

    // Confirmation dialog
    static boolean confirm(Component parent,
                           String title, String text,
                           String action, Color color) {

        return showDialog(
                parent, title, text, action, color, true);
    }

    // Custom dialog
    private static boolean showDialog(
            Component parent, String title,
            String text, String action,
            Color color, boolean cancel) {

        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(parent),
                title,
                Dialog.ModalityType.APPLICATION_MODAL);

        dialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE);

        JPanel body = card(new BorderLayout(0, 18));

        body.add(label(title, 19, Font.BOLD, TEXT),
                BorderLayout.NORTH);

        JTextArea description = new JTextArea(text, 3, 34);

        description.setFont(
                new Font("SansSerif", Font.PLAIN, 14));

        description.setForeground(MUTED);
        description.setBackground(SURFACE);

        description.setEditable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFocusable(false);

        body.add(description, BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));

        actions.setOpaque(false);

        boolean[] accepted = {false};

        JButton ok = button(action, color);

        ok.addActionListener(e -> {

            accepted[0] = true;

            dialog.dispose();
        });

        if (cancel) {

            JButton back = button("Cancel", SECONDARY);

            back.addActionListener(e -> dialog.dispose());

            actions.add(back);

            dialog.getRootPane().setDefaultButton(back);

        } else {

            dialog.getRootPane().setDefaultButton(ok);
        }

        actions.add(ok);

        body.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(body);

        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.pack();

        dialog.setLocationRelativeTo(parent);

        dialog.setVisible(true);

        return accepted[0];
    }
}