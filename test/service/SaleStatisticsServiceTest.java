package service;

import data.InitialSales;
import model.*;
import model.SaleStatistics.TariffCount;
import org.junit.jupiter.api.Test;
import repository.SaleRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SaleStatisticsServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 3);
    private final SaleStatisticsService stats = new SaleStatisticsService(TODAY);

    private static SimSale sale(String date, String name, String passportNumber, Tariff tariff) {
        return new SimSale(LocalDate.parse(date), name, "4512", passportNumber, "450-001",
                "+79000" + passportNumber, tariff.toString(), tariff.price());
    }

    private static List<SimSale> seed() {
        SaleRepository repo = new repository.InMemorySaleRepository();
        InitialSales.loadInto(new SaleRegistrationService(repo));
        return repo.findAll().stream().map(SaleEntry::sale).toList();
    }

    private static List<SimSale> where(List<SimSale> sales, Tariff tariff, String nameQuery) {
        return sales.stream()
                .filter(s -> tariff == null || tariff.toString().equals(s.tariff()))
                .filter(SaleFilters.fullNameContains(nameQuery))
                .toList();
    }

    private void assertControlRow(List<SimSale> rows, int count, int revenue, Double average,
                                  int day, int week, int month, int year) {
        assertEquals(count, stats.calculate(rows, Period.DAY, Tariff.START).shown());
        assertEquals(revenue, stats.calculate(rows, Period.DAY, Tariff.START).revenue());
        if (average == null) {
            assertTrue(stats.calculate(rows, Period.DAY, Tariff.START).averagePrice().isEmpty());
        } else {
            assertEquals(average, stats.calculate(rows, Period.DAY, Tariff.START).averagePrice().orElseThrow(), 0.001);
        }
        assertEquals(day, stats.calculate(rows, Period.DAY, Tariff.START).periodCount());
        assertEquals(week, stats.calculate(rows, Period.WEEK, Tariff.START).periodCount());
        assertEquals(month, stats.calculate(rows, Period.MONTH, Tariff.START).periodCount());
        assertEquals(year, stats.calculate(rows, Period.YEAR, Tariff.START).periodCount());
    }

    @Test
    void controlTableForSeedData() {
        List<SimSale> all = seed();
        assertControlRow(all, 12, 9000, 750.0, 4, 8, 6, 11);
        assertControlRow(where(all, Tariff.UNLIMITED, ""), 4, 3600, 900.0, 2, 3, 2, 4);
        assertControlRow(where(all, null, "анна"), 2, 2400, 1200.0, 1, 1, 1, 2);
        assertControlRow(where(all, Tariff.START, ""), 3, 900, 300.0, 1, 2, 1, 2);
        assertControlRow(where(all, Tariff.UNLIMITED, "АННА"), 1, 900, 900.0, 1, 1, 1, 1);
        assertControlRow(where(all, null, "яяяя"), 0, 0, null, 0, 0, 0, 0);
    }

    @Test
    void revenueByTariffForSeedData() {
        List<SimSale> all = seed();
        assertEquals(900, stats.calculate(all, Period.DAY, Tariff.START).tariffRevenue());
        assertEquals(1500, stats.calculate(all, Period.DAY, Tariff.OPTIMUM).tariffRevenue());
        assertEquals(3600, stats.calculate(all, Period.DAY, Tariff.UNLIMITED).tariffRevenue());
        assertEquals(3000, stats.calculate(all, Period.DAY, Tariff.PREMIUM).tariffRevenue());
    }

    @Test
    void topTariffsAreSortedByCountThenByName() {
        List<TariffCount> top = stats.calculate(seed(), Period.DAY, Tariff.START).topTariffs();
        assertEquals(List.of(
                new TariffCount(Tariff.UNLIMITED, 4),
                new TariffCount(Tariff.OPTIMUM, 3),
                new TariffCount(Tariff.START, 3)), top);
    }

    @Test
    void topTariffsBreakTiesAlphabetically() {
        List<TariffCount> top = stats.calculate(where(seed(), null, "анна"), Period.DAY, Tariff.START).topTariffs();
        assertEquals(List.of(new TariffCount(Tariff.UNLIMITED, 1), new TariffCount(Tariff.PREMIUM, 1)), top);
    }

    @Test
    void topTariffsAreLimitedToThree() {
        List<SimSale> sales = List.of(
                sale("2026-12-03", "Аа Аа", "111111", Tariff.START),
                sale("2026-12-03", "Бб Бб", "222222", Tariff.OPTIMUM),
                sale("2026-12-03", "Вв Вв", "333333", Tariff.UNLIMITED),
                sale("2026-12-03", "Гг Гг", "444444", Tariff.PREMIUM));
        assertEquals(3, stats.calculate(sales, Period.DAY, Tariff.START).topTariffs().size());
    }

    @Test
    void uniqueClientsAreCountedByPassport() {
        assertEquals(9, stats.calculate(seed(), Period.DAY, Tariff.START).uniqueClients());
        assertEquals(1, stats.calculate(where(seed(), null, "анна"), Period.DAY, Tariff.START).uniqueClients());
    }

    @Test
    void sameNameWithDifferentPassportsAreDifferentClients() {
        List<SimSale> sales = List.of(
                sale("2026-12-03", "Иван Петров", "111111", Tariff.START),
                sale("2026-12-03", "Иван Петров", "222222", Tariff.START));
        assertEquals(2, stats.calculate(sales, Period.DAY, Tariff.START).uniqueClients());
    }

    @Test
    void emptyInputGivesZeroesAndNoAverage() {
        SaleStatistics result = stats.calculate(List.of(), Period.YEAR, Tariff.PREMIUM);
        assertEquals(0, result.shown());
        assertEquals(0, result.revenue());
        assertTrue(result.averagePrice().isEmpty());
        assertEquals(0, result.periodCount());
        assertEquals(0, result.tariffRevenue());
        assertTrue(result.topTariffs().isEmpty());
        assertEquals(0, result.uniqueClients());
    }

    @Test
    void periodCountIgnoresFutureSales() {
        List<SimSale> sales = List.of(sale("2026-12-04", "Иван Петров", "111111", Tariff.START));
        assertEquals(0, stats.calculate(sales, Period.DAY, Tariff.START).periodCount());
        assertEquals(0, stats.calculate(sales, Period.WEEK, Tariff.START).periodCount());
        assertEquals(1, stats.calculate(sales, Period.MONTH, Tariff.START).periodCount(), "месяц — календарный");
    }
}
