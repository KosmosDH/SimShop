package view;

import model.DateFormats;
import model.SimShopModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import repository.InMemorySaleRepository;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.InvocationTargetException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static support.TestDates.CONTROL_DATE;

/** Проверяет окно целиком (Shop + презентеры + модель) без показа на экране. */
class ShopTest {

    private static final int RED = 0xbb2337;
    private static final int GREEN = 0x147253;

    // ---------- вспомогательное ----------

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

    private static <T extends Component> void collect(Container root, Class<T> type, List<T> found) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) found.add(type.cast(child));
            if (child instanceof Container container) collect(container, type, found);
        }
    }

    /** Поле ввода, подписанное этим текстом (через JLabel.labelFor). */
    private static JTextField field(Shop ui, String caption) {
        List<JLabel> labels = new ArrayList<>();
        collect(ui, JLabel.class, labels);
        for (JLabel label : labels) {
            if (caption.equals(label.getText()) && label.getLabelFor() instanceof JTextField field) return field;
        }
        throw new AssertionError("Не найдено поле: " + caption);
    }

    private static JTable table(Shop ui) {
        List<JTable> tables = new ArrayList<>();
        collect(ui, JTable.class, tables);
        assertEquals(1, tables.size());
        return tables.getFirst();
    }

    private static void fillValidForm(Shop ui) {
        field(ui, "ФИО клиента").setText("Егор Орлов");
        field(ui, "Серия паспорта").setText("4517");
        field(ui, "Номер паспорта").setText("012345");
        field(ui, "Код подразделения").setText("450-010");
        field(ui, "Номер телефона").setText("+79812223344");
    }

    private static Shop newShop() {
        return new Shop(new SimShopModel(CONTROL_DATE));
    }

    private static int rgb(JLabel label) {
        return label.getForeground().getRGB() & 0xffffff;
    }

    // ---------- тесты ----------

    @ParameterizedTest
    @MethodSource("support.TestDates#referenceDates")
    void defaultFormDateAndStatisticsAgree(LocalDate date) throws Throwable {
        onEdt(() -> {
            Shop ui = new Shop(new SimShopModel(new InMemorySaleRepository(), date));
            assertEquals(date.format(DateFormats.DATE), field(ui, "Дата оформления").getText());
            assertEquals("0", ui.count.getText());
            fillValidForm(ui);
            ui.submit.doClick(0);
            assertEquals(1, table(ui).getRowCount());
            for (int i = 0; i < ui.period.getItemCount(); i++) {
                ui.period.setSelectedIndex(i);
                assertEquals("1", ui.count.getText());
            }
        });
    }

    @Test
    void initialState() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            JTable table = table(ui);

            assertEquals(12, table.getRowCount());
            assertEquals(7, table.getColumnCount());
            assertEquals("Показано 12 из 12     Выручка: 9000 ₽     Средний чек: 750.00 ₽", ui.status.getText());
            assertEquals("Показано 12 из 12", ui.shown.getText());
            assertEquals("Уникальных клиентов: 9", ui.unique.getText());
            assertEquals("Безлим — 4", ui.ranks[0].getText());
            assertEquals("Оптимум — 3", ui.ranks[1].getText());
            assertEquals("Старт — 3", ui.ranks[2].getText());
            assertEquals("4", ui.count.getText(), "по умолчанию период — День");
            assertEquals("3600 ₽", ui.amount.getText(), "по умолчанию тариф выручки — Безлим");
            assertEquals(" ", ui.message.getText());
            assertEquals("03.12.2026", field(ui, "Дата оформления").getText());
            assertEquals("Оптимум", String.valueOf(ui.plan.getSelectedItem()));
        });
    }

    @Test
    void journalIsReadOnly() throws Throwable {
        onEdt(() -> {
            JTable table = table(newShop());
            for (int row = 0; row < table.getRowCount(); row++) {
                for (int col = 0; col < table.getColumnCount(); col++) {
                    assertFalse(table.isCellEditable(row, col), "[" + row + "," + col + "]");
                }
            }
        });
    }

    @Test
    void revenueByTariffFollowsSelector() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            int[] sums = {900, 1500, 3600, 3000};   // Старт, Оптимум, Безлим, Премиум
            for (int i = 0; i < sums.length; i++) {
                ui.target.setSelectedIndex(i);
                assertEquals(sums[i] + " ₽", ui.amount.getText());
            }
        });
    }

    @Test
    void periodSelectorChangesCount() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            String[] expected = {"4", "8", "6", "11"};   // День, Неделя, Месяц, Год
            for (int i = 0; i < expected.length; i++) {
                ui.period.setSelectedIndex(i);
                assertEquals(expected[i], ui.count.getText());
            }
        });
    }

    @Test
    void tariffFilterNarrowsTable() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            ui.filter.setSelectedIndex(3);   // Безлим

            assertEquals(4, table(ui).getRowCount());
            assertEquals("Показано 4 из 12     Выручка: 3600 ₽     Средний чек: 900.00 ₽", ui.status.getText());

            ui.filter.setSelectedIndex(0);   // Все
            assertEquals(12, table(ui).getRowCount());
        });
    }

    @Test
    void nameQueryKeepsOriginalJournalNumbers() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            field(ui, "ФИО содержит").setText("анна");
            JTable table = table(ui);

            assertEquals(2, table.getRowCount());
            assertEquals(1, table.getValueAt(0, 0));
            assertEquals(9, table.getValueAt(1, 0));
            assertEquals("Уникальных клиентов: 1", ui.unique.getText());
            assertEquals("Безлим — 1", ui.ranks[0].getText());
            assertEquals("Премиум — 1", ui.ranks[1].getText());
            assertEquals(" ", ui.ranks[2].getText());
            assertEquals("900 ₽", ui.amount.getText());
            assertEquals("Показано 2 из 12", ui.shown.getText());
        });
    }

    @Test
    void emptyFilterResult() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            field(ui, "ФИО содержит").setText("яяяя");

            assertEquals(0, table(ui).getRowCount());
            assertEquals("Показано 0 из 12     Выручка: 0 ₽     Средний чек: —", ui.status.getText());
            assertEquals("0", ui.count.getText());
            assertEquals("0 ₽", ui.amount.getText());
            assertEquals("Уникальных клиентов: 0", ui.unique.getText());
            for (JLabel rank : ui.ranks) {
                assertEquals(" ", rank.getText());
            }
        });
    }

    @Test
    void invalidFieldsShowRedErrorAndAreNotAdded() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            fillValidForm(ui);

            String[][] cases = {
                    {"ФИО клиента", "Анна1", "ФИО"},
                    {"Серия паспорта", "451", "Серия паспорта"},
                    {"Номер паспорта", "12345", "Номер паспорта"},
                    {"Код подразделения", "450001", "Код подразделения"},
                    {"Номер телефона", "+7912123456", "Телефон"},
                    {"Номер телефона", "9812223344", "Телефон"},
                    {"Номер телефона", "79812223344", "Телефон"},
                    {"Номер телефона", "44 20 7946 0958", "Телефон"},
                    {"Номер телефона", "89121234567", "Телефон уже оформлен"},
                    {"Номер телефона", "+7(9812223344", "Телефон"},
                    {"Номер телефона", "+44 79ab 123456", "Телефон"},
                    {"Номер телефона", "+79121234567", "Телефон"},   // уже есть в журнале
                    {"Дата оформления", "2026-12-03", "Дата"},
                    {"Дата оформления", "32.12.2026", "Дата"},
            };
            for (String[] c : cases) {
                JTextField input = field(ui, c[0]);
                String good = input.getText();
                input.setText(c[1]);
                ui.submit.doClick(0);

                assertTrue(ui.message.getText().contains(c[2]),
                        "Ожидалось '" + c[2] + "', получено: " + ui.message.getText());
                assertEquals(RED, rgb(ui.message));
                assertEquals(12, table(ui).getRowCount());

                input.setText(good);
                assertEquals(" ", ui.message.getText(), "сообщение должно очищаться при правке поля");
            }
        });
    }

    @Test
    void clearingSelectorsDoesNotInterruptRefreshOrRegistration() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            ui.period.setSelectedIndex(-1);
            ui.target.setSelectedIndex(-1);
            ui.filter.setSelectedIndex(-1);
            ui.query.setText("анна");
            assertEquals(2, table(ui).getRowCount());
            assertEquals("0", ui.count.getText());
            assertEquals("0 ₽", ui.amount.getText());
            fillValidForm(ui);
            ui.submit.doClick(0);
            assertEquals("Добавлена запись № 13", ui.message.getText());
            ui.period.setSelectedIndex(0);
            ui.target.setSelectedIndex(2);
            assertEquals("1", ui.count.getText());
            assertEquals("900 ₽", ui.amount.getText());
            assertEquals("Показано 2 из 13", ui.shown.getText());
        });
    }

    @Test
    void formattedPhonesAreSavedOnceAndDuplicatesDoNotChangeStatistics() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            fillValidForm(ui);
            JTextField phone = field(ui, "Номер телефона");
            phone.setText("8 (981) 222-33-44");
            ui.submit.doClick(0);
            assertEquals("+79812223344", table(ui).getValueAt(12, 3));
            phone.setText("+44 20 7946 0958");
            ui.submit.doClick(0);
            assertEquals("+442079460958", table(ui).getValueAt(13, 3));
            String status = ui.status.getText();
            for (String duplicate : List.of("+79812223344", "0044 20 7946 0958")) {
                phone.setText(duplicate);
                ui.submit.doClick(0);
                assertEquals("Телефон уже оформлен", ui.message.getText());
                assertEquals(RED, rgb(ui.message));
                assertEquals(14, table(ui).getRowCount());
                assertEquals(status, ui.status.getText());
            }
        });
    }

    @Test
    void errorIsClearedWhenTariffIsChanged() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            ui.submit.doClick(0);   // пустая форма
            assertNotEquals(" ", ui.message.getText());

            ui.plan.setSelectedIndex(0);
            assertEquals(" ", ui.message.getText());
        });
    }

    @Test
    void successfulSubmitAddsRowAndUpdatesStatistics() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            fillValidForm(ui);

            ui.submit.doClick(0);
            JTable table = table(ui);

            assertEquals(13, table.getRowCount());
            assertEquals(13, table.getValueAt(12, 0));
            assertEquals("Егор Орлов", table.getValueAt(12, 2));
            assertEquals("4517 012345", table.getValueAt(12, 6));
            assertEquals("Добавлена запись № 13", ui.message.getText());
            assertEquals(GREEN, rgb(ui.message));
            assertEquals("Показано 13 из 13     Выручка: 9500 ₽     Средний чек: 730.77 ₽", ui.status.getText());
            assertEquals("5", ui.count.getText());
            assertEquals("Уникальных клиентов: 10", ui.unique.getText());
        });
    }

    @Test
    void submittingTheSameFormTwiceIsRejected() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            fillValidForm(ui);

            ui.submit.doClick(0);
            ui.submit.doClick(0);

            assertEquals("Телефон уже оформлен", ui.message.getText());
            assertEquals(RED, rgb(ui.message));
            assertEquals(13, table(ui).getRowCount());
        });
    }

    @Test
    void newSaleIsCountedEvenWhenHiddenByFilter() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            ui.filter.setSelectedIndex(1);   // Старт — Оптимум в списке не покажется
            fillValidForm(ui);              // тариф формы — Оптимум

            ui.submit.doClick(0);

            assertEquals(3, table(ui).getRowCount());
            assertEquals("Показано 3 из 13", ui.shown.getText());
            assertEquals("Добавлена запись № 13", ui.message.getText());
        });
    }

    @Test
    void allControlRowsAndSelectorsThroughSwingEvents() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            // filter index, query, rows, revenue, average, day, week, month, year
            Object[][] cases = {
                {0, "", 12, 9000, "750.00", 4, 8, 6, 11},
                {3, "", 4, 3600, "900.00", 2, 3, 2, 4},
                {0, "анна", 2, 2400, "1200.00", 1, 1, 1, 2},
                {1, "", 3, 900, "300.00", 1, 2, 1, 2},
                {3, "АННА", 1, 900, "900.00", 1, 1, 1, 1},
                {0, "яяяя", 0, 0, "—", 0, 0, 0, 0}
            };
            int[][] tariffSums = {
                {900, 1500, 3600, 3000}, {0, 0, 3600, 0}, {0, 0, 900, 1500},
                {900, 0, 0, 0}, {0, 0, 900, 0}, {0, 0, 0, 0}
            };
            for (int row = 0; row < cases.length; row++) {
                Object[] c = cases[row];
                ui.filter.setSelectedIndex((int)c[0]);
                ui.query.setText((String)c[1]);
                assertEquals(c[2], table(ui).getRowCount());
                assertEquals("Показано " + c[2] + " из 12     Выручка: " + c[3]
                        + " ₽     Средний чек: " + c[4] + ("—".equals(c[4]) ? "" : " ₽"), ui.status.getText());
                for (int period = 0; period < 4; period++) {
                    ui.period.setSelectedIndex(period);
                    assertEquals(String.valueOf(c[5 + period]), ui.count.getText());
                }
                for (int tariff = 0; tariff < 4; tariff++) {
                    ui.target.setSelectedIndex(tariff);
                    assertEquals(tariffSums[row][tariff] + " ₽", ui.amount.getText());
                }
            }
        });
    }

    @Test
    void nullTariffShowsErrorAndDoesNotAdd() throws Throwable {
        onEdt(() -> {
            Shop ui = newShop();
            fillValidForm(ui);
            ui.plan.setSelectedIndex(-1);
            ui.submit.doClick(0);
            assertTrue(ui.message.getText().contains("Тариф"));
            assertEquals(RED, rgb(ui.message));
            assertEquals(12, table(ui).getRowCount());
            ui.plan.setSelectedIndex(1);
            assertEquals(" ", ui.message.getText());
            ui.submit.doClick(0);
            assertEquals(13, table(ui).getRowCount());
            String[] counts = {"5", "9", "7", "12"};
            for (int i = 0; i < counts.length; i++) {
                ui.period.setSelectedIndex(i);
                assertEquals(counts[i], ui.count.getText());
            }
        });
    }
}
