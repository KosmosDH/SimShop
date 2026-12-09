package model;

import java.util.List;
import java.util.OptionalDouble;

/** Показатели по набору продаж; форматирование в текст — забота view. */
public record SaleStatistics(int shown, long revenue, OptionalDouble averagePrice,
                             int periodCount, long tariffRevenue,
                             List<TariffCount> topTariffs, int uniqueClients) {

    public SaleStatistics {
        topTariffs = List.copyOf(topTariffs);
    }

    public record TariffCount(String tariff, long count) {}
}
