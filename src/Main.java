import javax.swing.SwingUtilities;
import view.Shop;
import model.SimShopModel;
import application.SimShopApplication;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> Shop.openWindow(SimShopApplication.createShop(new SimShopModel())));
    }
}
