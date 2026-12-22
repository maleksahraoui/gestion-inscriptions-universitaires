# Conception du système

Ce projet porte sur la conception d'un système de gestion des inscriptions universitaires. Le système représente les étudiants, les programmes, les cours, les groupes-cours et les sessions. Il doit encadrer les inscriptions, notamment par une limite de quatre cours par étudiant et par session, puis permettre la consultation de statistiques et le calcul des montants facturés.

Le travail comporte deux étapes de conception. La première consiste à analyser le code fourni, à identifier ses lacunes et à proposer une structure améliorée sans les nouvelles fonctionnalités. La seconde complète cette structure pour répondre aux fonctionnalités F1 à F5, dont la facturation selon le statut de l'étudiant.

Ce rapport présente le domaine initial, les lacunes relevées, les conceptions améliorées, l'implémentation Java, les diagrammes de séquence et les résultats des tests. Les objets sont conservés en mémoire et manipulés directement par les services et les tests unitaires. Aucune interface utilisateur n'est nécessaire pour le périmètre demandé.

## Diagramme de classe correspondant au code fourni

Le diagramme suivant présente les six classes du domaine initial : `Cours`, `Enseignant`, `Etudiant`, `GroupeCours`, `Inscription` et `Session`. Il conserve leurs attributs publics et leurs types d'origine, notamment `Number` et `int statut`.

![Diagramme de classes du domaine initial](uml/diagramme_classes_initial.png)

Le code source PlantUML se trouve dans `uml/diagramme_classes_initial.puml`.

Un groupe-cours référence un cours, un enseignant et une session. Une inscription relie un étudiant à un groupe-cours et contient les dates d'inscription et d'abandon ainsi qu'une note. L'étudiant est associé à un programme par un simple code numérique.

Cette figure est limitée au domaine : les services, leurs opérations et les constructeurs ne sont pas détaillés. Les agrégations représentent les regroupements retenus dans le dessin, sans démontrer une gestion particulière du cycle de vie des objets dans le code Java. Les multiplicités `1` expriment les liens métier attendus, mais le code initial ne vérifie pas systématiquement que ces références sont présentes.

## Lacunes dans la conception initiale

L'analyse des classes du domaine et des services met en évidence neuf lacunes principales.

### 1. Dépendance aux implémentations concrètes

Les classes `CoursServiceImpl`, `EnseignantServiceImpl`, `EtudiantServiceImpl`, `GroupeCoursServiceImpl`, `InscriptionServiceImpl` et `SessionServiceImpl` ne réalisent aucune interface de service.

Les clients dépendent donc directement des implémentations. Cela complique leur remplacement par une autre stratégie de stockage ou par un double de test. L'absence d'interface ne rend pas les tests impossibles, mais elle limite les possibilités de substitution.

### 2. Retour de null pour une collection vide

Des méthodes comme `CoursServiceImpl.getTousCours()` et `InscriptionServiceImpl.getInscriptions()` retournent `null` lorsque leur résultat est vide.

Le client doit vérifier la présence de la collection avant de la parcourir, sous peine de provoquer une `NullPointerException`. Une liste vide permettrait de conserver un contrat uniforme. Pour une recherche d'un objet unique, `Optional` permettrait de représenter explicitement son absence.

### 3. Attributs publics et état non protégé

Les attributs des six classes du domaine sont publics. Ils peuvent être modifiés directement, sans validation.

Par exemple, l'instruction `etudiant.statut = 999` est autorisée par le type `int`, même si cette valeur ne représente aucun statut prévu. La liste publique de `CoursServiceImpl` expose également le stockage aux modifications extérieures.

### 4. Modèle de domaine anémique

Les classes du domaine contiennent principalement des attributs, un constructeur et une méthode `toString()`.

Elles ne prennent pas en charge les comportements liés à leur état, comme abandonner une inscription ou vérifier si une date appartient à une session. Les règles risquent alors d'être dispersées dans les services et leurs clients.

### 5. Duplication de la logique de stockage

Les six services répètent des opérations proches : conserver une liste, ajouter un objet, rechercher par une clé, modifier et supprimer.

Cette duplication augmente l'effort nécessaire pour faire évoluer une règle commune, par exemple le refus des clés dupliquées. Un dépôt générique peut mutualiser cette partie tout en laissant les règles métier dans les services concernés.

### 6. Règles d'inscription non appliquées

La méthode `InscriptionServiceImpl.addInscription()` ajoute directement une inscription à la liste.

Elle ne vérifie ni la limite de quatre cours par session ni la capacité du groupe. L'appartenance du cours au programme de l'étudiant n'est pas non plus contrôlée. La présence d'un attribut `maxInscriptions` ne suffit pas à faire respecter la capacité.

### 7. Types trop généraux

Le type `Number` représente des données de nature différente : codes, crédits, capacité et note. Il n'exprime pas précisément leur domaine de valeurs.

Le statut numérique permet également des valeurs arbitraires. Enfin, le simple `codeProgramme` ne donne pas accès aux cours offerts par le programme, alors que cette information est nécessaire aux règles d'inscription et à F1.

### 8. Identité métier non définie

Les classes initiales ne redéfinissent pas `equals()` et `hashCode()`.

Dans `InscriptionServiceImpl.getInscription()`, la comparaison des groupes-cours repose donc sur leur identité en mémoire. Deux instances représentant le même groupe peuvent être considérées différentes. Les recherches et le dédoublonnage doivent plutôt reposer sur une identité métier clairement définie.

### 9. Méthode non implémentée

La méthode `EtudiantServiceImpl.getEtudiantsCodeProgrammeSessionEnCours()` retourne toujours une liste vide.

Son existence ne signifie donc pas que la fonctionnalité fonctionne. Dans la nouvelle architecture, les recherches sont réorganisées autour des inscriptions et des groupes-cours, avec des comportements effectivement implémentés et testés.

## Nouvelle conception améliorée de la conception initiale, sans les nouvelles fonctionnalités

### Nouveau diagramme de classes

La conception v1 traite l'encapsulation, le stockage et les règles d'inscription avant l'ajout de F1 à F5.

![Conception améliorée sans les nouvelles fonctionnalités](uml/diagramme_classes_v1.png)

Le code source PlantUML se trouve dans `uml/diagramme_classes_v1.puml`.

### Encapsulation et comportements du domaine

Les attributs deviennent privés. Les informations d'identité sont stabilisées et les modifications de l'état d'une inscription passent par des méthodes métier.

La méthode `Inscription.abandonner(date)` refuse un second abandon et une date antérieure à l'inscription. `Session.contient(date)` vérifie l'appartenance à une session, bornes incluses. `Programme.ajouterCours(cours)` et `Programme.offreCours(cours)` regroupent les comportements concernant l'offre de cours.

L'étudiant référence désormais un objet `Programme`. Les énumérations `StatutEtudiant` et `TypeSession` remplacent des valeurs numériques peu explicites. Les codes, crédits et capacités utilisent des entiers. La note facultative utilise `Double` et est exposée par `Optional<Double>`.

### Mutualisation du stockage

Le stockage est confié à l'interface `Depot<T, K>` et à son implémentation `DepotEnMemoire<T, K>`.

Cette implémentation utilise une `LinkedHashMap` ainsi qu'une fonction d'extraction de clé fournie au constructeur. Elle refuse l'ajout d'une clé déjà présente, retourne un `Optional` pour une recherche et une copie non modifiable pour la liste des entités.

Le dépôt remplace la logique répétitive de stockage des anciens services, sans reprendre à l'identique toutes leurs anciennes opérations de modification.

### Services et règles métier

`InscriptionServiceImpl` coordonne les règles concernant plusieurs objets :

- maximum de quatre inscriptions actives par étudiant et par session ;
- respect de la capacité du groupe ;
- appartenance du cours au programme ;
- refus d'une seconde inscription du même étudiant au même groupe.

Une violation provoque une `RegleInscriptionException`.

`SessionServiceImpl` recherche la session contenant la date courante. Une `Clock` est injectée dans les services concernés pour contrôler la date utilisée et faciliter les tests.

### Identité des objets

Les entités redéfinissent `equals()` et `hashCode()` selon leur identité métier :

| Entité | Identité utilisée |
|---|---|
| `Cours` | Sigle |
| `Programme` | Code du programme |
| `Etudiant` | Code permanent |
| `Enseignant` | Code enseignant |
| `Session` | Code de session |
| `GroupeCours` | Sigle, code de session et local |
| `Inscription` | Code permanent et identifiant du groupe |

Dans le modèle actuel, les valeurs composant ces identités sont fixes. L'utilisation du local dans l'identifiant du groupe reste une limite : un numéro de groupe indépendant faciliterait une future gestion des changements de salle.

### Principes de conception mis en place

| Principe | Application |
|---|---|
| Encapsulation | Attributs privés et opérations contrôlant les changements d'état. |
| Responsabilité unique : SRP | Domaine pour l'état, dépôt pour le stockage et services pour la coordination métier. |
| Réduction de la duplication : DRY | Dépôt générique commun aux différents types d'entités. |
| Inversion des dépendances : DIP | Dépendances reçues sous forme d'interfaces dans les constructeurs. |
| Interfaces ciblées | Contrats distincts pour les opérations de session et d'inscription. |
| Gestion explicite de l'absence | `Optional` pour une valeur absente et liste vide pour une collection sans résultat. |
| Typage du domaine | Objets `Programme`, `StatutEtudiant` et `TypeSession`. |
| Identité stable | Comparaisons fondées sur les clés métier. |
| Testabilité | Injection des dépendances et d'une horloge contrôlable. |

Ces principes doivent être concrétisés dans le Java : un diagramme ou une interface ne garantit pas, à lui seul, la validation des données.

## Nouvelle conception améliorée incluant les choix de conception des nouvelles fonctionnalités

### Nouveau diagramme de classes

La conception v2 conserve la structure de la v1. Elle ajoute F1 à F3 au service d'inscription et introduit un service distinct pour la facturation.

![Conception améliorée avec les nouvelles fonctionnalités](uml/diagramme_classes_v2.png)

Le code source PlantUML se trouve dans `uml/diagramme_classes_v2.puml`.

### Année universitaire

La classe `AnneeUniversitaire` représente une année traversant deux années civiles.

La convention retenue regroupe :

- l'automne de l'année N ;
- l'hiver de l'année N+1 ;
- l'été de l'année N+1.

Ainsi, l'automne 2026, l'hiver 2027 et l'été 2027 appartiennent à l'année universitaire 2026-2027.

Cette classe est un objet-valeur : deux instances sont égales si elles représentent la même année de début.

### Facture

La classe `Facture` regroupe les inscriptions d'un étudiant pour une session.

Son constructeur vérifie que :

- la facture contient entre une et quatre inscriptions ;
- chaque inscription appartient à l'étudiant facturé ;
- chaque inscription appartient à la session facturée.

La liste des inscriptions est copiée et non modifiable. Le montant total est calculé en appliquant une politique de tarification à chaque inscription, puis en additionnant les résultats.

### Politique de tarification

L'interface `PolitiqueTarification` définit l'opération `calculerPrix(Inscription)`. La classe `TarificationParCredit` l'implémente selon la formule :

```text
prix d'une inscription = nombre de crédits × tarif du statut
```

Cette séparation correspond au patron Stratégie. Le service de facturation peut recevoir une autre politique sans modifier sa logique de regroupement des inscriptions.

Les tarifs sont actuellement stockés dans `StatutEtudiant`. Ils sont illustratifs et ne correspondent pas à de vrais frais de scolarité.

| Statut | Situation représentée | Tarif par crédit |
|---|---|---:|
| `QUEBEC` | Citoyen canadien ou résident permanent domicilié au Québec | 100,00 $ |
| `CANADA_HORS_QUEBEC` | Citoyen canadien ou résident permanent domicilié dans une autre province | 300,00 $ |
| `INTERNATIONAL` | Étudiant international | 900,00 $ |

Cette organisation convient à une grille fixe. Des tarifs configurables ou variant selon la session demanderaient d'extraire la grille de l'énumération.

### Calcul monétaire

Les montants utilisent `BigDecimal`. Les tarifs sont construits à partir de chaînes afin d'éviter les approximations liées aux nombres flottants.

Le prix par inscription est arrondi à deux décimales avec `RoundingMode.HALF_UP`. Le total correspond à la somme des prix retenus.

### Service de facturation

L'interface `FacturationService` définit la génération des factures et les fonctionnalités F4 et F5. Son implémentation utilise :

- `InscriptionService` pour obtenir les inscriptions actives ;
- `SessionService` pour déterminer les périodes concernées ;
- `PolitiqueTarification` pour calculer les prix.

Cette séparation évite de regrouper les règles d'inscription et les calculs monétaires dans une seule classe.

### Conventions retenues

Les comportements suivants définissent le périmètre de l'implémentation :

- Une inscription est active lorsque sa date d'abandon est absente.
- Les inscriptions abandonnées sont exclues des statistiques et de la facturation.
- Le code de session suit le format AAAAS : 1 pour l'hiver, 2 pour l'été et 3 pour l'automne.
- F1 décrit les cours offerts, même sans étudiant inscrit.
- F3 compte les inscriptions, et non les étudiants distincts.
- En cas d'égalité pour F3, le programme au plus petit code est retenu.
- Une inscription dans une autre session est permise ; la limite de quatre est calculée pour la session du groupe demandé.
- En l'absence de session courante, le service lève une `IllegalStateException`.
- Les objets sont conservés en mémoire et les factures sont générées à la demande.

L'implémentation ne conserve pas les factures comme des pièces comptables historiques. Les remboursements, les paiements et les changements de tarif dans le temps ne sont pas couverts.

### Cohérence des représentations

Les diagrammes améliorés sélectionnent les membres principaux des classes. Ils ne détaillent pas tous les accesseurs et regroupent visuellement les services, tandis que le Java distingue également le sous-paquet `service.impl`.

Le lien Programme–Cours est de multiplicité plusieurs-à-plusieurs : un cours peut être offert par plusieurs programmes, comme MAT1600, partagé entre les programmes d’informatique et de mathématiques dans le jeu de tests.

## Implémentation des fonctionnalités avec la nouvelle conception améliorée

### Organisation du code

| Emplacement | Responsabilité |
|---|---|
| `domain` | Entités, objets-valeurs, énumérations et exception métier |
| `depot` | Contrat de stockage et dépôt générique en mémoire |
| `service` | Interfaces des services et de tarification |
| `service.impl` | Implémentation des règles, recherches et calculs |
| `src/test/java` | Jeu de données commun et tests JUnit |

La classe `Main` construit un exemple en mémoire et appelle les cinq fonctionnalités. Les tests JUnit vérifient leurs résultats de façon automatisée.

### F1 : Récupérer les cours d'un programme dans la session courante

Méthode :

```java
getCoursProgrammeSessionCourante(Programme p)
```

Le service obtient la session courante et parcourt les groupes-cours du dépôt. Il conserve ceux de cette session, extrait leurs cours et vérifie leur présence dans le programme demandé.

La méthode élimine les doublons avec `distinct()` et trie les cours par sigle. Elle retourne une liste vide lorsqu'aucun cours ne correspond.

La recherche part des groupes offerts plutôt que des inscriptions : un cours sans étudiant inscrit reste donc présent dans le résultat.

### F2 : Compter les étudiants inscrits à un groupe-cours

Méthode :

```java
compterInscritsSessionCourante(GroupeCours gc)
```

Le service compare la session du groupe avec la session courante. Si elles diffèrent, il retourne zéro.

Sinon, il récupère les inscriptions du groupe et compte celles qui sont actives. Le refus d'une seconde inscription du même étudiant au même groupe évite de compter deux fois cet étudiant lorsque les ajouts passent par le service.

### F3 : Trouver le programme ayant le plus d'inscriptions

Méthode :

```java
getProgrammePlusInscritsSessionCourante()
```

Le service récupère les inscriptions actives de la session courante. Il les regroupe selon le programme de l'étudiant avec `Collectors.groupingBy` et compte les inscriptions avec `Collectors.counting`.

Il sélectionne ensuite le programme ayant le maximum d'inscriptions. En cas d'égalité, le programme au plus petit code est retenu.

Un étudiant inscrit à trois cours contribue trois inscriptions au programme. Si aucune inscription active n'existe, le résultat est `Optional.empty()`.

### Génération des factures

Méthode :

```java
genererFactures(Session s)
```

Le service récupère les inscriptions actives de la session et les regroupe par étudiant. Chaque regroupement produit une facture.

Un étudiant sans inscription active ne reçoit pas de facture. Les factures sont reconstruites à chaque appel : aucun dépôt ne conserve les factures déjà générées.

### F4 : Calculer le total facturé pour un cours

Méthode :

```java
calculerTotalCoursSessionCourante(Cours c)
```

Le service génère les factures de la session courante, parcourt leurs inscriptions et conserve celles du cours demandé.

La politique calcule le prix de chaque inscription retenue. Les prix sont ensuite additionnés, tous groupes du cours confondus.

Le test principal obtient 3 900,00 $ pour INF5153 :

- Alice : 300,00 $ ;
- Bob : 900,00 $ ;
- Chen : 2 700,00 $.

Les autres cours, les inscriptions abandonnées et les autres sessions sont exclus. Sans inscription correspondante, le total est zéro.

### F5 : Calculer le total annuel d'un programme

Méthode :

```java
calculerTotalProgrammeAnneeCourante(Programme p)
```

Le service de session sélectionne les sessions enregistrées appartenant à la même année universitaire que la session courante.

Pour chaque session, le service de facturation génère les factures. Il conserve celles des étudiants du programme demandé et additionne leurs montants.

Le test principal utilise l'automne 2026 et l'hiver 2027. Il obtient :

- 4 300,00 $ pour le programme d'informatique ;
- 400,00 $ pour le programme de mathématiques.

La convention de l'année universitaire inclut également l'été, mais l'été 2027 n'est pas présent dans ce scénario.

## Diagrammes de séquence des fonctionnalités de la nouvelle conception améliorée

Les diagrammes suivants décrivent les collaborations entre les clients, les services, les dépôts et les objets du domaine.

### F1 : Consulter les cours offerts

![Diagramme de séquence F1](uml/sequence_f1.png)

Source PlantUML : `uml/sequence_f1.puml`.

Le client appelle le service d'inscription. Celui-ci demande la session courante au service de session, qui consulte son horloge et son dépôt.

Le service d'inscription filtre ensuite les groupes de la session et interroge le programme pour savoir s'il offre chaque cours. La liste obtenue est dédoublonnée et triée avant son retour au client.

Dans le Java, l'absence de session courante interrompt le traitement par une exception : le filtrage des groupes ne se poursuit pas dans cette situation.

### F2 : Compter les inscrits d'un groupe

![Diagramme de séquence F2](uml/sequence_f2.png)

Source PlantUML : `uml/sequence_f2.puml`.

Le service compare la session du groupe à la session courante. Si elles diffèrent, le résultat est zéro.

Sinon, il récupère les inscriptions du groupe, consulte leur état et compte uniquement les inscriptions actives.

### F3 : Rechercher le programme le plus inscrit

![Diagramme de séquence F3](uml/sequence_f3.png)

Source PlantUML : `uml/sequence_f3.puml`.

Le service sélectionne les inscriptions actives de la session courante. Pour chacune, il consulte le programme de l'étudiant et incrémente un compteur associé au programme.

La sélection finale applique le maximum et le départage par code. Le retour est un `Optional`, vide lorsqu'aucune inscription active n'est disponible.

### F4 : Calculer le total pour un cours

![Diagramme de séquence F4](uml/sequence_f4.png)

Source PlantUML : `uml/sequence_f4.puml`.

Le service de facturation obtient la session courante et génère les factures à partir des inscriptions actives regroupées par étudiant.

Il parcourt leurs inscriptions et applique la politique de tarification à celles du cours demandé. La politique consulte le statut de l'étudiant et les crédits du cours, puis retourne le prix ajouté au total.

### F5 : Calculer le total annuel d'un programme

![Diagramme de séquence F5](uml/sequence_f5.png)

Source PlantUML : `uml/sequence_f5.puml`.

Le service de facturation demande les sessions de l'année universitaire courante. Une boucle génère les factures de chaque session.

Le programme de chaque étudiant est comparé au programme demandé. Les factures retenues calculent leur montant à l'aide de la politique, puis les montants sont additionnés avant le retour au client.

## Tests et validation

### Environnement

La validation ci-dessous date du 14 octobre 2026, avant l'ajout des six patrons de conception (voir [patrons-de-conception.md](patrons-de-conception.md)).

| Élément | Version |
|---|---|
| Système | Windows 11, architecture amd64 |
| Java | Eclipse Temurin OpenJDK 25.0.4.1+1 LTS |
| Maven | Apache Maven 3.9.16 |
| JUnit | 4.13.2 |
| Maven Surefire Plugin | 2.22.2 |
| Maven Compiler Plugin | 3.15.0, avec `release=25` |

### Exécution

Depuis le dossier contenant `pom.xml`, la validation peut être reproduite avec :

```bash
java -version
mvn -version
mvn clean verify
```

L'exécution de référence a utilisé un dépôt de dépendances isolé et les options de journalisation `-B -ntp`. Les contrôles du projet n'ont pas été désactivés.

La validation comprend :

1. le nettoyage des résultats précédents ;
2. le contrôle Checkstyle ;
3. la compilation du code et des tests ;
4. l'exécution des tests ;
5. la création du JAR ;
6. la génération de la Javadoc.

### Organisation des tests

La classe `Fixture` fournit les programmes, cours, sessions, groupes et étudiants communs aux tests.

Une horloge fixe au 9 octobre 2026 permet de vérifier la session et l'année universitaire courantes sans dépendre de la date réelle. Certains scénarios injectent une autre horloge, notamment pour l'hiver et pour les périodes entre deux sessions.

Les classes concernées préparent un nouveau jeu de données avant chaque test afin de limiter les interactions entre scénarios.

| Classe de test | Vérifications principales | Tests | Échecs | Erreurs | Ignorés |
|---|---|---:|---:|---:|---:|
| `DepotEnMemoireTest` | Stockage, recherche, suppression, doublons et liste non modifiable | 4 | 0 | 0 | 0 |
| `FactureTest` | Total, facture vide, nombre d'inscriptions, étudiant et session | 5 | 0 | 0 | 0 |
| `InscriptionTest` | État initial, abandon, note et identifiant | 7 | 0 | 0 | 0 |
| `SessionTest` | Code, type, bornes des dates et année universitaire | 5 | 0 | 0 | 0 |
| `FacturationServiceImplTest` | Tarification, génération des factures, F4 et F5 | 7 | 0 | 0 | 0 |
| `InscriptionServiceImplTest` | Règles d'inscription, recherches, F1, F2 et F3 | 18 | 0 | 0 | 0 |
| `SessionServiceImplTest` | Session courante, absence de session et année universitaire | 5 | 0 | 0 | 0 |
| **Total** | | **51** | **0** | **0** | **0** |

### Scénarios vérifiés

Les tests couvrent des situations normales et des refus attendus :

- **Inscriptions :** création, limite de quatre cours, capacité des groupes, cours hors programme et doublons.
- **Abandons :** changement d'état, refus d'un second abandon et refus d'une date antérieure à l'inscription.
- **F1 :** cours offerts, exclusion des cours hors programme, dédoublonnage et programme vide.
- **F2 :** inscriptions actives, exclusion des abandons, groupe vide et autre session.
- **F3 :** comparaison des programmes, exclusion des abandons et autres sessions, égalité et absence de résultat.
- **Facturation :** tarifs selon le statut et les crédits, validité des factures, totaux F4 et F5 et résultats nuls.
- **Sessions :** décodage, bornes inclusives, dates invalides et année universitaire.

### Résultats

```text
Tests run: 51, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 39.474 s
```

Les rapports XML produits dans `target/surefire-reports` confirment ces résultats.

Les 27 fichiers Java de production et les huit fichiers de test, dont `Fixture`, ont été compilés. Le JAR applicatif et le JAR de Javadoc ont été générés. Le processus Maven s'est terminé avec le code de sortie 0.

Checkstyle a émis quatre avertissements `VariableDeclarationUsageDistance` dans `Main.java`, aux lignes 38, 54, 55 et 70. Ils concernent la distance entre la déclaration de certaines variables et leur premier usage.

La configuration considère uniquement les violations de sévérité `error` comme bloquantes. Ces avertissements n'ont donc pas empêché la construction, mais restent des points de style à améliorer.

### Limites et améliorations possibles

La réussite des tests confirme les scénarios exercés, sans garantir l'absence de défauts. Aucune mesure du pourcentage de couverture des lignes ou des branches n'a été réalisée.

Les limites suivantes restent identifiées :

- **Calendrier :** F5 dépend d'une session active pour déterminer l'année courante. Entre deux sessions, cette recherche lève une exception.
- **Facturation historique :** les factures sont recalculées et leurs montants ne sont pas conservés comme des montants émis.
- **Abandons :** `estActive()` vérifie l'absence de date d'abandon sans la comparer à la date courante.
- **Identité des groupes :** l'identifiant inclut le local, ce qui limite une future gestion des changements de salle.
- **Validation des notes :** la valeur `Double.NaN` n'est pas rejetée par le contrôle actuel des bornes.
- **Scénarios annuels :** le test principal de F5 n'inclut pas explicitement l'été 2027.
- **Persistance :** les données en mémoire ne sont pas conservées après la fin du programme.
- **Concurrence :** aucune gestion spécifique des inscriptions simultanées n'est mise en place.

Ces éléments constituent des limites de la version analysée et ne sont pas présentés comme des corrections déjà réalisées.

## Conclusion

Le projet transforme une structure initiale fondée sur des attributs publics et des services répétitifs en une architecture séparant les objets du domaine, le stockage et les services métier.

Les comportements liés à l'état sont rapprochés des objets concernés. Les règles d'inscription sont centralisées, les dépendances sont injectées et les recherches utilisent des contrats plus explicites.

Les cinq fonctionnalités sont implémentées dans les services d'inscription et de facturation. Les diagrammes de séquence expliquent leurs collaborations. La validation de référence a exécuté 51 tests sans échec ni erreur et a produit une construction Maven réussie.

La solution reste en mémoire et utilise une grille tarifaire illustrative. Les évolutions possibles concernent notamment la gestion du calendrier, l'identité des groupes et la conservation historique des factures. Les limites identifiées permettent de distinguer les comportements effectivement vérifiés des améliorations encore possibles.
