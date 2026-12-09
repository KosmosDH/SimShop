import model.SimShopModel;
import view.Shop;

import javax.swing.*;

void main() {
    SwingUtilities.invokeLater(
            () -> Shop.openWindow(
                    new SimShopModel()
            )
    );
}
