package view;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import javax.swing.SwingUtilities;
import java.lang.reflect.InvocationTargetException;

import static org.junit.jupiter.api.Assertions.*;

class ShopViewTest {

    /** Swing-компоненты создаём и проверяем в потоке событий (EDT). */
    private static void onEdt(Executable body) throws Throwable {
        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    body.execute();
                } catch (Throwable t) {
                    sneakyThrow(t);
                }
            });
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
        throw (T) t;
    }

    @Test
    void testInitialUiStateAndReadOnlyTable() throws Throwable {
        onEdt(() -> {
            Shop ui = new Shop();
            assertEquals(12, ui.table.getRowCount());
            assertEquals("Показано 12 из 12     Выручка: 9000 ₽     Средний чек: 750.00 ₽", ui.status.getText());
            assertEquals("Уникальных клиентов: 9", ui.unique.getText());
            assertEquals("Безлим — 4", ui.ranks[0].getText());
            assertEquals("Оптимум — 3", ui.ranks[1].getText());
            assertEquals("Старт — 3", ui.ranks[2].getText());

            for (int row = 0; row < ui.table.getRowCount(); row++) {
                for (int col = 0; col < ui.table.getColumnCount(); col++) {
                    assertFalse(ui.table.isCellEditable(row, col),
                            "Ячейка [" + row + "," + col + "] не должна редактироваться");
                }
            }

            int[] sums = {900, 1500, 3600, 3000};
            for (int i = 0; i < sums.length; i++) {
                ui.target.setSelectedIndex(i);
                assertEquals(sums[i] + " ₽", ui.amount.getText());
            }
        });
    }

    @Test
    void testFilterControlTable() throws Throwable {
        onEdt(() -> {
            Shop ui = new Shop();
            checkRow(ui, "Все", "", 12, 9000, "750.00", 4, 8, 6, 11);
            checkRow(ui, "Безлим", "", 4, 3600, "900.00", 2, 3, 2, 4);
            checkRow(ui, "Все", "анна", 2, 2400, "1200.00", 1, 1, 1, 2);
            checkRow(ui, "Старт", "", 3, 900, "300.00", 1, 2, 1, 2);
            checkRow(ui, "Безлим", "АННА", 1, 900, "900.00", 1, 1, 1, 1);
            checkRow(ui, "Все", "яяяя", 0, 0, "—", 0, 0, 0, 0);
        });
    }

    private static void checkRow(Shop ui, String plan, String query,
                                 int n, int revenue, String avg, int... counts) {
        ui.filter.setSelectedItem(plan);
        ui.query.setText(query);
        assertEquals(n, ui.table.getRowCount());
        assertEquals("Показано " + n + " из 12     Выручка: " + revenue + " ₽     Средний чек: "
                + avg + (n == 0 ? "" : " ₽"), ui.status.getText());
        for (int i = 0; i < 4; i++) {
            ui.period.setSelectedIndex(i);
            assertEquals(String.valueOf(counts[i]), ui.count.getText());
        }
    }

    @Test
    void testOriginalIdPreservedOnFilter() throws Throwable {
        onEdt(() -> {
            Shop ui = new Shop();
            ui.query.setText("анна");
            assertEquals(2, ui.table.getRowCount());
            assertEquals(1, ui.table.getValueAt(0, 0));
            assertEquals(9, ui.table.getValueAt(1, 0));
            assertEquals("Уникальных клиентов: 1", ui.unique.getText());
            assertEquals("Безлим — 1", ui.ranks[0].getText());
            assertEquals("Премиум — 1", ui.ranks[1].getText());
            assertEquals(" ", ui.ranks[2].getText());
            assertEquals("900 ₽", ui.amount.getText());
        });
    }

    @Test
    void testEmptyFilterResult() throws Throwable {
        onEdt(() -> {
            Shop ui = new Shop();
            ui.query.setText("яяяя");
            assertEquals(0, ui.table.getRowCount());
            assertEquals("0 ₽", ui.amount.getText());
            assertEquals("Уникальных клиентов: 0", ui.unique.getText());
            for (var rank : ui.ranks) {
                assertEquals(" ", rank.getText());
            }
        });
    }

    @Test
    void testNegativeFormValidationAndClearOnEdit() throws Throwable {
        onEdt(() -> {
            Shop ui = new Shop();
            String[] valid = {"Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026"};
            for (int i = 0; i < valid.length; i++) {
                ui.fields[i].setText(valid[i]);
            }

            reject(ui, 0, "Анна1", "ФИО");
            reject(ui, 1, "451", "Серия паспорта");
            reject(ui, 2, "12345", "Номер паспорта");
            reject(ui, 3, "450001", "Код подразделения");
            reject(ui, 4, "89121234567", "Телефон");
            reject(ui, 4, "+7912123456", "Телефон");
            reject(ui, 4, "+79121234567", "Телефон");
            reject(ui, 5, "2026-12-03", "Дата");
            reject(ui, 5, "32.12.2026", "Дата");
        });
    }

    private static void reject(Shop ui, int index, String badValue, String expectedField) {
        var input = ui.fields[index];
        String good = input.getText();
        input.setText(badValue);
        ui.submit.doClick(0);

        assertTrue(ui.message.getText().contains(expectedField),
                "Ожидалось поле '" + expectedField + "', получено: " + ui.message.getText());
        assertEquals(0xbb2337, ui.message.getForeground().getRGB() & 0xffffff);
        assertEquals(12, ui.table.getRowCount());

        input.setText(good);
        assertEquals(" ", ui.message.getText());
    }

    @Test
    void testSuccessfulSubmit() throws Throwable {
        onEdt(() -> {
            Shop ui = new Shop();
            String[] valid = {"Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026"};
            for (int i = 0; i < valid.length; i++) {
                ui.fields[i].setText(valid[i]);
            }
            ui.plan.setSelectedItem("Оптимум");
            ui.submit.doClick(0);

            assertEquals(13, ui.table.getRowCount());
            assertEquals("4517 012345", ui.table.getValueAt(12, 6));
            assertEquals("Добавлена запись № 13", ui.message.getText());
            assertEquals(0x147253, ui.message.getForeground().getRGB() & 0xffffff);
            assertEquals("Показано 13 из 13     Выручка: 9500 ₽     Средний чек: 730.77 ₽", ui.status.getText());
        });
    }
}
