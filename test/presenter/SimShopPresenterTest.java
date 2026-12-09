package presenter;

import model.SimSale;
import model.SimShopModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import view.SimShopView;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Модульные тесты презентера (SimShopPresenter)")
class SimShopPresenterTest {

    private SimShopModel model;
    private FakeShopView view;
    private SimShopPresenter presenter;

    @BeforeEach
    void setUp() {
        model = new SimShopModel();
        view = new FakeShopView();
        presenter = new SimShopPresenter(model, view);
    }

    @Test
    @DisplayName("Обновление представления (refresh) передаёт отфильтрованные данные и расчёты")
    void refreshTest() {
        view.filterTariff = "Безлим";
        view.filterName = "анна";
        view.statPeriod = "День";
        view.statTariff = "Безлим";

        presenter.refresh();

        assertEquals(1, view.shownRows.size());
        assertEquals(1, view.shownCount);
        assertEquals(12, view.totalCount);
        assertEquals(900, view.shownRevenue);
        assertEquals("900.00", view.shownAverage);
        assertEquals(1, view.periodCount);
        assertEquals(900, view.tariffRevenue);
        assertEquals(List.of("Безлим — 1"), view.top3Lines);
        assertEquals(1, view.uniqueCount);
    }

    @Test
    @DisplayName("Успешное добавление через onAdd очищает ошибку, обновляет таблицу и уведомляет view")
    void onAddSuccessTest() {
        view.formValues = new String[]{"Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026"};
        view.formTariff = "Оптимум";
        view.errorMessage = "Предыдущая ошибка";

        presenter.onAdd();

        assertNull(view.errorMessage);
        assertTrue(view.errorCleared);
        assertEquals(13, view.addedId);
        assertEquals(13, model.size());
        assertEquals(13, view.totalCount);
    }

    @Test
    @DisplayName("Ошибка валидации при onAdd показывает сообщение об ошибке и не добавляет запись")
    void onAddValidationErrorTest() {
        view.formValues = new String[]{"Анна1", "4517", "012345", "450-010", "+79812223344", "03.12.2026"};
        view.formTariff = "Оптимум";

        presenter.onAdd();

        assertNotNull(view.errorMessage);
        assertTrue(view.errorMessage.contains("ФИО"));
        assertEquals(-1, view.addedId);
        assertEquals(12, model.size());
    }

    @Test
    @DisplayName("Обработчики смены фильтра, периода и тарифа статистики пересчитывают представление")
    void changeListenersRefreshViewTest() {
        view.filterTariff = "Старт";
        presenter.onFilterChanged();
        assertEquals(3, view.shownCount);

        view.statPeriod = "Год";
        presenter.onPeriodChanged();
        assertEquals(2, view.periodCount);

        view.statTariff = "Старт";
        presenter.onStatTariffChanged();
        assertEquals(900, view.tariffRevenue);
    }

    private static class FakeShopView implements SimShopView {
        String[] formValues = {"", "", "", "", "", ""};
        String formTariff = "Оптимум";
        String filterTariff = "Все";
        String filterName = "";
        String statPeriod = "День";
        String statTariff = "Безлим";

        List<SimSale> shownRows = new ArrayList<>();
        int shownCount;
        int totalCount;
        int shownRevenue;
        String shownAverage;
        int periodCount;
        int tariffRevenue;
        List<String> top3Lines = List.of();
        int uniqueCount;
        String errorMessage;
        boolean errorCleared;
        int addedId = -1;

        @Override public String[] formValues() { return formValues; }
        @Override public String formTariff() { return formTariff; }
        @Override public String filterTariff() { return filterTariff; }
        @Override public String filterName() { return filterName; }
        @Override public String statPeriod() { return statPeriod; }
        @Override public String statTariff() { return statTariff; }

        @Override public void showTable(List<SimSale> list) { this.shownRows = list; }
        @Override public void showStatus(int shown, int total, int revenue, String average) {
            this.shownCount = shown;
            this.totalCount = total;
            this.shownRevenue = revenue;
            this.shownAverage = average;
        }
        @Override public void showPeriodCount(int n) { this.periodCount = n; }
        @Override public void showTariffRevenue(int sum) { this.tariffRevenue = sum; }
        @Override public void showTop3(List<String> lines) { this.top3Lines = lines; }
        @Override public void showUnique(int n) { this.uniqueCount = n; }
        @Override public void showError(String message) { this.errorMessage = message; }
        @Override public void clearError() { this.errorMessage = null; this.errorCleared = true; }
        @Override public void added(int id) { this.addedId = id; }
    }
}
