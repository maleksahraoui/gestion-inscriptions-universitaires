# Tests de l'API REST avec les outils `cURL` et `jq`

Avant chaque section (Cours, Enseignant, Étudiant, Groupe-cours, F1, Inscription, Inscriptions internationales, Session, puis F3 et F4 ensemble), l'API
a été redémarrée avec la commande
`mvn exec:java -Dexec.mainClass="ca.uqam.info.inf5153.InscriptionsAPI"`, pour repartir des
données de démonstration. Les commandes de chaque section ont ensuite été lancées une après
l'autre, dans l'ordre présenté.

## Cours

### Test 1 : Retrouver tous les cours
**Requête :** `GET /cours`, **Code attendu :** `200 OK`

```bash
curl -s http://localhost:9090/api/cours | jq .
```

```json
[
  {
    "sigle": "INF1070",
    "titre": "Utilisation des systemes informatiques",
    "description": "Introduction aux systemes d'exploitation",
    "nbCredits": 3
  },
  {
    "sigle": "INF2120",
    "titre": "Programmation II",
    "description": "Programmation orientee objet en Java",
    "nbCredits": 3
  },
  {
    "sigle": "INF3135",
    "titre": "Construction et maintenance de logiciels",
    "description": "Programmation en C et outils de developpement",
    "nbCredits": 3
  },
  {
    "sigle": "INF5153",
    "titre": "Genie logiciel : conception",
    "description": "Patrons de conception et architecture logicielle",
    "nbCredits": 3
  },
  {
    "sigle": "MAT1060",
    "titre": "Mathematiques algorithmiques",
    "description": "Logique, ensembles et denombrement",
    "nbCredits": 4
  }
]
```

### Test 2 : Retrouver un cours existant
**Requête :** `GET /cours/{sigle}`, **Code attendu :** `200 OK`

```bash
curl -s http://localhost:9090/api/cours/INF1070 | jq .
```

```json
{
  "sigle": "INF1070",
  "titre": "Utilisation des systemes informatiques",
  "description": "Introduction aux systemes d'exploitation",
  "nbCredits": 3
}
```

### Test 3 : Retrouver un cours qui n'existe pas
**Requête :** `GET /cours/{sigle}`, **Code attendu :** `404 Not Found`

```bash
curl -s http://localhost:9090/api/cours/INF0000 | jq .
```

```json
{
  "statut": 404,
  "erreur": "Le cours INF0000 n'existe pas"
}
```

### Test 4 : Créer un nouveau cours
**Requête :** `POST /cours`, **Code attendu :** `201 Created`

```bash
curl -s -X POST http://localhost:9090/api/cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF4150","titre":"Interfaces personnes-machines","description":"Conception des interfaces utilisateur","nbCredits":3}' | jq .
```

```json
{
  "sigle": "INF4150",
  "titre": "Interfaces personnes-machines",
  "description": "Conception des interfaces utilisateur",
  "nbCredits": 3
}
```

### Test 5 : Créer un cours qui existe déjà
**Requête :** `POST /cours`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF3135","titre":"Construction et maintenance de logiciels","description":"Doublon","nbCredits":3}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le cours INF3135 existe deja"
}
```

### Test 6 : Créer un cours avec un nombre de crédits invalide
**Requête :** `POST /cours`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF4180","titre":"Systemes d exploitation","description":"","nbCredits":0}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le nombre de credits doit etre plus grand que 0"
}
```

### Test 7 : Créer un cours avec un JSON mal formaté
**Requête :** `POST /cours`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF4190", "titre":' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le document JSON est mal forme"
}
```

### Test 8 : Mettre à jour un cours existant
**Requête :** `PUT /cours/{sigle}`, **Code attendu :** `200 OK`

```bash
curl -s -X PUT http://localhost:9090/api/cours/INF4150 \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF4150","titre":"Interfaces personnes-machines","description":"Conception et evaluation des interfaces utilisateur","nbCredits":4}' | jq .
```

```json
{
  "sigle": "INF4150",
  "titre": "Interfaces personnes-machines",
  "description": "Conception et evaluation des interfaces utilisateur",
  "nbCredits": 4
}
```

### Test 9 : Mettre à jour un cours qui n'existe pas
**Requête :** `PUT /cours/{sigle}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X PUT http://localhost:9090/api/cours/INF6666 \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF6666","titre":"Cours inexistant","description":"","nbCredits":3}' | jq .
```

```json
{
  "statut": 404,
  "erreur": "Le cours INF6666 n'existe pas"
}
```

### Test 10 : Mettre à jour un cours avec un sigle différent de celui de l'URI
**Requête :** `PUT /cours/{sigle}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X PUT http://localhost:9090/api/cours/INF2120 \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF2121","titre":"Programmation II","description":"","nbCredits":3}' | jq .
```

```json
{
  "statut": 404,
  "erreur": "Le sigle de la representation (INF2121) ne correspond pas au sigle de l'URI (INF2120)"
}
```

### Test 11 : Mettre à jour un cours avec un titre vide
**Requête :** `PUT /cours/{sigle}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X PUT http://localhost:9090/api/cours/INF4150 \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF4150","titre":"","description":"","nbCredits":3}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le titre du cours est obligatoire"
}
```

### Test 12 : Supprimer un cours
**Requête :** `DELETE /cours/{sigle}`, **Code attendu :** `204 No Content`

La réponse n'a pas de contenu, donc seul le code HTTP est affiché.

```bash
curl -s -o /dev/null -w "%{http_code}\n" -X DELETE http://localhost:9090/api/cours/INF4150
```

```
204
```

### Test 13 : Supprimer un cours qui n'existe pas
**Requête :** `DELETE /cours/{sigle}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X DELETE http://localhost:9090/api/cours/INF5555 | jq .
```

```json
{
  "statut": 404,
  "erreur": "Le cours INF5555 n'existe pas"
}
```

### Test 14 : Supprimer un cours utilisé par un groupe-cours
**Requête :** `DELETE /cours/{sigle}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X DELETE http://localhost:9090/api/cours/MAT1060 | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le cours MAT1060 ne peut pas etre supprime car il est utilise par un groupe-cours"
}
```

## Enseignant

### Test 1 : Retrouver tous les enseignants
**Requête :** `GET /enseignants`, **Code attendu :** `200 OK`

```bash
curl -s http://localhost:9090/api/enseignants | jq .
```

```json
[
  {
    "codeEnseignant": "BERC01",
    "nom": "Bergeron",
    "prenom": "Claire"
  },
  {
    "codeEnseignant": "TREJ02",
    "nom": "Tremblay",
    "prenom": "Julie"
  },
  {
    "codeEnseignant": "GAGL03",
    "nom": "Gagnon",
    "prenom": "Luc"
  }
]
```

### Test 2 : Retrouver un enseignant existant
**Requête :** `GET /enseignants/{code}`, **Code attendu :** `200 OK`

```bash
curl -s http://localhost:9090/api/enseignants/BERC01 | jq .
```

```json
{
  "codeEnseignant": "BERC01",
  "nom": "Bergeron",
  "prenom": "Claire"
}
```

### Test 3 : Retrouver un enseignant qui n'existe pas
**Requête :** `GET /enseignants/{code}`, **Code attendu :** `404 Not Found`

```bash
curl -s http://localhost:9090/api/enseignants/INCONNU | jq .
```

```json
{
  "statut": 404,
  "erreur": "L'enseignant INCONNU n'existe pas"
}
```

### Test 4 : Créer un nouvel enseignant
**Requête :** `POST /enseignants`, **Code attendu :** `201 Created`

```bash
curl -s -X POST http://localhost:9090/api/enseignants \
  -H "Content-Type: application/json" \
  -d '{"codeEnseignant":"TEST01","nom":"Dupont","prenom":"Jean"}' | jq .
```

```json
{
  "codeEnseignant": "TEST01",
  "nom": "Dupont",
  "prenom": "Jean"
}
```

### Test 5 : Créer un enseignant qui existe déjà
**Requête :** `POST /enseignants`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/enseignants \
  -H "Content-Type: application/json" \
  -d '{"codeEnseignant":"TEST01","nom":"Dupont","prenom":"Jean"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "L'enseignant TEST01 existe deja"
}
```

### Test 6 : Créer un enseignant avec un nom vide
**Requête :** `POST /enseignants`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/enseignants \
  -H "Content-Type: application/json" \
  -d '{"codeEnseignant":"TEST02","nom":"","prenom":"Jean"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le nom de l'enseignant est obligatoire"
}
```

### Test 7 : Mettre à jour un enseignant existant
**Requête :** `PUT /enseignants/{code}`, **Code attendu :** `200 OK`

```bash
curl -s -X PUT http://localhost:9090/api/enseignants/BERC01 \
  -H "Content-Type: application/json" \
  -d '{"codeEnseignant":"BERC01","nom":"Bergeron","prenom":"Claire Modifie"}' | jq .
```

```json
{
  "codeEnseignant": "BERC01",
  "nom": "Bergeron",
  "prenom": "Claire Modifie"
}
```

### Test 8 : Mettre à jour un enseignant qui n'existe pas
**Requête :** `PUT /enseignants/{code}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X PUT http://localhost:9090/api/enseignants/INCONNU \
  -H "Content-Type: application/json" \
  -d '{"codeEnseignant":"INCONNU","nom":"Dupont","prenom":"Jean"}' | jq .
```

```json
{
  "statut": 404,
  "erreur": "L'enseignant INCONNU n'existe pas"
}
```

### Test 9 : Mettre à jour un enseignant avec un code différent de celui de l'URI
**Requête :** `PUT /enseignants/{code}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X PUT http://localhost:9090/api/enseignants/BERC01 \
  -H "Content-Type: application/json" \
  -d '{"codeEnseignant":"AUTRE","nom":"Dupont","prenom":"Jean"}' | jq .
```

```json
{
  "statut": 404,
  "erreur": "Le code de la representation (AUTRE) ne correspond pas au code de l'URI (BERC01)"
}
```

### Test 10 : Mettre à jour un enseignant avec un nom vide
**Requête :** `PUT /enseignants/{code}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X PUT http://localhost:9090/api/enseignants/BERC01 \
  -H "Content-Type: application/json" \
  -d '{"codeEnseignant":"BERC01","nom":"","prenom":"Jean"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le nom de l'enseignant est obligatoire"
}
```

### Test 11 : Supprimer un enseignant
**Requête :** `DELETE /enseignants/{code}`, **Code attendu :** `204 No Content`

La réponse n'a pas de contenu, donc seul le code HTTP est affiché.

```bash
curl -s -o /dev/null -w "%{http_code}\n" -X DELETE http://localhost:9090/api/enseignants/TEST01
```

```
204
```

### Test 12 : Supprimer un enseignant qui n'existe pas
**Requête :** `DELETE /enseignants/{code}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X DELETE http://localhost:9090/api/enseignants/TEST01 | jq .
```

```json
{
  "statut": 404,
  "erreur": "L'enseignant TEST01 n'existe pas"
}
```

### Test 13 : Supprimer un enseignant utilisé par un groupe-cours
**Requête :** `DELETE /enseignants/{code}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X DELETE http://localhost:9090/api/enseignants/BERC01 | jq .
```

```json
{
  "statut": 400,
  "erreur": "L'enseignant BERC01 ne peut pas etre supprime car il est utilise par un groupe-cours"
}
```

## Étudiant

### Test 1 : Retrouver tous les étudiants
**Requête :** `GET /etudiants`, **Code attendu :** `200 OK`

```bash
curl -s http://localhost:9090/api/etudiants | jq .
```

```json
[
  {
    "codePermanent": "TREA01019901",
    "nom": "Tremblay",
    "prenom": "Alice",
    "codeProgramme": 7316,
    "statut": "QUEBEC"
  },
  {
    "codePermanent": "ROYM02029902",
    "nom": "Roy",
    "prenom": "Marc",
    "codeProgramme": 7316,
    "statut": "CANADA_HORS_QUEBEC"
  },
  {
    "codePermanent": "CHEC03039903",
    "nom": "Chen",
    "prenom": "Chao",
    "codeProgramme": 7316,
    "statut": "INTERNATIONAL"
  },
  {
    "codePermanent": "DIAF04049904",
    "nom": "Diallo",
    "prenom": "Fatou",
    "codeProgramme": 7416,
    "statut": "INTERNATIONAL"
  },
  {
    "codePermanent": "LAVS05059905",
    "nom": "Lavoie",
    "prenom": "Sophie",
    "codeProgramme": 7416,
    "statut": "QUEBEC"
  },
  {
    "codePermanent": "MART06069906",
    "nom": "Martin",
    "prenom": "Thomas",
    "codeProgramme": 4733,
    "statut": "CANADA_HORS_QUEBEC"
  }
]
```

### Test 2 : Retrouver un étudiant existant
**Requête :** `GET /etudiants/{codePermanent}`, **Code attendu :** `200 OK`

```bash
curl -s http://localhost:9090/api/etudiants/CHEC03039903 | jq .
```

```json
{
  "codePermanent": "CHEC03039903",
  "nom": "Chen",
  "prenom": "Chao",
  "codeProgramme": 7316,
  "statut": "INTERNATIONAL"
}
```

### Test 3 : Retrouver un étudiant qui n'existe pas
**Requête :** `GET /etudiants/{codePermanent}`, **Code attendu :** `404 Not Found`

```bash
curl -s http://localhost:9090/api/etudiants/INCO00000000 | jq .
```

```json
{
  "statut": 404,
  "erreur": "L'etudiant INCO00000000 n'existe pas"
}
```

### Test 4 : Créer un nouvel étudiant
**Requête :** `POST /etudiants`, **Code attendu :** `201 Created`

```bash
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"GAGE07079907","nom":"Gagnon","prenom":"Emma","codeProgramme":7316,"statut":"QUEBEC"}' | jq .
```

```json
{
  "codePermanent": "GAGE07079907",
  "nom": "Gagnon",
  "prenom": "Emma",
  "codeProgramme": 7316,
  "statut": "QUEBEC"
}
```

### Test 5 : Créer un étudiant qui existe déjà
**Requête :** `POST /etudiants`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"GAGE07079907","nom":"Gagnon","prenom":"Emma","codeProgramme":7316,"statut":"QUEBEC"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "L'etudiant GAGE07079907 existe deja"
}
```

### Test 6 : Créer un étudiant dans un programme qui n'existe pas
**Requête :** `POST /etudiants`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"BELN08089908","nom":"Belanger","prenom":"Noah","codeProgramme":9999,"statut":"QUEBEC"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le programme 9999 n'existe pas"
}
```

### Test 7 : Créer un étudiant avec un statut invalide
**Requête :** `POST /etudiants`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"BELN08089908","nom":"Belanger","prenom":"Noah","codeProgramme":7416,"statut":"ETRANGER"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le statut de l'etudiant doit etre QUEBEC, CANADA_HORS_QUEBEC ou INTERNATIONAL"
}
```

### Test 8 : Créer un étudiant avec un code permanent mal formé
**Requête :** `POST /etudiants`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"BEL123","nom":"Belanger","prenom":"Noah","codeProgramme":7416,"statut":"QUEBEC"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le code permanent doit avoir quatre lettres majuscules suivies de huit chiffres (ex. TREA01019901)"
}
```

### Test 9 : Créer un étudiant avec un nom vide
**Requête :** `POST /etudiants`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"BELN08089908","nom":"","prenom":"Noah","codeProgramme":7416,"statut":"QUEBEC"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le nom de l'etudiant est obligatoire"
}
```

### Test 10 : Créer un étudiant avec un JSON mal formaté
**Requête :** `POST /etudiants`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"BELN08089908", "nom":' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le document JSON est mal forme"
}
```

### Test 11 : Créer un étudiant avec un code de programme du mauvais type
**Requête :** `POST /etudiants`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"BELN08089908","nom":"Belanger","prenom":"Noah","codeProgramme":"informatique","statut":"QUEBEC"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La structure ou le type des donnees JSON est invalide"
}
```

### Test 12 : Mettre à jour un étudiant (programme et statut)
**Requête :** `PUT /etudiants/{codePermanent}`, **Code attendu :** `200 OK`

```bash
curl -s -X PUT http://localhost:9090/api/etudiants/GAGE07079907 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"GAGE07079907","nom":"Gagnon","prenom":"Emma","codeProgramme":7416,"statut":"INTERNATIONAL"}' | jq .
```

```json
{
  "codePermanent": "GAGE07079907",
  "nom": "Gagnon",
  "prenom": "Emma",
  "codeProgramme": 7416,
  "statut": "INTERNATIONAL"
}
```

### Test 13 : Mettre à jour le prénom d'un étudiant qui a des inscriptions
**Requête :** `PUT /etudiants/{codePermanent}`, **Code attendu :** `200 OK`

```bash
curl -s -X PUT http://localhost:9090/api/etudiants/TREA01019901 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"TREA01019901","nom":"Tremblay","prenom":"Alice-Marie","codeProgramme":7316,"statut":"QUEBEC"}' | jq .
```

```json
{
  "codePermanent": "TREA01019901",
  "nom": "Tremblay",
  "prenom": "Alice-Marie",
  "codeProgramme": 7316,
  "statut": "QUEBEC"
}
```

### Test 14 : Mettre à jour un étudiant qui n'existe pas
**Requête :** `PUT /etudiants/{codePermanent}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X PUT http://localhost:9090/api/etudiants/INCO00000000 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"INCO00000000","nom":"Inconnu","prenom":"Jean","codeProgramme":7316,"statut":"QUEBEC"}' | jq .
```

```json
{
  "statut": 404,
  "erreur": "L'etudiant INCO00000000 n'existe pas"
}
```

### Test 15 : Mettre à jour un étudiant avec un code permanent différent de celui de l'URI
**Requête :** `PUT /etudiants/{codePermanent}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X PUT http://localhost:9090/api/etudiants/ROYM02029902 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"ROYM02029999","nom":"Roy","prenom":"Marc","codeProgramme":7316,"statut":"CANADA_HORS_QUEBEC"}' | jq .
```

```json
{
  "statut": 404,
  "erreur": "Le code permanent de la representation (ROYM02029999) ne correspond pas au code permanent de l'URI (ROYM02029902)"
}
```

### Test 16 : Changer le programme d'un étudiant qui a des inscriptions
**Requête :** `PUT /etudiants/{codePermanent}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X PUT http://localhost:9090/api/etudiants/ROYM02029902 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"ROYM02029902","nom":"Roy","prenom":"Marc","codeProgramme":7416,"statut":"CANADA_HORS_QUEBEC"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le programme de l'etudiant ROYM02029902 ne peut pas etre modifie car il a deja des inscriptions"
}
```

### Test 17 : Mettre à jour un étudiant avec un programme qui n'existe pas
**Requête :** `PUT /etudiants/{codePermanent}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X PUT http://localhost:9090/api/etudiants/GAGE07079907 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"GAGE07079907","nom":"Gagnon","prenom":"Emma","codeProgramme":9999,"statut":"QUEBEC"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le programme 9999 n'existe pas"
}
```

### Test 18 : Supprimer un étudiant
**Requête :** `DELETE /etudiants/{codePermanent}`, **Code attendu :** `204 No Content`

La réponse n'a pas de contenu, donc seul le code HTTP est affiché.

```bash
curl -s -o /dev/null -w "%{http_code}\n" -X DELETE http://localhost:9090/api/etudiants/GAGE07079907
```

```
204
```

### Test 19 : Supprimer un étudiant qui n'existe pas
**Requête :** `DELETE /etudiants/{codePermanent}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X DELETE http://localhost:9090/api/etudiants/GAGE07079907 | jq .
```

```json
{
  "statut": 404,
  "erreur": "L'etudiant GAGE07079907 n'existe pas"
}
```

### Test 20 : Supprimer un étudiant qui a des inscriptions
**Requête :** `DELETE /etudiants/{codePermanent}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X DELETE http://localhost:9090/api/etudiants/CHEC03039903 | jq .
```

```json
{
  "statut": 400,
  "erreur": "L'etudiant CHEC03039903 ne peut pas etre supprime car il a des inscriptions"
}
```

## Groupe-cours

### Test 1 : Retrouver tous les groupes-cours
**Requête :** `GET /groupes-cours`, **Code attendu :** `200 OK`

La liste contient 10 groupes-cours. Pour garder le rapport lisible, `jq` affiche seulement
le nombre de groupes-cours et le premier.

```bash
curl -s http://localhost:9090/api/groupes-cours | jq '{nombre: length, premier: .[0]}'
```

```json
{
  "nombre": 10,
  "premier": {
    "identifiant": "INF1070-20253-PK-1140",
    "sigle": "INF1070",
    "codeSession": 20253,
    "local": "PK-1140",
    "codeEnseignant": "BERC01",
    "maxInscriptions": 30,
    "nbInscrits": 3
  }
}
```

### Test 2 : Retrouver un groupe-cours existant
**Requête :** `GET /groupes-cours/{id}`, **Code attendu :** `200 OK`

```bash
curl -s http://localhost:9090/api/groupes-cours/INF5153-20263-PK-1140 | jq .
```

```json
{
  "identifiant": "INF5153-20263-PK-1140",
  "sigle": "INF5153",
  "codeSession": 20263,
  "local": "PK-1140",
  "codeEnseignant": "BERC01",
  "maxInscriptions": 30,
  "nbInscrits": 2
}
```

### Test 3 : Retrouver un groupe-cours qui n'existe pas
**Requête :** `GET /groupes-cours/{id}`, **Code attendu :** `404 Not Found`

```bash
curl -s http://localhost:9090/api/groupes-cours/INF9999-20263-PK-0000 | jq .
```

```json
{
  "statut": 404,
  "erreur": "Le groupe-cours INF9999-20263-PK-0000 n'existe pas"
}
```

### Test 4 : Créer un groupe-cours
**Requête :** `POST /groupes-cours`, **Code attendu :** `201 Created`

```bash
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF2120","codeSession":20271,"local":"SH-2800","codeEnseignant":"GAGL03","maxInscriptions":25}' | jq .
```

```json
{
  "identifiant": "INF2120-20271-SH-2800",
  "sigle": "INF2120",
  "codeSession": 20271,
  "local": "SH-2800",
  "codeEnseignant": "GAGL03",
  "maxInscriptions": 25,
  "nbInscrits": 0
}
```

### Test 5 : Créer un groupe-cours sans capacité (30 par défaut)
**Requête :** `POST /groupes-cours`, **Code attendu :** `201 Created`

```bash
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF3135","codeSession":20271,"local":"PK-1620","codeEnseignant":"GAGL03"}' | jq .
```

```json
{
  "identifiant": "INF3135-20271-PK-1620",
  "sigle": "INF3135",
  "codeSession": 20271,
  "local": "PK-1620",
  "codeEnseignant": "GAGL03",
  "maxInscriptions": 30,
  "nbInscrits": 0
}
```

### Test 6 : Créer un groupe-cours qui existe déjà
**Requête :** `POST /groupes-cours`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF2120","codeSession":20271,"local":"SH-2800","codeEnseignant":"TREJ02"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le groupe-cours INF2120-20271-SH-2800 existe deja"
}
```

### Test 7 : Créer un groupe-cours pour un cours qui n'existe pas
**Requête :** `POST /groupes-cours`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF9999","codeSession":20271,"local":"PK-1140","codeEnseignant":"BERC01"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le cours INF9999 n'existe pas"
}
```

### Test 8 : Créer un groupe-cours avec un enseignant qui n'existe pas
**Requête :** `POST /groupes-cours`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF1070","codeSession":20271,"local":"PK-1140","codeEnseignant":"INCONNU"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "L'enseignant INCONNU n'existe pas"
}
```

### Test 9 : Créer un groupe-cours dans une session qui n'existe pas
**Requête :** `POST /groupes-cours`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF1070","codeSession":20301,"local":"PK-1140","codeEnseignant":"BERC01"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La session 20301 n'existe pas"
}
```

### Test 10 : Créer un groupe-cours avec une capacité invalide
**Requête :** `POST /groupes-cours`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF1070","codeSession":20271,"local":"PK-1140","codeEnseignant":"BERC01","maxInscriptions":0}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le nombre maximal d'inscriptions doit etre plus grand que 0"
}
```

### Test 11 : Créer un groupe-cours sans local
**Requête :** `POST /groupes-cours`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF1070","codeSession":20271,"codeEnseignant":"BERC01"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le local du groupe-cours est obligatoire"
}
```

### Test 12 : Créer un groupe-cours avec un JSON mal formaté
**Requête :** `POST /groupes-cours`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF1070", "codeSession":' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le document JSON est mal forme"
}
```

### Test 13 : Créer un groupe-cours avec un code de session du mauvais type
**Requête :** `POST /groupes-cours`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF1070","codeSession":"automne","local":"PK-1140","codeEnseignant":"BERC01"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La structure ou le type des donnees JSON est invalide"
}
```

### Test 14 : Mettre à jour un groupe-cours (enseignant et capacité)
**Requête :** `PUT /groupes-cours/{id}`, **Code attendu :** `200 OK`

```bash
curl -s -X PUT http://localhost:9090/api/groupes-cours/INF2120-20271-SH-2800 \
  -H "Content-Type: application/json" \
  -d '{"identifiant":"INF2120-20271-SH-2800","sigle":"INF2120","codeSession":20271,"local":"SH-2800","codeEnseignant":"TREJ02","maxInscriptions":40}' | jq .
```

```json
{
  "identifiant": "INF2120-20271-SH-2800",
  "sigle": "INF2120",
  "codeSession": 20271,
  "local": "SH-2800",
  "codeEnseignant": "TREJ02",
  "maxInscriptions": 40,
  "nbInscrits": 0
}
```

### Test 15 : Mettre à jour un groupe-cours qui n'existe pas
**Requête :** `PUT /groupes-cours/{id}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X PUT http://localhost:9090/api/groupes-cours/INF9999-20271-SH-2800 \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF9999","codeSession":20271,"local":"SH-2800","codeEnseignant":"TREJ02","maxInscriptions":40}' | jq .
```

```json
{
  "statut": 404,
  "erreur": "Le groupe-cours INF9999-20271-SH-2800 n'existe pas"
}
```

### Test 16 : Mettre à jour un groupe-cours avec un identifiant différent de celui de l'URI
**Requête :** `PUT /groupes-cours/{id}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X PUT http://localhost:9090/api/groupes-cours/INF2120-20271-SH-2800 \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF2120","codeSession":20271,"local":"PK-9999","codeEnseignant":"TREJ02","maxInscriptions":40}' | jq .
```

```json
{
  "statut": 404,
  "erreur": "L'identifiant de la representation (INF2120-20271-PK-9999) ne correspond pas a l'identifiant de l'URI (INF2120-20271-SH-2800)"
}
```

### Test 17 : Mettre à jour un groupe-cours avec un enseignant qui n'existe pas
**Requête :** `PUT /groupes-cours/{id}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X PUT http://localhost:9090/api/groupes-cours/INF2120-20271-SH-2800 \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF2120","codeSession":20271,"local":"SH-2800","codeEnseignant":"INCONNU","maxInscriptions":40}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "L'enseignant INCONNU n'existe pas"
}
```

### Test 18 : Réduire la capacité sous le nombre d'inscrits
**Requête :** `PUT /groupes-cours/{id}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X PUT http://localhost:9090/api/groupes-cours/INF5153-20263-PK-1140 \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF5153","codeSession":20263,"local":"PK-1140","codeEnseignant":"BERC01","maxInscriptions":1}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le nombre maximal d'inscriptions (1) ne peut pas etre plus petit que le nombre d'inscrits (2)"
}
```

### Test 19 : Supprimer un groupe-cours
**Requête :** `DELETE /groupes-cours/{id}`, **Code attendu :** `204 No Content`

La réponse n'a pas de contenu, donc seul le code HTTP est affiché.

```bash
curl -s -o /dev/null -w "%{http_code}\n" -X DELETE http://localhost:9090/api/groupes-cours/INF2120-20271-SH-2800
```

```
204
```

### Test 20 : Supprimer un groupe-cours qui n'existe pas
**Requête :** `DELETE /groupes-cours/{id}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X DELETE http://localhost:9090/api/groupes-cours/INF2120-20271-SH-2800 | jq .
```

```json
{
  "statut": 404,
  "erreur": "Le groupe-cours INF2120-20271-SH-2800 n'existe pas"
}
```

### Test 21 : Supprimer un groupe-cours qui a des inscriptions
**Requête :** `DELETE /groupes-cours/{id}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X DELETE http://localhost:9090/api/groupes-cours/INF5153-20263-PK-1140 | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le groupe-cours INF5153-20263-PK-1140 ne peut pas etre supprime car il a des inscriptions"
}
```

## Étudiants inscrits à un cours durant la session en cours (F1)

### Test 1 : Étudiants inscrits au cours INF5153 (deux groupes-cours)
**Requête :** `GET /etudiants/inscrits?cours={sigle}`, **Code attendu :** `200 OK`

```bash
curl -s "http://localhost:9090/api/etudiants/inscrits?cours=INF5153" | jq .
```

```json
[
  {
    "codePermanent": "CHEC03039903",
    "nom": "Chen",
    "prenom": "Chao",
    "codeProgramme": 7316,
    "statut": "INTERNATIONAL",
    "idGroupe": "INF5153-20263-PK-1140"
  },
  {
    "codePermanent": "TREA01019901",
    "nom": "Tremblay",
    "prenom": "Alice",
    "codeProgramme": 7316,
    "statut": "QUEBEC",
    "idGroupe": "INF5153-20263-PK-1140"
  },
  {
    "codePermanent": "ROYM02029902",
    "nom": "Roy",
    "prenom": "Marc",
    "codeProgramme": 7316,
    "statut": "CANADA_HORS_QUEBEC",
    "idGroupe": "INF5153-20263-PK-1620"
  }
]
```

### Test 2 : Étudiants inscrits au cours INF1070 (une inscription abandonnée est exclue)
**Requête :** `GET /etudiants/inscrits?cours={sigle}`, **Code attendu :** `200 OK`

Sophie Lavoie (LAVS05059905) a abandonné le groupe INF1070-20263-SH-3420 : elle n'apparaît pas.

```bash
curl -s "http://localhost:9090/api/etudiants/inscrits?cours=INF1070" | jq .
```

```json
[
  {
    "codePermanent": "DIAF04049904",
    "nom": "Diallo",
    "prenom": "Fatou",
    "codeProgramme": 7416,
    "statut": "INTERNATIONAL",
    "idGroupe": "INF1070-20263-SH-3420"
  },
  {
    "codePermanent": "MART06069906",
    "nom": "Martin",
    "prenom": "Thomas",
    "codeProgramme": 4733,
    "statut": "CANADA_HORS_QUEBEC",
    "idGroupe": "INF1070-20263-SH-3420"
  }
]
```

### Test 3 : Cours qui n'a aucun groupe-cours durant la session en cours
**Requête :** `GET /etudiants/inscrits?cours={sigle}`, **Code attendu :** `200 OK`

```bash
curl -s "http://localhost:9090/api/etudiants/inscrits?cours=MAT1060" | jq .
```

```json
[]
```

### Test 4 : Paramètre cours absent
**Requête :** `GET /etudiants/inscrits`, **Code attendu :** `400 Bad Request`

```bash
curl -s http://localhost:9090/api/etudiants/inscrits | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le parametre cours est obligatoire"
}
```

### Test 5 : Cours qui n'existe pas
**Requête :** `GET /etudiants/inscrits?cours={sigle}`, **Code attendu :** `404 Not Found`

```bash
curl -s "http://localhost:9090/api/etudiants/inscrits?cours=INF0000" | jq .
```

```json
{
  "statut": 404,
  "erreur": "Le cours INF0000 n'existe pas"
}
```

## Inscription

### Test 1 : Retrouver toutes les inscriptions
**Requête :** `GET /inscriptions`, **Code attendu :** `200 OK`

La liste contient 20 inscriptions. Pour garder le rapport lisible, `jq` affiche seulement
le nombre d'inscriptions et la première.

```bash
curl -s http://localhost:9090/api/inscriptions | jq '{nombre: length, premiere: .[0]}'
```

```json
{
  "nombre": 20,
  "premiere": {
    "codePermanent": "TREA01019901",
    "idGroupe": "INF1070-20253-PK-1140",
    "dateInscription": "2026-11-23",
    "dateAbandon": null,
    "note": null
  }
}
```

### Test 2 : Retrouver une inscription existante
**Requête :** `GET /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `200 OK`

```bash
curl -s http://localhost:9090/api/inscriptions/CHEC03039903/INF5153-20263-PK-1140 | jq .
```

```json
{
  "codePermanent": "CHEC03039903",
  "idGroupe": "INF5153-20263-PK-1140",
  "dateInscription": "2026-11-23",
  "dateAbandon": null,
  "note": null
}
```

### Test 3 : Retrouver une inscription qui n'existe pas
**Requête :** `GET /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `404 Not Found`

```bash
curl -s http://localhost:9090/api/inscriptions/INCONNU/INF5153-20263-PK-1140 | jq .
```

```json
{
  "statut": 404,
  "erreur": "L'inscription de l'etudiant INCONNU au groupe INF5153-20263-PK-1140 n'existe pas"
}
```

### Test 4 : Créer une inscription avec une date et une note
**Requête :** `POST /inscriptions`, **Code attendu :** `201 Created`

```bash
curl -s -X POST http://localhost:9090/api/inscriptions \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"CHEC03039903","idGroupe":"INF1070-20263-SH-3420","dateInscription":"2026-09-10","dateAbandon":null,"note":85.5}' | jq .
```

```json
{
  "codePermanent": "CHEC03039903",
  "idGroupe": "INF1070-20263-SH-3420",
  "dateInscription": "2026-09-10",
  "dateAbandon": null,
  "note": 85.5
}
```

### Test 5 : Créer une inscription qui existe déjà
**Requête :** `POST /inscriptions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/inscriptions \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"CHEC03039903","idGroupe":"INF1070-20263-SH-3420","dateInscription":"2026-09-10","dateAbandon":null,"note":85.5}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "L'etudiant CHEC03039903 a deja une inscription au groupe INF1070-20263-SH-3420"
}
```

### Test 6 : Créer une inscription pour un étudiant qui n'existe pas
**Requête :** `POST /inscriptions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/inscriptions \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"INCONNU","idGroupe":"INF3135-20263-SH-2800"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "L'etudiant INCONNU n'existe pas"
}
```

### Test 7 : Créer une inscription à un groupe-cours qui n'existe pas
**Requête :** `POST /inscriptions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/inscriptions \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"CHEC03039903","idGroupe":"INCONNU"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le groupe-cours INCONNU n'existe pas"
}
```

### Test 8 : Créer une inscription à un cours hors programme
**Requête :** `POST /inscriptions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/inscriptions \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"DIAF04049904","idGroupe":"INF5153-20263-PK-1140"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le cours INF5153 ne fait pas partie du programme 7416"
}
```

### Test 9 : Créer une inscription avec une note invalide
**Requête :** `POST /inscriptions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/inscriptions \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"CHEC03039903","idGroupe":"INF3135-20263-SH-2800","note":120}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La note doit etre entre 0 et 100"
}
```

### Test 10 : Créer une inscription avec une date impossible
**Requête :** `POST /inscriptions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/inscriptions \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"CHEC03039903","idGroupe":"INF3135-20263-SH-2800","dateInscription":"2026-02-30"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "dateInscription contient une date invalide"
}
```

### Test 11 : Mettre à jour la note d'une inscription
**Requête :** `PUT /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `200 OK`

```bash
curl -s -X PUT http://localhost:9090/api/inscriptions/CHEC03039903/INF5153-20263-PK-1140 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"CHEC03039903","idGroupe":"INF5153-20263-PK-1140","dateInscription":"2026-11-23","dateAbandon":null,"note":90}' | jq .
```

```json
{
  "codePermanent": "CHEC03039903",
  "idGroupe": "INF5153-20263-PK-1140",
  "dateInscription": "2026-11-23",
  "dateAbandon": null,
  "note": 90.0
}
```

### Test 12 : Mettre à jour une inscription avec une date d'abandon invalide
**Requête :** `PUT /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X PUT http://localhost:9090/api/inscriptions/CHEC03039903/INF5153-20263-PK-1140 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"CHEC03039903","idGroupe":"INF5153-20263-PK-1140","dateInscription":"2026-11-23","dateAbandon":"2026-11-22","note":95}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La date d'abandon precede la date d'inscription"
}
```

### Test 13 : Vérifier que l'inscription n'a pas été modifiée en partie
**Requête :** `GET /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `200 OK`

Après l'erreur du test 12, la note doit encore être 90 et non 95.

```bash
curl -s http://localhost:9090/api/inscriptions/CHEC03039903/INF5153-20263-PK-1140 | jq .
```

```json
{
  "codePermanent": "CHEC03039903",
  "idGroupe": "INF5153-20263-PK-1140",
  "dateInscription": "2026-11-23",
  "dateAbandon": null,
  "note": 90.0
}
```

### Test 14 : Mettre à jour une inscription avec des identifiants différents de ceux de l'URI
**Requête :** `PUT /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X PUT http://localhost:9090/api/inscriptions/CHEC03039903/INF5153-20263-PK-1140 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"AUTRE","idGroupe":"INF5153-20263-PK-1140","dateInscription":"2026-11-23","dateAbandon":null,"note":90}' | jq .
```

```json
{
  "statut": 404,
  "erreur": "Les identifiants de la representation ne correspondent pas a ceux de l'URI de l'inscription de l'etudiant CHEC03039903 au groupe INF5153-20263-PK-1140"
}
```

### Test 15 : Mettre à jour une inscription qui n'existe pas
**Requête :** `PUT /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X PUT http://localhost:9090/api/inscriptions/INCONNU/INF5153-20263-PK-1140 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"INCONNU","idGroupe":"INF5153-20263-PK-1140","dateInscription":"2026-11-23","dateAbandon":null,"note":90}' | jq .
```

```json
{
  "statut": 404,
  "erreur": "L'inscription de l'etudiant INCONNU au groupe INF5153-20263-PK-1140 n'existe pas"
}
```

### Test 16 : Abandonner une inscription
**Requête :** `PUT /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `200 OK`

```bash
curl -s -X PUT http://localhost:9090/api/inscriptions/CHEC03039903/INF5153-20263-PK-1140 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"CHEC03039903","idGroupe":"INF5153-20263-PK-1140","dateInscription":"2026-11-23","dateAbandon":"2026-11-23","note":90}' | jq .
```

```json
{
  "codePermanent": "CHEC03039903",
  "idGroupe": "INF5153-20263-PK-1140",
  "dateInscription": "2026-11-23",
  "dateAbandon": "2026-11-23",
  "note": 90.0
}
```

### Test 17 : Répéter le même abandon
**Requête :** `PUT /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `200 OK`

```bash
curl -s -X PUT http://localhost:9090/api/inscriptions/CHEC03039903/INF5153-20263-PK-1140 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"CHEC03039903","idGroupe":"INF5153-20263-PK-1140","dateInscription":"2026-11-23","dateAbandon":"2026-11-23","note":90}' | jq .
```

```json
{
  "codePermanent": "CHEC03039903",
  "idGroupe": "INF5153-20263-PK-1140",
  "dateInscription": "2026-11-23",
  "dateAbandon": "2026-11-23",
  "note": 90.0
}
```

### Test 18 : Modifier la note d'une inscription abandonnée
**Requête :** `PUT /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X PUT http://localhost:9090/api/inscriptions/CHEC03039903/INF5153-20263-PK-1140 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"CHEC03039903","idGroupe":"INF5153-20263-PK-1140","dateInscription":"2026-11-23","dateAbandon":"2026-11-23","note":95}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Une inscription abandonnee ne peut pas etre modifiee"
}
```

### Test 19 : Réactiver une inscription abandonnée
**Requête :** `PUT /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X PUT http://localhost:9090/api/inscriptions/CHEC03039903/INF5153-20263-PK-1140 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"CHEC03039903","idGroupe":"INF5153-20263-PK-1140","dateInscription":"2026-11-23","dateAbandon":null,"note":90}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Une inscription abandonnee ne peut pas etre modifiee"
}
```

### Test 20 : Supprimer une inscription
**Requête :** `DELETE /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `204 No Content`

La réponse n'a pas de contenu, donc seul le code HTTP est affiché.

```bash
curl -s -o /dev/null -w "%{http_code}\n" -X DELETE http://localhost:9090/api/inscriptions/CHEC03039903/INF5153-20263-PK-1140
```

```
204
```

### Test 21 : Retrouver une inscription supprimée
**Requête :** `GET /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `404 Not Found`

```bash
curl -s http://localhost:9090/api/inscriptions/CHEC03039903/INF5153-20263-PK-1140 | jq .
```

```json
{
  "statut": 404,
  "erreur": "L'inscription de l'etudiant CHEC03039903 au groupe INF5153-20263-PK-1140 n'existe pas"
}
```

### Test 22 : Supprimer une inscription qui n'existe plus
**Requête :** `DELETE /inscriptions/{codePermanent}/{idGroupe}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X DELETE http://localhost:9090/api/inscriptions/CHEC03039903/INF5153-20263-PK-1140 | jq .
```

```json
{
  "statut": 404,
  "erreur": "L'inscription de l'etudiant CHEC03039903 au groupe INF5153-20263-PK-1140 n'existe pas"
}
```

### Test 23 : Créer une inscription avec un JSON mal formaté
**Requête :** `POST /inscriptions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/inscriptions \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"CHEC03039903"' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le document JSON est mal forme"
}
```

### Test 24 : Créer une inscription avec une note du mauvais type
**Requête :** `POST /inscriptions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/inscriptions \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"CHEC03039903","idGroupe":"INF3135-20263-SH-2800","note":"abc"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La structure ou le type des donnees JSON est invalide"
}
```

## Inscriptions internationales

### Test 1 : Inscriptions internationales du programme 7316 à l'automne 2026
**Requête :** `GET /inscriptions/internationales`, **Code attendu :** `200 OK`

```bash
curl -s "http://localhost:9090/api/inscriptions/internationales?session=20263&programme=7316" | jq .
```

```json
[
  {
    "codePermanent": "CHEC03039903",
    "idGroupe": "INF5153-20263-PK-1140",
    "dateInscription": "2026-11-23",
    "dateAbandon": null,
    "note": null
  }
]
```

### Test 2 : Inscriptions internationales du programme 7416 à l'automne 2026
**Requête :** `GET /inscriptions/internationales`, **Code attendu :** `200 OK`

```bash
curl -s "http://localhost:9090/api/inscriptions/internationales?session=20263&programme=7416" | jq .
```

```json
[
  {
    "codePermanent": "DIAF04049904",
    "idGroupe": "INF1070-20263-SH-3420",
    "dateInscription": "2026-11-23",
    "dateAbandon": null,
    "note": null
  }
]
```

### Test 3 : Programme sans inscription internationale
**Requête :** `GET /inscriptions/internationales`, **Code attendu :** `200 OK`

```bash
curl -s "http://localhost:9090/api/inscriptions/internationales?session=20263&programme=4733" | jq .
```

```json
[]
```

### Test 4 : Paramètre programme absent
**Requête :** `GET /inscriptions/internationales`, **Code attendu :** `400 Bad Request`

```bash
curl -s "http://localhost:9090/api/inscriptions/internationales?session=20263" | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le parametre programme est obligatoire"
}
```

### Test 5 : Paramètre session invalide
**Requête :** `GET /inscriptions/internationales`, **Code attendu :** `400 Bad Request`

```bash
curl -s "http://localhost:9090/api/inscriptions/internationales?session=abc&programme=7316" | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le parametre session doit etre un code AAAAS valide (1 = hiver, 2 = ete, 3 = automne)"
}
```

### Test 6 : Programme qui n'existe pas
**Requête :** `GET /inscriptions/internationales`, **Code attendu :** `404 Not Found`

```bash
curl -s "http://localhost:9090/api/inscriptions/internationales?session=20263&programme=9999" | jq .
```

```json
{
  "statut": 404,
  "erreur": "Le programme 9999 n'existe pas"
}
```

### Test 7 : Session qui n'existe pas
**Requête :** `GET /inscriptions/internationales`, **Code attendu :** `404 Not Found`

```bash
curl -s "http://localhost:9090/api/inscriptions/internationales?session=20993&programme=7316" | jq .
```

```json
{
  "statut": 404,
  "erreur": "La session 20993 n'existe pas"
}
```

## Session

### Test 1 : Retrouver toutes les sessions
**Requête :** `GET /sessions`, **Code attendu :** `200 OK`

```bash
curl -s http://localhost:9090/api/sessions | jq .
```

```json
[
  {
    "codeSession": 20253,
    "dateDebut": "2025-09-02",
    "dateFin": "2025-12-21"
  },
  {
    "codeSession": 20261,
    "dateDebut": "2026-01-06",
    "dateFin": "2026-04-23"
  },
  {
    "codeSession": 20262,
    "dateDebut": "2026-05-04",
    "dateFin": "2026-08-21"
  },
  {
    "codeSession": 20263,
    "dateDebut": "2026-09-02",
    "dateFin": "2026-12-21"
  },
  {
    "codeSession": 20271,
    "dateDebut": "2027-01-06",
    "dateFin": "2027-04-23"
  },
  {
    "codeSession": 20272,
    "dateDebut": "2027-05-04",
    "dateFin": "2027-08-21"
  }
]
```

### Test 2 : Retrouver une session existante
**Requête :** `GET /sessions/{code}`, **Code attendu :** `200 OK`

```bash
curl -s http://localhost:9090/api/sessions/20263 | jq .
```

```json
{
  "codeSession": 20263,
  "dateDebut": "2026-09-02",
  "dateFin": "2026-12-21"
}
```

### Test 3 : Retrouver une session qui n'existe pas
**Requête :** `GET /sessions/{code}`, **Code attendu :** `404 Not Found`

```bash
curl -s http://localhost:9090/api/sessions/20283 | jq .
```

```json
{
  "statut": 404,
  "erreur": "La session 20283 n'existe pas"
}
```

### Test 4 : Créer une session avec ses dates
**Requête :** `POST /sessions`, **Code attendu :** `201 Created`

```bash
curl -s -X POST http://localhost:9090/api/sessions \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20273,"dateDebut":"2027-09-01","dateFin":"2027-12-20"}' | jq .
```

```json
{
  "codeSession": 20273,
  "dateDebut": "2027-09-01",
  "dateFin": "2027-12-20"
}
```

### Test 5 : Créer une session sans dates (calendrier par défaut de la fabrique)
**Requête :** `POST /sessions`, **Code attendu :** `201 Created`

Les dates sont absentes : l'API utilise le calendrier de la fabrique de session d'hiver (patron Factory Method).

```bash
curl -s -X POST http://localhost:9090/api/sessions \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20281}' | jq .
```

```json
{
  "codeSession": 20281,
  "dateDebut": "2028-01-06",
  "dateFin": "2028-04-23"
}
```

### Test 6 : Créer une session qui existe déjà
**Requête :** `POST /sessions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/sessions \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20263,"dateDebut":"2026-09-02","dateFin":"2026-12-21"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La session 20263 existe deja"
}
```

### Test 7 : Créer une session avec un code invalide
**Requête :** `POST /sessions`, **Code attendu :** `400 Bad Request`

Le dernier chiffre du code doit être 1 (hiver), 2 (été) ou 3 (automne).

```bash
curl -s -X POST http://localhost:9090/api/sessions \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20284,"dateDebut":"2028-09-01","dateFin":"2028-12-20"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le code de session 20284 est invalide : format AAAAS attendu (1 = hiver, 2 = ete, 3 = automne)"
}
```

### Test 8 : Créer une session sans code
**Requête :** `POST /sessions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/sessions \
  -H "Content-Type: application/json" \
  -d '{"dateDebut":"2028-05-01","dateFin":"2028-08-20"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le code de la session est obligatoire"
}
```

### Test 9 : Créer une session dont la date de fin précède la date de début
**Requête :** `POST /sessions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/sessions \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20282,"dateDebut":"2028-08-20","dateFin":"2028-05-01"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La date de fin precede la date de debut"
}
```

### Test 10 : Créer une session avec une date impossible
**Requête :** `POST /sessions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/sessions \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20282,"dateDebut":"2028-13-40","dateFin":"2028-08-20"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Les dates doivent etre valides et au format AAAA-MM-JJ"
}
```

### Test 11 : Créer une session avec une seule date
**Requête :** `POST /sessions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/sessions \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20282,"dateDebut":"2028-05-01"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La date de debut et la date de fin doivent etre fournies ensemble"
}
```

### Test 12 : Créer une session avec une date de début hors de son année
**Requête :** `POST /sessions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/sessions \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20282,"dateDebut":"2027-05-01","dateFin":"2027-08-20"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La date de debut doit etre dans l'annee 2028 de la session 20282"
}
```

### Test 13 : Créer une session qui chevauche une autre session
**Requête :** `POST /sessions`, **Code attendu :** `400 Bad Request`

La session 20281 créée au test 5 se termine le 2028-04-23.

```bash
curl -s -X POST http://localhost:9090/api/sessions \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20282,"dateDebut":"2028-04-01","dateFin":"2028-08-20"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Les dates de la session 20282 chevauchent celles de la session 20281"
}
```

### Test 14 : Créer une session avec un JSON mal formaté
**Requête :** `POST /sessions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/sessions \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20282, "dateDebut":' | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le document JSON est mal forme"
}
```

### Test 15 : Créer une session avec un code du mauvais type
**Requête :** `POST /sessions`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X POST http://localhost:9090/api/sessions \
  -H "Content-Type: application/json" \
  -d '{"codeSession":"abc","dateDebut":"2028-05-01","dateFin":"2028-08-20"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La structure ou le type des donnees JSON est invalide"
}
```

### Test 16 : Mettre à jour une session existante
**Requête :** `PUT /sessions/{code}`, **Code attendu :** `200 OK`

```bash
curl -s -X PUT http://localhost:9090/api/sessions/20273 \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20273,"dateDebut":"2027-09-03","dateFin":"2027-12-22"}' | jq .
```

```json
{
  "codeSession": 20273,
  "dateDebut": "2027-09-03",
  "dateFin": "2027-12-22"
}
```

### Test 17 : Vérifier la mise à jour
**Requête :** `GET /sessions/{code}`, **Code attendu :** `200 OK`

```bash
curl -s http://localhost:9090/api/sessions/20273 | jq .
```

```json
{
  "codeSession": 20273,
  "dateDebut": "2027-09-03",
  "dateFin": "2027-12-22"
}
```

### Test 18 : Mettre à jour une session qui n'existe pas
**Requête :** `PUT /sessions/{code}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X PUT http://localhost:9090/api/sessions/20283 \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20283,"dateDebut":"2028-09-01","dateFin":"2028-12-20"}' | jq .
```

```json
{
  "statut": 404,
  "erreur": "La session 20283 n'existe pas"
}
```

### Test 19 : Mettre à jour une session avec un code différent de celui de l'URI
**Requête :** `PUT /sessions/{code}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X PUT http://localhost:9090/api/sessions/20273 \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20272,"dateDebut":"2027-09-03","dateFin":"2027-12-22"}' | jq .
```

```json
{
  "statut": 404,
  "erreur": "Le code de la representation (20272) ne correspond pas au code de l'URI (20273)"
}
```

### Test 20 : Mettre à jour une session avec des dates invalides
**Requête :** `PUT /sessions/{code}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X PUT http://localhost:9090/api/sessions/20273 \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20273,"dateDebut":"2027-12-22","dateFin":"2027-09-03"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La date de fin precede la date de debut"
}
```

### Test 21 : Mettre à jour une session sans ses dates
**Requête :** `PUT /sessions/{code}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X PUT http://localhost:9090/api/sessions/20273 \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20273}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La date de debut et la date de fin sont obligatoires pour une mise a jour"
}
```

### Test 22 : Mettre à jour une session utilisée par un groupe-cours
**Requête :** `PUT /sessions/{code}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X PUT http://localhost:9090/api/sessions/20263 \
  -H "Content-Type: application/json" \
  -d '{"codeSession":20263,"dateDebut":"2026-09-03","dateFin":"2026-12-20"}' | jq .
```

```json
{
  "statut": 400,
  "erreur": "La session 20263 ne peut pas etre modifiee car elle est utilisee par un groupe-cours"
}
```

### Test 23 : Supprimer une session
**Requête :** `DELETE /sessions/{code}`, **Code attendu :** `204 No Content`

La réponse n'a pas de contenu, donc seul le code HTTP est affiché.

```bash
curl -s -o /dev/null -w "%{http_code}\n" -X DELETE http://localhost:9090/api/sessions/20281
```

```
204
```

### Test 24 : Retrouver une session supprimée
**Requête :** `GET /sessions/{code}`, **Code attendu :** `404 Not Found`

```bash
curl -s http://localhost:9090/api/sessions/20281 | jq .
```

```json
{
  "statut": 404,
  "erreur": "La session 20281 n'existe pas"
}
```

### Test 25 : Supprimer une session qui n'existe pas
**Requête :** `DELETE /sessions/{code}`, **Code attendu :** `404 Not Found`

```bash
curl -s -X DELETE http://localhost:9090/api/sessions/20283 | jq .
```

```json
{
  "statut": 404,
  "erreur": "La session 20283 n'existe pas"
}
```

### Test 26 : Supprimer une session utilisée par un groupe-cours
**Requête :** `DELETE /sessions/{code}`, **Code attendu :** `400 Bad Request`

```bash
curl -s -X DELETE http://localhost:9090/api/sessions/20263 | jq .
```

```json
{
  "statut": 400,
  "erreur": "La session 20263 ne peut pas etre supprimee car elle est utilisee par un groupe-cours"
}
```

## Montant payé par catégorie d'étudiants (F3)

### Test 1 : Programme 7316 pour l'année 2025-2026
**Requête :** `GET /facturation/categories`, **Code attendu :** `200 OK`

```bash
curl -s "http://localhost:9090/api/facturation/categories?programme=7316&annee=2025-2026" | jq .
```

```json
{
  "sessions": [
    {
      "session": "Automne 2025",
      "quebec": 300.00,
      "canada": 900.00,
      "international": 2700.00,
      "total": 3900.00
    },
    {
      "session": "Hiver 2026",
      "quebec": 300.00,
      "canada": 0.00,
      "international": 2700.00,
      "total": 3000.00
    },
    {
      "session": "Été 2026",
      "quebec": 0.00,
      "canada": 900.00,
      "international": 0.00,
      "total": 900.00
    }
  ],
  "total_annee": 7800.00
}
```

### Test 2 : Programme 7416 pour l'année 2026-2027
**Requête :** `GET /facturation/categories`, **Code attendu :** `200 OK`

L'inscription abandonnée de Sophie (statut Québec) à l'automne 2026 n'est pas comptée.

```bash
curl -s "http://localhost:9090/api/facturation/categories?programme=7416&annee=2026-2027" | jq .
```

```json
{
  "sessions": [
    {
      "session": "Automne 2026",
      "quebec": 0.00,
      "canada": 0.00,
      "international": 2700.00,
      "total": 2700.00
    },
    {
      "session": "Hiver 2027",
      "quebec": 0.00,
      "canada": 0.00,
      "international": 0.00,
      "total": 0.00
    },
    {
      "session": "Été 2027",
      "quebec": 0.00,
      "canada": 0.00,
      "international": 0.00,
      "total": 0.00
    }
  ],
  "total_annee": 2700.00
}
```

### Test 3 : Programme sans inscription durant l'année
**Requête :** `GET /facturation/categories`, **Code attendu :** `200 OK`

```bash
curl -s "http://localhost:9090/api/facturation/categories?programme=4733&annee=2025-2026" | jq .
```

```json
{
  "sessions": [
    {
      "session": "Automne 2025",
      "quebec": 0.00,
      "canada": 0.00,
      "international": 0.00,
      "total": 0.00
    },
    {
      "session": "Hiver 2026",
      "quebec": 0.00,
      "canada": 0.00,
      "international": 0.00,
      "total": 0.00
    },
    {
      "session": "Été 2026",
      "quebec": 0.00,
      "canada": 0.00,
      "international": 0.00,
      "total": 0.00
    }
  ],
  "total_annee": 0.00
}
```

### Test 4 : Paramètre programme absent
**Requête :** `GET /facturation/categories`, **Code attendu :** `400 Bad Request`

```bash
curl -s "http://localhost:9090/api/facturation/categories?annee=2025-2026" | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le parametre programme est obligatoire"
}
```

### Test 5 : Paramètre annee absent
**Requête :** `GET /facturation/categories`, **Code attendu :** `400 Bad Request`

```bash
curl -s "http://localhost:9090/api/facturation/categories?programme=7316" | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le parametre annee est obligatoire"
}
```

### Test 6 : Paramètre annee invalide
**Requête :** `GET /facturation/categories`, **Code attendu :** `400 Bad Request`

```bash
curl -s "http://localhost:9090/api/facturation/categories?programme=7316&annee=2025-2027" | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le parametre annee doit avoir le format AAAA-AAAA avec deux annees consecutives (ex. 2025-2026)"
}
```

### Test 7 : Paramètre programme invalide
**Requête :** `GET /facturation/categories`, **Code attendu :** `400 Bad Request`

```bash
curl -s "http://localhost:9090/api/facturation/categories?programme=abc&annee=2025-2026" | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le parametre programme doit etre un entier positif"
}
```

### Test 8 : Programme qui n'existe pas
**Requête :** `GET /facturation/categories`, **Code attendu :** `404 Not Found`

```bash
curl -s "http://localhost:9090/api/facturation/categories?programme=9999&annee=2025-2026" | jq .
```

```json
{
  "statut": 404,
  "erreur": "Le programme 9999 n'existe pas"
}
```

### Test 9 : Année sans aucune session
**Requête :** `GET /facturation/categories`, **Code attendu :** `404 Not Found`

```bash
curl -s "http://localhost:9090/api/facturation/categories?programme=7316&annee=2030-2031" | jq .
```

```json
{
  "statut": 404,
  "erreur": "Aucune session n'existe pour l'annee universitaire 2030-2031"
}
```

## Total facturé par programme (F4)

### Test 1 : Totaux par programme pour l'année 2026-2027
**Requête :** `GET /facturation/programmes`, **Code attendu :** `200 OK`

```bash
curl -s "http://localhost:9090/api/facturation/programmes?annee=2026-2027" | jq .
```

```json
{
  "programmes": [
    {
      "code_programme": "7316",
      "total": 6900.00
    },
    {
      "code_programme": "7416",
      "total": 2700.00
    },
    {
      "code_programme": "4733",
      "total": 900.00
    }
  ],
  "total_programmes": 10500.00
}
```

### Test 2 : Totaux par programme pour l'année 2025-2026
**Requête :** `GET /facturation/programmes`, **Code attendu :** `200 OK`

```bash
curl -s "http://localhost:9090/api/facturation/programmes?annee=2025-2026" | jq .
```

```json
{
  "programmes": [
    {
      "code_programme": "7416",
      "total": 12400.00
    },
    {
      "code_programme": "7316",
      "total": 7800.00
    },
    {
      "code_programme": "4733",
      "total": 0.00
    }
  ],
  "total_programmes": 20200.00
}
```

### Test 3 : Paramètre annee absent
**Requête :** `GET /facturation/programmes`, **Code attendu :** `400 Bad Request`

```bash
curl -s http://localhost:9090/api/facturation/programmes | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le parametre annee est obligatoire"
}
```

### Test 4 : Paramètre annee mal formaté
**Requête :** `GET /facturation/programmes`, **Code attendu :** `400 Bad Request`

```bash
curl -s "http://localhost:9090/api/facturation/programmes?annee=2026" | jq .
```

```json
{
  "statut": 400,
  "erreur": "Le parametre annee doit avoir le format AAAA-AAAA avec deux annees consecutives (ex. 2025-2026)"
}
```

### Test 5 : Année sans aucune session
**Requête :** `GET /facturation/programmes`, **Code attendu :** `404 Not Found`

```bash
curl -s "http://localhost:9090/api/facturation/programmes?annee=2030-2031" | jq .
```

```json
{
  "statut": 404,
  "erreur": "Aucune session n'existe pour l'annee universitaire 2030-2031"
}
```
