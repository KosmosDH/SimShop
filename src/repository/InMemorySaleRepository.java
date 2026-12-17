package repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import model.PhoneNumbers;
import model.SaleEntry;
import model.SimSale;

public final class InMemorySaleRepository implements SaleRepository {

    private final Map<String, SaleEntry> byPhone = new LinkedHashMap<>();

    @Override
    public synchronized boolean containsPhone(String phone) {
        return byPhone.containsKey(PhoneNumbers.normalize(phone));
    }

    /** @return сохранённая запись или пусто, если телефон уже оформлен */
    @Override
    public synchronized Optional<SaleEntry> add(SimSale sale) {
        SaleEntry entry = new SaleEntry(byPhone.size() + 1, sale);
        return byPhone.putIfAbsent(sale.phone(), entry) == null ? Optional.of(entry) : Optional.empty();
    }

    @Override
    public synchronized List<SaleEntry> findAll() {
        return List.copyOf(byPhone.values());
    }
}
