package presenter;

import model.SaleEntry;
import model.SaleForm;
import model.SimShopModel;
import model.Tariff;
import org.junit.jupiter.api.Test;
import view.SaleFormView;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SaleFormPresenterTest {

    private final SimShopModel model = new SimShopModel();
    private final FakeFormView view = new FakeFormView();
    private final List<String> events = view.events;
    private final SaleFormPresenter presenter = new SaleFormPresenter(view, model, () -> events.add("refresh"));

    @Test
    void successfulAddRefreshesListBeforeShowingAdded() {
        view.form = new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026");
        view.tariff = Tariff.OPTIMUM;

        presenter.addClicked();

        assertEquals(List.of("clearError", "refresh", "added"), events);
        assertNotNull(view.added);
        assertEquals(13, view.added.number());
        assertEquals(13, model.entries().size());
        assertNull(view.error);
    }

    @Test
    void validationErrorIsShownAndNothingElseHappens() {
        view.form = new SaleForm("Анна1", "4517", "012345", "450-010", "+79812223344", "03.12.2026");
        view.tariff = Tariff.OPTIMUM;

        presenter.addClicked();

        assertEquals(List.of("error"), events);
        assertTrue(view.error.contains("ФИО"));
        assertNull(view.added);
        assertEquals(12, model.entries().size());
    }

    @Test
    void missingTariffIsReported() {
        view.form = new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026");
        view.tariff = null;

        presenter.addClicked();

        assertTrue(view.error.contains("Тариф"));
        assertEquals(12, model.entries().size());
    }

    @Test
    void duplicatePhoneIsReported() {
        view.form = new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79121234567", "03.12.2026");
        view.tariff = Tariff.START;

        presenter.addClicked();

        assertEquals("Телефон уже оформлен", view.error);
        assertEquals(12, model.entries().size());
    }

    @Test
    void secondClickWithSameDataIsRejectedAsDuplicate() {
        view.form = new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026");
        view.tariff = Tariff.START;

        presenter.addClicked();
        presenter.addClicked();

        assertEquals("Телефон уже оформлен", view.error);
        assertEquals(13, model.entries().size());
    }

    private static final class FakeFormView implements SaleFormView {
        final List<String> events = new ArrayList<>();
        SaleForm form;
        Tariff tariff;
        String error;
        SaleEntry added;

        @Override public SaleForm getSaleForm() { return form; }
        @Override public Tariff getTariff() { return tariff; }
        @Override public void showError(String message) { error = message; events.add("error"); }
        @Override public void clearError() { error = null; events.add("clearError"); }
        @Override public void showAdded(SaleEntry entry) { added = entry; events.add("added"); }
    }
}
