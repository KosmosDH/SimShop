package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TariffTest {

    @Test
    void pricesAndLabels() {
        assertEquals(4, Tariff.values().length);
        assertEquals(300, Tariff.START.price());
        assertEquals(500, Tariff.OPTIMUM.price());
        assertEquals(900, Tariff.UNLIMITED.price());
        assertEquals(1500, Tariff.PREMIUM.price());

        assertEquals("Старт", Tariff.START.toString());
        assertEquals("Оптимум", Tariff.OPTIMUM.toString());
        assertEquals("Безлим", Tariff.UNLIMITED.toString());
        assertEquals("Премиум", Tariff.PREMIUM.toString());
    }

    @Test
    void fromLabelFindsTariffOrReturnsNull() {
        for (Tariff tariff : Tariff.values()) {
            assertSame(tariff, Tariff.fromLabel(tariff.toString()));
        }
        assertNull(Tariff.fromLabel("Неизвестный"));
        assertNull(Tariff.fromLabel("старт"));
        assertNull(Tariff.fromLabel(null));
    }
}
