package BoardPackage;

import Enums.Color;
import Piecess.*;
import java.util.ArrayList;
import java.util.List;

public class Board {
    public Pieces[][] grid;
    private List<Pieces> capturedByWhite = new ArrayList<>();
    private List<Pieces> capturedByBlack = new ArrayList<>();

    public Board() {
        grid = new Pieces[8][8];
        resetBoard();
    }

    public void resetBoard() {
        capturedByWhite.clear();
        capturedByBlack.clear();
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) grid[i][j] = null;
        }
        for(int i=0; i<8; i++) {
            grid[1][i] = new Pawn(Color.BLACK, 1, i);
            grid[6][i] = new Pawn(Color.WHITE, 6, i);
        }
        grid[0][0] = new Rook(Color.BLACK, 0, 0); grid[0][7] = new Rook(Color.BLACK, 0, 7);
        grid[7][0] = new Rook(Color.WHITE, 7, 0); grid[7][7] = new Rook(Color.WHITE, 7, 7);
        grid[0][1] = new Knight(Color.BLACK, 0, 1); grid[0][6] = new Knight(Color.BLACK, 0, 6);
        grid[7][1] = new Knight(Color.WHITE, 7, 1); grid[7][6] = new Knight(Color.WHITE, 7, 6);
        grid[0][2] = new Bishop(Color.BLACK, 0, 2); grid[0][5] = new Bishop(Color.BLACK, 0, 5);
        grid[7][2] = new Bishop(Color.WHITE, 7, 2); grid[7][5] = new Bishop(Color.WHITE, 7, 5);
        grid[0][3] = new Queen(Color.BLACK, 0, 3); grid[0][4] = new King(Color.BLACK, 0, 4);
        grid[7][3] = new Queen(Color.WHITE, 7, 3); grid[7][4] = new King(Color.WHITE, 7, 4);
    }

    public void movePiece(int sx, int sy, int ex, int ey) {
        Pieces target = grid[ex][ey];
        if (target != null) {
            if (grid[sx][sy].getColor() == Color.WHITE) capturedByWhite.add(target);
            else capturedByBlack.add(target);
        }
        grid[ex][ey] = grid[sx][sy];
        grid[sx][sy] = null;
        if (grid[ex][ey] != null) {
            grid[ex][ey].setX(ex);
            grid[ex][ey].setY(ey);
        }
    }

    public List<Pieces> getCapturedByWhite() { return capturedByWhite; }
    public List<Pieces> getCapturedByBlack() { return capturedByBlack; }

    public Pieces getPiece(int x, int y) {
        if (x < 0 || x > 7 || y < 0 || y > 7) return null;
        return grid[x][y];
    }

    public void setPiece(int x, int y, Pieces p) {
        if (x >= 0 && x < 8 && y >= 0 && y < 8) grid[x][y] = p;
    }

    public boolean isCheck(Color c) {
        int[] kingPos = findKing(c);
        if (kingPos == null) return false;

        // Tahtadaki tüm rakip taşları tara
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieces p = grid[i][j];
                // Eğer rakip bir taş senin şahının olduğu kareye gidebiliyorsa...
                if (p != null && p.getColor() != c) {
                    if (p.canMove(this, i, j, kingPos[0], kingPos[1])) {
                        return true; // Şah çekilmiş!
                    }
                }
            }
        }
        return false;
    }

    public boolean isCheckmate(Color c) {
        if (!isCheck(c)) return false;
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieces p = grid[i][j];
                if (p != null && p.getColor() == c) {
                    for (int tx = 0; tx < 8; tx++) {
                        for (int ty = 0; ty < 8; ty++) {
                            if (p.canMove(this, i, j, tx, ty) && isMoveLegal(i, j, tx, ty, c)) return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    public boolean isMoveLegal(int sx, int sy, int ex, int ey, Color c) {
        Board temp = this.copy();
        temp.movePiece(sx, sy, ex, ey);
        return !temp.isCheck(c);
    }

    public int[] findKing(Color c) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (grid[i][j] instanceof King && grid[i][j].getColor() == c) return new int[]{i, j};
            }
        }
        return null;
    }

    public Board copy() {
        Board nb = new Board();
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieces p = grid[i][j];
                if (p != null) {
                    try {
                        nb.grid[i][j] = p.getClass().getConstructor(Color.class, int.class, int.class).newInstance(p.getColor(), i, j);
                        nb.grid[i][j].setHasMoved(p.isHasMoved());
                    } catch (Exception e) {}
                }
            }
        }
        nb.capturedByWhite = new ArrayList<>(this.capturedByWhite);
        nb.capturedByBlack = new ArrayList<>(this.capturedByBlack);
        return nb;
    }
}