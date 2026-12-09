package validation;

import org.junit.jupiter.api.Test;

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

    @Test
    void validPhones() {
        String[] valid = {
                "+79812223344", "+79121234567", "+12345678901", "+447911123456", "+12",
                "89121234567", "79121234567", "9121234567",
                "+7 912 123 45 67", "8 (912) 123-45-67", "+7(912)1234567", "+44 7911 123456",
                "  +79121234567  "
        };
        for (String phone : valid) {
            assertTrue(Validators.isValidPhone(phone), "Должно быть валидно: " + phone);
        }
    }

    @Test
    void invalidPhones() {
        String[] invalid = {
                null, "", " ", "+", "+1", "+0123456789", "+7912123456", "+791212345678",
                "+1234567890123456", "+7912123456a", "89121234", "12345678901", "+7-", "++79121234567"
        };
        for (String phone : invalid) {
            assertFalse(Validators.isValidPhone(phone), "Не должно быть валидно: " + phone);
        }
    }

    @Test
    void normalizePhoneProducesInternationalFormat() {
        assertEquals("+79121234567", Validators.normalizePhone("+79121234567"));
        assertEquals("+79121234567", Validators.normalizePhone("89121234567"));
        assertEquals("+79121234567", Validators.normalizePhone("79121234567"));
        assertEquals("+79121234567", Validators.normalizePhone("9121234567"));
        assertEquals("+79121234567", Validators.normalizePhone("8 (912) 123-45-67"));
        assertEquals("+79121234567", Validators.normalizePhone("+7 912 123 45 67"));
        assertEquals("+79121234567", Validators.normalizePhone("+7 912 123 45 67"));
        assertEquals("+447911123456", Validators.normalizePhone("+44 7911 123456"));
        assertNull(Validators.normalizePhone("+7912123456"));
        assertNull(Validators.normalizePhone("abc"));
        assertNull(Validators.normalizePhone(null));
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
