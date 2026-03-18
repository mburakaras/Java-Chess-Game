package Logic;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

public class OpeningBook {
    private Map<String, int[]> book = new HashMap<>();

    public OpeningBook() {
        loadOpenings();
    }

    private void loadOpenings() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader("openings"));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length == 2) {
                    String moveKey = parts[0];
                    String[] coords = parts[1].split(",");
                    int[] move = new int[]{
                            Integer.parseInt(coords[0]),
                            Integer.parseInt(coords[1]),
                            Integer.parseInt(coords[2]),
                            Integer.parseInt(coords[3])
                    };
                    book.put(moveKey, move);
                }
            }
            reader.close();
        } catch (Exception e) {
            System.out.println("Dosya okuma hatasi: " + e.getMessage());
        }
    }

    public int[] getMove(String moveSequence) {
        return book.get(moveSequence);
    }
}