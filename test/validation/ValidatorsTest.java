package validation;

import static test.TestAssert.*;

public final class ValidatorsTest {

    public static void runAll() {
        testValidFullName();
        testInvalidFullName();
        testPassportSeries();
        testPassportNumber();
        testDepartmentCode();
        testPhone();
        testDate();
        System.out.println("[OK] ValidatorsTest");
    }

    public static void testValidFullName() {
        String[] valid = {
                "Егор Орлов",
                "Анна Смирнова",
                "Анна-Мария Орлова",
                "Иван Иванов Иванович",
                "Жан-Клод Ван-Дамм"
        };
        for (String name : valid) {
            assertTrue(Validators.isValidFullName(name), "Должно быть валидно: " + name);
        }
    }

    public static void testInvalidFullName() {
        String[] invalid = {
                null, "", "   ", "Анна", "Анна1", "Егор Орлов2",
                "Анна_Смирнова", "-Анна Смирнова", "Анна Смирнова-"
        };
        for (String name : invalid) {
            assertFalse(Validators.isValidFullName(name), "Не должно быть валидно: " + name);
        }
    }

    public static void testPassportSeries() {
        assertTrue(Validators.isValidPassportSeries("4517"));
        assertTrue(Validators.isValidPassportSeries("0000"));
        assertFalse(Validators.isValidPassportSeries(null));
        assertFalse(Validators.isValidPassportSeries(""));
        assertFalse(Validators.isValidPassportSeries("451"));
        assertFalse(Validators.isValidPassportSeries("45178"));
        assertFalse(Validators.isValidPassportSeries("45a7"));
    }

    public static void testPassportNumber() {
        assertTrue(Validators.isValidPassportNumber("012345"));
        assertTrue(Validators.isValidPassportNumber("123456"));
        assertFalse(Validators.isValidPassportNumber(null));
        assertFalse(Validators.isValidPassportNumber(""));
        assertFalse(Validators.isValidPassportNumber("12345"));
        assertFalse(Validators.isValidPassportNumber("1234567"));
        assertFalse(Validators.isValidPassportNumber("12345a"));
    }

    public static void testDepartmentCode() {
        assertTrue(Validators.isValidDepartmentCode("450-010"));
        assertTrue(Validators.isValidDepartmentCode("000-000"));
        assertFalse(Validators.isValidDepartmentCode(null));
        assertFalse(Validators.isValidDepartmentCode(""));
        assertFalse(Validators.isValidDepartmentCode("450001"));
        assertFalse(Validators.isValidDepartmentCode("45-0010"));
        assertFalse(Validators.isValidDepartmentCode("450-01"));
        assertFalse(Validators.isValidDepartmentCode("450-0100"));
        assertFalse(Validators.isValidDepartmentCode("abc-def"));
    }

    public static void testPhone() {
        assertTrue(Validators.isValidPhone("+79812223344"));
        assertTrue(Validators.isValidPhone("+79121234567"));
        assertTrue(Validators.isValidPhone("+12345678901"));
        assertTrue(Validators.isValidPhone("+447911123456"));
        assertTrue(Validators.isValidPhone("+12"));

        assertFalse(Validators.isValidPhone(null));
        assertFalse(Validators.isValidPhone(""));
        assertFalse(Validators.isValidPhone("89121234567"));
        assertFalse(Validators.isValidPhone("79121234567"));
        assertFalse(Validators.isValidPhone("+7912123456"));
        assertFalse(Validators.isValidPhone("+791212345678"));
        assertFalse(Validators.isValidPhone("+0123456789"));
        assertFalse(Validators.isValidPhone("+1"));
        assertFalse(Validators.isValidPhone("+1234567890123456"));
        assertFalse(Validators.isValidPhone("+7 912 123 45 67"));
        assertFalse(Validators.isValidPhone("+7(912)1234567"));
        assertFalse(Validators.isValidPhone("+7912123456a"));
    }

    public static void testDate() {
        assertTrue(Validators.isValidDate("03.12.2026"));
        assertTrue(Validators.isValidDate("29.02.2024"));
        assertTrue(Validators.isValidDate("31.01.2026"));

        assertFalse(Validators.isValidDate(null));
        assertFalse(Validators.isValidDate(""));
        assertFalse(Validators.isValidDate("2026-12-03"));
        assertFalse(Validators.isValidDate("3.12.2026"));
        assertFalse(Validators.isValidDate("32.12.2026"));
        assertFalse(Validators.isValidDate("31.04.2026"));
        assertFalse(Validators.isValidDate("29.02.2026"));
        assertFalse(Validators.isValidDate("00.12.2026"));
        assertFalse(Validators.isValidDate("03.13.2026"));
    }

    public static void main(String[] args) {
        runAll();
    }
}
