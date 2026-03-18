package Logic;

import java.util.HashMap;
import java.util.Map;

public class TranspositionTable {
    private Map<Long, Integer> table = new HashMap<>();

    public void store(long hash, int score) {
        table.put(hash, score);
    }

    public Integer lookup(long hash) {
        return table.get(hash);
    }

    public void clear() {
        table.clear();
    }
}