package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Модульные тесты модели и статистики (SimShopModel)")
class SimShopModelTest {

    private SimShopModel model;

    @BeforeEach
    void setUp() {
        model = new SimShopModel();
    }

    @Test
    @DisplayName("Начальное состояние журнала: 12 записей и корректные ID")
    void initialStateTest() {
        assertEquals(12, model.size());
        List<SimSale> all = model.filtered("Все", "");
        assertEquals(12, all.size());
        assertEquals(1, model.id(all.getFirst()));
        assertEquals(12, model.id(all.getLast()));
    }

    @ParameterizedTest
    @DisplayName("Контрольная таблица статистики по фильтрам")
    @CsvSource({
            "Все, '', 12, 9000, 750.00, 4, 8, 6, 11",
            "Безлим, '', 4, 3600, 900.00, 2, 3, 2, 4",
            "Все, анна, 2, 2400, 1200.00, 1, 1, 1, 2",
            "Старт, '', 3, 900, 300.00, 1, 2, 1, 2",
            "Безлим, АННА, 1, 900, 900.00, 1, 1, 1, 1",
            "Все, яяяя, 0, 0, —, 0, 0, 0, 0"
    })
    void controlTableStatisticsTest(String tariff, String query,
                                    int expectedCount, int expectedRevenue, String expectedAvg,
                                    int expectedDay, int expectedWeek, int expectedMonth, int expectedYear) {
        List<SimSale> rows = model.filtered(tariff, query);

        assertEquals(expectedCount, rows.size());
        assertEquals(expectedRevenue, model.revenue(rows));
        assertEquals(expectedAvg, model.average(rows));
        assertEquals(expectedDay, model.countPeriod(rows, "День"));
        assertEquals(expectedWeek, model.countPeriod(rows, "Неделя"));
        assertEquals(expectedMonth, model.countPeriod(rows, "Месяц"));
        assertEquals(expectedYear, model.countPeriod(rows, "Год"));
    }

    @ParameterizedTest
    @DisplayName("Выручка по выбранному тарифу без фильтров")
    @CsvSource({
            "Старт, 900",
            "Оптимум, 1500",
            "Безлим, 3600",
            "Премиум, 3000"
    })
    void revenueByTariffTest(String tariff, int expectedSum) {
        List<SimSale> all = model.filtered("Все", "");
        assertEquals(expectedSum, model.revenueByTariff(all, tariff));
    }

    @Test
    @DisplayName("Топ-3 тарифов и уникальные клиенты (без фильтров, при поиске 'анна' и на пустой выборке)")
    void top3AndUniqueClientsTest() {
        List<SimSale> all = model.filtered("Все", "");
        assertEquals(List.of("Безлим — 4", "Оптимум — 3", "Старт — 3"), model.top3(all));
        assertEquals(9, model.uniqueClients(all));

        List<SimSale> anna = model.filtered("Все", "анна");
        assertEquals(List.of("Безлим — 1", "Премиум — 1"), model.top3(anna));
        assertEquals(1, model.uniqueClients(anna));

        List<SimSale> empty = model.filtered("Все", "яяяя");
        assertTrue(model.top3(empty).isEmpty());
        assertEquals(0, model.uniqueClients(empty));
        assertEquals("—", model.average(empty));
    }

    @Test
    @DisplayName("Успешное добавление новой записи и пересчёт контрольных показателей")
    void successfulAddTest() {
        String error = model.tryAdd(
                "Егор Орлов", "4517", "012345", "450-010",
                "+79812223344", "03.12.2026", "Оптимум"
        );

        assertNull(error);
        assertEquals(13, model.size());

        List<SimSale> all = model.filtered("Все", "");
        SimSale added = all.getLast();
        assertEquals(13, model.id(added));
        assertEquals("Егор Орлов", added.fullName());
        assertEquals(500, added.price());

        assertEquals(9500, model.revenue(all));
        assertEquals("730.77", model.average(all));
        assertEquals(5, model.countPeriod(all, "День"));
        assertEquals(9, model.countPeriod(all, "Неделя"));
        assertEquals(7, model.countPeriod(all, "Месяц"));
        assertEquals(12, model.countPeriod(all, "Год"));
        assertEquals(10, model.uniqueClients(all));
    }

    @Test
    @DisplayName("Отклонение дубликата номера телефона")
    void duplicatePhoneRejectionTest() {
        String error = model.tryAdd(
                "Егор Орлов", "4517", "012345", "450-010",
                "+79121234567", "03.12.2026", "Оптимум"
        );

        assertNotNull(error);
        assertTrue(error.contains("Телефон"));
        assertEquals(12, model.size());
    }

    @ParameterizedTest
    @DisplayName("Отклонение некорректных данных формы с указанием названия поля")
    @MethodSource("invalidFormArgs")
    void invalidFormInputsTest(String fullName, String series, String number, String code,
                               String phone, String date, String tariff, String expectedField) {
        String error = model.tryAdd(fullName, series, number, code, phone, date, tariff);

        assertNotNull(error);
        assertTrue(error.contains(expectedField),
                "Ожидалось упоминание поля '" + expectedField + "', но получено: " + error);
        assertEquals(12, model.size());
    }

    static Stream<Arguments> invalidFormArgs() {
        return Stream.of(
                Arguments.of("Анна1", "4517", "012345", "450-010", "+79812223344", "03.12.2026", "Оптимум", "ФИО"),
                Arguments.of("Егор Орлов", "451", "012345", "450-010", "+79812223344", "03.12.2026", "Оптимум", "Серия паспорта"),
                Arguments.of("Егор Орлов", "4517", "12345", "450-010", "+79812223344", "03.12.2026", "Оптимум", "Номер паспорта"),
                Arguments.of("Егор Орлов", "4517", "012345", "450001", "+79812223344", "03.12.2026", "Оптимум", "Код подразделения"),
                Arguments.of("Егор Орлов", "4517", "012345", "450-010", "89121234567", "03.12.2026", "Оптимум", "Телефон"),
                Arguments.of("Егор Орлов", "4517", "012345", "450-010", "+7912123456", "03.12.2026", "Оптимум", "Телефон"),
                Arguments.of("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "2026-12-03", "Оптимум", "Дата"),
                Arguments.of("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "32.12.2026", "Оптимум", "Дата"),
                Arguments.of("Егор Орлов", "4517", "012345", "450-010", "+79812223344", "03.12.2026", "Несуществующий", "Тариф")
        );
    }
}
