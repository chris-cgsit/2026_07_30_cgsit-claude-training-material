---
name: surveying-test-gaps
description: Erhebt, welche oeffentlichen Methoden dieses Repositories keinen Test haben. Zu benutzen bei Fragen nach Testabdeckung oder Testluecken.
context: fork
agent: Explore
---

# Testluecken erheben

1. Sammle alle oeffentlichen Methoden unter `src/main/java/`.
2. Suche unter `src/test/` nach Tests, die sie aufrufen.
3. Gib zwei Listen aus: "hat einen Test" und "hat keinen Test".
4. Wenn es kein `src/test/`-Verzeichnis gibt, sag das in einem Satz und liste alle
   oeffentlichen Methoden als ungetestet auf.

Antworte nur mit diesen Listen.

Dieser Skill setzt `background` nicht und laeuft deshalb im Hintergrund: das Ergebnis
kommt als Benachrichtigung, nicht im ausloesenden Zug.
