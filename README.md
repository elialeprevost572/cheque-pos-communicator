# cheque-pos-communicator

Atelier 2 - Tests unitaires du module de communication POS (Java 21, Maven).

Le module `PosCommunicator` demande à la caisse les données d'un chèque via une liaison série
virtuelle (`GET_CHEQUE_DATA\n` -> `OK;YYYY-MM-DD;MONTANT\n`). Le port série (`PosChannel`) et l'horloge
(`Clock`) sont injectés pour pouvoir être remplacés par des mocks.

> Choix du canal : l'atelier 1 retient l'USB. Côté logiciel, un périphérique USB est vu comme un port
> COM virtuel, ce qui correspond à la liaison série décrite dans l'annexe de l'atelier 2.

## Structure

- `docs/prompt-llm.md` : prompt utilisé pour générer le module (étape 2)
- `src/main/java/fr/efrei/cheque/` : code (`PosCommunicator`, `PosChannel`, `SerialPortChannel`, ...)
- `src/test/java/fr/efrei/cheque/` : tests JUnit 5 + Mockito

## Commandes

Tests unitaires :

```
mvn test
```

Couverture de code (lignes et branches, JaCoCo). Rapport HTML : `target/site/jacoco/index.html` :

```
mvn verify
```

`SerialPortChannel` (adaptateur du port série physique) est exclu de la couverture et des mutations,
car il ne peut pas être testé sans matériel. Des messages "Unsupported class file major version"
peuvent s'afficher pendant `mvn verify` : JaCoCo n'arrive pas à instrumenter les classes générées par
Mockito. Ils n'ont pas d'effet sur le résultat.

Tests de mutation (PIT). Rapport HTML : `target/pit-reports/index.html` :

```
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```
