package model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import repository.InMemorySaleRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static support.TestDates.CONTROL_DATE;

class SimShopModelTest {

    private static SaleForm validForm() {
        return validForm(CONTROL_DATE);
    }

    private static SaleForm validForm(LocalDate date) {
        return new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344",
                date.format(DateFormats.DATE));
    }

    @Test
    void startsWithTwelveSeedEntriesNumberedFromOne() {
        SimShopModel model = new SimShopModel();
        List<SaleEntry> entries = model.entries();
        assertEquals(12, entries.size());
        for (int i = 0; i < entries.size(); i++) {
            assertEquals(i + 1, entries.get(i).number());
        }
    }

    @Test
    void selectionKeepsRowsAndTotalsTogetherWhenJournalChanges() {
        var journal = new InMemorySaleRepository();
        var first = new SimShopModel(journal);
        first.register(validForm(), Tariff.OPTIMUM);
        var other = new SimShopModel(journal);
        var snapshot = other.select("Оптимум", "егор");
        first.register(new SaleForm("Егор Орлов", "4517", "012345", "450-010",
                "+1 (202) 555-0123", "03.12.2026"), Tariff.OPTIMUM);
        assertEquals(1, snapshot.total());
        assertEquals(1, snapshot.sales().size());
        assertEquals(1, snapshot.entries().getFirst().number());
        assertEquals(2, other.select("Все", "").total());
    }

    @Test
    void defaultModelUsesCurrentDateEvenWhenCreatedAroundMidnight() {
        LocalDate before = LocalDate.now();
        LocalDate date = new SimShopModel().referenceDate();
        LocalDate after = LocalDate.now();
        assertTrue(date.equals(before) || date.equals(after));
    }

    @ParameterizedTest
    @MethodSource("support.TestDates#referenceDates")
    void sameJournalCanBeCheckedOnDifferentDates(LocalDate date) {
        var journal = new InMemorySaleRepository();
        var onSaleDate = new SimShopModel(journal, date);
        onSaleDate.register(validForm(date), Tariff.OPTIMUM);
        var sixDaysLater = new SimShopModel(journal, date.plusDays(6));
        var sevenDaysLater = new SimShopModel(journal, date.plusDays(7));
        var sales = onSaleDate.filtered("Все", "");

        assertEquals(1, onSaleDate.countPeriod(sales, "День"));
        assertEquals(0, sixDaysLater.countPeriod(sales, "День"));
        assertEquals(1, sixDaysLater.countPeriod(sales, "Неделя"));
        assertEquals(0, sevenDaysLater.countPeriod(sales, "Неделя"));
    }

    @Test
    void registerAddsEntryWithNextNumber() {
        SimShopModel model = new SimShopModel();
        SaleEntry entry = model.register(validForm(), Tariff.OPTIMUM);

        assertEquals(13, entry.number());
        assertEquals(Tariff.OPTIMUM.toString(), entry.sale().tariff());
        assertEquals(500, entry.sale().price());
        assertEquals(LocalDate.of(2026, 12, 3), entry.sale().date());
        assertEquals(13, model.entries().size());
        assertEquals(entry, model.entries().getLast());
    }

    @Test
    void registerRejectsInvalidFormWithUserMessage() {
        SimShopModel model = new SimShopModel();
        SaleForm bad = new SaleForm("Анна1", "4517", "012345", "450-010", "+79812223344", "03.12.2026");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> model.register(bad, Tariff.OPTIMUM));
        assertTrue(ex.getMessage().contains("ФИО"));
        assertEquals(12, model.entries().size());
    }

    @Test
    void entriesIsASnapshot() {
        SimShopModel model = new SimShopModel();
        List<SaleEntry> before = model.entries();
        model.register(validForm(), Tariff.START);
        assertEquals(12, before.size());
        assertEquals(13, model.entries().size());
    }

    @Test
    void statisticsDelegatesToService() {
        SimShopModel model = new SimShopModel(CONTROL_DATE);
        List<SimSale> all = model.entries().stream().map(SaleEntry::sale).toList();

        SaleStatistics stats = model.statistics(all, Period.WEEK, Tariff.PREMIUM);

        assertEquals(12, stats.shown());
        assertEquals(9000, stats.revenue());
        assertEquals(8, stats.periodCount());
        assertEquals(3000, stats.tariffRevenue());
    }
}
