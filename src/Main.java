import model.SimShopModel;
import view.Shop;

import javax.swing.*;

void main() {
    SimShopModel model = new SimShopModel();
    SwingUtilities.invokeLater(() -> Shop.openWindow(model));
}
