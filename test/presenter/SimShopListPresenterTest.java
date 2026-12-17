package presenter;

import model.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static support.TestDates.CONTROL_DATE;

class SimShopListPresenterTest {

    private final SimShopModel model = new SimShopModel(CONTROL_DATE);
    private final FakeShopView view = new FakeShopView();
    private final SimShopPresenter presenter = new SimShopPresenter(view, model);

    @Test
    void startShowsEverythingWithStatistics() {
        presenter.start();

        assertEquals(12, view.entries.size());
        assertEquals(12, view.total);
        assertEquals(12, view.shown);
        assertEquals(9000, view.revenue);
        assertEquals(4, view.periodCount);
        assertEquals(3600, view.tariffRevenue);
        assertEquals(9, view.unique);
    }

    @Test
    void tariffFilterNarrowsTheList() {
        view.tariffFilter = SaleFilters.byTariff().get(1);   // Старт

        presenter.onFilterChanged();

        assertEquals(3, view.entries.size());
        assertTrue(view.entries.stream().allMatch(e -> Tariff.START.toString().equals(e.sale().tariff())));
        assertEquals(12, view.total, "общее число записей не зависит от фильтра");
        assertEquals(3, view.shown);
        assertEquals(900, view.revenue);
    }

    @Test
    void nameQueryNarrowsTheListAndKeepsOriginalNumbers() {
        view.query = "анна";

        presenter.onFilterChanged();

        assertEquals(List.of(1, 9), view.entries.stream().map(SaleEntry::number).toList());
        assertEquals(2, view.entries.size());
        assertEquals(1, view.unique);
    }

    @Test
    void filtersAreCombined() {
        view.tariffFilter = SaleFilters.byTariff().get(3);   // Безлим
        view.query = "АННА";

        presenter.onFilterChanged();

        assertEquals(List.of(1), view.entries.stream().map(SaleEntry::number).toList());
        assertEquals(900, view.revenue);
    }

    @Test
    void nullQueryIsTreatedAsEmpty() {
        view.query = null;
        presenter.onFilterChanged();
        assertEquals(12, view.entries.size());
    }

    @Test
    void nothingFoundGivesEmptyStatistics() {
        view.query = "яяяя";

        presenter.onFilterChanged();

        assertTrue(view.entries.isEmpty());
        assertEquals(12, view.total);
        assertEquals(0, view.shown);
        assertEquals("—", view.average);
        assertTrue(view.top.isEmpty());
    }

    @Test
    void periodAndRevenueTariffAreTakenFromView() {
        view.period = Period.YEAR;
        view.revenueTariff = Tariff.PREMIUM;

        presenter.onFilterChanged();

        assertEquals(11, view.periodCount);
        assertEquals(3000, view.tariffRevenue);
    }

    @Test
    void refreshPicksUpNewlyRegisteredSales() {
        presenter.start();
        model.register(new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026"),
                Tariff.OPTIMUM);

        presenter.onFilterChanged();

        assertEquals(13, view.entries.size());
        assertEquals(13, view.total);
        assertEquals(9500, view.revenue);
    }

}
