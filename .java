import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SpinnerGame extends JFrame {
    private String leftName = "Your Name";
    private String rightName = "Friend's Name";
    private int scoreLeft = 0;
    private int scoreRight = 0;

    private double currentAngle = 35.0; // 0 degrees = straight UP
    private double startAngle = 35.0;
    private double targetAngle = 35.0;
    private long spinStartTime = 0;
    private final long spinDuration = 3800; // ms
    private boolean isSpinning = false;
    private int lastNotch = 0;
    private boolean soundEnabled = true;

    private JTextField leftInput;
    private JTextField rightInput;
    private JLabel scoreLeftLabel;
    private JLabel scoreRightLabel;
    private JLabel statusLabel;
    private JButton spinButton;
    private WheelPanel wheelPanel;
    private Timer animationTimer;
    private final Random random = new Random();

    // Confetti particles
    private static class Confetti {
        double x, y, vx, vy, size, angle, vAngle;
        Color color;
    }
    private final List<Confetti> confettiList = new ArrayList<>();

    public SpinnerGame() {
        setTitle("Spinner Showdown - 2 Player Wheel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 680);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(15, 23, 42));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Top Controls: Header + Name Inputs + Scoreboard
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setOpaque(false);

        // Header Row
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        JLabel titleLabel = new JLabel("Spinner Showdown");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(new Color(56, 189, 248));

        JButton soundBtn = new JButton("Sound: ON");
        soundBtn.setFocusPainted(false);
        soundBtn.setBackground(new Color(30, 41, 59));
        soundBtn.setForeground(Color.WHITE);
        soundBtn.addActionListener(e -> {
            soundEnabled = !soundEnabled;
            soundBtn.setText(soundEnabled ? "Sound: ON" : "Sound: OFF");
        });
        headerRow.add(titleLabel, BorderLayout.WEST);
        headerRow.add(soundBtn, BorderLayout.EAST);
        topContainer.add(headerRow);
        topContainer.add(Box.createVerticalStrut(12));

        // Inputs Row
        JPanel inputsPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        inputsPanel.setOpaque(false);

        leftInput = createStyledTextField("Enter your name");
        rightInput = createStyledTextField("Enter friend's name");

        inputsPanel.add(wrapLabeledField("YOUR NAME (LEFT)", leftInput, new Color(56, 189, 248)));
        inputsPanel.add(wrapLabeledField("FRIEND'S NAME (RIGHT)", rightInput, new Color(251, 113, 133)));
        topContainer.add(inputsPanel);
        topContainer.add(Box.createVerticalStrut(12));

        // Scoreboard Row
        JPanel scorePanel = new JPanel(new BorderLayout());
        scorePanel.setBackground(new Color(30, 41, 59));
        scorePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                BorderFactory.createEmptyBorder(8, 16
