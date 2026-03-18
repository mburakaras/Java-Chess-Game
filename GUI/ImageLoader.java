package GUI;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class ImageLoader {
    private Map<String, Image> pieceImages = new HashMap<>();

    public void loadImages(String theme) {
        pieceImages.clear();
        String[] types = {"P", "R", "N", "B", "Q", "K"};
        String[] colors = {"W", "B"};
        for (String c : colors) {
            for (String t : types) {
                String key = c + t;
                // KRALIM BURAYA DİKKAT: /resources yazısını sildik,
                // çünkü resources klasörü zaten "kök" klasördür.
                String path = "/Resimler/Classic/" + key + ".png";
                java.net.URL imgURL = getClass().getResource(path);
                if (imgURL != null) {
                    pieceImages.put(key, new ImageIcon(imgURL).getImage());
                } else {
                    System.out.println("Resim bulunamadi kralim: " + path);
                }
            }
        }
    }

    public Image getImage(String name) {
        // Eğer resim önceden yüklenmişse hafızadan (Map) getiriyoruz
        if (pieceImages.containsKey(name)) {
            return pieceImages.get(name);
        }

        // Eğer yüklenmemişse yoldan deniyoruz
        String path = "/Resimler/Classic/" + name + ".png";
        java.net.URL imgURL = getClass().getResource(path);

        if (imgURL != null) {
            return new ImageIcon(imgURL).getImage();
        } else {
            System.out.println("HATA: Resim bulunamadı! Aranan yol: " + path);
            return null;
        }
    }
}