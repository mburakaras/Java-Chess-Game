package GUI;

import javax.swing.*;
import java.awt.*;

public class MenuPanel extends JPanel {
    private JPanel centerPanel;
    private MainFrame mainFrame;
    private GridBagConstraints gbc;
    private static int whiteWins = 0;
    private static int blackWins = 0;
    public static boolean isDarkMode = true;
    private ImageIcon playIcon;

    public MenuPanel(MainFrame frame) {
        this.mainFrame = frame;
        setLayout(new BorderLayout());
        updateBackground();

        try {
            java.net.URL imgURL = getClass().getResource("/assets/hand_with_pawn.png");
            if (imgURL != null) {
                Image img = new ImageIcon(imgURL).getImage();
                Image scaledImg = img.getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                playIcon = new ImageIcon(scaledImg);
            }
        } catch (Exception e) {
            playIcon = null;
        }

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel("KRAL SATRANÇ");
        title.setFont(new Font("Serif", Font.BOLD, 35));
        title.setForeground(new Color(214, 175, 54));
        topBar.add(title, BorderLayout.WEST);

        JLabel themeLabel = new JLabel("Tema ▼");
        themeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        themeLabel.setForeground(isDarkMode ? Color.LIGHT_GRAY : Color.DARK_GRAY);
        themeLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPopupMenu themeMenu = new JPopupMenu();
        JMenuItem darkItem = new JMenuItem("Karanlık Mod");
        JMenuItem lightItem = new JMenuItem("Aydınlık Mod");

        darkItem.addActionListener(e -> { isDarkMode = true; updateBackground(); showMainMenu(); });
        lightItem.addActionListener(e -> { isDarkMode = false; updateBackground(); showMainMenu(); });

        themeMenu.add(darkItem);
        themeMenu.add(lightItem);

        themeLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                themeMenu.show(themeLabel, 0, themeLabel.getHeight());
            }
        });

        topBar.add(themeLabel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(10, 0, 10, 0);

        showMainMenu();
        add(centerPanel, BorderLayout.CENTER);
    }

    public void showMainMenu() {
        centerPanel.removeAll();

        JLabel scoreLabel = new JLabel("SKOR: Beyaz " + whiteWins + " - " + blackWins + " Siyah");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 18));
        scoreLabel.setForeground(isDarkMode ? Color.WHITE : Color.BLACK);
        gbc.gridy = 0;
        centerPanel.add(scoreLabel, gbc);

        if (playIcon != null) {
            JLabel iconDisplay = new JLabel(playIcon);
            gbc.gridy = 1;
            centerPanel.add(iconDisplay, gbc);
        }

        JButton playBtn = new JButton("OYUNA BAŞLA");
        styleButton(playBtn, new Color(115, 149, 82), 260, 60);
        playBtn.addActionListener(e -> showTimeSelection());
        gbc.gridy = 2;
        centerPanel.add(playBtn, gbc);

        JButton trainingBtn = new JButton("EĞİTİM (BOTA KARŞI)");
        styleButton(trainingBtn, new Color(50, 100, 150), 260, 60);
        trainingBtn.addActionListener(e -> mainFrame.showTrainingMode());
        gbc.gridy = 3;
        centerPanel.add(trainingBtn, gbc);

        JButton exitBtn = new JButton("ÇIKIŞ");
        styleButton(exitBtn, new Color(150, 50, 50), 140, 40);
        exitBtn.addActionListener(e -> System.exit(0));
        gbc.gridy = 4;
        centerPanel.add(exitBtn, gbc);

        revalidate(); repaint();
    }

    private void showTimeSelection() {
        centerPanel.removeAll();
        addTimeBtn("3 Dakika", 180, 0);
        addTimeBtn("5 Dakika", 300, 1);
        addTimeBtn("10 Dakika", 600, 2);
        JButton backBtn = new JButton("Geri");
        styleButton(backBtn, Color.DARK_GRAY, 120, 40);
        backBtn.addActionListener(e -> showMainMenu());
        gbc.gridy = 3; centerPanel.add(backBtn, gbc);
        revalidate(); repaint();
    }

    private void addTimeBtn(String txt, int sec, int row) {
        JButton b = new JButton(txt);
        styleButton(b, new Color(115, 149, 82), 220, 50);
        b.addActionListener(e -> mainFrame.startGameWithTime(sec));
        gbc.gridy = row; centerPanel.add(b, gbc);
    }

    private void styleButton(JButton b, Color bg, int w, int h) {
        b.setPreferredSize(new Dimension(w, h));
        b.setFont(new Font("Arial", Font.BOLD, 15));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
    }

    private void updateBackground() {
        setBackground(isDarkMode ? new Color(30, 30, 30) : new Color(245, 245, 245));
    }

    public static void addWin(boolean isWhite) { if(isWhite) whiteWins++; else blackWins++; }
}