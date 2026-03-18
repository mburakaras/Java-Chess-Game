package Piecess;

import Enums.Color;
import BoardPackage.Board;

public class Knight extends Pieces {
    public Knight(Color color, int x, int y) { super(color, x, y); }

    @Override
    public boolean canMove(Board board, int startX, int startY, int endX, int endY) {
        int dx = Math.abs(startX - endX);
        int dy = Math.abs(startY - endY);
        if ((dx == 2 && dy == 1) || (dx == 1 && dy == 2)) {
            Pieces target = board.getPiece(endX, endY);
            return target == null || target.getColor() != this.getColor();
        }
        return false;
    }
}