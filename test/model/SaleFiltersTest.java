package model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class SaleFiltersTest {

    private static SimSale sale(String name, Tariff tariff) {
        return new SimSale(LocalDate.of(2026, 12, 3), name, "4512", "123456", "450-001",
                "+79121234567", tariff.toString(), tariff.price());
    }

    @Test
    void byTariffHasAllPlusOneFilterPerTariff() {
        List<SaleFilter> filters = SaleFilters.byTariff();
        assertEquals(5, filters.size());
        assertEquals("Все", filters.get(0).toString());
        assertEquals("Старт", filters.get(1).toString());
        assertEquals("Оптимум", filters.get(2).toString());
        assertEquals("Безлим", filters.get(3).toString());
        assertEquals("Премиум", filters.get(4).toString());
    }

    @Test
    void allFilterAcceptsEverything() {
        SaleFilter all = SaleFilters.byTariff().get(0);
        for (Tariff tariff : Tariff.values()) {
            assertTrue(all.condition().test(sale("Анна Смирнова", tariff)));
        }
    }

    @Test
    void tariffFilterAcceptsOnlyItsTariff() {
        SaleFilter unlimited = SaleFilters.byTariff().get(3);
        assertTrue(unlimited.condition().test(sale("Анна Смирнова", Tariff.UNLIMITED)));
        assertFalse(unlimited.condition().test(sale("Анна Смирнова", Tariff.START)));
        assertFalse(unlimited.condition().test(sale("Анна Смирнова", Tariff.PREMIUM)));
    }

    @Test
    void listIsImmutable() {
        assertThrows(UnsupportedOperationException.class, () -> SaleFilters.byTariff().clear());
    }

    @Test
    void fullNameContainsIgnoresCase() {
        SimSale anna = sale("Анна Смирнова", Tariff.START);
        assertTrue(SaleFilters.fullNameContains("анна").test(anna));
        assertTrue(SaleFilters.fullNameContains("АННА").test(anna));
        assertTrue(SaleFilters.fullNameContains("смир").test(anna));
        assertTrue(SaleFilters.fullNameContains("а с").test(anna), "совпадение через пробел");
        assertFalse(SaleFilters.fullNameContains("яяяя").test(anna));
    }

    @Test
    void emptyOrNullQueryMatchesEveryone() {
        SimSale anna = sale("Анна Смирнова", Tariff.START);
        assertTrue(SaleFilters.fullNameContains("").test(anna));
        assertTrue(SaleFilters.fullNameContains(null).test(anna));
    }

    @Test
    void filtersCanBeCombined() {
        Predicate<SimSale> condition = SaleFilters.byTariff().get(3).condition()
                .and(SaleFilters.fullNameContains("анна"));
        assertTrue(condition.test(sale("Анна Смирнова", Tariff.UNLIMITED)));
        assertFalse(condition.test(sale("Анна Смирнова", Tariff.START)));
        assertFalse(condition.test(sale("Иван Петров", Tariff.UNLIMITED)));
    }
}
