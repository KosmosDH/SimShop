package model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import static test.TestAssert.*;

public final class ModelEntitiesTest {

    public static void runAll() {
        testTariffEnum();
        testDateFormats();
        testSaleFormAndSimSale();
        testSimShopModelFacade();
        System.out.println("[OK] ModelEntitiesTest");
    }

    public static void testTariffEnum() {
        assertEquals(4, Tariff.values().length);
        assertEquals(300, Tariff.START.price());
        assertEquals(500, Tariff.OPTIMUM.price());
        assertEquals(900, Tariff.UNLIMITED.price());
        assertEquals(1500, Tariff.PREMIUM.price());

        assertEquals("Старт", Tariff.START.toString());
        assertEquals("Оптимум", Tariff.OPTIMUM.toString());
        assertEquals("Безлим", Tariff.UNLIMITED.toString());
        assertEquals("Премиум", Tariff.PREMIUM.toString());

        assertEquals(Tariff.START, Tariff.fromLabel("Старт"));
        assertEquals(Tariff.OPTIMUM, Tariff.fromLabel("Оптимум"));
        assertEquals(Tariff.UNLIMITED, Tariff.fromLabel("Безлим"));
        assertEquals(Tariff.PREMIUM, Tariff.fromLabel("Премиум"));
        assertNull(Tariff.fromLabel("Неизвестный"));
        assertNull(Tariff.fromLabel(null));
    }

    public static void testDateFormats() {
        LocalDate parsed = LocalDate.parse("03.12.2026", DateFormats.DATE);
        assertEquals(LocalDate.of(2026, 12, 3), parsed);
        assertEquals("03.12.2026", parsed.format(DateFormats.DATE));

        assertThrows(DateTimeParseException.class, () -> LocalDate.parse("29.02.2026", DateFormats.DATE));
        assertThrows(DateTimeParseException.class, () -> LocalDate.parse("31.04.2026", DateFormats.DATE));
    }

    public static void testSaleFormAndSimSale() {
        SaleForm form = new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026");
        assertEquals("Егор Орлов", form.fullName());
        assertEquals("4517", form.passportSeries());
        assertEquals("012345", form.passportNumber());
        assertEquals("450-010", form.departmentCode());
        assertEquals("+79812223344", form.phone());
        assertEquals("03.12.2026", form.dateText());

        SimSale sale = new SimSale(LocalDate.of(2026, 12, 3), "Егор Орлов", "4517", "012345", "450-010", "+79812223344", "Оптимум", 500);
        assertEquals(500, sale.price());
        assertEquals("Оптимум", sale.tariff());
    }

    public static void testSimShopModelFacade() {
        SimShopModel model = new SimShopModel();
        assertEquals(12, model.size());
        assertEquals(List.of("Старт", "Оптимум", "Безлим", "Премиум"), SimShopModel.TARIFFS);

        List<SimSale> all = model.filtered("Все", "");
        assertEquals(12, all.size());
        assertEquals(1, model.id(all.getFirst()));
        assertEquals(12, model.id(all.getLast()));

        assertNull(model.tryAdd("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026", "Оптимум"));
        assertEquals(13, model.size());

        String err = model.tryAdd(new SaleForm("Иван Иностранцев", "4518", "112233", "450-011", "+447911123456", "03.12.2026"), Tariff.PREMIUM);
        assertNull(err);
        assertEquals(14, model.size());
    }

    public static void main(String[] args) {
        runAll();
    }
}
