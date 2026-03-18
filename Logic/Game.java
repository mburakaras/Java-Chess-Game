package Logic;

import BoardPackage.Board;
import Enums.Color;
import Piecess.*;

public class Game {
    private Board board;
    private Color turn;
    private int[] lastDoubleStepPawn = {-1, -1};
    private boolean isGameOver = false;
    private StringBuilder moveHistory = new StringBuilder();

    public Game() {
        this.board = new Board();
        this.turn = Color.WHITE;
    }

    public boolean makeMove(int startX, int startY, int endX, int endY) {
        if (isGameOver) return false;
        Pieces piece = board.getPiece(startX, startY);

        // Botun seçtiği kalede taş yoksa veya taş botun renginde değilse reddet
        if (piece == null || piece.getColor() != turn) {
            System.out.println("Hata: " + startX + "," + startY + " karesinde " + turn + " taşı yok!");
            return false;
        }
        if (board.getPiece(endX, endY) instanceof King) {
            System.out.println("Hata: Şah yenilemez kralım!");
            return false;
        }

        if (MoveValidator.isFriendlyFire(board, startX, startY, endX, endY)) return false;

        boolean isCastle = MoveValidator.canCastle(board, startX, startY, endX, endY);
        boolean isEnPassant = checkEnPassant(piece, startX, startY, endX, endY);

        boolean validPath = false;
        if (piece instanceof Rook) validPath = MoveValidator.isPathClearStraight(board, startX, startY, endX, endY);
        else if (piece instanceof Bishop) validPath = MoveValidator.isPathClearDiagonal(board, startX, startY, endX, endY);
        else if (piece instanceof Queen) validPath = MoveValidator.isPathClearStraight(board, startX, startY, endX, endY) ||
                MoveValidator.isPathClearDiagonal(board, startX, startY, endX, endY);
        else if (piece instanceof Pawn) {
            int dx = endX - startX;
            int dy = Math.abs(endY - startY);
            // Piyonun önü boş mu kontrolü
            if (dy == 0) {
                validPath = (board.getPiece(endX, endY) == null);
                if (Math.abs(dx) == 2 && validPath) {
                    validPath = board.getPiece((startX + endX) / 2, startY) == null;
                }
            } else {
                // Taş yeme durumu
                validPath = board.getPiece(endX, endY) != null || isEnPassant;
            }
        }
        else validPath = true; // At ve Şah

        if ((validPath && piece.canMove(board, startX, startY, endX, endY)) || isCastle || isEnPassant) {
            updateHistory(startX, startY, endX, endY);
            executeMove(piece, startX, startY, endX, endY, isCastle, isEnPassant);
            checkPromotion(piece, endX, endY);
            updateGameState(piece, startX, startY, endX, endY);
            checkEndConditions();
            return true;
        }
        return false;
    }

    private void executeMove(Pieces piece, int startX, int startY, int endX, int endY, boolean isCastle, boolean isEnPassant) {
        if (isCastle) {
            int rSY = (endY > startY) ? 7 : 0;
            int rEY = (endY > startY) ? 5 : 3;
            Pieces rook = board.getPiece(startX, rSY);
            board.movePiece(startX, rSY, startX, rEY);
            if (rook != null) rook.setHasMoved(true);
        }
        if (isEnPassant) board.setPiece(startX, endY, null);
        board.movePiece(startX, startY, endX, endY);
    }

    private void checkPromotion(Pieces piece, int endX, int endY) {
        if (piece instanceof Pawn) {
            if ((piece.getColor() == Color.WHITE && endX == 0) || (piece.getColor() == Color.BLACK && endX == 7)) {
                board.setPiece(endX, endY, new Queen(piece.getColor(), endX, endY));
            }
        }
    }

    private void updateGameState(Pieces piece, int startX, int startY, int endX, int endY) {
        lastDoubleStepPawn = (piece instanceof Pawn && Math.abs(endX - startX) == 2) ? new int[]{endX, endY} : new int[]{-1, -1};
        piece.setHasMoved(true);
        turn = (turn == Color.WHITE) ? Color.BLACK : Color.WHITE;
    }

    private boolean checkEnPassant(Pieces p, int sX, int sY, int eX, int eY) {
        if (!(p instanceof Pawn)) return false;
        if (Math.abs(eY - sY) == 1 && eX == lastDoubleStepPawn[0] && eY == lastDoubleStepPawn[1]) {
            return (p.getColor() == Color.WHITE && sX == 3) || (p.getColor() == Color.BLACK && sX == 4);
        }
        return false;
    }

    private void checkEndConditions() {
        if (CheckManager.isCheckmate(board, turn, this)) isGameOver = true;
    }

    private void updateHistory(int sx, int sy, int ex, int ey) {
        String move = getSquareName(sx, sy) + getSquareName(ex, ey);
        if (moveHistory.length() > 0) moveHistory.append("_");
        moveHistory.append(move);
    }

    private String getSquareName(int x, int y) {
        return "" + (char) ('a' + y) + (8 - x);
    }

    public String getMoveHistory() { return moveHistory.length() == 0 ? "start" : moveHistory.toString(); }
    public Board getBoard() { return board; }
    public Color getTurn() { return turn; }
}