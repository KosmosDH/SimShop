package presenter;
import view.SimShopView;
import model.SimShopModel;

public record SimShopPresenter(SimShopModel model, SimShopView view) implements SimShopListener {
    public void onAdd() {
        String[] f = view.formValues();
        String error = model.tryAdd(f[0],f[1],f[2],f[3],f[4],f[5],view.formTariff());
        if (error != null) {
            view.showError(error);
            return;
        }
        view.clearError();
        refresh();
        view.added(model.size());
    }

    public void onFilterChanged() { refresh(); }
    public void onPeriodChanged() { refresh(); }
    public void onStatTariffChanged() { refresh(); }

    public void refresh() {
        var rows = model.filtered(view.filterTariff(),view.filterName());
        view.showTable(rows);
        view.showStatus(rows.size(),model.size(),model.revenue(rows),model.average(rows));
        view.showPeriodCount(model.countPeriod(rows,view.statPeriod()));
        view.showTariffRevenue(model.revenueByTariff(rows,view.statTariff()));
        view.showTop3(model.top3(rows));
        view.showUnique(model.uniqueClients(rows));
    }
}

// TODO скорее всего сделать не Record
