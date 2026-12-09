package view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Интеграционные и UI-тесты окна приложения (Shop)")
class ShopViewTest {

    private Shop ui;

    @BeforeEach
    void setUp() throws Exception {
        SwingUtilities.invokeAndWait(() -> ui = application.SimShopApplication.createShop(new model.SimShopModel()));
    }

    @Test
    @DisplayName("Начальная отрисовка окна, запрет редактирования таблицы и карточка выручки по тарифам")
    void initialUiStateTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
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

            int[] expectedSums = {900, 1500, 3600, 3000};
            for (int i = 0; i < expectedSums.length; i++) {
                ui.target.setSelectedIndex(i);
                assertEquals(expectedSums[i] + " ₽", ui.amount.getText());
            }
        });
    }

    @ParameterizedTest
    @DisplayName("Проверка контрольных значений в компонентах Swing при фильтрации")
    @CsvSource({
            "Все, '', 12, 9000, 750.00, 4, 8, 6, 11",
            "Безлим, '', 4, 3600, 900.00, 2, 3, 2, 4",
            "Все, анна, 2, 2400, 1200.00, 1, 1, 1, 2",
            "Старт, '', 3, 900, 300.00, 1, 2, 1, 2",
            "Безлим, АННА, 1, 900, 900.00, 1, 1, 1, 1",
            "Все, яяяя, 0, 0, —, 0, 0, 0, 0"
    })
    void filterUiControlTableTest(String plan, String query,
                                  int expectedRows, int expectedRevenue, String expectedAvg,
                                  int day, int week, int month, int year) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ui.filter.setSelectedItem(plan);
            ui.query.setText(query);

            assertEquals(expectedRows, ui.table.getRowCount());
            String expectedStatus = "Показано " + expectedRows + " из 12     Выручка: "
                    + expectedRevenue + " ₽     Средний чек: " + expectedAvg + (expectedRows == 0 ? "" : " ₽");
            assertEquals(expectedStatus, ui.status.getText());

            int[] counts = {day, week, month, year};
            for (int i = 0; i < 4; i++) {
                ui.period.setSelectedIndex(i);
                assertEquals(String.valueOf(counts[i]), ui.count.getText());
            }
        });
    }

    @Test
    @DisplayName("Сохранение исходного номера записи (№ 9) при фильтрации по ФИО 'анна'")
    void originalRowIdPreservedOnFilterTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ui.query.setText("анна");
            assertEquals(2, ui.table.getRowCount());
            assertEquals(1, ui.table.getValueAt(0, 0));
            assertEquals(9, ui.table.getValueAt(1, 0));
            assertEquals("Уникальных клиентов: 1", ui.unique.getText());
            assertEquals("Безлим — 1", ui.ranks[0].getText());
            assertEquals("Премиум — 1", ui.ranks[1].getText());
            assertEquals(" ", ui.ranks[2].getText());
            ui.target.setSelectedItem(model.Tariff.PREMIUM);
            assertEquals("1500 ₽", ui.amount.getText());
        });
    }

    @Test
    @DisplayName("Пустая выборка отображает нули и прочерк без NaN и исключений")
    void emptyFilterResultTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ui.query.setText("яяяя");
            assertEquals(0, ui.table.getRowCount());
            assertEquals("0 ₽", ui.amount.getText());
            assertEquals("Уникальных клиентов: 0", ui.unique.getText());
            for (var rank : ui.ranks) {
                assertEquals(" ", rank.getText());
            }
        });
    }

    @ParameterizedTest
    @DisplayName("Отклонение некорректных данных в форме UI и снятие ошибки после исправления")
    @CsvSource({
            "0, Анна1, ФИО",
            "1, 451, Серия паспорта",
            "2, 12345, Номер паспорта",
            "3, 450001, Код подразделения",
            "4, 89121234567, Телефон",
            "4, +7912123456, Телефон",
            "4, +79121234567, Телефон",
            "5, 2026-12-03, Дата",
            "5, 32.12.2026, Дата"
    })
    void negativeFormValidationUiTest(int fieldIndex, String badValue, String expectedFieldLabel) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            String[] valid = {"Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026"};
            for (int i = 0; i < valid.length; i++) {
                ui.formFields.get(i).setText(valid[i]);
            }

            String goodValue = ui.formFields.get(fieldIndex).getText();
            ui.formFields.get(fieldIndex).setText(badValue);
            ui.submit.doClick(0);

            assertTrue(ui.message.getText().contains(expectedFieldLabel),
                    "Ожидалось название поля '" + expectedFieldLabel + "', получено: " + ui.message.getText());
            assertEquals(0xbb2337, ui.message.getForeground().getRGB() & 0xffffff);
            assertEquals(12, ui.table.getRowCount());

            ui.formFields.get(fieldIndex).setText(goodValue);
            assertEquals(" ", ui.message.getText());
        });
    }

    @Test
    @DisplayName("Успешное оформление SIM-карты через форму UI")
    void successfulSubmitUiTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            String[] valid = {"Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026"};
            for (int i = 0; i < valid.length; i++) {
                ui.formFields.get(i).setText(valid[i]);
            }
            ui.plan.setSelectedItem(model.Tariff.OPTIMUM);
            ui.submit.doClick(0);

            assertEquals(13, ui.table.getRowCount());
            assertEquals("4517 012345", ui.table.getValueAt(12, 6));
            assertEquals("Добавлена запись № 13", ui.message.getText());
            assertEquals(0x147253, ui.message.getForeground().getRGB() & 0xffffff);
            assertEquals("Показано 13 из 13     Выручка: 9500 ₽     Средний чек: 730.77 ₽", ui.status.getText());
        });
    }
}
