package Piecess;

import Enums.Color;
import BoardPackage.Board;

public class Pawn extends Pieces {
    public Pawn(Color color, int x, int y) { super(color, x, y); }

    @Override
    public boolean canMove(Board board, int startX, int startY, int endX, int endY) {
        int dx = endX - startX;
        int dy = Math.abs(endY - startY);

        int direction = (this.getColor() == Enums.Color.WHITE) ? -1 : 1;

        if (this.getColor() == Enums.Color.BLACK && startX >= 6) direction = -1;
        if (this.getColor() == Enums.Color.WHITE && startX <= 1) direction = 1;

        if (dy == 0 && dx == direction) {
            return board.getPiece(endX, endY) == null;
        }
        if (dy == 0 && dx == 2 * direction) {

            boolean isAtStart = (this.getColor() == Color.WHITE && startX == 6) ||
                    (this.getColor() == Color.BLACK && startX == 1) ||
                    (this.getColor() == Color.BLACK && startX == 6);
            if (isAtStart) {
                return board.getPiece(startX + direction, startY) == null && board.getPiece(endX, endY) == null;
            }
        }
        if (dy == 1 && dx == direction) {
            Pieces target = board.getPiece(endX, endY);
            return target != null && target.getColor() != this.getColor();
        }
        return false;
    }
}