package parking;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Timer;
import java.util.TimerTask;

/**
 * ParkingGUI — Java Swing Visual Interface
 * Shows parking grid with color-coded slots + entry/exit controls
 */
public class ParkingGUI extends JFrame {

    private ParkingLot parkingLot;
    private JPanel gridPanel;
    private JLabel[] slotLabels;
    private JLabel statusLabel;
    private JLabel statsLabel;
    private Timer refreshTimer;

    // Colors
    private static final Color FREE_COLOR       = new Color(46, 204, 113);   // green
    private static final Color OCCUPIED_COLOR   = new Color(231, 76, 60);    // red
    private static final Color HANDICAP_COLOR   = new Color(52, 152, 219);   // blue
    private static final Color EV_COLOR         = new Color(155, 89, 182);   // purple
    private static final Color BG_COLOR         = new Color(30, 39, 46);     // dark
    private static final Color PANEL_COLOR      = new Color(44, 62, 80);     // dark panel
    private static final Color TEXT_COLOR       = new Color(236, 240, 241);  // white

    public ParkingGUI(ParkingLot lot) {
        this.parkingLot = lot;
        initUI();
        startAutoRefresh();
        setVisible(true);
    }

    private void initUI() {
        setTitle("🚗 Smart Parking System — " + parkingLot.getLotName());
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG_COLOR);

        add(buildHeader(),    BorderLayout.NORTH);
        add(buildGrid(),      BorderLayout.CENTER);
        add(buildControls(),  BorderLayout.SOUTH);
        add(buildLegend(),    BorderLayout.EAST);
    }

    // ── HEADER ──────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PANEL_COLOR);
        panel.setBorder(new EmptyBorder(12, 15, 12, 15));

        JLabel title = new JLabel("🅿️  " + parkingLot.getLotName() + " — Smart Parking System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(TEXT_COLOR);

        statsLabel = new JLabel(getStatsText());
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statsLabel.setForeground(new Color(149, 165, 166));

        panel.add(title,      BorderLayout.WEST);
        panel.add(statsLabel, BorderLayout.EAST);
        return panel;
    }

    // ── PARKING GRID ─────────────────────────────────────────────────────
    private JScrollPane buildGrid() {
        int total = parkingLot.getTotalSlots();
        int cols  = 4; // 4 columns
        int rows  = (int) Math.ceil(total / (double) cols);

        gridPanel   = new JPanel(new GridLayout(rows, cols, 8, 8));
        slotLabels  = new JLabel[total + 1];
        gridPanel.setBackground(BG_COLOR);
        gridPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        ParkingSlot[] slots = parkingLot.getSlots();
        for (int i = 1; i <= total; i++) {
            slotLabels[i] = createSlotLabel(slots[i]);
            gridPanel.add(slotLabels[i]);
        }

        JScrollPane scroll = new JScrollPane(gridPanel);
        scroll.setBackground(BG_COLOR);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG_COLOR);
        return scroll;
    }

    private JLabel createSlotLabel(ParkingSlot slot) {
        String typeIcon = getTypeIcon(slot.getSlotType());
        String text = "<html><center>" +
                "<b>Slot " + slot.getSlotId() + "</b><br/>" +
                typeIcon + " " + slot.getSlotType() + "<br/>" +
                (slot.isOccupied()
                        ? "<font color='#ffcccc'>" + slot.getVehiclePlate() + "</font>"
                        : "<font color='#ccffcc'>AVAILABLE</font>") +
                "<br/><font size='2'>" + slot.getDistanceFromEntry() + "m</font>" +
                "</center></html>";

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createLineBorder(new Color(60, 80, 100), 1));
        label.setPreferredSize(new Dimension(180, 80));
        updateSlotColor(label, slot);
        return label;
    }

    private void updateSlotColor(JLabel label, ParkingSlot slot) {
        if (slot.isOccupied()) {
            label.setBackground(OCCUPIED_COLOR);
        } else {
            switch (slot.getSlotType()) {
                case "HANDICAPPED": label.setBackground(HANDICAP_COLOR); break;
                case "EV":          label.setBackground(EV_COLOR);       break;
                default:            label.setBackground(FREE_COLOR);     break;
            }
        }
    }

    // ── CONTROLS PANEL ───────────────────────────────────────────────────
    private JPanel buildControls() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(PANEL_COLOR);
        outer.setBorder(new EmptyBorder(10, 15, 10, 15));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        inputPanel.setBackground(PANEL_COLOR);

        JTextField plateField = new JTextField(10);
        JTextField ownerField = new JTextField(10);
        String[] types        = {"CAR", "BIKE", "EV"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        styleInput(plateField);
        styleInput(ownerField);

        JButton parkBtn   = createButton("🚗 Park",   new Color(39, 174, 96));
        JButton removeBtn = createButton("🚪 Exit",   new Color(192, 57, 43));
        JButton searchBtn = createButton("🔍 Search", new Color(41, 128, 185));
        JButton refreshBtn= createButton("🔄 Refresh",new Color(100, 100, 100));

        statusLabel = new JLabel("  Ready");
        statusLabel.setForeground(TEXT_COLOR);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        // Park button
        parkBtn.addActionListener(e -> {
            String plate = plateField.getText().trim().toUpperCase();
            String owner = ownerField.getText().trim();
            if (plate.isEmpty() || owner.isEmpty()) {
                setStatus("⚠️ Please fill Plate and Owner name!", Color.YELLOW);
                return;
            }
            String type = (String) typeBox.getSelectedItem();
            Vehicle v   = new Vehicle(plate, owner, type);
            boolean ok  = parkingLot.parkVehicle(v);
            setStatus(ok ? "✅ " + plate + " parked!" : "🔴 Lot full! Added to queue.", ok ? FREE_COLOR : OCCUPIED_COLOR);
            plateField.setText(""); ownerField.setText("");
            refreshGrid();
        });

        // Remove button
        removeBtn.addActionListener(e -> {
            String plate = plateField.getText().trim().toUpperCase();
            if (plate.isEmpty()) {
                setStatus("⚠️ Enter plate number to remove!", Color.YELLOW);
                return;
            }
            parkingLot.removeVehicle(plate);
            setStatus("🚪 " + plate + " exited.", OCCUPIED_COLOR);
            plateField.setText("");
            refreshGrid();
        });

        // Search button
        searchBtn.addActionListener(e -> {
            String plate = plateField.getText().trim().toUpperCase();
            Vehicle v    = parkingLot.getParkedVehicles().get(plate);
            if (v != null) {
                highlightSlot(v.getAssignedSlotId());
                setStatus("🔍 Found: " + plate + " at Slot " + v.getAssignedSlotId(), HANDICAP_COLOR);
            } else {
                setStatus("❌ " + plate + " not found.", OCCUPIED_COLOR);
            }
        });

        refreshBtn.addActionListener(e -> refreshGrid());

        inputPanel.add(new JLabel("Plate: ") {{ setForeground(TEXT_COLOR); }});
        inputPanel.add(plateField);
        inputPanel.add(new JLabel("Owner: ") {{ setForeground(TEXT_COLOR); }});
        inputPanel.add(ownerField);
        inputPanel.add(typeBox);
        inputPanel.add(parkBtn);
        inputPanel.add(removeBtn);
        inputPanel.add(searchBtn);
        inputPanel.add(refreshBtn);

        outer.add(inputPanel,  BorderLayout.CENTER);
        outer.add(statusLabel, BorderLayout.SOUTH);
        return outer;
    }

    // ── LEGEND ──────────────────────────────────────────────────────────
    private JPanel buildLegend() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(PANEL_COLOR);
        panel.setBorder(new EmptyBorder(15, 10, 15, 15));
        panel.setPreferredSize(new Dimension(150, 0));

        panel.add(legendTitle("LEGEND"));
        panel.add(Box.createVerticalStrut(10));
        panel.add(legendItem(FREE_COLOR,     "🟢 Free (Regular)"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(legendItem(OCCUPIED_COLOR, "🔴 Occupied"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(legendItem(HANDICAP_COLOR, "🔵 Handicapped"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(legendItem(EV_COLOR,       "🟣 EV Charging"));
        panel.add(Box.createVerticalStrut(20));
        panel.add(legendTitle("RATES (₹/hr)"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(legendText("🚗 Car: ₹50 + 30/hr"));
        panel.add(legendText("🏍️ Bike: ₹20 + 10/hr"));
        panel.add(legendText("⚡ EV: ₹40 + 35/hr"));
        return panel;
    }

    private JLabel legendTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(new Color(189, 195, 199));
        return l;
    }

    private JPanel legendItem(Color color, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setBackground(PANEL_COLOR);
        JPanel dot = new JPanel();
        dot.setPreferredSize(new Dimension(14, 14));
        dot.setBackground(color);
        JLabel lbl = new JLabel(text.substring(2));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(TEXT_COLOR);
        p.add(dot); p.add(lbl);
        return p;
    }

    private JLabel legendText(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(new Color(149, 165, 166));
        return l;
    }

    // ── HELPERS ──────────────────────────────────────────────────────────
    private void refreshGrid() {
        ParkingSlot[] slots = parkingLot.getSlots();
        for (int i = 1; i <= parkingLot.getTotalSlots(); i++) {
            ParkingSlot slot = slots[i];
            String typeIcon  = getTypeIcon(slot.getSlotType());
            String html      = "<html><center>" +
                    "<b>Slot " + slot.getSlotId() + "</b><br/>" +
                    typeIcon + " " + slot.getSlotType() + "<br/>" +
                    (slot.isOccupied()
                            ? "<font color='#ffcccc'>" + slot.getVehiclePlate() + "</font>"
                            : "<font color='#ccffcc'>AVAILABLE</font>") +
                    "<br/><font size='2'>" + slot.getDistanceFromEntry() + "m</font>" +
                    "</center></html>";
            slotLabels[i].setText(html);
            updateSlotColor(slotLabels[i], slot);
        }
        statsLabel.setText(getStatsText());
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private void highlightSlot(int slotId) {
        if (slotId < 1 || slotId > parkingLot.getTotalSlots()) return;
        slotLabels[slotId].setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
        new Timer().schedule(new TimerTask() {
            public void run() {
                SwingUtilities.invokeLater(() ->
                        slotLabels[slotId].setBorder(
                                BorderFactory.createLineBorder(new Color(60, 80, 100), 1)));
            }
        }, 2000);
    }

    private void setStatus(String msg, Color color) {
        statusLabel.setText("  " + msg);
        statusLabel.setForeground(color);
    }

    private String getStatsText() {
        int total    = parkingLot.getTotalSlots();
        int occupied = parkingLot.getParkedVehicles().size();
        int free     = total - occupied;
        int waiting  = parkingLot.getWaitingQueue().size();
        return String.format("  🟢 Free: %d  |  🔴 Occupied: %d  |  ⏳ Waiting: %d  |  Total: %d  ",
                free, occupied, waiting, total);
    }

    private String getTypeIcon(String type) {
        switch (type) {
            case "HANDICAPPED": return "♿";
            case "EV":          return "⚡";
            default:            return "🚗";
        }
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleInput(JTextField field) {
        field.setBackground(new Color(52, 73, 94));
        field.setForeground(TEXT_COLOR);
        field.setCaretColor(TEXT_COLOR);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 100, 120)),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
    }

    // Auto-refresh every 5 seconds
    private void startAutoRefresh() {
        refreshTimer = new Timer();
        refreshTimer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                SwingUtilities.invokeLater(() -> refreshGrid());
            }
        }, 5000, 5000);
    }
}