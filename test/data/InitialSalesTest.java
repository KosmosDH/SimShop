package data;

import model.SimSale;
import repository.SaleRepository;
import service.SaleRegistrationService;

import java.util.List;

import static test.TestAssert.*;

public final class InitialSalesTest {

    public static void runAll() {
        testLoadIntoLoads12SeedRecords();
        System.out.println("[OK] InitialSalesTest");
    }

    public static void testLoadIntoLoads12SeedRecords() {
        SaleRepository repo = new SaleRepository();
        SaleRegistrationService registration = new SaleRegistrationService(repo);

        InitialSales.loadInto(registration);

        assertEquals(12, repo.size());
        assertTrue(repo.containsPhone("+79121234567"));
        assertTrue(repo.containsPhone("+79811112234"));

        List<SimSale> all = repo.filtered("Все", "");
        assertEquals("Анна Смирнова", all.getFirst().fullName());
        assertEquals("Артём Новиков", all.getLast().fullName());
    }

    public static void main(String[] args) {
        runAll();
    }
}
