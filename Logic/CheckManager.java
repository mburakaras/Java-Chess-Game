package Logic;

import BoardPackage.Board;
import Enums.Color;
import Piecess.*;

public class CheckManager {

    public static boolean isKingInCheck(Board board, Color kingColor) {
        int kingX = -1, kingY = -1;
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieces p = board.getPiece(i, j);
                if (p instanceof King && p.getColor() == kingColor) {
                    kingX = i;
                    kingY = j;
                    break;
                }
            }
        }

        Color opponentColor = (kingColor == Color.WHITE) ? Color.BLACK : Color.WHITE;
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieces p = board.getPiece(i, j);
                if (p != null && p.getColor() == opponentColor) {
                    if (p.canMove(board, i, j, kingX, kingY)) {
                        if (p instanceof Knight || p instanceof Pawn) return true;
                        if (p instanceof Rook && MoveValidator.isPathClearStraight(board, i, j, kingX, kingY)) return true;
                        if (p instanceof Bishop && MoveValidator.isPathClearDiagonal(board, i, j, kingX, kingY)) return true;
                        if (p instanceof Queen && (MoveValidator.isPathClearStraight(board, i, j, kingX, kingY) || MoveValidator.isPathClearDiagonal(board, i, j, kingX, kingY))) return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean isCheckmate(Board board, Color kingColor, Game game) {
        if (!isKingInCheck(board, kingColor)) return false;

        for (int startX = 0; startX < 8; startX++) {
            for (int startY = 0; startY < 8; startY++) {
                Pieces p = board.getPiece(startX, startY);
                if (p != null && p.getColor() == kingColor) {
                    for (int endX = 0; endX < 8; endX++) {
                        for (int endY = 0; endY < 8; endY++) {
                            Board tempBoard = copyBoard(board);
                            if (simulateMoveAndCheck(tempBoard, startX, startY, endX, endY, kingColor)) {
                                return false;
                            }
                        }
                    }
                }
            }
        }
        return true;
    }

    private static boolean simulateMoveAndCheck(Board board, int sX, int sY, int eX, int eY, Color color) {
        Pieces p = board.getPiece(sX, sY);
        if (p == null || !p.canMove(board, sX, sY, eX, eY) || MoveValidator.isFriendlyFire(board, sX, sY, eX, eY)) return false;

        if (p instanceof Rook && !MoveValidator.isPathClearStraight(board, sX, sY, eX, eY)) return false;
        if (p instanceof Bishop && !MoveValidator.isPathClearDiagonal(board, sX, sY, eX, eY)) return false;
        if (p instanceof Queen && !MoveValidator.isPathClearStraight(board, sX, sY, eX, eY) && !MoveValidator.isPathClearDiagonal(board, sX, sY, eX, eY)) return false;

        board.movePiece(sX, sY, eX, eY);
        return !isKingInCheck(board, color);
    }

    private static Board copyBoard(Board original) {
        Board copy = new Board();
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                copy.setPiece(i, j, original.getPiece(i, j));
            }
        }
        return copy;
    }
}