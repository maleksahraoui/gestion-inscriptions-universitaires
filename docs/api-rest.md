# API REST

L'API expose l'application avec le cadriciel Jersey et le serveur HTTP Grizzly. Tous les échanges sont en JSON, à l'adresse `http://localhost:9090/api`.

L'API offre les opérations CRUD sur les six classes du domaine (Cours, Enseignant, Étudiant, Session, Groupe-cours et Inscription), ainsi que quatre fonctionnalités : les étudiants inscrits à un cours durant la session en cours (F1), les inscriptions des étudiants internationaux d'une session et d'un programme (F2), le montant payé par chaque catégorie d'étudiants d'un programme durant une année universitaire (F3) et le total facturé par programme durant une année universitaire (F4).

Les ressources Jersey ne manipulent pas directement les objets du domaine : chaque ressource reçoit et retourne des objets de transfert (DTO), puis délègue les règles d'affaires aux dépôts et aux services (inscriptions, sessions, facturation), partagés grâce à l'injection de dépendances. Les données sont gardées en mémoire et un jeu de démonstration est chargé au démarrage. La date du jour de l'API est fixée au 23 novembre 2026, donc la session en cours est toujours l'automne 2026 (`20263`), ce qui rend les résultats des tests reproductibles. Toutes les erreurs sont retournées dans le même format JSON, avec le code de statut HTTP approprié.

## Interface uniforme de l'API

**URI de base :** `http://localhost:9090/api`

**URI des ressources :** URI de base + URI de la ressource
(ex. `http://localhost:9090/api/cours/INF5153`)

**Format des données :** `JSON`

| URI de la ressource (préfixée par l'URI de base) | Méthode | Description |
|---|---|---|
| `/cours` | `GET` | Retrouver la liste de tous les cours |
| `/cours` | `POST` | Créer un cours |
| `/cours/{sigle}` | `GET` | Retrouver un cours |
| `/cours/{sigle}` | `DELETE` | Supprimer un cours |
| `/cours/{sigle}` | `PUT` | Mettre à jour un cours |
| `/enseignants` | `GET` | Retrouver la liste de tous les enseignants |
| `/enseignants` | `POST` | Créer un enseignant |
| `/enseignants/{code}` | `GET` | Retrouver un enseignant |
| `/enseignants/{code}` | `DELETE` | Supprimer un enseignant |
| `/enseignants/{code}` | `PUT` | Mettre à jour un enseignant |
| `/etudiants` | `GET` | Retrouver la liste de tous les étudiants |
| `/etudiants` | `POST` | Créer un étudiant |
| `/etudiants/{codePermanent}` | `GET` | Retrouver un étudiant |
| `/etudiants/{codePermanent}` | `DELETE` | Supprimer un étudiant |
| `/etudiants/{codePermanent}` | `PUT` | Mettre à jour un étudiant (nom, prénom, programme et statut) |
| `/etudiants/inscrits?cours={sigle}` | `GET` | Retrouver les étudiants inscrits aux groupes-cours d'un cours durant la session en cours (F1) |
| `/groupes-cours` | `GET` | Retrouver la liste de tous les groupes-cours |
| `/groupes-cours` | `POST` | Créer un groupe-cours |
| `/groupes-cours/{id}` | `GET` | Retrouver un groupe-cours |
| `/groupes-cours/{id}` | `DELETE` | Supprimer un groupe-cours |
| `/groupes-cours/{id}` | `PUT` | Mettre à jour un groupe-cours (enseignant et capacité) |
| `/inscriptions` | `GET` | Retrouver la liste de toutes les inscriptions |
| `/inscriptions` | `POST` | Créer une inscription |
| `/inscriptions/{codePermanent}/{idGroupe}` | `GET` | Retrouver une inscription |
| `/inscriptions/{codePermanent}/{idGroupe}` | `DELETE` | Supprimer une inscription |
| `/inscriptions/{codePermanent}/{idGroupe}` | `PUT` | Mettre à jour une inscription (note et abandon) |
| `/inscriptions/internationales?session={codeSession}&programme={codeProgramme}` | `GET` | Retrouver les inscriptions des étudiants internationaux d'une session et d'un programme |
| `/sessions` | `GET` | Retrouver la liste de toutes les sessions |
| `/sessions` | `POST` | Créer une session |
| `/sessions/{code}` | `GET` | Retrouver une session |
| `/sessions/{code}` | `DELETE` | Supprimer une session |
| `/sessions/{code}` | `PUT` | Mettre à jour une session (dates de début et de fin) |
| `/facturation/categories?programme={codeProgramme}&annee={AAAA-AAAA}` | `GET` | Calculer le montant total payé par chaque catégorie d'étudiants d'un programme, session par session, durant une année universitaire |
| `/facturation/programmes?annee={AAAA-AAAA}` | `GET` | Calculer le total facturé pour chaque programme durant une année universitaire, trié en ordre décroissant du total |

## Règles de validation

- Une création réussie renvoie `201` avec la ressource créée. Une consultation ou une mise à jour réussie renvoie `200`. Une suppression réussie renvoie `204` sans contenu.
- Une ressource absente produit `404` sur `GET`, `PUT` et `DELETE`. Pour un `PUT`, l'identifiant de l'URI doit être le même que celui de la représentation, sinon l'API renvoie aussi `404`.
- Les erreurs sont renvoyées en `JSON` sous la forme `{"statut": 400, "erreur": "..."}`. Un JSON mal formé ou un type de donnée incorrect produit `400`.
- **Cours :** le sigle et le titre sont obligatoires et le nombre de crédits doit être plus grand que 0. Un cours utilisé par un groupe-cours ne peut pas être supprimé.
- **Enseignant :** le code, le nom et le prénom sont obligatoires. Un enseignant utilisé par un groupe-cours ne peut pas être supprimé. Le `PUT` modifie seulement le nom et le prénom.
- **Étudiant :** un étudiant est identifié par son code permanent, formé de quatre lettres majuscules suivies de huit chiffres (ex. `TREA01019901`). Le nom, le prénom, le code du programme et le statut sont obligatoires. Le statut doit être `QUEBEC`, `CANADA_HORS_QUEBEC` ou `INTERNATIONAL`. Le programme doit exister, sinon l'API renvoie `400`. Le `PUT` modifie le nom, le prénom, le statut et le programme, mais le programme ne peut pas être changé si l'étudiant a déjà des inscriptions (`400`), car elles ont été validées selon les cours de son programme. La facturation (F3 et F4) utilise le statut actuel de l'étudiant. Un étudiant qui a des inscriptions, actives ou abandonnées, ne peut pas être supprimé (`400`).
- **Groupe-cours :** un groupe-cours est identifié par `SIGLE-SESSION-LOCAL` (ex. `INF5153-20263-PK-1140`). L'API calcule cet identifiant ; il peut donc être omis au `POST`. Le sigle, le code de la session, le local et le code de l'enseignant sont obligatoires, et le cours, l'enseignant et la session doivent exister (`400` sinon). La capacité (`maxInscriptions`) doit être plus grande que 0 ; si elle est absente, le Builder utilise 30. Le champ `nbInscrits` (inscriptions actives) est calculé par l'API et ignoré en entrée. Le `PUT` modifie seulement l'enseignant et la capacité : le sigle, la session et le local doivent donner l'identifiant de l'URI, sinon l'API renvoie `404`. La capacité ne peut pas devenir plus petite que le nombre d'inscrits (`400`). Un groupe-cours qui a des inscriptions ne peut pas être supprimé (`400`).
- **Étudiants inscrits à un cours (F1) :** le paramètre `cours` est obligatoire (`400` s'il est absent). Un cours inexistant produit `404`. La session en cours est celle qui contient la date du jour de l'API (automne 2026). Seules les inscriptions actives sont retenues : un étudiant qui a abandonné n'est plus inscrit. Chaque étudiant est retourné avec l'identifiant de son groupe-cours (`idGroupe`), et la liste est triée par groupe-cours, puis par nom et prénom. Si le cours n'a aucun groupe-cours ou aucun inscrit durant la session en cours, l'API renvoie `200` avec une liste vide `[]`.
- **Inscription :** une inscription est identifiée par l'étudiant et le groupe-cours. Le `POST` vérifie que l'étudiant et le groupe-cours existent, puis applique les règles (cours du programme, quatre cours au maximum par session, capacité du groupe, pas de doublon). Si la date d'inscription est absente, l'API utilise sa date du jour (23 novembre 2026). Les dates sont au format `AAAA-MM-JJ`, la note est facultative ou entre 0 et 100, et la date d'abandon ne peut pas précéder la date d'inscription. Une inscription abandonnée ne peut plus être modifiée.
- **Inscriptions internationales :** les paramètres `session` et `programme` sont obligatoires (`400` s'ils sont absents ou invalides). Une session ou un programme inexistant produit `404`. S'il n'y a aucun résultat, l'API renvoie `200` avec une liste vide `[]`.
- **Session :** une session est identifiée par son code `AAAAS` (ex. `20263` = automne 2026), où le dernier chiffre vaut 1 (hiver), 2 (été) ou 3 (automne). Les dates sont au format `AAAA-MM-JJ`, la date de fin ne peut pas précéder la date de début, la date de début doit être dans l'année du code, et une session ne peut pas chevaucher une autre session. Au `POST`, si les deux dates sont absentes, l'API utilise le calendrier par défaut de la fabrique de session (patron Factory Method) ; une seule date fournie produit `400`. Le `PUT` modifie seulement les dates et les exige toutes les deux. Une session utilisée par un groupe-cours ne peut être ni modifiée ni supprimée (`400`), car les groupes-cours et les inscriptions dépendent de ses dates.
- **Facturation (F3 et F4) :** l'année universitaire `AAAA-BBBB` regroupe l'automne `AAAA`, l'hiver `BBBB` et l'été `BBBB` (ex. `2025-2026` = Automne 2025, Hiver 2026 et Été 2026). Seules les inscriptions actives sont facturées : une inscription abandonnée n'est pas comptée. Le montant d'une inscription est le nombre de crédits du cours multiplié par le tarif par crédit du statut de l'étudiant (Québec : 100 $, Canada hors Québec : 300 $, international : 900 $). Les paramètres sont obligatoires et doivent être valides (`400` sinon). Un programme inexistant, ou une année qui n'a aucune session, produit `404`. F3 retourne toujours les trois catégories, à `0.00` si aucun étudiant de la catégorie n'a payé. F4 retourne tous les programmes, triés en ordre décroissant du total, puis par code en cas d'égalité.

## Tests

Tous les cas de succès et d'erreur sont dans [tests-api.md](tests-api.md), avec les commandes `curl` et les réponses.

## Limites

L'API a aussi des limites. Les données sont en mémoire et sont perdues à chaque redémarrage, et la date du jour est fixe pour rendre les tests reproductibles. Une prochaine version pourrait ajouter une base de données, l'authentification des utilisateurs et la pagination des listes.
