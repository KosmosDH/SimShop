package model;

import data.InitialSales;
import java.time.LocalDate;
import java.util.List;
import repository.SaleRepository;
import repository.InMemorySaleRepository;
import java.util.Locale;
import service.SaleRegistrationService;
import service.SaleStatisticsService;

public class SimShopModel {

    public static final LocalDate TODAY = LocalDate.of(2026, 12, 3);

    private final SaleRepository journal = new InMemorySaleRepository();
    private final SaleRegistrationService registration = new SaleRegistrationService(journal);
    private final SaleStatisticsService statistics = new SaleStatisticsService(TODAY);

    public SimShopModel() {
        InitialSales.loadInto(registration);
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

    /** Контракт задания: неизменяемая выборка в порядке оформления. */
    public List<SimSale> filtered(String tariff, String nameQuery) {
        return entries().stream().map(SaleEntry::sale)
                .filter(sale -> "Все".equals(tariff) || sale.tariff().equals(tariff))
                .filter(SaleFilters.fullNameContains(nameQuery)).toList();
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
