package validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import model.PhoneNumbers;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorsTest {

    @Test
    void validFullNames() {
        String[] valid = {
                "Егор Орлов",
                "Анна-Мария Орлова",
                "Иван Иванов Иванович",
                "Жан-Клод Ван-Дамм",
                "John Smith",
                "Анна  Смирнова"
        };
        for (String name : valid) {
            assertTrue(Validators.isValidFullName(name), "Должно быть валидно: " + name);
        }
    }

    @Test
    void invalidFullNames() {
        String[] invalid = {
                null, "", "   ", "Анна", "Анна1", "Егор Орлов2", "Анна_Смирнова",
                "-Анна Смирнова", "Анна Смирнова-", "Анна--Мария Орлова",
                " Анна Смирнова", "Анна Смирнова "
        };
        for (String name : invalid) {
            assertFalse(Validators.isValidFullName(name), "Не должно быть валидно: " + name);
        }
    }

    @Test
    void passportSeries() {
        assertTrue(Validators.isValidPassportSeries("4517"));
        assertTrue(Validators.isValidPassportSeries("0000"));
        for (String bad : new String[]{null, "", "451", "45178", "45a7", " 4517"}) {
            assertFalse(Validators.isValidPassportSeries(bad), "Не должно быть валидно: " + bad);
        }
    }

    @Test
    void passportNumber() {
        assertTrue(Validators.isValidPassportNumber("012345"));
        assertTrue(Validators.isValidPassportNumber("123456"));
        for (String bad : new String[]{null, "", "12345", "1234567", "12345a"}) {
            assertFalse(Validators.isValidPassportNumber(bad), "Не должно быть валидно: " + bad);
        }
    }

    @Test
    void departmentCode() {
        assertTrue(Validators.isValidDepartmentCode("450-010"));
        assertTrue(Validators.isValidDepartmentCode("000-000"));
        for (String bad : new String[]{null, "", "450001", "45-0010", "450-01", "450-0100", "abc-def"}) {
            assertFalse(Validators.isValidDepartmentCode(bad), "Не должно быть валидно: " + bad);
        }
    }

    @ParameterizedTest
    @CsvSource({
            "+79812223344, +79812223344",
            "+70000000000, +70000000000",
            "89121234567, +79121234567",
            "8 (912) 123-45-67, +79121234567",
            "+7(912)1234567, +79121234567",
            "'  +7 912 123‑45‑67  ', +79121234567",
            "+1 (202) 555-0123, +12025550123",
            "00 44 20 7946 0958, +442079460958",
            "+33 1.23.45.67.89, +33123456789",
            "+49 30 123456, +4930123456",
            "+123456789012345, +123456789012345"
    })
    void validPhones(String input, String canonical) {
        assertTrue(Validators.isValidPhone(input));
        assertEquals(canonical, PhoneNumbers.normalize(input));
        assertEquals(canonical, PhoneNumbers.normalize(canonical));
    }

    @ParameterizedTest
    @CsvSource({"79121234567", "9121234567", "(912) 123-45-67"})
    void russianNumbersRequireEightOrPlusSeven(String input) {
        assertFalse(Validators.isValidPhone(input));
        assertNull(PhoneNumbers.normalize(input));
    }

    @Test
    void invalidPhones() {
        String[] invalid = {
            null, "", " ", "+", "+1", "+7912123456", "+791212345678",
            "+7912123456a", "+12", "123456789", "+0123456789", "00044123456789",
            "007912123456", "0079121234567", "8123456789", "44 20 7946 0958",
            "+1234567890123456", "44+7911123456", "12345678901",
            "+7 (912 123-45-67", "+7 912)1234567", "+7 () 9121234567", "8 ((912))1234567",
            "+7 912--123-45-67", "-89121234567", "+79121234567-", "+44 20/7946/0958",
            "+44 20 7946 0958 ext. 1", "1-".repeat(10_000) + "1",
            "++79121234567", "+79121234567\n", "+79121234567\r\n"
        };
        for (String phone : invalid) assertFalse(Validators.isValidPhone(phone), String.valueOf(phone));
    }

    @Test
    void dates() {
        for (String ok : new String[]{"03.12.2026", "29.02.2024", "31.01.2026"}) {
            assertTrue(Validators.isValidDate(ok), "Должно быть валидно: " + ok);
        }
        String[] bad = {
                null, "", "2026-12-03", "3.12.2026", "32.12.2026", "31.04.2026",
                "29.02.2026", "00.12.2026", "03.13.2026", "01.01.0000", "03.12.26"
        };
        for (String date : bad) {
            assertFalse(Validators.isValidDate(date), "Не должно быть валидно: " + date);
        }
    }
}
