# Gestion des inscriptions universitaires

**Projet d'équipe** · Java

Application Java qui gère les inscriptions aux cours d'une université : étudiants, programmes, cours, groupes, sessions et facturation. Le projet met en pratique la conception orientée objet et six patrons de conception.

Projet réalisé en équipe de quatre à l'UQAM, dans le cours INF5153 (Génie logiciel : conception), à l'automne 2026.

## Fonctionnalités

- Inscrire un étudiant à un groupe et gérer les abandons.
- Appliquer les règles : quatre cours au maximum par session, places limitées, cours du programme seulement, pas de doublon.
- Lister les cours d'un programme offerts pendant la session en cours.
- Compter les inscrits d'un groupe et trouver le programme qui a le plus d'inscriptions.
- Calculer le total facturé par cours et par programme, selon le statut de l'étudiant.
- Faire tout ça par une API REST, avec des codes HTTP et des messages d'erreur clairs.

## Patrons de conception

| Patron | Rôle dans le projet | Classe principale |
|---|---|---|
| Builder | Construire un groupe-cours étape par étape | `GroupeCoursBuilder` |
| Factory Method | Créer une session à partir de son code | `FabriqueSession` |
| Adapter | Brancher le calendrier externe du Registrariat | `CalendrierRegistrariatAdapter` |
| Decorator | Ajouter les dates limites au portail étudiant | `DecorateurInscription` |
| Observer | Avertir le journal et les avis de places libérées | `InscriptionObserver` |
| State | Changer le comportement d'une inscription abandonnée | `InscriptionState` |

La tarification utilise aussi le patron Strategy (`PolitiqueTarification`).

## Technologies

Java 25, Maven, Jersey (API REST), JUnit 4 et Checkstyle.

## Lancer le projet

Il faut Java 25 et Maven.

```bash
# Compiler, vérifier le style et lancer les tests
mvn clean verify

# Démarrer l'API sur http://localhost:9090/api
mvn compile exec:java

# Lancer la démonstration dans le terminal, sans API
mvn compile exec:java -Dexec.mainClass="ca.uqam.info.inf5153.Main"
```

Une fois l'API démarrée, essayez par exemple :

```bash
curl -s http://localhost:9090/api/cours | jq
curl -s 'http://localhost:9090/api/facturation/programmes?annee=2025-2026' | jq
```

## Organisation du code

| Dossier | Contenu |
|---|---|
| `domain` | Entités, énumérations et règles liées à leur état |
| `depot` | Stockage générique en mémoire |
| `service` | Interfaces et implémentations des services |
| `externe` | Calendrier du Registrariat, simulé |
| `api` | Ressources REST, représentations JSON, gestion des erreurs et données de démonstration |
| `docs` | Documents de conception et diagrammes UML |
| `scripts` | Commandes `curl` pour essayer une partie de l'API |

## Documentation

- [Conception du système](docs/conception.md) : analyse du code de départ, nouvelle architecture et diagrammes de séquence.
- [API REST](docs/api-rest.md) : routes et règles de validation.
- [Tests de l'API](docs/tests-api.md) : 144 cas avec les commandes `curl` et les réponses.
- [Patrons de conception](docs/patrons-de-conception.md) : le problème, la solution et les tests pour chaque patron.

![Diagramme de classes](docs/uml/diagramme_classes_v2.png)

## Limites

- Les données sont gardées en mémoire et disparaissent à la fermeture.
- Il n'y a ni authentification ni gestion des requêtes simultanées : c'est un projet pédagogique, pas un service à mettre en production.
- Les personnes, les codes permanents et les tarifs sont fictifs.
