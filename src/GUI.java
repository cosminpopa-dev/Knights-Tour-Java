import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.List;

public class GUI extends JFrame {

    private static final int BOARD_PX = 700;

    // Culori
    private static final Color C_LIGHT  = new Color(240, 217, 181);
    private static final Color C_DARK   = new Color(181, 136,  99);
    private static final Color C_VISIT  = new Color(100, 160, 220);
    private static final Color C_KNIGHT = new Color(220,  50,  50);
    private static final Color C_START  = new Color( 50, 180,  50);

    // Componente
    private JPanel    boardPanel;
    private JTextArea log;
    private JLabel    statusLbl, timeLbl;
    private JSlider   speedSlider;
    private JSpinner  sizeSpin;
    private JButton   btnNew, btnSolve, btnNext, btnStop, btnSave;

    // Stare
    private Board board;
    private int   N = 8;
    private int   startR = -1, startC = -1;
    private int   knightR = -1, knightC = -1;
    private boolean running = false;
    private Thread  animThread;
    private Solver  solver;
    private List<List<int[]>> solutions;
    private int solIdx = 0;

    public GUI() {
        super("Calul pe Tabla de Sah - Knight's Tour");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        board = new Board(N);
        buildUI();
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    // ======================== UI ========================

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.setBackground(new Color(50, 50, 50));

        // --- Tabla ---
        boardPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawBoard((Graphics2D) g);
            }
        };
        boardPanel.setPreferredSize(new Dimension(BOARD_PX, BOARD_PX));
        boardPanel.setBackground(new Color(50, 50, 50));
        boardPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { clickBoard(e); }
        });
        root.add(boardPanel, BorderLayout.CENTER);

        // --- Panou dreapta ---
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBackground(new Color(60, 60, 60));
        right.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        right.setPreferredSize(new Dimension(250, BOARD_PX));

        // Dimensiune
        sizeSpin = new JSpinner(new SpinnerNumberModel(8, 4, 20, 1));
        sizeSpin.setMaximumSize(new Dimension(250, 30));
        sizeSpin.setAlignmentX(LEFT_ALIGNMENT);

        // Butoane
        btnNew   = btn("Tabla noua",        new Color( 70, 130, 180));
        btnSolve = btn("Gaseste solutii",   new Color( 46, 139,  87));
        btnNext  = btn("Solutia urmatoare", new Color(140,  70, 180));
        btnStop  = btn("Stop",              new Color(180,  50,  50));
        btnSave  = btn("Salveaza mutarile", new Color(100, 100, 100));
        btnSolve.setEnabled(false);
        btnNext.setEnabled(false);
        btnStop.setEnabled(false);
        btnSave.setEnabled(false);

        btnNew  .addActionListener(e -> doNew());
        btnSolve.addActionListener(e -> doSolve());
        btnNext .addActionListener(e -> doNext());
        btnStop .addActionListener(e -> doStop());
        btnSave .addActionListener(e -> doSave());

        // Slider viteza: 1=lent ... 10=rapid
        speedSlider = new JSlider(1, 10, 5);
        speedSlider.setPaintTicks(true);
        speedSlider.setPaintLabels(true);
        speedSlider.setMajorTickSpacing(1);
        speedSlider.setBackground(new Color(60, 60, 60));
        speedSlider.setForeground(Color.WHITE);
        speedSlider.setMaximumSize(new Dimension(250, 50));
        speedSlider.setAlignmentX(LEFT_ALIGNMENT);
        java.util.Hashtable<Integer, JLabel> tbl = new java.util.Hashtable<>();
        JLabel sl = new JLabel("Lent");  sl.setForeground(Color.WHITE);
        JLabel sr = new JLabel("Rapid"); sr.setForeground(Color.WHITE);
        tbl.put(1,  sl);
        tbl.put(10, sr);
        speedSlider.setLabelTable(tbl);

        // Timer
        timeLbl = new JLabel("Timp: -");
        timeLbl.setForeground(new Color(255, 215, 0));
        timeLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        timeLbl.setAlignmentX(LEFT_ALIGNMENT);

        // Log
        log = new JTextArea();
        log.setEditable(false);
        log.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane sp = new JScrollPane(log);
        sp.setPreferredSize(new Dimension(240, 300));
        sp.setMaximumSize(new Dimension(250, 600));
        sp.setAlignmentX(LEFT_ALIGNMENT);

        // Asamblare
        right.add(white("Dimensiune tabla (N):"));
        right.add(sizeSpin);
        right.add(Box.createVerticalStrut(6));
        right.add(btnNew);
        right.add(Box.createVerticalStrut(12));
        right.add(white("Viteza animatie:"));
        right.add(speedSlider);
        right.add(Box.createVerticalStrut(12));
        right.add(btnSolve);
        right.add(Box.createVerticalStrut(4));
        right.add(btnNext);
        right.add(Box.createVerticalStrut(4));
        right.add(btnStop);
        right.add(Box.createVerticalStrut(4));
        right.add(btnSave);
        right.add(Box.createVerticalStrut(12));
        right.add(timeLbl);
        right.add(Box.createVerticalStrut(6));
        right.add(white("Istoricul mutarilor:"));
        right.add(Box.createVerticalStrut(4));
        right.add(sp);

        root.add(right, BorderLayout.EAST);

        // Status bar
        statusLbl = new JLabel("  Click pe un patrat pentru a plasa calul.");
        statusLbl.setForeground(new Color(200, 200, 200));
        statusLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.setBackground(new Color(35, 35, 35));
        bar.add(statusLbl);
        root.add(bar, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JLabel white(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JButton btn(String t, Color c) {
        JButton b = new JButton(t);
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        b.setMaximumSize(new Dimension(250, 38));
        b.setAlignmentX(LEFT_ALIGNMENT);
        return b;
    }

    // ======================== ACTIUNI ========================

    private void doNew() {
        doStop();
        N = (Integer) sizeSpin.getValue();
        board = new Board(N);
        startR = startC = knightR = knightC = -1;
        solutions = null; solIdx = 0;
        log.setText(""); timeLbl.setText("Timp: -");
        btnSolve.setEnabled(false);
        btnNext.setEnabled(false);
        btnSave.setEnabled(false);
        boardPanel.repaint();
        status("Tabla " + N + "x" + N + ". Click pe un patrat pentru a plasa calul.");
    }

    private void doSolve() {
        if (startR < 0) { status("Plasati calul pe tabla!"); return; }
        board.reset(); solutions = null; solIdx = 0;
        log.setText(""); running = true;
        btnSolve.setEnabled(false); btnNext.setEnabled(false);
        btnStop.setEnabled(true);   btnSave.setEnabled(false);
        status("Caut solutii...");

        new Thread(() -> {
            long t0 = System.currentTimeMillis();
            solver = new Solver(N);
            solver.solve(startR, startC);
            long ms = System.currentTimeMillis() - t0;
            SwingUtilities.invokeLater(() -> {
                solutions = solver.getSolutions();
                timeLbl.setText("Timp: " + ms + " ms");
                if (solutions.isEmpty()) {
                    status("Nicio solutie gasita de la aceasta pozitie.");
                    running = false; btnStop.setEnabled(false); btnSolve.setEnabled(true);
                } else {
                    status("Gasite " + solutions.size() + " solutii.");
                    solIdx = 0; animate(0);
                }
            });
        }).start();
    }

    private void doNext() {
        if (solutions == null || solutions.isEmpty()) return;
        solIdx = (solIdx + 1) % solutions.size();
        animate(solIdx);
    }

    private void doStop() {
        running = false;
        if (solver != null) solver.stop();
        if (animThread != null) animThread.interrupt();
        btnStop.setEnabled(false);
        btnSolve.setEnabled(startR >= 0);
        status("Oprit.");
    }

    private void doSave() {
        if (solutions == null || solutions.isEmpty()) return;
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("mutari_cal.txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (PrintWriter pw = new PrintWriter(new FileWriter(fc.getSelectedFile()))) {
            pw.println("=== Calul pe Tabla de Sah ===");
            pw.println("Tabla: " + N + "x" + N);
            pw.println("Start: (" + (startR+1) + "," + (startC+1) + ")");
            pw.println("Solutia " + (solIdx+1) + " din " + solutions.size());
            pw.println("-----------------------------");
            pw.print(log.getText());
            JOptionPane.showMessageDialog(this, "Salvat!", "OK", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Eroare: " + ex.getMessage(), "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ======================== CLICK TABLA ========================

    private void clickBoard(MouseEvent e) {
        if (running) return;
        int cell = BOARD_PX / N;
        int c = e.getX() / cell;
        int r = e.getY() / cell;
        if (!board.isValid(r, c)) return;
        startR = r; startC = c; knightR = r; knightC = c;
        board.reset(); log.setText(""); solutions = null;
        btnSolve.setEnabled(true); btnNext.setEnabled(false); btnSave.setEnabled(false);
        boardPanel.repaint();
        status("Cal plasat la (" + (r+1) + "," + (c+1) + "). Apasa 'Gaseste solutii'.");
    }

    // ======================== ANIMATIE ========================

    private void animate(int idx) {
        if (animThread != null) animThread.interrupt();
        List<int[]> path = solutions.get(idx);
        board.reset(); log.setText(""); running = true;
        btnNext.setEnabled(false); btnSave.setEnabled(false); btnStop.setEnabled(true);

        animThread = new Thread(() -> {
            for (int i = 0; i < path.size(); i++) {
                if (!running) break;
                final int step = i + 1, r = path.get(i)[0], c = path.get(i)[1];
                SwingUtilities.invokeLater(() -> {
                    board.set(r, c, step);
                    knightR = r; knightC = c;
                    log.append(String.format("Pas %3d: %c%d%n", step, (char)('A'+c), r+1));
                    log.setCaretPosition(log.getDocument().getLength());
                    boardPanel.repaint();
                    status("Solutia " + (idx+1) + "  —  Pas " + step + "/" + path.size());
                });
                // Slider: 1=lent(1000ms) ... 10=rapid(100ms)
                int delay = (11 - speedSlider.getValue()) * 100;
                try { Thread.sleep(delay); } catch (InterruptedException ex) { break; }
            }
            SwingUtilities.invokeLater(() -> {
                running = false; btnStop.setEnabled(false);
                btnSolve.setEnabled(true); btnSave.setEnabled(true);
                if (solutions.size() > 1) btnNext.setEnabled(true);
                status("Solutia " + (idx+1) + " completa!" +
                    (solutions.size() > 1 ? " Apasa 'Solutia urmatoare'." : ""));
            });
        });
        animThread.setDaemon(true);
        animThread.start();
    }

    private void status(String s) { statusLbl.setText("  " + s); }

    // ======================== DESENARE TABLA ========================

    private void drawBoard(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int cell = BOARD_PX / N;

        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                int x = c * cell, y = r * cell;
                int v = board.get(r, c);

                // Culoare patrat
                Color bg;
                if (r == knightR && c == knightC)           bg = C_KNIGHT;
                else if (r == startR && c == startC && v==0) bg = C_START;
                else if (v > 0)                              bg = C_VISIT;
                else bg = ((r+c) % 2 == 0) ? C_LIGHT : C_DARK;

                g.setColor(bg);
                g.fillRect(x, y, cell, cell);
                g.setColor(new Color(60, 50, 40));
                g.drawRect(x, y, cell, cell);

                // Numarul pasului
                if (v > 0) {
                    g.setColor(Color.WHITE);
                    int fs = Math.max(9, cell / 3);
                    g.setFont(new Font("SansSerif", Font.BOLD, fs));
                    String t = String.valueOf(v);
                    FontMetrics fm = g.getFontMetrics();
                    g.drawString(t, x + (cell - fm.stringWidth(t))/2,
                                    y + (cell + fm.getAscent())/2 - 2);
                }

                // Simbolul calului
                if (r == knightR && c == knightC && knightR >= 0) {
                    g.setColor(Color.WHITE);
                    int fs = Math.max(11, cell / 2);
                    g.setFont(new Font("Serif", Font.BOLD, fs));
                    // Unicode knight symbol
                    String sym = "\u265E";
                    FontMetrics fm = g.getFontMetrics();
                    g.drawString(sym, x + (cell - fm.stringWidth(sym))/2,
                                      y + (cell + fm.getAscent())/2 - 2);
                }
            }
        }
    }
}
