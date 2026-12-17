package model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.List;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;
import static support.TestDates.CONTROL_DATE;

/** Контрольные значения Common и RoleC проверяются через обязательный публичный API. */
class ContractAcceptanceTest {
    private final SimShopModel model = new SimShopModel(CONTROL_DATE);

    @ParameterizedTest
    @CsvSource({
        "Все, '', 12, 9000, 750.00, 4, 8, 6, 11",
        "Безлим, '', 4, 3600, 900.00, 2, 3, 2, 4",
        "Все, анна, 2, 2400, 1200.00, 1, 1, 1, 2",
        "Старт, '', 3, 900, 300.00, 1, 2, 1, 2",
        "Безлим, АННА, 1, 900, 900.00, 1, 1, 1, 1",
        "Все, яяяя, 0, 0, —, 0, 0, 0, 0"
    })
    void controlTable(String tariff, String query, int count, int revenue, String average,
                      int day, int week, int month, int year) {
        List<SimSale> sales = model.filtered(tariff, query);
        assertEquals(count, sales.size());
        assertEquals(revenue, model.revenue(sales));
        assertEquals(average, model.average(sales));
        assertEquals(day, model.countPeriod(sales, "День"));
        assertEquals(week, model.countPeriod(sales, "Неделя"));
        assertEquals(month, model.countPeriod(sales, "Месяц"));
        assertEquals(year, model.countPeriod(sales, "Год"));
    }

    @Test void allTariffRevenueAndRanking() {
        var all = model.filtered("Все", "");
        assertEquals(900, model.revenueByTariff(all, "Старт"));
        assertEquals(1500, model.revenueByTariff(all, "Оптимум"));
        assertEquals(3600, model.revenueByTariff(all, "Безлим"));
        assertEquals(3000, model.revenueByTariff(all, "Премиум"));
        assertEquals(List.of("Безлим — 4", "Оптимум — 3", "Старт — 3"), model.top3(all));
        assertEquals(9, model.uniqueClients(all));
        var anna = model.filtered("Все", "анна");
        assertEquals(List.of("Безлим — 1", "Премиум — 1"), model.top3(anna));
        assertEquals(1, model.uniqueClients(anna));
        assertEquals(0, model.revenueByTariff(anna, "Старт"));
        assertEquals(900, model.revenueByTariff(anna, "Безлим"));
        assertEquals(1500, model.revenueByTariff(anna, "Премиум"));
    }

    @Test void successfulAddAndDuplicate() {
        assertNull(add("+79812223344", "Оптимум"));
        var all = model.filtered("Все", "");
        assertEquals(13, all.size());
        assertEquals(9500, model.revenue(all));
        assertEquals("730.77", model.average(all));
        assertEquals(5, model.countPeriod(all, "День"));
        assertEquals(9, model.countPeriod(all, "Неделя"));
        assertEquals(7, model.countPeriod(all, "Месяц"));
        assertEquals(12, model.countPeriod(all, "Год"));
        assertTrue(add("+79121234567", "Оптимум").contains("Телефон"));
        assertEquals(all, model.filtered("Все", ""));
    }

    @Test void invalidTariffDoesNotMutateJournal() {
        for (String tariff : new String[]{null, "", "Все", "Несуществующий"}) {
            assertTrue(add("+79812223344", tariff).contains("Тариф"));
            assertEquals(12, model.entries().size());
        }
    }

    @Test void countryCodeIsPartOfPhoneIdentity() {
        assertNull(add("+7 202 555 0123", "Старт"));
        assertNull(add("+1 (202) 555-0123", "Премиум"));
        var before = model.filtered("Все", "Орлов");
        assertEquals(List.of("+72025550123", "+12025550123"), before.stream().map(SimSale::phone).toList());
        assertEquals("Телефон уже оформлен", add("001 202 555 0123", "Оптимум"));
        assertEquals("Телефон уже оформлен", add("8 (202) 555-01-23", "Оптимум"));
        assertEquals(before, model.filtered("Все", "Орлов"));
    }

    @Test void nullAndEmptyFieldsAreRejectedWithoutMutation() {
        String[] good = {"Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026"};
        String[] names = {"ФИО", "Серия паспорта", "Номер паспорта", "Код подразделения", "Телефон", "Дата"};
        for (int i = 0; i < good.length; i++) {
            for (String bad : new String[]{null, ""}) {
                String[] values = good.clone(); values[i] = bad;
                String error = model.tryAdd(values[0], values[1], values[2], values[3], values[4], values[5], "Старт");
                assertNotNull(error);
                assertTrue(error.contains(names[i]), error);
                assertEquals(12, model.entries().size());
            }
        }
    }

    @Test void averagesDoNotDependOnSystemLocale() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.GERMANY);
            assertEquals("750.00", model.average(model.filtered("Все", "")));
            assertEquals("—", model.average(List.of()));
        } finally { Locale.setDefault(previous); }
    }

    @Test void selectionIsAnImmutableSnapshotAndTariffIsString() {
        var before = model.filtered("Все", null);
        assertEquals("Безлим", before.getFirst().tariff());
        assertThrows(UnsupportedOperationException.class, before::clear);
        assertNull(add("+79812223344", "Оптимум"));
        assertEquals(12, before.size());
    }

    private String add(String phone, String tariff) {
        return model.tryAdd("Егор Орлов", "4517", "012345", "450-010", phone, "03.12.2026", tariff);
    }
}
