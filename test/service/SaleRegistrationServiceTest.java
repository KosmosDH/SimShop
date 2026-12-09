package service;

import data.InitialSales;
import model.SaleEntry;
import model.SaleForm;
import model.Tariff;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import repository.SaleRepository;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SaleRegistrationServiceTest {

    private final SaleRepository repo = new SaleRepository();
    private final SaleRegistrationService service = new SaleRegistrationService(repo);

    private static SaleForm form(String name, String series, String number, String code, String phone, String date) {
        return new SaleForm(name, series, number, code, phone, date);
    }

    private static SaleForm validForm() {
        return form("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026");
    }

    private String errorOf(SaleForm form, Tariff tariff) {
        return assertThrows(IllegalArgumentException.class, () -> service.register(form, tariff)).getMessage();
    }

    @Test
    void registersValidSale() {
        SaleEntry entry = service.register(validForm(), Tariff.OPTIMUM);

        assertEquals(1, entry.number());
        assertEquals(LocalDate.of(2026, 12, 3), entry.sale().date());
        assertEquals("Егор Орлов", entry.sale().fullName());
        assertEquals("4517", entry.sale().passportSeries());
        assertEquals("012345", entry.sale().passportNumber());
        assertEquals("450-010", entry.sale().departmentCode());
        assertEquals("+79812223344", entry.sale().phone());
        assertEquals(Tariff.OPTIMUM, entry.sale().tariff());
        assertEquals(500, entry.sale().price());
        assertEquals(1, repo.findAll().size());
    }

    @Test
    void priceIsTakenFromTariff() {
        int phone = 0;
        for (Tariff tariff : Tariff.values()) {
            SaleEntry entry = service.register(
                    form("Егор Орлов", "4517", "012345", "450-010", "+7981222330" + phone++, "03.12.2026"), tariff);
            assertEquals(tariff.price(), entry.sale().price());
        }
    }

    @Test
    void acceptsInternationalPhone() {
        SaleEntry entry = service.register(
                form("Джон Смит", "4518", "654321", "450-011", "+447911123456", "03.12.2026"), Tariff.UNLIMITED);
        assertEquals("+447911123456", entry.sale().phone());
    }

    @Test
    void nullFormIsReportedAsFullNameError() {
        assertTrue(errorOf(null, Tariff.START).contains("ФИО"));
        assertEquals(0, repo.findAll().size());
    }

    @Test
    void eachInvalidFieldProducesMessageNamingThatField() {
        Object[][] cases = {
                {form("Анна1", "4517", "012345", "450-010", "+79812223344", "03.12.2026"), Tariff.OPTIMUM, "ФИО"},
                {form("Егор Орлов", "451", "012345", "450-010", "+79812223344", "03.12.2026"), Tariff.OPTIMUM, "Серия паспорта"},
                {form("Егор Орлов", "4517", "12345", "450-010", "+79812223344", "03.12.2026"), Tariff.OPTIMUM, "Номер паспорта"},
                {form("Егор Орлов", "4517", "012345", "450001", "+79812223344", "03.12.2026"), Tariff.OPTIMUM, "Код подразделения"},
                {form("Егор Орлов", "4517", "012345", "450-010", "+7912123456", "03.12.2026"), Tariff.OPTIMUM, "Телефон"},
                {form("Егор Орлов", "4517", "012345", "450-010", "abc", "03.12.2026"), Tariff.OPTIMUM, "Телефон"},
                {form("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "2026-12-03"), Tariff.OPTIMUM, "Дата"},
                {form("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "32.12.2026"), Tariff.OPTIMUM, "Дата"},
                {validForm(), null, "Тариф"},
        };
        for (Object[] c : cases) {
            String message = errorOf((SaleForm) c[0], (Tariff) c[1]);
            assertTrue(message.contains((String) c[2]),
                    "Ожидалось поле '" + c[2] + "', получено: " + message);
        }
        assertEquals(0, repo.findAll().size(), "ни одна некорректная форма не должна попасть в журнал");
    }

    @Test
    void duplicatePhoneIsRejected() {
        InitialSales.loadInto(service);

        String message = errorOf(
                form("Егор Орлов", "4517", "012345", "450-010", "+79121234567", "03.12.2026"), Tariff.OPTIMUM);

        assertEquals("Телефон уже оформлен", message);
        assertEquals(12, repo.findAll().size());
    }

    @Test
    void failedRegistrationDoesNotConsumeANumber() {
        errorOf(form("Анна1", "4517", "012345", "450-010", "+79812223344", "03.12.2026"), Tariff.START);
        assertEquals(1, service.register(validForm(), Tariff.START).number());
    }

    /**
     * Известная проблема: isValidPhone принимает "8 912 ...", "9121234567" и т.п., но в журнал
     * телефон сохраняется как ввели, без normalizePhone, поэтому один и тот же номер в разной
     * записи проходит проверку на дубликат. Уберите @Disabled, когда это будет исправлено.
     */
    @Disabled("Баг: дубликат телефона не находится, если номер записан в другом формате")
    @Test
    void samePhoneInAnotherFormatIsRejectedAsDuplicate() {
        InitialSales.loadInto(service);   // уже есть +79121234567

        for (String variant : new String[]{"89121234567", "9121234567", "+7 912 123 45 67"}) {
            assertThrows(IllegalArgumentException.class, () -> service.register(
                    form("Егор Орлов", "4517", "012345", "450-010", variant, "03.12.2026"), Tariff.OPTIMUM),
                    "Должно считаться дубликатом: " + variant);
        }
    }
}
