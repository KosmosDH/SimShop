package repository;

import model.SaleEntry;
import model.SimSale;
import model.Tariff;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SaleRepositoryTest {

    private static SimSale sale(String name, String phone, Tariff tariff) {
        return new SimSale(LocalDate.of(2026, 12, 3), name, "4512", "123456", "450-001",
                phone, tariff.toString(), tariff.price());
    }

    @Test
    void newRepositoryIsEmpty() {
        SaleRepository repo = new repository.InMemorySaleRepository();
        assertTrue(repo.findAll().isEmpty());
        assertFalse(repo.containsPhone("+79121234567"));
    }

    @Test
    void addAssignsConsecutiveNumbers() {
        SaleRepository repo = new repository.InMemorySaleRepository();
        SimSale first = sale("Анна Смирнова", "+79121234567", Tariff.UNLIMITED);
        SimSale second = sale("Иван Петров", "+79121234568", Tariff.START);

        Optional<SaleEntry> e1 = repo.add(first);
        Optional<SaleEntry> e2 = repo.add(second);

        assertTrue(e1.isPresent());
        assertTrue(e2.isPresent());
        assertEquals(1, e1.get().number());
        assertEquals(2, e2.get().number());
        assertSame(first, e1.get().sale());
        assertSame(second, e2.get().sale());
    }

    @Test
    void duplicatePhoneIsRejectedAndNumberingIsNotAffected() {
        SaleRepository repo = new repository.InMemorySaleRepository();
        repo.add(sale("Анна Смирнова", "+79121234567", Tariff.UNLIMITED));

        Optional<SaleEntry> duplicate = repo.add(sale("Другой Клиент", "+79121234567", Tariff.START));
        assertTrue(duplicate.isEmpty());
        assertEquals(1, repo.findAll().size());
        assertEquals("Анна Смирнова", repo.findAll().getFirst().sale().fullName(), "старая запись не затёрта");

        Optional<SaleEntry> next = repo.add(sale("Иван Петров", "+79121234568", Tariff.START));
        assertEquals(2, next.orElseThrow().number());
    }

    @Test
    void containsPhoneChecksExactString() {
        SaleRepository repo = new repository.InMemorySaleRepository();
        repo.add(sale("Анна Смирнова", "+79121234567", Tariff.UNLIMITED));
        assertTrue(repo.containsPhone("+79121234567"));
        assertFalse(repo.containsPhone("+79121234568"));
        assertFalse(repo.containsPhone(""));
    }

    @Test
    void findAllKeepsInsertionOrder() {
        SaleRepository repo = new repository.InMemorySaleRepository();
        repo.add(sale("Первый Клиент", "+79000000003", Tariff.START));
        repo.add(sale("Второй Клиент", "+79000000001", Tariff.START));
        repo.add(sale("Третий Клиент", "+79000000002", Tariff.START));

        List<String> names = repo.findAll().stream().map(e -> e.sale().fullName()).toList();
        assertEquals(List.of("Первый Клиент", "Второй Клиент", "Третий Клиент"), names);
    }

    @Test
    void findAllReturnsIndependentUnmodifiableSnapshot() {
        SaleRepository repo = new repository.InMemorySaleRepository();
        repo.add(sale("Анна Смирнова", "+79121234567", Tariff.UNLIMITED));
        List<SaleEntry> snapshot = repo.findAll();

        repo.add(sale("Иван Петров", "+79121234568", Tariff.START));

        assertEquals(1, snapshot.size());
        assertEquals(2, repo.findAll().size());
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
    }
}
