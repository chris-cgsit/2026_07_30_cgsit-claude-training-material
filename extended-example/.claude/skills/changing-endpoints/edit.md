# Bestehenden Endpunkt aendern

1. Alle Aufrufer finden: mit Grep nach dem Methodennamen und nach dem Pfad suchen.
2. Pruefen, ob die Aenderung die Schnittstelle bricht. Bricht sie sie, sag das
   ausdruecklich, bevor du aenderst.
3. Aendern -- Signatur, Annotationen und Rueckgabetyp gemeinsam betrachten.
4. Die Fachlogik im `*Service` mitziehen, wenn sich die Bedeutung aendert.

Eine gebrochene Schnittstelle ohne Hinweis ist der schlimmere Fehler als eine
nicht durchgefuehrte Aenderung.
