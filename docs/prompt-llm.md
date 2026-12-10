# Prompt envoyé au LLM (Atelier 2, étape 2)

```
Tu es un développeur Java senior spécialisé en logiciel embarqué pour le retail.

Génère une classe Java 21 `PosCommunicator` (package `fr.efrei.cheque`) qui permet à un
périphérique remplisseur de chèques de récupérer les données d'un chèque auprès d'une
caisse enregistreuse (POS) via une liaison série virtuelle (port COM / flux d'octets).

Protocole :
- Le périphérique envoie la requête : "GET_CHEQUE_DATA\n"
- Réponse nominale de la caisse : "OK;YYYY-MM-DD;MONTANT\n"
  Exemple : "OK;2026-11-16;145.50\n"
- Réponses d'erreur possibles :
  - "ERR_NO_TRANSACTION\n" (aucun paiement par chèque en cours)
  - "ERR_BUSY\n" (caisse occupée)
  - toute trame malformée, vide, ou absence de réponse (timeout)

Exigences :
- Méthode principale publique `fetch_cheque_data()` (nom en snake_case conservé tel quel
  pour coller à la spécification) qui :
  1. envoie la commande,
  2. lit la réponse (avec un timeout),
  3. valide les données : la date doit être une vraie date calendaire au format
     YYYY-MM-DD, le montant doit être un nombre décimal strictement positif avec au plus
     2 décimales,
  4. retourne une structure de données propre (`ChequeData` : date + montant),
  5. ou lève une exception métier explicite (une classe d'exception distincte, ou un code
     d'erreur explicite, pour chaque cas : pas de transaction, caisse occupée, timeout,
     trame malformée, données invalides).
- Le code doit être complet, compilable et documenté (Javadoc).
- Ne fournis que le code source (une classe par fichier), sans tests.
```
