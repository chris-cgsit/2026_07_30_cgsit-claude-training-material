# vendor/ — lokal bereitgestellte Bibliotheken

Bis 2026-08-03 kamen diese Dateien von fremden CDNs. Sie liegen jetzt im Repo, damit die
Folien **ohne Internet** laufen: als Foliensatz im Teilnehmer-Repo, und im Kursraum, falls
das WLAN oder eine Firewall den Weg nach draußen versperrt. Nebeneffekt: Die Browser der
Teilnehmer:innen sprechen mit keinem Drittanbieter mehr.

Es gibt **keinen Paketmanager** hier. Wer eine Version wechselt, holt die Dateien von Hand
und trägt es hier ein.

| Verzeichnis | Version | Quelle |
|---|---|---|
| `reveal.js-5.1.0/` | 5.1.0 | `https://cdnjs.cloudflare.com/ajax/libs/reveal.js/5.1.0/` |
| `line-awesome-1.3.0/` | 1.3.0 | `https://maxst.icons8.com/vue-static/landings/line-awesome/line-awesome/1.3.0/` |
| `mermaid-11.16.0/` | 11.16.0 | npm-Paket `mermaid@11.16.0`, daraus `dist/mermaid.min.js` |

**Die Verzeichnisstruktur entspricht der des jeweiligen CDN.** Das ist Absicht: In den
Vorlagen wird nur das Präfix getauscht, und die internen Verweise stimmen von selbst — die
Line-Awesome-CSS zeigt auf `../fonts/`, deshalb liegen `css/` und `fonts/` nebeneinander.

## Zwei bewusste Abweichungen vom Original

1. **Line Awesome nur als `woff2`.** Die CSS wurde gekürzt: `eot`, `woff`, `ttf` und `svg`
   bedienen Browser, die dieser Kurs nicht voraussetzt, und kosteten 830 statt 189 KB.
   Der Grund steht als Kommentar im Kopf der CSS.
2. **Mermaid als UMD-Einzeldatei statt als ES-Modul.** Der Modul-Build besteht aus über 200
   Chunk-Dateien, und ES-Module blockiert der Browser unter `file://` grundsätzlich — ein
   Foliensatz zum Doppelklicken wäre damit unmöglich. `mermaid.min.js` ist ein klassisches
   Skript und in sich vollständig.
   Es kostet 3,5 MB für **vier Diagramme in einem Deck**. Werden die in die `dg`-Grammatik
   übertragen (siehe `tasks/T-015`), fällt dieses Verzeichnis ersatzlos weg.
