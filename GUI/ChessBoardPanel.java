package GUI;

import BoardPackage.Board;
import Logic.Game;
import Logic.ChessEngine;
import Piecess.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class ChessBoardPanel extends JPanel {
    private Game game;
    private ImageLoader imageLoader;
    private ChessEngine engine = new ChessEngine();
    private final int TILE_SIZE = 80;
    private int selectedX = -1, selectedY = -1;
    private Enums.Color currentTurn = Enums.Color.WHITE;
    private List<Point> validMoves = new ArrayList<>();
    private boolean whiteInCheck = false, blackInCheck = false, isGameOver = true, isTrainingMode = false;
    private Timer gameTimer;
    private int whiteSeconds, blackSeconds;

    public ChessBoardPanel(Game game, ImageLoader imageLoader) {
        this.game = game;
        this.imageLoader = imageLoader;
        setPreferredSize(new Dimension(8 * TILE_SIZE, 8 * TILE_SIZE + 100));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (isGameOver) return;
                if (isTrainingMode && currentTurn == Enums.Color.BLACK) return;
                int mouseX = e.getX();
                int mouseY = e.getY();
                if (mouseY < 50 || mouseY > 8 * TILE_SIZE + 50) return;
                int gridY = mouseX / TILE_SIZE;
                int gridX = (mouseY - 50) / TILE_SIZE;
                if (gridX >= 0 && gridX < 8 && gridY >= 0 && gridY < 8) handleMouseClick(gridX, gridY);
            }
        });
    }

    public void setTrainingMode(boolean mode) { this.isTrainingMode = mode; }

    public void setupGameWithTime(int sec) {
        whiteSeconds = sec; blackSeconds = sec;
        currentTurn = Enums.Color.WHITE;
        selectedX = -1; selectedY = -1;
        whiteInCheck = false; blackInCheck = false; isGameOver = false;
        game.getBoard().resetBoard();
        if (gameTimer != null) gameTimer.stop();
        gameTimer = new Timer(1000, e -> {
            if (!isGameOver) {
                if (currentTurn == Enums.Color.WHITE) { if (whiteSeconds > 0) whiteSeconds--; else endGame(false); }
                else { if (blackSeconds > 0) blackSeconds--; else endGame(true); }
                repaint();
            }
        });
        gameTimer.start();
        repaint();
    }

    private void handleMouseClick(int x, int y) {
        Board board = game.getBoard();
        if (selectedX == -1) {
            Pieces p = board.getPiece(x, y);
            if (p != null && p.getColor() == currentTurn) { selectedX = x; selectedY = y; calculateValidMoves(p, board); repaint(); }
        } else {
            Pieces p = board.getPiece(selectedX, selectedY);
            if (p != null && game.makeMove(selectedX, selectedY, x, y)) {
                currentTurn = Enums.Color.BLACK;
                whiteInCheck = board.isCheck(Enums.Color.WHITE);
                blackInCheck = board.isCheck(Enums.Color.BLACK);
                if (board.isCheckmate(Enums.Color.BLACK)) { endGame(true); return; }
                selectedX = -1; selectedY = -1; validMoves.clear();
                repaint();
                if (isTrainingMode && !isGameOver) {
                    Timer botThinker = new Timer(500, e -> {
                        makeBotMove();
                        ((Timer)e.getSource()).stop();
                    });
                    botThinker.start();
                }
            } else { selectedX = -1; selectedY = -1; validMoves.clear(); repaint(); }
        }
    }
    private void makeBotMove() {
        System.out.println("Siyah botun sırası, düşünülüyor..."); //
        new Thread(() -> {
            try {
                int[] best = engine.getBestMove(game.getBoard(), game.getMoveHistory());
                if (best != null) {
                    SwingUtilities.invokeLater(() -> {
                        boolean success = game.makeMove(best[0], best[1], best[2], best[3]);
                        if (success) {
                            currentTurn = Enums.Color.WHITE;
                            whiteInCheck = game.getBoard().isCheck(Enums.Color.WHITE);
                            blackInCheck = game.getBoard().isCheck(Enums.Color.BLACK);
                            repaint();
                            System.out.println("Bot hamlesini yaptı."); //
                        } else {
                            System.out.println("Botun seçtiği hamle game.makeMove tarafından reddedildi!"); //
                        }
                    });
                } else {
                    System.out.println("Bot hiçbir hamle üretemedi."); //
                }
            } catch (Exception e) {
                System.out.println("Bot çalışırken hata oluştu: " + e.getMessage()); //
                e.printStackTrace();
            }
        }).start();
    }
    private void calculateValidMoves(Pieces p, Board b) {
        validMoves.clear();
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (p.canMove(b, selectedX, selectedY, i, j) && b.isMoveLegal(selectedX, selectedY, i, j, currentTurn)) validMoves.add(new Point(i, j));
            }
        }
    }

    private void endGame(boolean whiteWon) {
        if (isGameOver) return;
        isGameOver = true; if (gameTimer != null) gameTimer.stop();
        MenuPanel.addWin(whiteWon);
        repaint();
        JOptionPane.showMessageDialog(this, whiteWon ? "BEYAZ KAZANDI KRALIM!" : "SİYAH KAZANDI!");
        MainFrame frame = (MainFrame) SwingUtilities.getWindowAncestor(this);
        if (frame != null) frame.showMenu();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        drawUpperPanel(g);
        g2.translate(0, 50);
        drawBoard(g2);
        drawCheckHighlight(g2);
        drawPieces(g2);
        drawHighlights(g2);
        g2.translate(0, -50);
        drawLowerPanel(g);
    }

    private void drawUpperPanel(Graphics g) {
        g.setColor(MenuPanel.isDarkMode ? new Color(15, 15, 15) : new Color(210, 210, 210));
        g.fillRect(0, 0, 8 * TILE_SIZE, 50);
        g.setColor(MenuPanel.isDarkMode ? Color.WHITE : Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 15));
        g.drawString("SİYAH (BOT): " + fmt(blackSeconds), 20, 32);
        List<Pieces> bCap = game.getBoard().getCapturedByBlack();
        for (int i = 0; i < bCap.size(); i++) g.drawImage(imageLoader.getImage("W" + getL(bCap.get(i))), 180 + (i * 22), 15, 20, 20, null);
    }

    private void drawLowerPanel(Graphics g) {
        int yOffset = 8 * TILE_SIZE + 50;
        g.setColor(MenuPanel.isDarkMode ? new Color(15, 15, 15) : new Color(210, 210, 210));
        g.fillRect(0, yOffset, 8 * TILE_SIZE, 50);
        g.setColor(MenuPanel.isDarkMode ? Color.WHITE : Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 15));
        g.drawString("BEYAZ (KRAL): " + fmt(whiteSeconds), 20, yOffset + 32);
        List<Pieces> wCap = game.getBoard().getCapturedByWhite();
        for (int i = 0; i < wCap.size(); i++) g.drawImage(imageLoader.getImage("B" + getL(wCap.get(i))), 210 + (i * 22), yOffset + 15, 20, 20, null);
    }

    private String fmt(int s) { return String.format("%02d:%02d", s / 60, s % 60); }
    private void drawBoard(Graphics g) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                g.setColor((i + j) % 2 == 0 ? new Color(235, 235, 210) : new Color(115, 149, 82));
                g.fillRect(j * TILE_SIZE, i * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }
    }
    private void drawPieces(Graphics g) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieces p = game.getBoard().getPiece(i, j);
                if (p != null) g.drawImage(imageLoader.getImage((p.getColor() == Enums.Color.WHITE ? "W" : "B") + getL(p)), j * TILE_SIZE, i * TILE_SIZE, TILE_SIZE, TILE_SIZE, null);
            }
        }
    }
    private void drawHighlights(Graphics g) {
        if (selectedX != -1) {
            g.setColor(new Color(255, 255, 0, 100)); g.fillRect(selectedY * TILE_SIZE, selectedX * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            g.setColor(new Color(0, 0, 0, 50));
            for (Point m : validMoves) g.fillOval(m.y * TILE_SIZE + 30, m.x * TILE_SIZE + 30, 20, 20);
        }
    }
    private void drawCheckHighlight(Graphics g) {
        g.setColor(new Color(255, 0, 0, 150));
        if (whiteInCheck) { int[] p = game.getBoard().findKing(Enums.Color.WHITE); if(p!=null) g.fillRect(p[1]*TILE_SIZE, p[0]*TILE_SIZE, TILE_SIZE, TILE_SIZE); }
        if (blackInCheck) { int[] p = game.getBoard().findKing(Enums.Color.BLACK); if(p!=null) g.fillRect(p[1]*TILE_SIZE, p[0]*TILE_SIZE, TILE_SIZE, TILE_SIZE); }
    }
    private String getL(Pieces p) {
        if (p instanceof Pawn) return "P"; if (p instanceof Rook) return "R";
        if (p instanceof Knight) return "N"; if (p instanceof Bishop) return "B";
        if (p instanceof Queen) return "Q"; return "K";
    }
    private void promotePawn(int x, int y, Enums.Color color) {
        String[] options = {"Queen", "Rook", "Bishop", "Knight"};
        int choice = JOptionPane.showOptionDialog(this, "Terfi", "Terfi", 0, 1, null, options, options[0]);
        Pieces n; switch(choice) { case 1: n = new Rook(color, x, y); break; case 2: n = new Bishop(color, x, y); break; case 3: n = new Knight(color, x, y); break; default: n = new Queen(color, x, y); break; }
        game.getBoard().setPiece(x, y, n);
    }
}