package Piecess;

import Enums.Color;
import BoardPackage.Board;

public class Bishop extends Pieces {
    public Bishop(Color color, int x, int y) { super(color, x, y); }

    @Override
    public boolean canMove(Board board, int startX, int startY, int endX, int endY) {
        int dx = Math.abs(startX - endX);
        int dy = Math.abs(startY - endY);

        if (dx == dy) {

            if (!isPathClear(board, startX, startY, endX, endY)) return false;

            Pieces target = board.getPiece(endX, endY);
            return target == null || target.getColor() != this.getColor();
        }
        return false;
    }

    private boolean isPathClear(Board board, int startX, int startY, int endX, int endY) {
        int xDir = (endX > startX) ? 1 : -1;
        int yDir = (endY > startY) ? 1 : -1;
        int x = startX + xDir;
        int y = startY + yDir;

        while (x != endX && y != endY) {
            if (board.getPiece(x, y) != null) return false;
            x += xDir;
            y += yDir;
        }
        return true;
    }
}