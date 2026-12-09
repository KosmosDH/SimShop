package view;

import model.SaleEntry;
import model.SaleForm;
import model.Tariff;

/** Форма оформления новой SIM-карты. */
public interface SaleFormView {

    SaleForm getSaleForm();
    Tariff getTariff();

    void showError(String message);
    void clearError();
    void showAdded(SaleEntry entry);
}
