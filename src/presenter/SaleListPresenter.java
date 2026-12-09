package presenter;

import model.*;
import view.SaleListView;

import java.util.List;
import java.util.function.Predicate;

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
        List<SaleEntry> shown = all.stream().filter(selectedByUser()).toList();
        SaleStatistics statistics = model.statistics(
                shown.stream().map(SaleEntry::sale).toList(), view.getPeriod(), view.getRevenueTariff());
        view.showEntries(shown);
        view.showStatistics(statistics, all.size());
    }

    private Predicate<SaleEntry> selectedByUser() {
        Predicate<SimSale> condition = view.getTariffFilter().condition()
                .and(SaleFilters.fullNameContains(view.getFullNameQuery()));
        return entry -> condition.test(entry.sale());
    }
}
