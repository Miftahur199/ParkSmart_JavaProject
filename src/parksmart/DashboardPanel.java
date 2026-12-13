package parksmart;

import javax.swing.*;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import static parksmart.MainFrame.*;

public class DashboardPanel extends JPanel {

    private ParkingManager manager;

    private JLabel parked = label(
            "0", 30, Font.BOLD, TEXT);

    private JLabel available = label(
            "0", 30, Font.BOLD, TEAL);

    private JLabel revenue = label(
            "BDT 0", 30, Font.BOLD, new Color(253, 211, 77));

    private JLabel capacity = label(
            "0", 30, Font.BOLD, TEXT);

    private JLabel occupancy = label(
            "0% occupied", 13, Font.BOLD, TEAL);

    private JLabel recentCount = label(
            "No active vehicles", 12, Font.PLAIN, MUTED);

    private JPanel[] slotCards;
    private JLabel[] slotNames;
    private JLabel[] slotStates;

    private JProgressBar occupancyBar;
    private DefaultTableModel tableModel;

    public DashboardPanel(ParkingManager manager) {

        this.manager = manager;

        setLayout(new BorderLayout());
        setBackground(BG);

        JPanel content = new JPanel(new BorderLayout(0, 16));

        content.setBackground(BG);

        content.setBorder(BorderFactory.createEmptyBorder(
                20, 24, 20, 24));

        // Dashboard heading
        JPanel top = new JPanel(new BorderLayout(0, 14));

        top.setOpaque(false);

        JPanel heading = new JPanel(new BorderLayout());

        heading.setOpaque(false);

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 4));

        titles.setOpaque(false);

        titles.add(label(
                "Parking overview", 28, Font.BOLD, TEXT));

        titles.add(label(
                "Monitor your parking spaces and collected revenue.",
                13, Font.PLAIN, MUTED));

        heading.add(titles, BorderLayout.WEST);

        top.add(heading, BorderLayout.NORTH);

        // Statistics cards
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));

        stats.setOpaque(false);

        stats.add(statCard(
                "PARKED VEHICLES",
                parked,
                new Color(96, 165, 250)));

        stats.add(statCard(
                "AVAILABLE SLOTS",
                available,
                TEAL));

        stats.add(statCard(
                "TOTAL REVENUE",
                revenue,
                new Color(253, 211, 77)));

        stats.add(statCard(
                "TOTAL CAPACITY",
                capacity,
                new Color(167, 139, 250)));

        top.add(stats, BorderLayout.CENTER);

        content.add(top, BorderLayout.NORTH);

        // Parking availability section
        JPanel parking = card(new BorderLayout(0, 12));

        parking.setPreferredSize(new Dimension(0, 285));

        JPanel parkingHeader = new JPanel(
                new BorderLayout(0, 9));

        parkingHeader.setOpaque(false);

        JPanel parkingTitle = new JPanel(new BorderLayout());

        parkingTitle.setOpaque(false);

        parkingTitle.add(
                label("Parking availability", 17, Font.BOLD, TEXT),
                BorderLayout.WEST);

        parkingTitle.add(occupancy, BorderLayout.EAST);

        parkingHeader.add(parkingTitle, BorderLayout.NORTH);

        // Occupancy progress bar
        occupancyBar = new JProgressBar(
                0, manager.getCapacity());

        occupancyBar.setUI(new BasicProgressBarUI());

        occupancyBar.setBackground(SECONDARY);
        occupancyBar.setForeground(TEAL);

        occupancyBar.setBorderPainted(false);

        occupancyBar.setPreferredSize(
                new Dimension(0, 8));

        parkingHeader.add(
                occupancyBar, BorderLayout.SOUTH);

        parking.add(parkingHeader, BorderLayout.NORTH);

        // Visual parking grid
        JPanel grid = new JPanel(new GridLayout(0, 5, 8, 8));

        grid.setOpaque(false);

        int count = manager.getCapacity();

        slotCards = new JPanel[count];
        slotNames = new JLabel[count];
        slotStates = new JLabel[count];

        for (int i = 0; i < count; i++) {

            JPanel tile = new JPanel(
                    new GridLayout(2, 1, 0, 0));

            slotNames[i] = label(
                    String.format("P%02d", i + 1),
                    14, Font.BOLD, TEXT);

            slotStates[i] = label(
                    "Available", 11, Font.PLAIN, MUTED);

            slotNames[i].setHorizontalAlignment(
                    SwingConstants.CENTER);

            slotStates[i].setHorizontalAlignment(
                    SwingConstants.CENTER);

            tile.add(slotNames[i]);
            tile.add(slotStates[i]);

            slotCards[i] = tile;

            grid.add(tile);
        }

        parking.add(grid, BorderLayout.CENTER);

        // Parking status legend
        JPanel legend = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0));

        legend.setOpaque(false);

        legend.add(label(
                "Available", 12, Font.BOLD, TEAL));

        legend.add(Box.createHorizontalStrut(18));

        legend.add(label(
                "Occupied", 12, Font.BOLD,
                new Color(252, 165, 165)));

        parking.add(legend, BorderLayout.SOUTH);

        content.add(parking, BorderLayout.CENTER);

        // Recently parked vehicles
        JPanel recent = card(new BorderLayout(0, 10));

        JPanel recentHeader = new JPanel(new BorderLayout());

        recentHeader.setOpaque(false);

        recentHeader.add(
                label("Recently parked", 17, Font.BOLD, TEXT),
                BorderLayout.WEST);

        recentHeader.add(recentCount, BorderLayout.EAST);

        recent.add(recentHeader, BorderLayout.NORTH);

        String[] columns = {
            "Vehicle number",
            "Owner",
            "Type",
            "Slot"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);

        JScrollPane tableScroll = styleTable(table);

        tableScroll.setPreferredSize(
                new Dimension(0, 139));

        table.getColumnModel()
                .getColumn(0).setPreferredWidth(180);

        table.getColumnModel()
                .getColumn(3).setPreferredWidth(65);

        recent.add(tableScroll, BorderLayout.CENTER);

        content.add(recent, BorderLayout.SOUTH);

        // Scrollable dashboard
        JScrollPane page = new JScrollPane(content);

        page.setBorder(BorderFactory.createEmptyBorder());

        page.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        page.getViewport().setBackground(BG);

        page.getVerticalScrollBar().setUnitIncrement(16);

        styleScrollPane(page);

        add(page, BorderLayout.CENTER);

        refreshDashboard();
    }

    // Create statistics card
    private JPanel statCard(String title,
                            JLabel value, Color accent) {

        JPanel panel = card(new BorderLayout(0, 8));

        panel.setBorder(BorderFactory.createCompoundBorder(

                BorderFactory.createMatteBorder(
                        2, 0, 0, 0, accent),

                BorderFactory.createEmptyBorder(
                        14, 14, 14, 14)
        ));

        panel.add(
                label(title, 11, Font.BOLD, MUTED),
                BorderLayout.NORTH);

        panel.add(value, BorderLayout.CENTER);

        return panel;
    }

    // Refresh dashboard
    public void refreshDashboard() {

        parked.setText(
                String.valueOf(manager.getTotalVehicles()));

        available.setText(
                String.valueOf(manager.getAvailableSlots()));

        revenue.setText(
                "BDT " + manager.getTotalRevenue());

        capacity.setText(
                String.valueOf(manager.getCapacity()));

        // Calculate occupancy percentage
        int percent = manager.getTotalVehicles()
                * 100 / manager.getCapacity();

        occupancy.setText(percent + "% occupied");

        occupancyBar.setValue(manager.getTotalVehicles());

        // Update parking slots
        for (int i = 0; i < slotCards.length; i++) {

            boolean occupied = manager.isSlotOccupied(i + 1);

            Color color;

            if (occupied) {

                color = new Color(252, 165, 165);

                slotCards[i].setBackground(
                        new Color(65, 32, 43));

                slotCards[i].setBorder(
                        BorderFactory.createLineBorder(
                                new Color(123, 62, 75)));

                slotStates[i].setText("Occupied");

            } else {

                color = TEAL;

                slotCards[i].setBackground(
                        new Color(19, 52, 49));

                slotCards[i].setBorder(
                        BorderFactory.createLineBorder(
                                new Color(40, 92, 85)));

                slotStates[i].setText("Available");
            }

            slotNames[i].setForeground(color);

            slotStates[i].setForeground(color);
        }

        // Update recently parked vehicles
        tableModel.setRowCount(0);

        ArrayList<Vehicle> vehicles = manager.getVehicles();

        int count = 0;

        for (int i = vehicles.size() - 1;
                i >= 0 && count < 5; i--) {

            Vehicle vehicle = vehicles.get(i);

            tableModel.addRow(new Object[]{

                vehicle.getVehicleNumber(),

                vehicle.getOwnerName(),

                vehicle.getVehicleType(),

                String.format("P%02d",
                        vehicle.getParkingSlot())
            });

            count++;
        }

        if (vehicles.isEmpty()) {

            recentCount.setText("No active vehicles");

        } else {

            recentCount.setText(
                    "Showing " + count + " of " + vehicles.size());
        }
    }
}