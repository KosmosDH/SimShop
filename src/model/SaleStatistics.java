package model;

import java.util.List;
import java.util.OptionalDouble;

/** Показатели по набору продаж; форматирование в текст — забота view. */
public record SaleStatistics(int shown, int revenue, OptionalDouble averagePrice,
                             int periodCount, int tariffRevenue,
                             List<TariffCount> topTariffs, int uniqueClients) {

    public record TariffCount(Tariff tariff, long count) {}
}
