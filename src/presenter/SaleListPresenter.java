package presenter;

import java.util.List;

import model.SaleEntry;

import model.SaleStatistics;
import model.SimSale;
import model.SimShopModel;
import view.SaleListView;

public class SaleListPresenter {
    private final SaleListView view;
    private final SimShopModel model;

    public SaleListPresenter(SaleListView view, SimShopModel model) {
        this.view = view;
        this.model = model;
    }

    public void start() {
        refresh();
    }

    public void refresh() {
        List<SaleEntry> all = model.entries();
        List<SaleEntry> shown = model.filteredEntries(view.getTariffFilter(), view.getFullNameQuery());
        SaleStatistics statistics = model.statistics(
                shown.stream().map(SaleEntry::sale).toList(), view.getPeriod(), view.getRevenueTariff());
        view.showEntries(shown);
        view.showStatistics(statistics, all.size());
    }

}
