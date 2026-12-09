package view;
import model.DateFormats;
import javax.swing.table.AbstractTableModel;
import java.util.List;
import java.util.function.ToIntFunction;
import model.*;

final class Journal extends AbstractTableModel {
    private final String[] titles = {"№","Дата","ФИО","Телефон","Тариф","Цена ₽","Паспорт"};
    private final ToIntFunction<SimSale> id;
    private List<SimSale> rows = List.of();

    Journal(ToIntFunction<SimSale> id) { this.id = id; }

    void update(List<SimSale> rows) {
        if (this.rows.equals(rows)) return;
        this.rows = rows;
        fireTableDataChanged();
    }
    public int getRowCount() { return rows.size(); }
    public int getColumnCount() { return titles.length; }
    public String getColumnName(int column) { return titles[column]; }
    public Object getValueAt(int row, int column) {
        SimSale sale = rows.get(row);
        return switch(column) {
            case 0 -> id.applyAsInt(sale);
            case 1 -> sale.date().format(DateFormats.DATE);
            case 2 -> sale.fullName();
            case 3 -> sale.phone();
            case 4 -> sale.tariff();
            case 5 -> sale.price();
            case 6 -> sale.passportSeries()+" "+sale.passportNumber();
            default -> throw new IndexOutOfBoundsException(column);
        };
        // TODO Возможно антипаттерн
    }
}
