# Neuen Endpunkt anlegen

1. Methode in der passenden `*Resource.java` ergaenzen. Gibt es keine passende
   Resource-Klasse, lege eine an: ein `@Path` pro fachlichem Sammelbegriff.
2. Die HTTP-Methodenannotation setzen (`@GET`, `@POST`, `@PUT`, `@DELETE`).
3. Bei schreibenden Methoden `@Consumes(MediaType.APPLICATION_JSON)` ergaenzen.
4. Die Fachlogik in den zugehoerigen `*Service` legen, nicht in die Resource.
   Die Resource ruft auf und uebersetzt in eine `Response`.
5. Bei einer Neuanlage `Response.Status.CREATED` zurueckgeben, nicht `OK`.

Lege **keinen** Test an, solange nicht danach gefragt wurde -- dieses Beispielprojekt
hat absichtlich kein Testverzeichnis.
