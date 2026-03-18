package Piecess;

import Enums.Color;
import BoardPackage.Board;

public class Rook extends Pieces {
    public Rook(Color color, int x, int y) { super(color, x, y); }


    @Override
    public boolean canMove(Board board, int startX, int startY, int endX, int endY) {
        if (startX == endX || startY == endY) {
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