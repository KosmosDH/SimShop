package application;

import model.SimShopModel;
import presenter.SaleFormPresenter;
import presenter.SaleListPresenter;
import view.Shop;

/** Creates and connects the application components on the Swing event thread. */
public final class SimShopApplication {
    private SimShopApplication() {}

    public static Shop createShop(SimShopModel model) {
        var shop = new Shop();
        var listPresenter = new SaleListPresenter(shop, model);
        var formPresenter = new SaleFormPresenter(shop, model, listPresenter::refresh);
        shop.connect(formPresenter, listPresenter);
        return shop;
    }
}
