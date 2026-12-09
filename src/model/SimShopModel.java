package model;

import data.InitialSales;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import repository.SaleRepository;
import service.SaleRegistrationService;
import service.SaleStatisticsService;

public class SimShopModel {
    public static final LocalDate TODAY = LocalDate.of(2026, 12, 3);
    public static final List<String> TARIFFS = Arrays.stream(Tariff.values())
            .map(Tariff::toString).toList();
    private final SaleStatisticsService statistics = new SaleStatisticsService(TODAY);

    private final SaleRepository journal = new SaleRepository();
    private final SaleRegistrationService registration = new SaleRegistrationService(journal);

    public SimShopModel() {
        InitialSales.loadInto(registration);
    }

    public int size() { return journal.size(); }
    public int id(SimSale sale) { return journal.id(sale); }

    public String tryAdd(String fullName, String series, String number, String code,
                         String phone, String dateText, String tariff) {
        return tryAdd(new SaleForm(fullName, series, number, code, phone, dateText), Tariff.fromLabel(tariff));
    }

    public String tryAdd(SaleForm form, Tariff plan) {
        return registration.tryAdd(form, plan);
    }

    public List<SimSale> filtered(String tariff, String nameQuery) {
        return journal.filtered(tariff, nameQuery);
    }

    public int countPeriod(List<SimSale> list, String period) {
        return statistics.countPeriod(list, period);
    }

    public int revenue(List<SimSale> list) {
        return statistics.revenue(list);
    }

    public String average(List<SimSale> list) {
        return statistics.average(list);
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        return statistics.revenueByTariff(list, tariff);
    }

    public List<String> top3(List<SimSale> list) {
        return statistics.top3(list);
    }

    public int uniqueClients(List<SimSale> list) {
        return statistics.uniqueClients(list);
    }
}
