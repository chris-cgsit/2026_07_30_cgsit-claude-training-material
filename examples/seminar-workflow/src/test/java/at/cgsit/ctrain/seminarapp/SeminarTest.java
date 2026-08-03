package at.cgsit.ctrain.seminarapp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SeminarTest {

    @Test
    void freiePlaetzeSindNieNegativ() {
        assertEquals(7, Seminar.freiePlaetze(10, 3));
        assertEquals(0, Seminar.freiePlaetze(10, 10));
        assertEquals(0, Seminar.freiePlaetze(10, 12));
    }

    @Test
    void istAusgebuchtAbVollerKapazitaet() {
        assertFalse(Seminar.istAusgebucht(10, 9));
        assertTrue(Seminar.istAusgebucht(10, 10));
        assertTrue(Seminar.istAusgebucht(10, 12));
    }
}
