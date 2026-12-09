package service;

import model.SimSale;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public final class SaleStatisticsService {
    private final LocalDate referenceDate;

    public SaleStatisticsService(LocalDate referenceDate) {
        this.referenceDate = referenceDate;
    }

    public int countPeriod(List<SimSale> list, String period) {
        return (int) list.stream().map(SimSale::date).filter(d -> switch(period) {
            case "День" -> d.equals(referenceDate);
            case "Неделя" -> !d.isBefore(referenceDate.minusDays(6)) && !d.isAfter(referenceDate);
            case "Месяц" -> YearMonth.from(d).equals(YearMonth.from(referenceDate));
            case "Год" -> d.getYear() == referenceDate.getYear();
            case null, default -> false;
        }).count();
    }

    public int revenue(List<SimSale> list) {
        return list.stream().mapToInt(SimSale::price).sum();
    }

    public String average(List<SimSale> list) {
        if (list.isEmpty()) return "—";
        long sum = list.stream().mapToLong(SimSale::price).sum();
        return String.format(Locale.ROOT, "%.2f", (double) sum / list.size());
    }

    public int revenueByTariff(List<SimSale> list, String tariff) {
        return list.stream().filter(s -> s.tariff().equals(tariff)).mapToInt(SimSale::price).sum();
    }

    public List<String> top3(List<SimSale> list) {
        Map<String, Long> counts = list.stream()
                .collect(Collectors.groupingBy(SimSale::tariff, Collectors.counting()));
        return counts.keySet().stream()
                .sorted(Comparator.<String>comparingLong(counts::get).reversed()
                        .thenComparing(Comparator.naturalOrder()))
                .limit(3).map(t -> t + " — " + counts.get(t)).toList();
    }

    public int uniqueClients(List<SimSale> list) {
        return (int) list.stream().map(s -> s.passportSeries()+" "+s.passportNumber()).distinct().count();
    }
}
