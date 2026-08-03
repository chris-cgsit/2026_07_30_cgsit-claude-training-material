# legacy-playground

Ein gewachsenes Stück Java aus der Rechnungsabteilung eines Schulungsanbieters.
Es wird im Kurs für **Refactoring-, Test- und Security-Übungen** verwendet.

Das Modul hat keine Tests, keine Frameworks und keine Dokumentation außer dieser Datei.
Diese Datei beschreibt, **was die Software fachlich leisten soll** — nicht, wie gut sie das tut.

## Fachliche Anforderungen

### Rechnungspositionen

Eine Rechnung besteht aus Positionen. Jede Position ist eine Seminarbuchung mit Seminartitel,
Starttermin, Teilnehmerzahl und Einzelpreis. Stornierte Positionen werden auf der Rechnung
ausgewiesen, aber nicht verrechnet.

### Rabatte

Auf den Positionsbetrag (Einzelpreis × Teilnehmerzahl) werden gewährt:

| Regel            | Bedingung                          | Rabatt |
|------------------|------------------------------------|--------|
| Mengenrabatt     | ab 3 Teilnehmer:innen              | 5 %    |
|                  | ab 5 Teilnehmer:innen              | 10 %   |
|                  | ab 10 Teilnehmer:innen             | 15 %   |
| Frühbucher       | Seminarstart ≥ 60 Tage entfernt    | 5 %    |
|                  | Seminarstart ≥ 90 Tage entfernt    | 7 %    |

Zusätzlich auf die gesamte Rechnung, abhängig von der Kundenklasse:

| Kundenklasse  | Rabatt |
|---------------|--------|
| `STANDARD`    | 0 %    |
| `PARTNER`     | 3 %    |
| `KEY_ACCOUNT` | 8 %    |

Kunden mit einem Vorjahresumsatz über 20.000 EUR erhalten 2 % Treuerabatt.

**Der Gesamtrabatt einer Rechnung ist mit 25 % des Nettobetrags gedeckelt.**

### Umsatzsteuer

20 % auf den rabattierten Nettobetrag. Bei Kunden außerhalb Österreichs mit gültiger
UID-Nummer wird keine Umsatzsteuer verrechnet (Reverse Charge), und die Rechnung trägt
den entsprechenden Hinweis.

### Zahlungsziel und Skonto

| Kundenklasse  | Zahlungsziel |
|---------------|--------------|
| `STANDARD`    | 14 Tage      |
| `PARTNER`     | 30 Tage      |
| `KEY_ACCOUNT` | 45 Tage      |

Bei Zahlung innerhalb von 8 Tagen ab Rechnungsdatum werden 2 % Skonto gewährt.

### Mahnwesen

Gemessen ab Fälligkeitsdatum:

| Verzug     | Mahnstufe | Spesen | Verzugszinsen |
|------------|-----------|--------|---------------|
| ab 14 Tage | 1         | 0 EUR  | –             |
| ab 30 Tage | 2         | 10 EUR | –             |
| ab 45 Tage | 3         | 25 EUR | 4 % p. a.     |

Zu jeder Mahnstufe gehört ein Mahntext mit der offenen Gesamtforderung.

### Stammdaten und Ausgabe

Kundenname, Kundenklasse, UID, Land und Vorjahresumsatz kommen aus der Kundendatenbank.
Ist die Datenbank nicht erreichbar, arbeitet das Programm mit einem hinterlegten Datenbestand
weiter, damit die Rechnungsläufe nicht stehen bleiben.

Ausgegeben werden: ein Rechnungsbeleg je Rechnung, eine Sammelauswertung
(Umsatz, offener Betrag, Anzahl Mahnungen) und ein CSV-Export für die Buchhaltung.
Exportierte Rechnungen werden in der Datenbank als exportiert markiert.

## Starten

Voraussetzungen: **JDK 21**, **Maven 3.9+**. Keine Datenbank nötig.

> Beim ersten Lauf lädt Maven die Build-Plugins herunter und braucht dafür Internet.

```bash
mvn package
java -jar target/legacy-playground-1.0.0-SNAPSHOT.jar
```

`Main` rechnet drei Beispielrechnungen zu einem festen Stichtag durch und gibt Belege,
Auswertung, Mahnungen und CSV aus.

## Arbeitsauftrag im Kurs

Verschaffen Sie sich mit Claude Code einen Überblick, bevor Sie irgendetwas ändern.
Die Aufgaben der jeweiligen Übung stehen im Übungsteil — nicht hier.
