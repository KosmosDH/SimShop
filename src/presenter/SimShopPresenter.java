package presenter;

import java.util.HashSet;
import model.SimShopModel;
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
        String error = model.tryAdd(fields[0], fields[1], fields[2], fields[3], fields[4], fields[5],
                view.formTariff());
        if (error != null) {
            view.showError(error);
            return;
        }
        view.clearError();
        refresh();
        view.showAdded(model.entries().getLast());
    }

    @Override public void onFilterChanged() { refresh(); }
    @Override public void onPeriodChanged() { refresh(); }
    @Override public void onStatTariffChanged() { refresh(); }

    private void refresh() {
        var all = model.entries();
        var sales = model.filtered(view.filterTariff(), view.filterName());
        var selected = new HashSet<>(sales);
        view.showTable(all.stream().filter(entry -> selected.contains(entry.sale())).toList());
        view.showStatus(sales.size(), all.size(), model.revenue(sales), model.average(sales));
        view.showPeriodCount(model.countPeriod(sales, view.statPeriod()));
        view.showTariffRevenue(model.revenueByTariff(sales, view.statTariff()));
        view.showTop3(model.top3(sales));
        view.showUnique(model.uniqueClients(sales));
    }
}
