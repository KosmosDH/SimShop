package presenter;

import model.SaleEntry;
import model.SaleForm;
import model.SimShopModel;
import model.Tariff;
import view.SimShopView;

/** Координирует форму, журнал и статистику через контракт задания. */
public final class SimShopPresenter implements SimShopListener {
    private final SimShopView view;
    private final SimShopModel model;

    public SimShopPresenter(SimShopView view, SimShopModel model) {
        this.view = view;
        this.model = model;
    }

    public void start() { refresh(); }

    @Override public void onAdd() {
        String[] fields = view.formValues();
        var form = new SaleForm(fields[0], fields[1], fields[2], fields[3], fields[4], fields[5]);
        SaleEntry added;
        try {
            added = model.register(form, Tariff.fromLabel(view.formTariff()));
        } catch (IllegalArgumentException invalid) {
            view.showError(invalid.getMessage());
            return;
        }
        view.clearError();
        refresh();
        view.showAdded(added);
    }

    @Override public void onFilterChanged() { refresh(); }
    @Override public void onPeriodChanged() { refresh(); }
    @Override public void onStatTariffChanged() { refresh(); }

    private void refresh() {
        var selection = model.select(view.filterTariff(), view.filterName());
        var sales = selection.sales();
        view.showTable(selection.entries());
        view.showStatus(sales.size(), selection.total(), model.revenue(sales), model.average(sales));
        view.showPeriodCount(model.countPeriod(sales, view.statPeriod()));
        view.showTariffRevenue(model.revenueByTariff(sales, view.statTariff()));
        view.showTop3(model.top3(sales));
        view.showUnique(model.uniqueClients(sales));
    }
}
