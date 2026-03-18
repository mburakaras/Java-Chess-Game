package Logic;

import BoardPackage.Board;
import Piecess.*;
import java.util.ArrayList;
import java.util.List;

public class ChessEngine {
    private OpeningBook openingBook = new OpeningBook();
    private SearchParameters params = new SearchParameters();
    private TranspositionTable tt = new TranspositionTable();

    public int[] getBestMove(Board realBoard, String history) {
        // Kitap koordinatları hatalı olduğu için şimdilik devre dışı bıraktık
        // int[] bookMove = openingBook.getMove(history);
        // if (bookMove != null) return bookMove;

        List<int[]> moves = getAllLegalMoves(realBoard, Enums.Color.BLACK);
        if (moves.isEmpty()) return null;

        MoveSorter.sortMoves(realBoard, moves);

        int bestScore = -2000000;
        int[] bestMove = null;

        for (int[] m : moves) {
            Board vBoard = realBoard.copy();
            vBoard.movePiece(m[0], m[1], m[2], m[3]);
            // params.depth değerini kullanarak minimax çağırıyoruz
            int score = minimax(vBoard, params.depth - 1, -2000000, 2000000, false);
            if (score > bestScore) {
                bestScore = score;
                bestMove = m;
            }
        }
        return (bestMove == null) ? moves.get(0) : bestMove;
    }

    private int minimax(Board b, int depth, int alpha, int beta, boolean isMax) {
        if (depth == 0) return evaluate(b);

        Enums.Color color = isMax ? Enums.Color.BLACK : Enums.Color.WHITE;
        List<int[]> moves = getAllLegalMoves(b, color);

        if (moves.isEmpty()) {
            if (b.isCheck(color)) return isMax ? -1000000 : 1000000;
            return 0;
        }

        if (isMax) {
            int maxEval = -2000000;
            for (int[] m : moves) {
                Board next = b.copy();
                next.movePiece(m[0], m[1], m[2], m[3]);
                int eval = minimax(next, depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break;
            }
            return maxEval;
        } else {
            int minEval = 2000000;
            for (int[] m : moves) {
                Board next = b.copy();
                next.movePiece(m[0], m[1], m[2], m[3]);
                int eval = minimax(next, depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break;
            }
            return minEval;
        }
    }

    private int evaluate(Board b) {
        int score = 0;
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieces p = b.grid[i][j];
                if (p != null) {
                    int v = (p instanceof Pawn)?100:(p instanceof Knight)?320:(p instanceof Bishop)?330:
                            (p instanceof Rook)?500:(p instanceof Queen)?900:20000;
                    boolean isW = (p.getColor() == Enums.Color.WHITE);
                    if (p instanceof Pawn) v += (isW ? EvoluationConstants.PAWN_PST[7-i][j] : EvoluationConstants.PAWN_PST[i][j]);
                    score += (isW ? -v : v);
                }
            }
        }
        return score;
    }

    private List<int[]> getAllLegalMoves(Board b, Enums.Color c) {
        List<int[]> m = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                Pieces p = b.getPiece(i, j);

                if (p != null && p.getColor() == c) {
                    for (int tx = 0; tx < 8; tx++) {
                        for (int ty = 0; ty < 8; ty++) {
                            if (p.canMove(b, i, j, tx, ty) && b.isMoveLegal(i, j, tx, ty, c)) {
                                m.add(new int[]{i, j, tx, ty});
                            }
                            if (p.canMove(b, i, j, tx, ty) && b.isMoveLegal(i, j, tx, ty, c)) {
                                m.add(new int[]{i, j, tx, ty});
                            }
                        }
                    }
                }

            }
        }
        return m;
    }
}