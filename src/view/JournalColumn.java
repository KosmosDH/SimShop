package view;

import model.DateFormats;
import model.SaleEntry;
import model.SimSale;

import java.util.function.Function;

/** Колонки журнала: заголовок, ширина и способ получить значение лежат в одном месте. */
public enum JournalColumn {

    NUMBER("№", 44, SaleEntry::number),
    DATE("Дата", 110, entry -> entry.sale().date().format(DateFormats.DATE)),
    FULL_NAME("ФИО", 231, entry -> entry.sale().fullName()),
    PHONE("Телефон", 153, entry -> entry.sale().phone()),
    TARIFF("Тариф", 110, entry -> entry.sale().tariff()),
    PRICE("Цена ₽", 78, entry -> entry.sale().price()),
    PASSPORT("Паспорт", 140, entry -> passport(entry.sale()));

    private final String title;
    private final int preferredWidth;
    private final Function<SaleEntry, Object> value;

    JournalColumn(String title, int preferredWidth, Function<SaleEntry, Object> value) {
        this.title = title;
        this.preferredWidth = preferredWidth;
        this.value = value;
    }

    public String title() { return title; }

    public int preferredWidth() { return preferredWidth; }

    Object valueOf(SaleEntry entry) { return value.apply(entry); }

    private static String passport(SimSale sale) {
        return sale.passportSeries() + " " + sale.passportNumber();
    }
}
