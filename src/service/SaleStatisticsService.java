package service;

import model.Period;
import model.SaleStatistics;
import model.SaleStatistics.TariffCount;
import model.SimSale;
import model.Tariff;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

public final class SaleStatisticsService {

    private static final int TOP_TARIFFS_LIMIT = 3;

    private final LocalDate referenceDate;

    public SaleStatisticsService(LocalDate referenceDate) {
        this.referenceDate = referenceDate;
    }

    public SaleStatistics calculate(List<SimSale> sales, Period period, Tariff revenueTariff) {
        return new SaleStatistics(
                sales.size(),
                revenue(sales),
                averagePrice(sales),
                countInPeriod(sales, period),
                revenueByTariff(sales, revenueTariff),
                topTariffs(sales),
                uniqueClients(sales));
    }

    public int countInPeriod(List<SimSale> sales, Period period) {
        return (int) sales.stream().filter(sale -> period.includes(sale.date(), referenceDate)).count();
    }

    public int revenue(List<SimSale> sales) {
        return sales.stream().mapToInt(SimSale::price).sum();
    }

    public OptionalDouble averagePrice(List<SimSale> sales) {
        return sales.stream().mapToInt(SimSale::price).average();
    }

    public int revenueByTariff(List<SimSale> sales, Tariff tariff) {
        return sales.stream().filter(sale -> tariff != null && tariff.toString().equals(sale.tariff())).mapToInt(SimSale::price).sum();
    }

    public List<TariffCount> topTariffs(List<SimSale> sales) {
        Map<Tariff, Long> counts = sales.stream()
                .collect(Collectors.groupingBy(sale -> Tariff.fromLabel(sale.tariff()), Collectors.counting()));
        return counts.entrySet().stream()
                .map(entry -> new TariffCount(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingLong(TariffCount::count).reversed()
                        .thenComparing(count -> count.tariff().toString()))
                .limit(TOP_TARIFFS_LIMIT)
                .toList();
    }

    public int uniqueClients(List<SimSale> sales) {
        return (int) sales.stream()
                .map(sale -> sale.passportSeries() + " " + sale.passportNumber())
                .distinct().count();
    }
}
