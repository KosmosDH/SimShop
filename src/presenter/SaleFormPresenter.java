package presenter;

import model.SaleEntry;
import model.SimShopModel;
import view.SaleFormView;

public class SaleFormPresenter {

    private final SaleFormView view;
    private final SimShopModel model;
    private final Runnable onSaleRegistered;

    /** @param onSaleRegistered вызывается после успешного оформления, до показа сообщения об успехе */
    public SaleFormPresenter(SaleFormView view, SimShopModel model, Runnable onSaleRegistered) {
        this.view = view;
        this.model = model;
        this.onSaleRegistered = onSaleRegistered;
    }

    public void addClicked() {
        SaleEntry entry;
        try {
            entry = model.register(view.getSaleForm(), view.getTariff());
        } catch (IllegalArgumentException ex) {
            view.showError(ex.getMessage());
            return;
        }
        view.clearError();
        onSaleRegistered.run(); // журнал должен обновиться раньше, чем view прокрутит его к новой записи
        view.showAdded(entry);
    }
}
