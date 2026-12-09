package repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import model.SimSale;

public final class SaleRepository {
    private record Entry(int id, SimSale sale) {}

    private final Map<String, Entry> byPhone = new LinkedHashMap<>();

    public synchronized boolean containsPhone(String phone) {
        return byPhone.containsKey(phone);
    }

    public synchronized boolean add(SimSale sale) {
        Entry entry = new Entry(byPhone.size() + 1, sale);
        return byPhone.putIfAbsent(sale.phone(), entry) == null;
    }

    public synchronized int size() {
        return byPhone.size();
    }

    public synchronized int id(SimSale sale) {
        return byPhone.get(sale.phone()).id();
    }

    public synchronized List<SimSale> filtered(String tariff, String nameQuery) {
        String query = Objects.toString(nameQuery, "").toLowerCase(Locale.ROOT);
        return byPhone.values().stream()
                .map(Entry::sale)
                .filter(s -> "Все".equals(tariff) || s.tariff().equals(tariff))
                .filter(s -> s.fullName().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }
}
