

import GUI.MainFrame;
import GUI.ImageLoader;
import Logic.Game;

public class Main {
    public static void main(String[] args) {
        Game game = new Game();
        ImageLoader loader = new ImageLoader(); // Kendi loader sınıfın

        MainFrame frame = new MainFrame(game, loader);
        frame.setVisible(true);
    }
}