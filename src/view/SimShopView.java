package view;

import java.util.List;
import model.SaleEntry;

/** Контракт окна: только значения и отображение, без Swing в презентере. */
public interface SimShopView {
    String[] formValues();
    String formTariff(); // тариф формы независим от фильтра и карточки выручки
    String filterTariff();
    String filterName();
    String statPeriod();
    String statTariff();
    void showTable(List<SaleEntry> list);
    void showStatus(int shown, int total, int revenue, String average);
    void showPeriodCount(int n);
    void showTariffRevenue(int sum);
    void showTop3(List<String> lines);
    void showUnique(int n);
    void showError(String message);
    void clearError();
    void showAdded(SaleEntry entry);
}
