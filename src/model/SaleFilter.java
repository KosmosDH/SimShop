package model;

import java.util.function.Predicate;

/** Именованное условие отбора продаж; {@code name} показывается в выпадающем списке. */
public record SaleFilter(String name, Predicate<SimSale> condition) {

    @Override
    public String toString() {
        return name;
    }
}
