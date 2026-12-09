package repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import model.SimSale;
import model.SaleEntry;

public final class SaleRepository {
    private final Map<String, SaleEntry> byPhone = new LinkedHashMap<>();

    public synchronized boolean containsPhone(String phone) {
        return byPhone.containsKey(phone);
    }

    public synchronized Optional<SaleEntry> add(SimSale sale) {
        SaleEntry entry = new SaleEntry(byPhone.size() + 1, sale);
        return byPhone.putIfAbsent(sale.phone(), entry) == null ? Optional.of(entry) : Optional.empty();
    }

    public synchronized int size() {
        return byPhone.size();
    }

    public synchronized int id(SimSale sale) {
        SaleEntry entry = byPhone.get(sale.phone());
        if (entry == null) throw new IllegalArgumentException("Запись отсутствует в журнале");
        return entry.number();
    }

    public synchronized List<SaleEntry> findAll() {
        return List.copyOf(byPhone.values());
    }

    public synchronized List<SaleEntry> filteredEntries(String tariff, String nameQuery) {
        String query = Objects.toString(nameQuery, "").toLowerCase(Locale.ROOT);
        return byPhone.values().stream()
                .filter(s -> "Все".equals(tariff) || s.sale().tariff().equals(tariff))
                .filter(s -> s.sale().fullName().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }
}
