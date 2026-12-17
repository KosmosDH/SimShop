package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Predicate;

public final class SaleFilters {
    private static final List<SaleFilter> TARIFF_FILTERS = createTariffFilters();

    private SaleFilters() {}

    /** «Все» и по одному фильтру на каждый тариф. */
    public static List<SaleFilter> byTariff() {
        return TARIFF_FILTERS;
    }

    private static List<SaleFilter> createTariffFilters() {
        List<SaleFilter> filters = new ArrayList<>();
        filters.add(new SaleFilter("Все", _ -> true));

        for (Tariff tariff : Tariff.values()) {
            filters.add(new SaleFilter(tariff.toString(), sale -> tariff.toString().equals(sale.tariff())));
        }

        return List.copyOf(filters);
    }

    public static Predicate<SimSale> matching(String tariff, String nameQuery) {
        if (tariff == null) return fullNameContains(nameQuery);
        for (SaleFilter filter : TARIFF_FILTERS) {
            if (filter.name().equals(tariff)) {
                return filter.condition().and(fullNameContains(nameQuery));
            }
        }
        return _ -> false;
    }

    /** ФИО содержит {@code query} без учёта регистра; пустой запрос подходит всем. */
    public static Predicate<SimSale> fullNameContains(String query) {

        String needle = Objects.toString(query, "").toLowerCase(Locale.ROOT);
        return sale -> sale.fullName().toLowerCase(Locale.ROOT).contains(needle);
    }
}
