package repository;

import model.SimSale;

import java.time.LocalDate;
import java.util.List;

import static test.TestAssert.*;

public final class SaleRepositoryTest {

    public static void runAll() {
        testAddAndDuplicatePhone();
        testIdAssignmentAndContainsPhone();
        testFilteredByTariffAndName();
        System.out.println("[OK] SaleRepositoryTest");
    }

    private static SimSale sampleSale(String name, String phone, String tariff, int price) {
        return new SimSale(LocalDate.of(2026, 12, 3), name, "4512", "123456", "450-001", phone, tariff, price);
    }

    public static void testAddAndDuplicatePhone() {
        SaleRepository repo = new SaleRepository();
        assertEquals(0, repo.size());

        SimSale s1 = sampleSale("Анна Смирнова", "+79121234567", "Безлим", 900);
        SimSale s2DuplicatePhone = sampleSale("Другой Клиент", "+79121234567", "Старт", 300);

        assertTrue(repo.add(s1));
        assertFalse(repo.add(s2DuplicatePhone));
        assertEquals(1, repo.size());
    }

    public static void testIdAssignmentAndContainsPhone() {
        SaleRepository repo = new SaleRepository();
        SimSale s1 = sampleSale("Анна Смирнова", "+79121234567", "Безлим", 900);
        SimSale s2 = sampleSale("Иван Петров", "+79121234568", "Старт", 300);

        assertFalse(repo.containsPhone("+79121234567"));
        repo.add(s1);
        repo.add(s2);

        assertTrue(repo.containsPhone("+79121234567"));
        assertTrue(repo.containsPhone("+79121234568"));
        assertFalse(repo.containsPhone("+79000000000"));

        assertEquals(1, repo.id(s1));
        assertEquals(2, repo.id(s2));
    }

    public static void testFilteredByTariffAndName() {
        SaleRepository repo = new SaleRepository();
        repo.add(sampleSale("Анна Смирнова", "+79121234567", "Безлим", 900));
        repo.add(sampleSale("Иван Петров", "+79121234568", "Старт", 300));
        repo.add(sampleSale("Анна Иванова", "+79121234569", "Старт", 300));

        assertEquals(3, repo.filtered("Все", "").size());
        assertEquals(3, repo.filtered("Все", null).size());
        assertEquals(2, repo.filtered("Старт", "").size());
        assertEquals(2, repo.filtered("Все", "АННА").size());
        assertEquals(1, repo.filtered("Старт", "анна").size());

        List<SimSale> empty = repo.filtered("Премиум", "яяяя");
        assertTrue(empty.isEmpty());
    }

    public static void main(String[] args) {
        runAll();
    }
}
