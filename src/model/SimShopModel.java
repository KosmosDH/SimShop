package model;

import data.InitialSales;
import java.time.LocalDate;
import java.util.List;
import repository.SaleRepository;
import service.SaleRegistrationService;
import service.SaleStatisticsService;

public class SimShopModel {

    public static final LocalDate TODAY = LocalDate.of(2026, 12, 3);

    private final SaleRepository journal = new SaleRepository();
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
}
