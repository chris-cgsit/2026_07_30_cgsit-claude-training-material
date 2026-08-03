package at.cgsit.ctrain.seminarapp;

public class Seminar {

    public static int freiePlaetze(int kapazitaet, int gebucht) {
        return Math.max(0, kapazitaet - gebucht);
    }

    public static boolean istAusgebucht(int kapazitaet, int gebucht) {
        return freiePlaetze(kapazitaet, gebucht) == 0;
    }
}
