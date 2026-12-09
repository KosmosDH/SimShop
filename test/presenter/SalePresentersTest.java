package presenter;

import model.*;
import view.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SalePresentersTest {
    private static final class FakeView implements SaleFormView, SaleListView {
        SaleForm form = new SaleForm("Егор Орлов", "4517", "012345", "450-010",
                "8 (981) 222-33-44", "03.12.2026");
        String filter = "Все";
        String query = "";
        String error;
        SaleEntry added;
        List<SaleEntry> rows = List.of();
        SaleStatistics statistics;
        int total;

        public SaleForm getSaleForm() { return form; }
        public Tariff getTariff() { return Tariff.OPTIMUM; }
        public void showError(String message) { error = message; }
        public void clearError() { error = null; }
        public void showAdded(SaleEntry entry) {
            assertTrue(rows.contains(entry), "Журнал должен обновиться до сообщения об успехе");
            added = entry;
        }
        public String getTariffFilter() { return filter; }
        public String getFullNameQuery() { return query; }
        public Period getPeriod() { return Period.DAY; }
        public Tariff getRevenueTariff() { return Tariff.UNLIMITED; }
        public void showEntries(List<SaleEntry> entries) { rows = entries; }
        public void showStatistics(SaleStatistics result, int count) {
            statistics = result;
            total = count;
        }
    }

    @Test
    void filteredStatistics() {
        var view = new FakeView();
        view.filter = "Безлим";
        view.query = "АННА";
        new SaleListPresenter(view, new SimShopModel()).start();
        assertEquals(1, view.rows.size());
        assertEquals(12, view.total);
        assertEquals(900, view.statistics.revenue());
        assertEquals(1, view.statistics.uniqueClients());
        assertEquals(1, view.statistics.periodCount());
    }

    @Test
    void successfulRegistrationRefreshesBeforeNotification() {
        var view = new FakeView();
        var model = new SimShopModel();
        var list = new SaleListPresenter(view, model);
        var form = new SaleFormPresenter(view, model, list::refresh);
        view.error = "Старая ошибка";
        form.addClicked();
        assertNull(view.error);
        assertEquals(13, view.added.number());
        assertEquals("+79812223344", view.added.sale().phone());
        assertEquals(13, view.rows.size());
        assertEquals(9500, view.statistics.revenue());
    }

    @Test
    void invalidFormDoesNotRefreshOrAdd() {
        var view = new FakeView();
        var model = new SimShopModel();
        view.form = new SaleForm("Анна1", "4517", "012345", "450-010",
                "+79812223344", "03.12.2026");
        var form = new SaleFormPresenter(view, model, () -> fail("Unexpected refresh"));
        form.addClicked();
        assertTrue(view.error.contains("ФИО"));
        assertNull(view.added);
        assertEquals(12, model.size());
    }
}
