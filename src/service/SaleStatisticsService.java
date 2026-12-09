package service;

import model.SimSale;
import model.SaleStatistics;
import model.Period;
import model.Tariff;

import java.time.LocalDate;


import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public final class SaleStatisticsService {
    private final LocalDate referenceDate;

    public SaleStatisticsService(LocalDate referenceDate) {
        this.referenceDate = referenceDate;
    }

    public long totalRevenue(List<SimSale> sales) {
        return sales.stream().mapToLong(SimSale::price).sum();
    }

    public long totalRevenueByTariff(List<SimSale> sales, String tariff) {
        return sales.stream().filter(sale -> sale.tariff().equals(tariff))
                .mapToLong(SimSale::price).sum();
    }

    public SaleStatistics calculate(List<SimSale> sales, Period period, Tariff tariff) {
        return new SaleStatistics(sales.size(), totalRevenue(sales),
                sales.stream().mapToInt(SimSale::price).average(),
                countPeriod(sales, period == null ? null : period.toString()),
                totalRevenueByTariff(sales, tariff == null ? null : tariff.toString()),
                topTariffs(sales), uniqueClients(sales));
    }

    public int countPeriod(List<SimSale> list, String period) {
        Period selected = Period.fromLabel(period);
        if (selected == null) return 0;
        return (int) list.stream().filter(sale -> selected.includes(sale.date(), referenceDate)).count();
    }

    public int revenue(List<SimSale> list) {
        return Math.toIntExact(totalRevenue(list));
    }

    public String average(List<SimSale> list) {
        if (list.isEmpty()) return "—";
        long sum = list.stream().mapToLong(SimSale::price).sum();
        return String.format(Locale.ROOT, "%.2f", (double) sum / list.size());
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        return Math.toIntExact(totalRevenueByTariff(list, tariff));
    }

    public List<String> top3(List<SimSale> list) {
        return topTariffs(list).stream()
                .map(count -> count.tariff() + " — " + count.count()).toList();
    }

    private List<SaleStatistics.TariffCount> topTariffs(List<SimSale> sales) {
        Map<String, Long> counts = sales.stream()
                .collect(Collectors.groupingBy(SimSale::tariff, Collectors.counting()));
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(3)
                .map(entry -> new SaleStatistics.TariffCount(entry.getKey(), entry.getValue()))
                .toList();
    }

    public int uniqueClients(List<SimSale> list) {
        return (int) list.stream().map(s -> s.passportSeries()+" "+s.passportNumber()).distinct().count();
    }
}
