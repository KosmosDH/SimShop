package repository;

import java.util.List;
import java.util.Optional;
import model.SaleEntry;
import model.SimSale;

/** Хранилище продаж; добавление и проверка уникальности телефона атомарны. */
public interface SaleRepository {
    boolean containsPhone(String phone);
    Optional<SaleEntry> add(SimSale sale);
    List<SaleEntry> findAll();
}
