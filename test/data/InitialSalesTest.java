package data;

import model.SaleEntry;
import model.Tariff;
import org.junit.jupiter.api.Test;
import repository.SaleRepository;
import service.SaleRegistrationService;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InitialSalesTest {

    private static List<SaleEntry> load() {
        SaleRepository repo = new repository.InMemorySaleRepository();
        InitialSales.loadInto(new SaleRegistrationService(repo));
        return repo.findAll();
    }

    @Test
    void loadsTwelveRecordsInSeedOrder() {
        List<SaleEntry> all = load();
        assertEquals(12, all.size());

        SaleEntry first = all.getFirst();
        assertEquals(1, first.number());
        assertEquals("Анна Смирнова", first.sale().fullName());
        assertEquals(LocalDate.of(2026, 12, 3), first.sale().date());
        assertEquals("+79121234567", first.sale().phone());
        assertEquals(Tariff.UNLIMITED.toString(), first.sale().tariff());
        assertEquals(900, first.sale().price());

        SaleEntry last = all.getLast();
        assertEquals(12, last.number());
        assertEquals("Артём Новиков", last.sale().fullName());
        assertEquals("+79811112234", last.sale().phone());
        assertEquals(Tariff.UNLIMITED.toString(), last.sale().tariff());
    }

    @Test
    void allPhonesAreUnique() {
        List<SaleEntry> all = load();
        assertEquals(all.size(), new HashSet<>(all.stream().map(e -> e.sale().phone()).toList()).size());
    }

    @Test
    void priceAlwaysMatchesTariff() {
        for (SaleEntry entry : load()) {
            assertEquals(Tariff.fromLabel(entry.sale().tariff()).price(), entry.sale().price());
        }
    }

    @Test
    void containsRepeatClientsWithTheSamePassport() {
        List<SaleEntry> all = load();
        long uniquePassports = all.stream()
                .map(e -> e.sale().passportSeries() + " " + e.sale().passportNumber())
                .distinct().count();
        assertEquals(9, uniquePassports);
    }
}
