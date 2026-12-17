package model;

import data.InitialSales;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import repository.InMemorySaleRepository;
import repository.SaleRepository;
import service.SaleRegistrationService;
import service.SaleStatisticsService;

public class SimShopModel {

    private final LocalDate referenceDate;
    private final SaleRepository journal;
    private final SaleRegistrationService registration;
    private final SaleStatisticsService statistics;

    public SimShopModel() {
        this(LocalDate.now());
    }

    /** Загружает учебные продажи и считает периоды относительно указанной даты. */
    public SimShopModel(LocalDate referenceDate) {
        this(new InMemorySaleRepository(), referenceDate);
        InitialSales.loadInto(registration);
    }

    /** Использует существующий журнал без повторной загрузки учебных данных. */
    public SimShopModel(SaleRepository journal) {
        this(journal, LocalDate.now());
    }

    public SimShopModel(SaleRepository journal, LocalDate referenceDate) {
        this.referenceDate = Objects.requireNonNull(referenceDate);
        this.journal = journal;
        this.registration = new SaleRegistrationService(journal);
        this.statistics = new SaleStatisticsService(referenceDate);
    }

    public LocalDate referenceDate() {
        return referenceDate;
    }

    /**
     * Оформляет продажу.
     *
     * @throws IllegalArgumentException если данные формы некорректны; сообщение пригодно для показа пользователю
     */
    public SaleEntry register(SaleForm form, Tariff plan) {
        return registration.register(form, plan);
    }

    /** Снимок всего журнала в порядке оформления. */
    public List<SaleEntry> entries() {
        return journal.findAll();
    }

    public SaleStatistics statistics(List<SimSale> sales, Period period, Tariff revenueTariff) {
        return statistics.calculate(sales, period, revenueTariff);
    }

    /** Номера строк и общий размер относятся к одному снимку журнала. */
    public record Selection(List<SaleEntry> entries, int total) {
        public Selection {
            entries = List.copyOf(entries);
        }

        public List<SimSale> sales() {
            return entries.stream().map(SaleEntry::sale).toList();
        }
    }

    public Selection select(String tariff, String nameQuery) {
        var all = entries();
        var matches = SaleFilters.matching(tariff, nameQuery);
        var shown = all.stream().filter(entry -> matches.test(entry.sale())).toList();
        return new Selection(shown, all.size());
    }

    public List<SimSale> filtered(String tariff, String nameQuery) {
        return select(tariff, nameQuery).sales();
    }

    public String tryAdd(String fullName, String series, String number, String code,
                         String phone, String dateText, String tariff) {
        try {
            register(new SaleForm(fullName, series, number, code, phone, dateText), Tariff.fromLabel(tariff));
            return null;
        } catch (IllegalArgumentException invalid) {
            return invalid.getMessage();
        }
    }

    public int countPeriod(List<SimSale> list, String period) {
        if (period == null) return 0;
        for (Period value : Period.values()) {
            if (value.toString().equals(period)) return statistics.countInPeriod(list, value);
        }
        throw new IllegalArgumentException("Период — выберите из списка");
    }

    public int revenue(List<SimSale> list) { return statistics.revenue(list); }

    public String average(List<SimSale> list) {
        var average = statistics.averagePrice(list);
        return average.isPresent() ? String.format(Locale.ROOT, "%.2f", average.getAsDouble()) : "—";
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        return statistics.revenueByTariff(list, Tariff.fromLabel(tariff));
    }

    public List<String> top3(List<SimSale> list) {
        return statistics.topTariffs(list).stream()
                .map(count -> count.tariff() + " — " + count.count()).toList();
    }

    public int uniqueClients(List<SimSale> list) { return statistics.uniqueClients(list); }
}
