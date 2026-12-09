package model;
import validation.Validators;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Модульные тесты валидаторов (Validators)")
class ValidatorsTest {

    @ParameterizedTest
    @DisplayName("Корректные значения ФИО")
    @ValueSource(strings = {
            "Егор Орлов",
            "Анна Смирнова",
            "Анна-Мария Орлова",
            "Иван Иванов Иванович",
            "Жан-Клод Ван-Дамм"
    })
    void validFullNameTest(String fullName) {
        assertTrue(Validators.isValidFullName(fullName));
    }

    @ParameterizedTest
    @DisplayName("Некорректные значения ФИО (одно слово, цифры, спецсимволы, пусто)")
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "Анна",
            "Анна1",
            "Егор Орлов2",
            "Анна_Смирнова",
            "-Анна Смирнова",
            "Анна Смирнова-"
    })
    void invalidFullNameTest(String fullName) {
        assertFalse(Validators.isValidFullName(fullName));
    }

    @ParameterizedTest
    @DisplayName("Проверка серии паспорта (ровно 4 цифры)")
    @CsvSource({
            "4517, true",
            "0000, true",
            "451, false",
            "45178, false",
            "45a7, false",
            "'', false"
    })
    void passportSeriesTest(String series, boolean expected) {
        assertEquals(expected, Validators.isValidPassportSeries(series));
    }

    @Test
    @DisplayName("Серия паспорта == null")
    void passportSeriesNullTest() {
        assertFalse(Validators.isValidPassportSeries(null));
    }

    @ParameterizedTest
    @DisplayName("Проверка номера паспорта (ровно 6 цифр)")
    @CsvSource({
            "012345, true",
            "123456, true",
            "12345, false",
            "1234567, false",
            "12345a, false",
            "'', false"
    })
    void passportNumberTest(String number, boolean expected) {
        assertEquals(expected, Validators.isValidPassportNumber(number));
    }

    @Test
    @DisplayName("Номер паспорта == null")
    void passportNumberNullTest() {
        assertFalse(Validators.isValidPassportNumber(null));
    }

    @ParameterizedTest
    @DisplayName("Проверка кода подразделения (формат 000-000)")
    @CsvSource({
            "450-010, true",
            "000-000, true",
            "450001, false",
            "45-0010, false",
            "450-01, false",
            "450-0100, false",
            "abc-def, false",
            "'', false"
    })
    void departmentCodeTest(String code, boolean expected) {
        assertEquals(expected, Validators.isValidDepartmentCode(code));
    }

    @Test
    @DisplayName("Код подразделения == null")
    void departmentCodeNullTest() {
        assertFalse(Validators.isValidDepartmentCode(null));
    }

    @ParameterizedTest
    @DisplayName("Проверка номера телефона (+7 и 10 цифр)")
    @CsvSource({
            "+79812223344, true",
            "+79121234567, true",
            "89121234567, true",
            "+7912123456, false",
            "+791212345678, false",
            "79121234567, true",
            "+7 912 123 45 67, true",
            "+7912123456a, false",
            "'', false"
    })
    void phoneTest(String phone, boolean expected) {
        assertEquals(expected, Validators.isValidPhone(phone));
    }

    @Test
    @DisplayName("Телефон == null")
    void phoneNullTest() {
        assertFalse(Validators.isValidPhone(null));
    }

    @ParameterizedTest
    @DisplayName("Проверка даты (строгий формат ДД.ММ.ГГГГ и календарная корректность)")
    @CsvSource({
            "03.12.2026, true",
            "29.02.2024, true",
            "31.01.2026, true",
            "2026-12-03, false",
            "3.12.2026, false",
            "32.12.2026, false",
            "31.04.2026, false",
            "29.02.2026, false",
            "00.12.2026, false",
            "03.13.2026, false",
            "'', false"
    })
    void dateTest(String date, boolean expected) {
        assertEquals(expected, Validators.isValidDate(date));
    }

    @Test
    @DisplayName("Дата == null")
    void dateNullTest() {
        assertFalse(Validators.isValidDate(null));
    }
}
