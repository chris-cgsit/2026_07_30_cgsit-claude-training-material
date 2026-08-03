# seminar-api

Beispielprojekt der Claude-Code-Schulung — der **rote Faden über alle drei Tage**.

Ein kleiner Quarkus-Service, der einen Seminarkatalog und die zugehörigen Buchungen verwaltet.
Das Projekt ist **Übungsgegenstand**, kein Lehrmaterial: Es ist absichtlich klein genug, um es an
einem Vormittag zu überblicken, aber groß genug, dass man es nicht auf einen Blick erfasst.

## Fachlichkeit

- **Seminar** — Titel, Beschreibung, Start-/Enddatum, maximale Teilnehmerzahl, Preis in Euro
- **Buchung** — verweist auf ein Seminar, Name und E-Mail der teilnehmenden Person,
  Buchungszeitpunkt, Status (`RESERVED`, `CONFIRMED`, `CANCELLED`)
- **Kunde** — Name, E-Mail, optionale Firma, Anlagezeitpunkt. Wer bucht, wird automatisch
  angelegt; die E-Mail ist der fachliche Schlüssel — **je Mandant** eindeutig, nicht global.

Eine stornierte Buchung belegt keinen Platz mehr; alle anderen schon.

### Mandant

Jeder Datensatz gehört zu genau einem **Mandanten**. Der Mandant kommt aus dem Header
`X-Mandant`; fehlt er, gilt `cgs`. Alle Abfragen sind auf den Mandanten der Anfrage
eingeschränkt — ein fremder Datensatz antwortet mit **404**, nicht mit 403: dass es ihn gibt,
ist selbst schon eine Information.

```bash
curl -s -H 'X-Mandant: akademie' localhost:8080/api/seminare
```

Der Mandant ist die interessanteste Stelle des Projekts. Er zieht sich quer durch alle
Schichten, und genau solche Querschnitts-Regeln vergisst man beim Erweitern zuerst.
`MandantIsolationTest` hält die Regel fest — fünf Missbrauchsfälle mit umgekehrter Erwartung:
nicht „funktioniert es", sondern „bleibt es unerreichbar".

## Endpunkte

| Methode | Pfad                          | Beschreibung                                  |
|---------|-------------------------------|-----------------------------------------------|
| GET     | `/api/seminare`               | Katalog inkl. belegter und freier Plätze      |
| GET     | `/api/seminare/{id}`          | einzelnes Seminar                             |
| GET     | `/api/seminare/{id}/buchungen`| Buchungen eines Seminars                      |
| POST    | `/api/seminare`               | neues Seminar anlegen                         |
| GET     | `/api/buchungen`              | alle Buchungen                                |
| POST    | `/api/buchungen`              | Platz buchen (legt den Kunden bei Bedarf an)  |
| GET     | `/api/kunden`                 | Kundenliste inkl. Anzahl Buchungen            |
| GET     | `/api/kunden/{id}`            | einzelner Kunde                               |
| POST    | `/api/kunden`                 | Kunde anlegen                                 |

Alle Endpunkte lesen den Header `X-Mandant` (Default `cgs`).

## Aufbau

```
src/main/java/at/cgs/training/seminar/
  api/          REST-Ressourcen, DTOs (records), ExceptionMapper
  service/      Anwendungslogik (CDI)
  repository/   Panache-Repositories (jede Abfrage mandantengebunden)
  domain/       JPA-Entities
  mandant/      MandantContext — liest X-Mandant je Request
  bootstrap/    Seed-Daten beim Start
```

## Starten und testen

Voraussetzungen: **JDK 21** und **Maven 3.9+**. Keine Datenbank, kein Docker —
die Anwendung läuft gegen eine H2-Datenbank im Arbeitsspeicher.

> Beim **ersten** Lauf lädt Maven die Abhängigkeiten herunter und braucht dafür Internet.
> Danach läuft alles offline.

```bash
# Tests (JUnit 5 + RestAssured)
mvn test

# einzelner Test
mvn test -Dtest=BookingResourceTest

# Entwicklungsmodus mit Live-Reload auf http://localhost:8080
mvn quarkus:dev
```

Kurzer Rauchtest bei laufendem Dev-Modus:

```bash
curl -s localhost:8080/api/seminare | head -c 400

curl -s -H 'X-Mandant: akademie' localhost:8080/api/seminare

curl -s -X POST localhost:8080/api/buchungen \
  -H 'Content-Type: application/json' \
  -d '{"seminarId":1,"participantName":"Max Muster","participantEmail":"max@example.com"}'
```

## Seed-Daten

Beim Start legt `SeedDataInitializer` **zwei Mandanten** an: `cgs` mit vier Seminaren, acht
Buchungen und drei Kunden, dazu `akademie` mit einem eigenen Seminar und einem eigenen Kunden.
Der Kunde des zweiten Mandanten trägt absichtlich **dieselbe E-Mail-Adresse** wie einer bei
`cgs` — was über die Mandantengrenze leckt, wird damit sofort sichtbar. Angelegt wird nur, wenn die
Datenbank leer ist. Die Termine sind relativ zum heutigen Datum, das Beispiel veraltet also nicht.
Da H2 im Arbeitsspeicher läuft, ist nach jedem Neustart wieder der Ausgangszustand hergestellt.

## Hinweis für Teilnehmer:innen

Der Code ist funktionsfähig und die Tests sind grün — das heißt nicht, dass er fertig ist.
Mehrere Übungen im Kurs bestehen genau darin, mit Claude Code herauszufinden, was hier
fachlich, sicherheitstechnisch oder performancemäßig noch nicht stimmt. Nicht raten,
sondern nachsehen und belegen.
