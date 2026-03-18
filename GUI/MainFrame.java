package GUI;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private ChessBoardPanel chessBoardPanel;
    private MenuPanel menuPanel;

    public MainFrame(Logic.Game game, ImageLoader loader) {
        setTitle("Kral Satranç");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(655, 760);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        menuPanel = new MenuPanel(this);
        chessBoardPanel = new ChessBoardPanel(game, loader);

        mainPanel.add(menuPanel, "MENU");
        mainPanel.add(chessBoardPanel, "GAME");

        add(mainPanel);
        cardLayout.show(mainPanel, "MENU");
    }

    public void startGameWithTime(int seconds) {
        chessBoardPanel.setTrainingMode(false);
        chessBoardPanel.setupGameWithTime(seconds);
        cardLayout.show(mainPanel, "GAME");
    }

    public void showTrainingMode() {
        chessBoardPanel.setTrainingMode(true);
        chessBoardPanel.setupGameWithTime(600);
        cardLayout.show(mainPanel, "GAME");
    }

    public void showMenu() {
        cardLayout.show(mainPanel, "MENU");
        menuPanel.showMainMenu();
    }
}