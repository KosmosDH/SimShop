package view;

import java.util.List;
import java.util.OptionalInt;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableColumnModel;
import model.SaleEntry;

/** Табличная модель журнала: только показывает переданные записи. */
final class Journal extends AbstractTableModel {

    private static final JournalColumn[] COLUMNS = JournalColumn.values();

    private List<SaleEntry> entries = List.of();

    void update(List<SaleEntry> newEntries) {
        // Тот же набор записей — таблицу не трогаем, чтобы не сбрасывать выделение и прокрутку.
        if (entries.equals(newEntries)) return;
        entries = List.copyOf(newEntries);
        fireTableDataChanged();
    }

    /** Номер строки таблицы, в которой показана запись с таким номером в журнале. */
    OptionalInt rowOf(int entryNumber) {
        for (int row = 0; row < entries.size(); row++) {
            if (entries.get(row).number() == entryNumber) return OptionalInt.of(row);
        }
        return OptionalInt.empty();
    }

    void applyColumnWidths(TableColumnModel columnModel) {
        for (int column = 0; column < COLUMNS.length; column++) {
            columnModel.getColumn(column).setPreferredWidth(COLUMNS[column].preferredWidth());
        }
    }

    @Override
    public int getRowCount() { return entries.size(); }

    @Override
    public int getColumnCount() { return COLUMNS.length; }

    @Override
    public String getColumnName(int column) { return COLUMNS[column].title(); }

    @Override
    public Object getValueAt(int row, int column) { return COLUMNS[column].valueOf(entries.get(row)); }
}
