package Logic;

import BoardPackage.Board;
import Piecess.*;
import java.util.List;

public class MoveSorter {
    public static void sortMoves(Board b, List<int[]> moves) {
        moves.sort((m1, m2) -> Integer.compare(scoreMove(b, m2), scoreMove(b, m1)));
    }

    private static int scoreMove(Board b, int[] m) {
        int score = 0;
        Pieces attacker = b.getPiece(m[0], m[1]);
        Pieces victim = b.getPiece(m[2], m[3]);
        if (victim != null) {
            score = (getVal(victim) * 10) - getVal(attacker);
        }
        return score;
    }

    private static int getVal(Pieces p) {
        if (p instanceof Pawn) return 100;
        if (p instanceof Knight) return 320;
        if (p instanceof Bishop) return 330;
        if (p instanceof Rook) return 500;
        if (p instanceof Queen) return 900;
        if (p instanceof King) return 20000;
        return 0;
    }
}