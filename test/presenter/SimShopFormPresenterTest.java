package presenter;

import model.SaleForm;
import model.SimShopModel;
import model.Tariff;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimShopFormPresenterTest {

    private final SimShopModel model = new SimShopModel();
    private final FakeShopView view = new FakeShopView();
    private final List<String> events = view.events;
    private final SimShopPresenter presenter = new SimShopPresenter(view, model);

    @Test
    void successfulAddRefreshesListBeforeShowingAdded() {
        view.form = new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026");
        view.tariff = Tariff.OPTIMUM;

        presenter.onAdd();

        assertEquals(List.of("clearError", "refresh", "added"), events);
        assertNotNull(view.added);
        assertEquals(13, view.added.number());
        assertEquals(13, model.entries().size());
        assertNull(view.error);
    }

    @Test
    void confirmationBelongsToSubmittedSaleEvenIfAnotherSaleArrivesDuringRefresh() {
        view.form = new SaleForm("Егор Орлов", "4517", "012345", "450-010", "8 (981) 222-33-44", "03.12.2026");
        view.tariff = Tariff.OPTIMUM;
        view.afterTableUpdate = () -> model.register(new SaleForm("Иван Петров", "4512", "234567",
                "450-002", "+44 20 7946 0958", "03.12.2026"), Tariff.START);

        presenter.onAdd();

        assertEquals(14, model.entries().size());
        assertEquals(13, view.added.number());
        assertEquals("+79812223344", view.added.sale().phone());
        assertEquals(13, view.total);
        assertEquals(9500, view.revenue);
    }

    @Test
    void validationErrorIsShownAndNothingElseHappens() {
        view.form = new SaleForm("Анна1", "4517", "012345", "450-010", "+79812223344", "03.12.2026");
        view.tariff = Tariff.OPTIMUM;

        presenter.onAdd();

        assertEquals(List.of("error"), events);
        assertTrue(view.error.contains("ФИО"));
        assertNull(view.added);
        assertEquals(12, model.entries().size());
    }

    @Test
    void missingTariffIsReported() {
        view.form = new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026");
        view.tariff = null;

        presenter.onAdd();

        assertTrue(view.error.contains("Тариф"));
        assertEquals(12, model.entries().size());
    }

    @Test
    void duplicatePhoneIsReported() {
        view.form = new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79121234567", "03.12.2026");
        view.tariff = Tariff.START;

        presenter.onAdd();

        assertEquals("Телефон уже оформлен", view.error);
        assertEquals(12, model.entries().size());
    }

    @Test
    void secondClickWithSameDataIsRejectedAsDuplicate() {
        view.form = new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026");
        view.tariff = Tariff.START;

        presenter.onAdd();
        presenter.onAdd();

        assertEquals("Телефон уже оформлен", view.error);
        assertEquals(13, model.entries().size());
    }

}
