package model;

import org.junit.jupiter.api.Test;
import repository.SaleRepository;
import service.SaleStatisticsService;
import validation.Validators;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;
import static org.junit.jupiter.api.Assertions.*;

class BackendRegressionTest {
    @Test
    void phoneFormatsReferToOneStoredNumber() {
        var model = new SimShopModel();
        String[] forms = {"+7 (981) 222-33-44", "8 981 222 33 44",
                "9812223344", "7(981)222-33-44", "0079812223344"};
        var form = new SaleForm("Егор Орлов", "4517", "012345", "450-010", forms[0], "03.12.2026");
        SaleEntry entry = model.register(form, Tariff.OPTIMUM);
        assertEquals("+79812223344", entry.sale().phone());
        assertEquals(13, entry.number());
        for (String phone : forms) {
            assertEquals("+79812223344", Validators.normalizePhone(phone));
            String error = model.tryAdd("Егор Орлов", "4517", "012345", "450-010",
                    phone, "03.12.2026", "Оптимум");
            assertNotNull(error);
            assertTrue(error.contains("Телефон"));
        }
        assertEquals(13, model.size());
    }

    @Test
    void internationalFormatsAndMalformedInput() {
        assertEquals("+442079460123", Validators.normalizePhone("+44 20 7946 0123"));
        assertEquals("+442079460123", Validators.normalizePhone("00442079460123"));
        assertEquals("+12025550123", Validators.normalizePhone("+1 (202) 555-0123"));
        for (String phone : List.of("+12", "+7 ((981))2223344", "+7 (9812223344",
                "+7 981--2223344", "+7 9812223344-", "+7 9812223344\n",
                "+44 (0)20 7946 0123", "+1234567890123456", "+7 abc 9812223344")) {
            assertNull(Validators.normalizePhone(phone), phone);
        }
        assertFalse(Validators.isValidPhone("1 ".repeat(10000) + "1"));
    }

    @Test
    void largeRevenueIsExactAndLegacyIntMethodsFailExplicitly() {
        var service = new SaleStatisticsService(SimShopModel.TODAY);
        SimSale sale = new SimShopModel().filtered("Премиум", "").getFirst();
        var sales = Collections.nCopies(1_500_000, sale);
        assertEquals(2_250_000_000L, service.totalRevenue(sales));
        assertEquals(2_250_000_000L, service.totalRevenueByTariff(sales, "Премиум"));
        assertThrows(ArithmeticException.class, () -> service.revenue(sales));
        assertThrows(ArithmeticException.class, () -> service.revenueByTariff(sales, "Премиум"));
        assertEquals("1500.00", service.average(sales));
    }

    @Test
    void concurrentDuplicateRegistrationHasOneWinner() {
        var model = new SimShopModel(new SaleRepository(), SimShopModel.TODAY);
        long successes = IntStream.range(0, 40).parallel().filter(i ->
                model.tryAdd("Егор Орлов", "4517", "012345", "450-010",
                        i % 2 == 0 ? "89812223344" : "+7 (981) 222-33-44",
                        "03.12.2026", "Оптимум") == null).count();
        assertEquals(1, successes);
        assertEquals(1, model.size());
        assertEquals(1, model.entries().getFirst().number());
    }

    @Test
    void emptyModelAndIndependentSnapshots() {
        var model = new SimShopModel(new SaleRepository(), SimShopModel.TODAY);
        var snapshot = model.entries();
        var result = model.statistics(List.of(), Period.DAY, Tariff.START);
        assertEquals(0, result.revenue());
        assertTrue(result.averagePrice().isEmpty());
        assertTrue(result.topTariffs().isEmpty());
        model.register(new SaleForm("Егор Орлов", "4517", "012345", "450-010",
                "+79812223344", "03.12.2026"), Tariff.OPTIMUM);
        assertTrue(snapshot.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> model.entries().clear());
        SimSale unknown = new SimSale(SimShopModel.TODAY, "Егор Орлов", "4517",
                "012345", "450-010", "+79999999999", "Старт", 300);
        assertThrows(IllegalArgumentException.class, () -> model.id(unknown));
    }
}
