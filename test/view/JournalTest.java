package view;

import model.SaleEntry;
import model.SimShopModel;
import model.Tariff;
import org.junit.jupiter.api.Test;

import javax.swing.JTable;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

class JournalTest {

    private final List<SaleEntry> entries = new SimShopModel().entries();

    @Test
    void emptyJournalHasNoRowsButHasColumns() {
        Journal journal = new Journal();
        assertEquals(0, journal.getRowCount());
        assertEquals(7, journal.getColumnCount());
    }

    @Test
    void columnTitlesAndOrder() {
        Journal journal = new Journal();
        String[] expected = {"№", "Дата", "ФИО", "Телефон", "Тариф", "Цена ₽", "Паспорт"};
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], journal.getColumnName(i));
        }
    }

    @Test
    void cellsAreRenderedFromEntries() {
        Journal journal = new Journal();
        journal.update(entries);

        assertEquals(12, journal.getRowCount());
        assertEquals(1, journal.getValueAt(0, 0));
        assertEquals("03.12.2026", journal.getValueAt(0, 1));
        assertEquals("Анна Смирнова", journal.getValueAt(0, 2));
        assertEquals("+79121234567", journal.getValueAt(0, 3));
        assertEquals(Tariff.UNLIMITED, journal.getValueAt(0, 4));
        assertEquals(900, journal.getValueAt(0, 5));
        assertEquals("4512 123456", journal.getValueAt(0, 6));
        assertEquals("05.03.2026", journal.getValueAt(8, 1));
    }

    @Test
    void cellsAreReadOnly() {
        Journal journal = new Journal();
        journal.update(entries);
        for (int row = 0; row < journal.getRowCount(); row++) {
            for (int col = 0; col < journal.getColumnCount(); col++) {
                assertFalse(journal.isCellEditable(row, col));
            }
        }
    }

    @Test
    void rowOfFindsEntryByItsJournalNumber() {
        Journal journal = new Journal();
        journal.update(List.of(entries.get(0), entries.get(8)));   // записи № 1 и № 9

        assertEquals(OptionalInt.of(0), journal.rowOf(1));
        assertEquals(OptionalInt.of(1), journal.rowOf(9));
        assertTrue(journal.rowOf(2).isEmpty());
    }

    @Test
    void updateWithDifferentEntriesNotifiesListeners() {
        Journal journal = new Journal();
        List<Object> events = new ArrayList<>();
        journal.addTableModelListener(events::add);

        journal.update(entries);
        assertEquals(1, events.size());

        journal.update(entries.subList(0, 3));
        assertEquals(2, events.size());
        assertEquals(3, journal.getRowCount());
    }

    @Test
    void updateWithSameEntriesDoesNotNotify() {
        Journal journal = new Journal();
        journal.update(entries);
        List<Object> events = new ArrayList<>();
        journal.addTableModelListener(events::add);

        journal.update(new ArrayList<>(entries));

        assertTrue(events.isEmpty(), "таблицу не нужно перерисовывать — сбросится выделение и прокрутка");
    }

    @Test
    void journalDoesNotSeeLaterChangesOfTheSourceList() {
        Journal journal = new Journal();
        List<SaleEntry> source = new ArrayList<>(entries);
        journal.update(source);
        source.clear();
        assertEquals(12, journal.getRowCount());
    }

    @Test
    void columnWidthsAreAppliedToTable() {
        Journal journal = new Journal();
        JTable table = new JTable(journal);
        journal.applyColumnWidths(table.getColumnModel());

        JournalColumn[] columns = JournalColumn.values();
        for (int i = 0; i < columns.length; i++) {
            assertEquals(columns[i].preferredWidth(), table.getColumnModel().getColumn(i).getPreferredWidth());
        }
        assertEquals(44, table.getColumnModel().getColumn(0).getPreferredWidth());
    }
}
