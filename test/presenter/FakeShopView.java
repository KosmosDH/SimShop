package presenter;

import model.*;
import view.SimShopView;
import java.util.ArrayList;
import java.util.List;

final class FakeShopView implements SimShopView {
    final List<String> events = new ArrayList<>();
    SaleForm form;
    Tariff tariff;
    String error;
    SaleEntry added;
    Runnable afterTableUpdate = () -> {};
    SaleFilter tariffFilter = SaleFilters.byTariff().getFirst();
    String query = "";
    Period period = Period.DAY;
    Tariff revenueTariff = Tariff.UNLIMITED;
    List<SaleEntry> entries = List.of();
    List<String> top = List.of();
    String average;
    int shown, total, revenue, periodCount, tariffRevenue, unique;

    @Override public String[] formValues() {
        return new String[]{form.fullName(), form.passportSeries(), form.passportNumber(),
                form.departmentCode(), form.phone(), form.dateText()};
    }
    @Override public String formTariff() { return tariff == null ? null : tariff.toString(); }
    @Override public String filterTariff() { return tariffFilter.toString(); }
    @Override public String filterName() { return query; }
    @Override public String statPeriod() { return period.toString(); }
    @Override public String statTariff() { return revenueTariff.toString(); }
    @Override public void showTable(List<SaleEntry> list) {
        entries = list;
        events.add("refresh");
        afterTableUpdate.run();
    }
    @Override public void showStatus(int shown, int total, int revenue, String average) {
        this.shown = shown; this.total = total; this.revenue = revenue; this.average = average;
    }
    @Override public void showPeriodCount(int n) { periodCount = n; }
    @Override public void showTariffRevenue(int sum) { tariffRevenue = sum; }
    @Override public void showTop3(List<String> lines) { top = lines; }
    @Override public void showUnique(int n) { unique = n; }
    @Override public void showError(String message) { error = message; events.add("error"); }
    @Override public void clearError() { error = null; events.add("clearError"); }
    @Override public void showAdded(SaleEntry entry) { added = entry; events.add("added"); }
}
