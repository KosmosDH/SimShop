package presenter;

import model.*;
import org.junit.jupiter.api.Test;
import view.SaleListView;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SaleListPresenterTest {

    private final SimShopModel model = new SimShopModel();
    private final FakeListView view = new FakeListView();
    private final SaleListPresenter presenter = new SaleListPresenter(view, model);

    @Test
    void startShowsEverythingWithStatistics() {
        presenter.start();

        assertEquals(12, view.entries.size());
        assertEquals(12, view.total);
        assertEquals(12, view.statistics.shown());
        assertEquals(9000, view.statistics.revenue());
        assertEquals(4, view.statistics.periodCount());
        assertEquals(3600, view.statistics.tariffRevenue());
        assertEquals(9, view.statistics.uniqueClients());
    }

    @Test
    void tariffFilterNarrowsTheList() {
        view.tariffFilter = SaleFilters.byTariff().get(1);   // Старт

        presenter.refresh();

        assertEquals(3, view.entries.size());
        assertTrue(view.entries.stream().allMatch(e -> e.sale().tariff() == Tariff.START));
        assertEquals(12, view.total, "общее число записей не зависит от фильтра");
        assertEquals(3, view.statistics.shown());
        assertEquals(900, view.statistics.revenue());
    }

    @Test
    void nameQueryNarrowsTheListAndKeepsOriginalNumbers() {
        view.query = "анна";

        presenter.refresh();

        assertEquals(List.of(1, 9), view.entries.stream().map(SaleEntry::number).toList());
        assertEquals(2, view.statistics.shown());
        assertEquals(1, view.statistics.uniqueClients());
    }

    @Test
    void filtersAreCombined() {
        view.tariffFilter = SaleFilters.byTariff().get(3);   // Безлим
        view.query = "АННА";

        presenter.refresh();

        assertEquals(List.of(1), view.entries.stream().map(SaleEntry::number).toList());
        assertEquals(900, view.statistics.revenue());
    }

    @Test
    void nullQueryIsTreatedAsEmpty() {
        view.query = null;
        presenter.refresh();
        assertEquals(12, view.entries.size());
    }

    @Test
    void nothingFoundGivesEmptyStatistics() {
        view.query = "яяяя";

        presenter.refresh();

        assertTrue(view.entries.isEmpty());
        assertEquals(12, view.total);
        assertEquals(0, view.statistics.shown());
        assertTrue(view.statistics.averagePrice().isEmpty());
        assertTrue(view.statistics.topTariffs().isEmpty());
    }

    @Test
    void periodAndRevenueTariffAreTakenFromView() {
        view.period = Period.YEAR;
        view.revenueTariff = Tariff.PREMIUM;

        presenter.refresh();

        assertEquals(11, view.statistics.periodCount());
        assertEquals(3000, view.statistics.tariffRevenue());
    }

    @Test
    void refreshPicksUpNewlyRegisteredSales() {
        presenter.start();
        model.register(new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026"),
                Tariff.OPTIMUM);

        presenter.refresh();

        assertEquals(13, view.entries.size());
        assertEquals(13, view.total);
        assertEquals(9500, view.statistics.revenue());
    }

    private static final class FakeListView implements SaleListView {
        SaleFilter tariffFilter = SaleFilters.byTariff().get(0);
        String query = "";
        Period period = Period.DAY;
        Tariff revenueTariff = Tariff.UNLIMITED;

        List<SaleEntry> entries = List.of();
        SaleStatistics statistics;
        int total;

        @Override public SaleFilter getTariffFilter() { return tariffFilter; }
        @Override public String getFullNameQuery() { return query; }
        @Override public Period getPeriod() { return period; }
        @Override public Tariff getRevenueTariff() { return revenueTariff; }
        @Override public void showEntries(List<SaleEntry> list) { entries = list; }
        @Override public void showStatistics(SaleStatistics stats, int totalSales) {
            statistics = stats;
            total = totalSales;
        }
    }
}
