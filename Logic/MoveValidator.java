package Logic;

import BoardPackage.Board;
import Piecess.*;
import Enums.Color;

public class MoveValidator {

    public static boolean isPathClearStraight(Board board, int startX, int startY, int endX, int endY) {
        if (startX == endX) {
            int min = Math.min(startY, endY);
            int max = Math.max(startY, endY);
            for (int i = min + 1; i < max; i++) {
                if (board.getPiece(startX, i) != null) return false;
            }
        } else {
            int min = Math.min(startX, endX);
            int max = Math.max(startX, endX);
            for (int i = min + 1; i < max; i++) {
                if (board.getPiece(i, startY) != null) return false;
            }
        }
        return true;
    }

    public static boolean isPathClearDiagonal(Board board, int startX, int startY, int endX, int endY) {
        int xDirection = (endX > startX) ? 1 : -1;
        int yDirection = (endY > startY) ? 1 : -1;
        int currentX = startX + xDirection;
        int currentY = startY + yDirection;
        while (currentX != endX && currentY != endY) {
            if (board.getPiece(currentX, currentY) != null) return false;
            currentX += xDirection;
            currentY += yDirection;
        }
        return true;
    }

    public static boolean isFriendlyFire(Board board, int startX, int startY, int endX, int endY) {
        Pieces actor = board.getPiece(startX, startY);
        Pieces target = board.getPiece(endX, endY);
        return target != null && actor.getColor() == target.getColor();
    }

    public static boolean canCastle(Board board, int startX, int startY, int endX, int endY) {
        Pieces king = board.getPiece(startX, startY);
        if (!(king instanceof King) || king.isHasMoved()) return false;
        if (startX != endX || Math.abs(endY - startY) != 2) return false;

        int rookY = (endY > startY) ? 7 : 0;
        Pieces rook = board.getPiece(startX, rookY);

        if (!(rook instanceof Rook) || rook.isHasMoved()) return false;
        return isPathClearStraight(board, startX, startY, startX, rookY);
    }
}