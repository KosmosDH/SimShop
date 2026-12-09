import javax.swing.SwingUtilities;
import view.Shop;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Shop::openWindow);
    }
}
