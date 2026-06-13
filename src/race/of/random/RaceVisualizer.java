package race.of.random;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class RaceVisualizer extends JFrame {
    private RaceTrack track;
    private RaceSimulator simulator;
    
    private TrackPanel trackPanel;
    private JButton btnPlayPause;
    private JButton btnStep;
    private JButton btnReset;
    private JSlider sliderSpeed;
    private JSpinner spinCarCount;
    private JLabel lblTime;
    private JLabel lblStatus;
    
    private JTable tblLeaderboard;
    private DefaultTableModel modelLeaderboard;
    private JList<Car> listCars;
    private DefaultListModel<Car> modelCars;
    private JTextArea txtCarDetails;
    
    private Car selectedCar = null;
    private boolean isPlaying = false;
    private Timer simTimer;
    private double simSpeedFactor = 1.0; // multiplier for simulation speed
    private static final double BASE_DT = 0.05; // base simulation time increment per tick (40ms)
    
    // Coordinates for checkpoints
    private int[][] nodeCoords;
    private static final int NODE_RADIUS = 22;

    public RaceVisualizer(RaceTrack track) {
        this.track = track;
        this.simulator = new RaceSimulator(track);
        
        setTitle("Race of Random - Simulator & Visualizer");
        setSize(1250, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        calculateNodeCoordinates();
        initComponents();
        
        // Initialize with default 10 cars
        resetRace(10);
        
        // Timer runs at ~25 FPS (40ms interval)
        simTimer = new Timer(40, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isPlaying) {
                    double dt = BASE_DT * simSpeedFactor;
                    boolean running = simulator.stepSimulation(dt);
                    lblTime.setText(String.format("Simulation Time: %.2f sec", simulator.getCurrentTime()));
                    
                    if (!running) {
                        isPlaying = false;
                        btnPlayPause.setText("Play");
                        simTimer.stop();
                        lblStatus.setText("Status: Race Finished");
                    }
                    
                    updateUIState();
                }
            }
        });
    }
    
    private void calculateNodeCoordinates() {
        int n = track.getNumberOfCheckPoints();
        nodeCoords = new int[n][2];
        
        if (n == 16) {
            // Predefined racetrack-style layout for 16 checkpoints
            // Top row
            nodeCoords[0] = new int[]{100, 100};
            nodeCoords[1] = new int[]{230, 100};
            nodeCoords[2] = new int[]{360, 100};
            nodeCoords[3] = new int[]{490, 100};
            nodeCoords[4] = new int[]{620, 100};
            nodeCoords[5] = new int[]{750, 100};
            // Right edge
            nodeCoords[6] = new int[]{750, 230};
            nodeCoords[7] = new int[]{750, 360};
            nodeCoords[8] = new int[]{750, 490};
            // Bottom row
            nodeCoords[9] = new int[]{620, 490};
            nodeCoords[10] = new int[]{490, 490}; // PIT
            nodeCoords[11] = new int[]{360, 490};
            nodeCoords[12] = new int[]{230, 490};
            nodeCoords[13] = new int[]{100, 490};
            // Left edge
            nodeCoords[14] = new int[]{100, 360};
            nodeCoords[15] = new int[]{100, 230}; // FINISH
        } else {
            // Circular layout fallback
            int centerX = 425;
            int centerY = 295;
            int radius = 200;
            for (int i = 0; i < n; i++) {
                double angle = i * (2 * Math.PI / n) - Math.PI / 2;
                nodeCoords[i][0] = (int) (centerX + radius * Math.cos(angle));
                nodeCoords[i][1] = (int) (centerY + radius * Math.sin(angle));
            }
        }
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(5, 5));
        
        // Main panel for Racetrack drawing
        trackPanel = new TrackPanel();
        trackPanel.setPreferredSize(new Dimension(850, 600));
        add(trackPanel, BorderLayout.CENTER);
        
        // Right sidebar for Leaderboard and Inspector
        JPanel sidebar = new JPanel(new GridLayout(2, 1, 5, 5));
        sidebar.setPreferredSize(new Dimension(380, 600));
        sidebar.setBorder(BorderBorderFactory());
        
        // Leaderboard Panel
        JPanel panelLeaderboard = new JPanel(new BorderLayout());
        panelLeaderboard.setBorder(BorderFactory.createTitledBorder(" Leaderboard (Fastest Finishers) "));
        modelLeaderboard = new DefaultTableModel(new String[]{"Rank", "Car #", "Behavior", "Distance", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblLeaderboard = new JTable(modelLeaderboard);
        tblLeaderboard.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblLeaderboard.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        panelLeaderboard.add(new JScrollPane(tblLeaderboard), BorderLayout.CENTER);
        sidebar.add(panelLeaderboard);
        
        // Inspector Panel
        JPanel panelInspector = new JPanel(new BorderLayout(5, 5));
        panelInspector.setBorder(BorderFactory.createTitledBorder(" Car Inspector & Path History "));
        
        modelCars = new DefaultListModel<>();
        listCars = new JList<>(modelCars);
        listCars.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listCars.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectedCar = listCars.getSelectedValue();
                updateCarInspector();
                trackPanel.repaint();
            }
        });
        
        JSplitPane splitInspector = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitInspector.setLeftComponent(new JScrollPane(listCars));
        
        txtCarDetails = new JTextArea();
        txtCarDetails.setEditable(false);
        txtCarDetails.setFont(new Font("Consolas", Font.PLAIN, 12));
        splitInspector.setRightComponent(new JScrollPane(txtCarDetails));
        splitInspector.setDividerLocation(120);
        
        panelInspector.add(splitInspector, BorderLayout.CENTER);
        sidebar.add(panelInspector);
        
        add(sidebar, BorderLayout.EAST);
        
        // Bottom control bar
        JPanel controlPanel = new JPanel(new GridBagLayout());
        controlPanel.setPreferredSize(new Dimension(1200, 75));
        controlPanel.setBorder(BorderBorderFactory());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new java.awt.Insets(5, 10, 5, 10);
        
        // Car Count Setup
        gbc.gridx = 0;
        gbc.gridy = 0;
        controlPanel.add(new JLabel("Cars (N):"), gbc);
        
        gbc.gridx = 1;
        spinCarCount = new JSpinner(new SpinnerNumberModel(15, 1, 100, 1));
        spinCarCount.setPreferredSize(new Dimension(60, 25));
        controlPanel.add(spinCarCount, gbc);
        
        // Play / Pause Button
        gbc.gridx = 2;
        btnPlayPause = new JButton("Play");
        btnPlayPause.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnPlayPause.addActionListener(e -> {
            if (isPlaying) {
                isPlaying = false;
                btnPlayPause.setText("Play");
                simTimer.stop();
                lblStatus.setText("Status: Paused");
            } else {
                isPlaying = true;
                btnPlayPause.setText("Pause");
                simTimer.start();
                lblStatus.setText("Status: Simulating...");
            }
        });
        controlPanel.add(btnPlayPause, gbc);
        
        // Step Button
        gbc.gridx = 3;
        btnStep = new JButton("Step");
        btnStep.addActionListener(e -> {
            if (!isPlaying) {
                simulator.stepSimulation(BASE_DT);
                lblTime.setText(String.format("Simulation Time: %.2f sec", simulator.getCurrentTime()));
                updateUIState();
            }
        });
        controlPanel.add(btnStep, gbc);
        
        // Reset Button
        gbc.gridx = 4;
        btnReset = new JButton("Reset");
        btnReset.addActionListener(e -> {
            int carsCount = (int) spinCarCount.getValue();
            resetRace(carsCount);
        });
        controlPanel.add(btnReset, gbc);
        
        // Speed Slider
        gbc.gridx = 5;
        controlPanel.add(new JLabel("Speed:"), gbc);
        
        gbc.gridx = 6;
        sliderSpeed = new JSlider(1, 10, 2);
        sliderSpeed.setPreferredSize(new Dimension(120, 30));
        sliderSpeed.addChangeListener(e -> {
            simSpeedFactor = sliderSpeed.getValue() / 2.0; // 0.5x to 5.0x speed
        });
        controlPanel.add(sliderSpeed, gbc);
        
        // Status Labels
        gbc.gridx = 7;
        gbc.weightx = 1.0;
        lblTime = new JLabel("Simulation Time: 0.00 sec");
        lblTime.setFont(new Font("Segoe UI", Font.BOLD, 13));
        controlPanel.add(lblTime, gbc);
        
        gbc.gridx = 8;
        lblStatus = new JLabel("Status: Ready");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        controlPanel.add(lblStatus, gbc);
        
        add(controlPanel, BorderLayout.SOUTH);
    }
    
    private javax.swing.border.Border BorderBorderFactory() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 223), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        );
    }
    
    private void resetRace(int numCars) {
        isPlaying = false;
        btnPlayPause.setText("Play");
        if (simTimer != null) {
            simTimer.stop();
        }
        
        // Create new simulation
        simulator = new RaceSimulator(track);
        simulator.initializeRace(numCars);
        
        selectedCar = null;
        lblTime.setText("Simulation Time: 0.00 sec");
        lblStatus.setText("Status: Initialized");
        
        // Repopulate cars list
        modelCars.clear();
        for (Car car : simulator.getAllCars()) {
            modelCars.addElement(car);
        }
        
        updateUIState();
    }
    
    private void updateUIState() {
        updateLeaderboard();
        updateCarInspector();
        trackPanel.repaint();
    }
    
    private void updateLeaderboard() {
        modelLeaderboard.setRowCount(0);
        
        ArrayList<Car> finishers = new ArrayList<>();
        ArrayList<Car> active = new ArrayList<>();
        ArrayList<Car> eliminated = new ArrayList<>();
        
        for (Car car : simulator.getAllCars()) {
            if (car.isFinished()) {
                finishers.add(car);
            } else if (car.isActive()) {
                active.add(car);
            } else {
                eliminated.add(car);
            }
        }
        
        // Sort finishers by total distance
        finishers.sort((c1, c2) -> Integer.compare(c1.getTotalDistance(), c2.getTotalDistance()));
        
        int rank = 1;
        for (Car car : finishers) {
            modelLeaderboard.addRow(new Object[]{
                    rank++,
                    "Car " + car.getCarNumber(),
                    car.getBehavior().toString(),
                    car.getTotalDistance(),
                    "FINISHED"
            });
        }
        
        for (Car car : active) {
            modelLeaderboard.addRow(new Object[]{
                    "-",
                    "Car " + car.getCarNumber(),
                    car.getBehavior().toString(),
                    car.getTotalDistance(),
                    "Checkpoint " + car.getCurrentCheckPoint()
            });
        }
        
        for (Car car : eliminated) {
            modelLeaderboard.addRow(new Object[]{
                    "DNF",
                    "Car " + car.getCarNumber(),
                    car.getBehavior().toString(),
                    car.getTotalDistance(),
                    "ELIMINATED (PIT)"
            });
        }
    }
    
    private void updateCarInspector() {
        if (selectedCar == null) {
            txtCarDetails.setText("Select a car from\nthe list to view its\ndetail report.");
            return;
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("CAR %d STATISTICS\n", selectedCar.getCarNumber()));
        sb.append("========================\n");
        sb.append(String.format("Behavior : %s\n", selectedCar.getBehavior()));
        sb.append(String.format("Speed    : %.2fx\n", selectedCar.getSpeed()));
        sb.append(String.format("Distance : %d\n", selectedCar.getTotalDistance()));
        
        String status = "Active";
        if (selectedCar.isFinished()) status = "Finished";
        else if (!selectedCar.isActive()) status = "Eliminated (PIT)";
        sb.append(String.format("Status   : %s\n\n", status));
        
        sb.append("PATH HISTORY:\n");
        ArrayList<Integer> hist = selectedCar.getPathHistory();
        for (int i = 0; i < hist.size(); i++) {
            sb.append(hist.get(i));
            if (i < hist.size() - 1) {
                sb.append(" -> ");
            }
            if ((i + 1) % 4 == 0 && i < hist.size() - 1) {
                sb.append("\n  ");
            }
        }
        
        txtCarDetails.setText(sb.toString());
    }

    private class TrackPanel extends JPanel {
        public TrackPanel() {
            setBackground(new Color(245, 247, 250));
            // Add mouse click handler to inspect checkpoints/nodes
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    // Check if clicked a node
                    for (int i = 0; i < track.getNumberOfCheckPoints(); i++) {
                        int[] coord = nodeCoords[i];
                        double dist = Point2D.distance(e.getX(), e.getY(), coord[0], coord[1]);
                        if (dist <= NODE_RADIUS) {
                            showCheckpointDetails(i);
                            return;
                        }
                    }
                }
            });
        }
        
        private void showCheckpointDetails(int nodeIndex) {
            checkPoint cp = simulator.getCheckpoints().get(nodeIndex);
            if (cp == null) return;
            
            JOptionPane.showMessageDialog(this,
                    "Checkpoint Details:\n" +
                    "-------------------\n" +
                    "Checkpoint #: " + cp.getNumber() + "\n" +
                    "Queue Behavior: " + cp.getTYpeDescription() + "\n" +
                    "Cars currently queueing: " + cp.getCarCount() + "\n",
                    "Checkpoint Inspector",
                    JOptionPane.INFORMATION_MESSAGE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            drawRoads(g2);
            drawNodes(g2);
            drawCars(g2);
            drawStaticInfo(g2);
        }
        
        private void drawRoads(Graphics2D g2) {
            g2.setStroke(new BasicStroke(1.5f));
            
            // Collect all roads to draw
            for (int i = 0; i < track.getNumberOfCheckPoints(); i++) {
                List<Road> roads = track.getRoadFrom(i);
                for (Road road : roads) {
                    int start = road.getStart();
                    int end = road.getEnd();
                    
                    int[] p1 = nodeCoords[start];
                    int[] p2 = nodeCoords[end];
                    
                    // Normal offset calculation to avoid overlap on reciprocal roads (e.g. A->B and B->A)
                    double dx = p2[0] - p1[0];
                    double dy = p2[1] - p1[1];
                    double length = Math.sqrt(dx*dx + dy*dy);
                    
                    double offsetX = 0;
                    double offsetY = 0;
                    
                    if (length > 0) {
                        double nx = -dy / length;
                        double ny = dx / length;
                        // Shift road to the right relative to its direction
                        offsetX = nx * 6.5;
                        offsetY = ny * 6.5;
                    }
                    
                    double startX = p1[0] + offsetX;
                    double startY = p1[1] + offsetY;
                    double endX = p2[0] + offsetX;
                    double endY = p2[1] + offsetY;
                    
                    // Let's determine if this road is part of the selected car's path
                    boolean isSelectedPath = false;
                    if (selectedCar != null) {
                        ArrayList<Integer> hist = selectedCar.getPathHistory();
                        for (int k = 0; k < hist.size() - 1; k++) {
                            if (hist.get(k) == start && hist.get(k+1) == end) {
                                isSelectedPath = true;
                                break;
                            }
                        }
                    }
                    
                    if (isSelectedPath) {
                        g2.setColor(new Color(155, 89, 182, 180)); // Purple line for selected path
                        g2.setStroke(new BasicStroke(3.5f));
                    } else {
                        g2.setColor(new Color(189, 195, 199)); // Gray line
                        g2.setStroke(new BasicStroke(1.5f));
                    }
                    
                    // Draw road line
                    g2.draw(new Line2D.Double(startX, startY, endX, endY));
                    
                    // Draw arrowhead slightly back from node center so it's not hidden
                    double arrowDist = NODE_RADIUS + 3;
                    double arrowX = endX - (dx / length) * arrowDist;
                    double arrowY = endY - (dy / length) * arrowDist;
                    drawArrowhead(g2, startX, startY, arrowX, arrowY);
                    
                    // Draw distance weight text
                    if (length > 0) {
                        double midX = (startX + endX) / 2.0 + (offsetX * 1.5);
                        double midY = (startY + endY) / 2.0 + (offsetY * 1.5);
                        g2.setColor(new Color(108, 117, 125));
                        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                        g2.drawString(String.valueOf(road.getDistance()), (float) midX - 3, (float) midY + 4);
                    }
                }
            }
        }
        
        private void drawArrowhead(Graphics2D g2, double sx, double sy, double ex, double ey) {
            double dx = ex - sx;
            double dy = ey - sy;
            double angle = Math.atan2(dy, dx);
            int arrowSize = 6;
            
            Path2D.Double path = new Path2D.Double();
            path.moveTo(ex, ey);
            path.lineTo(ex - arrowSize * Math.cos(angle - Math.PI/6), ey - arrowSize * Math.sin(angle - Math.PI/6));
            path.lineTo(ex - arrowSize * Math.cos(angle + Math.PI/6), ey - arrowSize * Math.sin(angle + Math.PI/6));
            path.closePath();
            g2.fill(path);
        }
        
        private void drawNodes(Graphics2D g2) {
            HashMap<Integer, checkPoint> cpMap = simulator.getCheckpoints();
            
            for (int i = 0; i < track.getNumberOfCheckPoints(); i++) {
                int[] coord = nodeCoords[i];
                int x = coord[0];
                int y = coord[1];
                
                checkPoint cp = cpMap.get(i);
                checkPoint.checkPointType type = (cp != null) ? cp.getType() : checkPoint.checkPointType.FIFO;
                
                Color nodeColor;
                Color textColor = Color.WHITE;
                String typeStr = "CP";
                
                switch (type) {
                    case START:
                        nodeColor = new Color(46, 204, 113); // Emerald Green
                        typeStr = "START";
                        break;
                    case PIT:
                        nodeColor = new Color(231, 76, 60); // Alizarin Red
                        typeStr = "PIT";
                        break;
                    case FINISH:
                        nodeColor = new Color(241, 196, 15); // Sunflower Yellow
                        textColor = new Color(44, 62, 80);
                        typeStr = "FINISH";
                        break;
                    case PRIORITY_HIGH:
                        nodeColor = new Color(52, 152, 219); // Peter River Blue
                        typeStr = "PRI";
                        break;
                    case FIFO:
                        nodeColor = new Color(44, 62, 80); // Wet Asphalt Dark Gray
                        typeStr = "FIFO";
                        break;
                    case LIFO:
                        nodeColor = new Color(127, 140, 141); // Asbestos Gray
                        typeStr = "LIFO";
                        break;
                    default:
                        nodeColor = new Color(189, 195, 199);
                }
                
                // Draw node shadow
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillOval(x - NODE_RADIUS + 2, y - NODE_RADIUS + 2, NODE_RADIUS * 2, NODE_RADIUS * 2);
                
                // Draw node circle
                g2.setColor(nodeColor);
                g2.fillOval(x - NODE_RADIUS, y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
                
                // Draw node outline
                g2.setColor(nodeColor.darker());
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(x - NODE_RADIUS, y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
                
                // Draw checkpoint index
                g2.setColor(textColor);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                String numStr = String.valueOf(i);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(numStr, x - fm.stringWidth(numStr)/2, y + 5);
                
                // Draw node type text under/above the circle
                g2.setColor(new Color(52, 73, 94));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                fm = g2.getFontMetrics();
                int labelY = (y > 300) ? y + NODE_RADIUS + 13 : y - NODE_RADIUS - 4;
                g2.drawString(typeStr, x - fm.stringWidth(typeStr)/2, labelY);
                
                // Render queue counts if cars are waiting
                if (cp != null && cp.hasCars()) {
                    int carCount = cp.getCarCount();
                    // Draw count bubble
                    int bx = x + NODE_RADIUS - 8;
                    int by = y - NODE_RADIUS + 2;
                    g2.setColor(new Color(52, 73, 94));
                    g2.fillOval(bx - 7, by - 7, 15, 15);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                    String cntStr = String.valueOf(carCount);
                    fm = g2.getFontMetrics();
                    g2.drawString(cntStr, bx - fm.stringWidth(cntStr)/2, by + 3);
                    
                    // Draw queue cars stacking above
                    int qOffset = 0;
                    for (Car c : simulator.getAllCars()) {
                        // Scan matching active cars not on road currently in this checkpoint
                        if (c.isActive() && !c.isOnRoad() && c.getCurrentCheckPoint() == i && c.getCarNumber() != 0) {
                            int qx = x - 15 + (qOffset % 4) * 8;
                            int qy = (y > 300) ? y - NODE_RADIUS - 10 - (qOffset / 4) * 8 : y + NODE_RADIUS + 15 + (qOffset / 4) * 8;
                            
                            g2.setColor(getCarColor(c));
                            g2.fillRect(qx, qy, 6, 6);
                            qOffset++;
                        }
                    }
                }
            }
        }
        
        private void drawCars(Graphics2D g2) {
            double time = simulator.getCurrentTime();
            
            for (Car car : simulator.getAllCars()) {
                if (!car.isActive() || !car.isOnRoad()) {
                    continue;
                }
                
                int start = car.getLastCheckPoint();
                int end = car.getTargetCheckPoint();
                
                int[] p1 = nodeCoords[start];
                int[] p2 = nodeCoords[end];
                
                double tStart = car.getDepartureTime();
                double tEnd = car.getArrivalTime();
                
                double ratio = (time - tStart) / (tEnd - tStart);
                if (ratio < 0.0) ratio = 0.0;
                if (ratio > 1.0) ratio = 1.0;
                
                // Calculate normal offset matching the road lines
                double dx = p2[0] - p1[0];
                double dy = p2[1] - p1[1];
                double length = Math.sqrt(dx*dx + dy*dy);
                
                double offsetX = 0;
                double offsetY = 0;
                if (length > 0) {
                    double nx = -dy / length;
                    double ny = dx / length;
                    offsetX = nx * 6.5;
                    offsetY = ny * 6.5;
                }
                
                double x = p1[0] + dx * ratio + offsetX;
                double y = p1[1] + dy * ratio + offsetY;
                
                // Draw car dot
                int radius = 9;
                g2.setColor(getCarColor(car));
                g2.fillOval((int)x - radius, (int)y - radius, radius * 2, radius * 2);
                
                // White outline
                if (car == selectedCar) {
                    g2.setColor(Color.BLACK);
                    g2.setStroke(new BasicStroke(2.0f));
                } else {
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(1.0f));
                }
                g2.drawOval((int)x - radius, (int)y - radius, radius * 2, radius * 2);
                
                // Write car number
                g2.setColor(car == selectedCar ? Color.YELLOW : Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                String numStr = String.valueOf(car.getCarNumber());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(numStr, (int)x - fm.stringWidth(numStr)/2, (int)y + 3);
            }
        }
        
        private Color getCarColor(Car car) {
            switch (car.getBehavior()) {
                case SMART:
                    return new Color(142, 68, 173); // Purple
                case PIT_AVOIDER:
                    return new Color(230, 126, 34); // Orange
                case RANDOM:
                default:
                    return new Color(52, 152, 219); // Blue
            }
        }
        
        private void drawStaticInfo(Graphics2D g2) {
            // Legends
            g2.setColor(new Color(255, 255, 255, 200));
            g2.fillRect(10, 10, 260, 85);
            g2.setColor(new Color(200, 200, 200));
            g2.drawRect(10, 10, 260, 85);
            
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.setColor(Color.BLACK);
            g2.drawString("BEHAVIOR LEGEND", 20, 25);
            
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            // SMART
            g2.setColor(new Color(142, 68, 173));
            g2.fillRect(20, 35, 10, 10);
            g2.setColor(Color.BLACK);
            g2.drawString("SMART (Dijkstra Shortest Path)", 35, 44);
            
            // PIT_AVOIDER
            g2.setColor(new Color(230, 126, 34));
            g2.fillRect(20, 50, 10, 10);
            g2.setColor(Color.BLACK);
            g2.drawString("PIT_AVOIDER (Avoids PIT Checkpoint)", 35, 59);
            
            // RANDOM
            g2.setColor(new Color(52, 152, 219));
            g2.fillRect(20, 65, 10, 10);
            g2.setColor(Color.BLACK);
            g2.drawString("RANDOM (Random road walk)", 35, 74);
        }
    }
}
