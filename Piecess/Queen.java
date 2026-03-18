package Piecess;

import Enums.Color;
import BoardPackage.Board;

public class Queen extends Pieces {
    public Queen(Color color, int x, int y) { super(color, x, y); }


    @Override
    public boolean canMove(Board board, int startX, int startY, int endX, int endY) {
        int dx = Math.abs(startX - endX);
        int dy = Math.abs(startY - endY);
        if (startX == endX || startY == endY || dx == dy) {
            if (!isPathClear(board, startX, startY, endX, endY)) return false;
            Pieces target = board.getPiece(endX, endY);
            return target == null || target.getColor() != this.getColor();
        }
        return false;
    }

    private boolean isPathClear(Board board, int startX, int startY, int endX, int endY) {
        int xDir = Integer.compare(endX, startX);
        int yDir = Integer.compare(endY, startY);
        int x = startX + xDir;
        int y = startY + yDir;
        while (x != endX || y != endY) {
            if (board.getPiece(x, y) != null) return false;
            x += xDir;
            y += yDir;
        }
        return true;
    }
}