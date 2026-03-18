package Piecess;

import Enums.Color;
import BoardPackage.Board;

public abstract class Pieces {
    protected Color color;
    protected int x, y;
    protected boolean hasMoved = false;

    public Pieces(Color color, int x, int y) {
        this.color = color;
        this.x = x;
        this.y = y;
    }

    public abstract boolean canMove(Board board, int startX, int startY, int endX, int endY);

    public Color getColor() { return color; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public boolean isHasMoved() { return hasMoved; }
    public void setHasMoved(boolean hasMoved) { this.hasMoved = hasMoved; }
}