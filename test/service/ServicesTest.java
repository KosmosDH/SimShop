package service;

import data.InitialSales;
import model.SaleForm;
import model.SimSale;
import model.Tariff;
import repository.SaleRepository;

import java.time.LocalDate;
import java.util.List;

import static test.TestAssert.*;

public final class ServicesTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 3);

    public static void runAll() {
        testRegistrationValidAndInternationalPhone();
        testRegistrationRejectionsAndErrorMessages();
        testStatisticsControlTable();
        testStatisticsTariffRevenueTop3AndUnique();
        testStatisticsAfterAddingNewSale();
        System.out.println("[OK] ServicesTest");
    }

    public static void testRegistrationValidAndInternationalPhone() {
        SaleRepository repo = new SaleRepository();
        SaleRegistrationService service = new SaleRegistrationService(repo);

        assertNull(service.tryAdd(
                new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026"),
                Tariff.OPTIMUM));
        assertNull(service.tryAdd(
                new SaleForm("Джон Смит", "4518", "654321", "450-011", "+447911123456", "03.12.2026"),
                Tariff.UNLIMITED));
        assertEquals(2, repo.size());
    }

    public static void testRegistrationRejectionsAndErrorMessages() {
        SaleRepository repo = new SaleRepository();
        SaleRegistrationService service = new SaleRegistrationService(repo);
        InitialSales.loadInto(service);

        String nullFormErr = service.tryAdd(null, Tariff.START);
        assertNotNull(nullFormErr);
        assertTrue(nullFormErr.contains("ФИО"));

        Object[][] cases = {
                {new SaleForm("Анна1", "4517", "012345", "450-010", "+79812223344", "03.12.2026"), Tariff.OPTIMUM, "ФИО"},
                {new SaleForm("Егор Орлов", "451", "012345", "450-010", "+79812223344", "03.12.2026"), Tariff.OPTIMUM, "Серия паспорта"},
                {new SaleForm("Егор Орлов", "4517", "12345", "450-010", "+79812223344", "03.12.2026"), Tariff.OPTIMUM, "Номер паспорта"},
                {new SaleForm("Егор Орлов", "4517", "012345", "450001", "+79812223344", "03.12.2026"), Tariff.OPTIMUM, "Код подразделения"},
                {new SaleForm("Егор Орлов", "4517", "012345", "450-010", "89121234567", "03.12.2026"), Tariff.OPTIMUM, "Телефон"},
                {new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+7912123456", "03.12.2026"), Tariff.OPTIMUM, "Телефон"},
                {new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79121234567", "03.12.2026"), Tariff.OPTIMUM, "Телефон"},
                {new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "2026-12-03"), Tariff.OPTIMUM, "Дата"},
                {new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "32.12.2026"), Tariff.OPTIMUM, "Дата"},
                {new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026"), null, "Тариф"}
        };

        for (Object[] c : cases) {
            String err = service.tryAdd((SaleForm) c[0], (Tariff) c[1]);
            String expectedField = (String) c[2];
            assertNotNull(err);
            assertTrue(err.contains(expectedField), "Ожидалось поле '" + expectedField + "', но получено: " + err);
        }
        assertEquals(12, repo.size());
    }

    public static void testStatisticsControlTable() {
        SaleRepository repo = new SaleRepository();
        InitialSales.loadInto(new SaleRegistrationService(repo));
        SaleStatisticsService stats = new SaleStatisticsService(TODAY);

        checkControlRow(stats, repo.filtered("Все", ""), 12, 9000, "750.00", 4, 8, 6, 11);
        checkControlRow(stats, repo.filtered("Безлим", ""), 4, 3600, "900.00", 2, 3, 2, 4);
        checkControlRow(stats, repo.filtered("Все", "анна"), 2, 2400, "1200.00", 1, 1, 1, 2);
        checkControlRow(stats, repo.filtered("Старт", ""), 3, 900, "300.00", 1, 2, 1, 2);
        checkControlRow(stats, repo.filtered("Безлим", "АННА"), 1, 900, "900.00", 1, 1, 1, 1);
        checkControlRow(stats, repo.filtered("Все", "яяяя"), 0, 0, "—", 0, 0, 0, 0);

        assertEquals(0, stats.countPeriod(repo.filtered("Все", ""), null));
        assertEquals(0, stats.countPeriod(repo.filtered("Все", ""), "Столетие"));
    }

    private static void checkControlRow(SaleStatisticsService stats, List<SimSale> rows,
                                        int expectedCount, int expectedRevenue, String expectedAvg,
                                        int day, int week, int month, int year) {
        assertEquals(expectedCount, rows.size());
        assertEquals(expectedRevenue, stats.revenue(rows));
        assertEquals(expectedAvg, stats.average(rows));
        assertEquals(day, stats.countPeriod(rows, "День"));
        assertEquals(week, stats.countPeriod(rows, "Неделя"));
        assertEquals(month, stats.countPeriod(rows, "Месяц"));
        assertEquals(year, stats.countPeriod(rows, "Год"));
    }

    public static void testStatisticsTariffRevenueTop3AndUnique() {
        SaleRepository repo = new SaleRepository();
        InitialSales.loadInto(new SaleRegistrationService(repo));
        SaleStatisticsService stats = new SaleStatisticsService(TODAY);

        List<SimSale> all = repo.filtered("Все", "");
        assertEquals(900, stats.revenueByTariff(all, "Старт"));
        assertEquals(1500, stats.revenueByTariff(all, "Оптимум"));
        assertEquals(3600, stats.revenueByTariff(all, "Безлим"));
        assertEquals(3000, stats.revenueByTariff(all, "Премиум"));

        assertEquals(List.of("Безлим — 4", "Оптимум — 3", "Старт — 3"), stats.top3(all));
        assertEquals(9, stats.uniqueClients(all));

        List<SimSale> anna = repo.filtered("Все", "анна");
        assertEquals(List.of("Безлим — 1", "Премиум — 1"), stats.top3(anna));
        assertEquals(1, stats.uniqueClients(anna));

        List<SimSale> empty = repo.filtered("Все", "яяяя");
        assertTrue(stats.top3(empty).isEmpty());
        assertEquals(0, stats.uniqueClients(empty));
    }

    public static void testStatisticsAfterAddingNewSale() {
        SaleRepository repo = new SaleRepository();
        SaleRegistrationService reg = new SaleRegistrationService(repo);
        InitialSales.loadInto(reg);
        SaleStatisticsService stats = new SaleStatisticsService(TODAY);

        assertNull(reg.tryAdd(
                new SaleForm("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026"),
                Tariff.OPTIMUM));
        checkControlRow(stats, repo.filtered("Все", ""), 13, 9500, "730.77", 5, 9, 7, 12);
    }

    public static void main(String[] args) {
        runAll();
    }
}
