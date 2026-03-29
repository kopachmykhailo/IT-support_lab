import ui.MainWindow;
import config.Config;

public class Main {
    public static void main(String[] args) {
        Config.load();
        new MainWindow().setVisible(true);
    }
}