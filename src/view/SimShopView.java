package view;
import model.SimSale;
import java.util.List;

public interface SimShopView {
    String[] formValues(); // TODO Переделать в Record
    String formTariff();
    String filterTariff();
    String filterName();
    String statPeriod();
    String statTariff(); // TODO Переделать в Enum
    void showTable(List<SimSale> list);
    void showStatus(int shown, int total, int revenue, String average);
    void showPeriodCount(int n);
    void showTariffRevenue(int sum);
    void showTop3(List<String> lines);
    void showUnique(int n);
    void showError(String message);
    void clearError();
    void added(int id);
}
