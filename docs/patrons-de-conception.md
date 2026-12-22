# Patrons de conception

Ce document part de la conception décrite dans [conception.md](conception.md). L’objectif est de la faire évoluer à l’aide de six patrons, tout en conservant les fonctionnalités de gestion des inscriptions et de facturation.

Builder construit les groupes-cours étape par étape, et Factory Method confie la création des sessions aux fabriques propres à chaque trimestre. Adapter permet d’utiliser le calendrier du Registrariat, et Decorator ajoute les règles de dates limites au portail étudiant. Observer avertit les composants abonnés lorsqu’une inscription ou un abandon réussit. Enfin, State fait varier le comportement d’une inscription selon qu’elle est active ou abandonnée. Pour chaque patron, le rapport présente le cas d’utilisation, un diagramme de classes et les tests associés.

## Patrons de conception de création

### Builder

#### Discussion

**Le problème**

Pour créer un groupe-cours, le constructeur de `GroupeCours` demande cinq paramètres d'un coup :

    new GroupeCours(inf5153, bergeron, automne2026, 30, "PK-1140");

En lisant cette ligne, on ne sait pas ce que représente `30` ni `"PK-1140"` sans ouvrir la classe. Trois problèmes en découlent :

- il faut connaître l'ordre exact des paramètres ;
- il faut toujours donner la capacité, même si presque tous nos groupes ont 30 places ;
- si plusieurs éléments manquent, l'erreur ne signale que le premier.

**La solution**

Avec le patron Builder, on construit le groupe-cours étape par étape, en nommant chaque élément :

    GroupeCours inf5153A = new GroupeCoursBuilder()
            .cours(inf5153)
            .enseignant(enseignant)
            .session(automne2026)
            .local("PK-1140")
            .construire();

`GroupeCoursBuilder` garde les valeurs reçues jusqu'à l'appel de `construire()`. Chaque étape retourne le builder lui-même, ce qui permet d'enchaîner les appels dans n'importe quel ordre.

La validation se fait à deux moments :

| Moment | Ce qui est vérifié | Erreur |
|---|---|---|
| À chaque étape | la valeur n'est pas `null`, la capacité est positive, le local n'est pas vide (les espaces autour sont retirés) | `NullPointerException` ou `IllegalArgumentException` |
| À `construire()` | le cours, l'enseignant, la session et le local ont tous été donnés | `IllegalStateException` qui nomme **tous** les éléments manquants, par exemple « il manque : enseignant, session » |

La capacité est optionnelle : si on n'appelle pas `maxInscriptions(...)`, le groupe a 30 places (`CAPACITE_PAR_DEFAUT`).

Les rôles du patron dans notre projet :

- **Client** : `Main`, qui construit ses trois groupes-cours avec le builder ;
- **Builder** : `GroupeCoursBuilder` ;
- **Product** (l'objet construit) : `GroupeCours`.

Il n'y a pas de **Director** : un seul type de groupe-cours est construit, et la suite d'étapes reste lisible directement dans le code client.

**Ce que ça apporte**

- Le code qui crée un groupe se lit comme une phrase : chaque valeur est nommée.
- Un oubli donne un message clair qui liste tout ce qui manque, au lieu d'une erreur sur le premier élément.
- La capacité par défaut évite de répéter 30 partout.
- `GroupeCours` n'a pas changé : son constructeur garde ses propres vérifications et le builder l'appelle à la fin. Les objets créés sont identiques à ceux d'avant.

L'inconvénient : une classe de plus, qui répète les attributs de `GroupeCours`. Si on ajoute un attribut au groupe-cours, il faut aussi l'ajouter au builder.

#### Un exemple de diagramme de classe

![Diagramme de classes du patron Builder](uml/patron_builder.png)

Source : `uml/patron_builder.puml`.

Comment lire le diagramme :

- En haut, `Main` (**Client**) utilise seulement le builder.
- Au milieu, `GroupeCoursBuilder` (**Builder**) garde les valeurs en attendant. Chaque méthode d'étape retourne le builder, ce qui permet d'enchaîner les appels.
- En bas, `construire()` crée le `GroupeCours` (**Product**), qui référence son cours, son enseignant et sa session.

#### Tests unitaires

Les tests sont dans `GroupeCoursBuilderTest`. Les cours, enseignants et sessions viennent de la `Fixture`.

1. **`construitUnGroupeComplet`** :
   On donne les cinq étapes dans un ordre mélangé (le local en premier, le cours en dernier). On vérifie que le groupe obtenu est égal à `inf5153B` de la `Fixture`, créé avec le constructeur, et que chaque attribut a la bonne valeur. Ce test montre que l'ordre des étapes n'a pas d'importance.

2. **`capaciteParDefautEtLocalNettoye`** :
   On ne donne pas de capacité et on écrit le local avec des espaces (`"  SH-2800 "`). On vérifie que le groupe a 30 places et que le local est `SH-2800`.

3. **`refuseUnGroupeIncomplet`** :
   On donne seulement le cours et le local. On vérifie que `construire()` lance une `IllegalStateException` avec le message exact « Groupe-cours incomplet, il manque : enseignant, session ».

4. **`refuseLesValeursInvalides`** :
   On vérifie que les étapes refusent tout de suite une capacité de 0 ou de -5, un local vide et un cours `null`.

5. **`groupeConstruitUtilisableParLeService`** :
   On construit un groupe d'une seule place et on l'ajoute au dépôt. Alice s'y inscrit, puis Bob est refusé parce que le groupe est plein. Ce test montre qu'un groupe construit par le builder fonctionne normalement avec `InscriptionServiceImpl`, y compris la règle de capacité.

### Factory Method

#### Discussion

**Le problème**

Une session est identifiée par son code AAAAS : `20263` veut dire automne 2026. Avant ce projet, chaque endroit qui créait une session devait écrire lui-même le code et les deux dates :

    new Session(20263, LocalDate.of(2026, 9, 2), LocalDate.of(2026, 12, 21));

Ça pose deux problèmes :

- les dates de chaque type de session (hiver, été, automne) sont recopiées partout ;
- rien n'empêche d'écrire un code et des dates qui ne vont pas ensemble, par exemple le code d'un hiver avec les dates d'un automne.

**La solution**

Avec le patron Factory Method, une classe abstraite définit **comment** on crée une session, et des sous-classes décident **quelle** session créer.

- `FabriqueSession` (**Creator**) contient l'opération publique `creerSession(annee)`. Elle vérifie que l'année a quatre chiffres, appelle la méthode de fabrication `fabriquer(annee)`, puis vérifie que la session obtenue est bien du type et de l'année attendus. Cette méthode est `final` : les sous-classes ne peuvent pas sauter les vérifications.
- `fabriquer(annee)` est la **méthode de fabrication**. Elle est abstraite : chaque sous-classe la redéfinit.
- `FabriqueSessionHiver`, `FabriqueSessionEte` et `FabriqueSessionAutomne` (**ConcreteCreator**) redéfinissent `fabriquer` et décident du code et des dates de leur session :

| Fabrique | Chiffre S | Calendrier |
|---|---|---|
| `FabriqueSessionHiver` | 1 | 6 janvier au 23 avril |
| `FabriqueSessionEte` | 2 | 4 mai au 21 août |
| `FabriqueSessionAutomne` | 3 | 2 septembre au 21 décembre |

Pour le code client, deux méthodes statiques choisissent la bonne fabrique :

- `pour(TypeSession)` retourne la fabrique d'un type de session ;
- `depuisCode(int)` lit un code AAAAS, vérifie qu'il a cinq chiffres, utilise `TypeSession.depuisChiffre` pour le dernier chiffre, puis appelle `pour(type).creerSession(annee)`.

Les rôles du patron dans notre projet :

- **Client** : `Main` ;
- **Creator** : `FabriqueSession` ;
- **ConcreteCreator** : `FabriqueSessionHiver`, `FabriqueSessionEte`, `FabriqueSessionAutomne` ;
- **Product** : `Session`.

Ici, les trois fabriques produisent la même classe `Session` ; ce qui change d'une fabrique à l'autre, c'est le code et le calendrier de la session créée. Le patron sert à placer ces règles dans une seule sous-classe par type de session.

**Exemple d'utilisation** (dans `Main`)

    Session automne2026 = FabriqueSession.depuisCode(20263);
    Session hiver2027 = FabriqueSession.depuisCode(20271);

Les deux sessions ont exactement les mêmes dates qu'avant, donc le programme affiche les mêmes résultats.

**Ce que ça apporte**

- Le calendrier de chaque type de session est écrit à un seul endroit.
- Un code invalide (`20264`, `2026`, `202631`) est refusé avant toute création.
- La vérification finale de `creerSession` garantit que le code, le type et l'année de la session sont cohérents, même si une fabrique se trompe.
- Pour changer le calendrier d'une session, on modifie une seule fabrique ; pour un nouveau type de session, on ajoute une fabrique.

Les limites :

- le calendrier est fixe d'une année à l'autre. Les dates réelles qui varient légèrement selon l'année restent fournies par le calendrier du Registrariat, via le patron Adapter ;
- ajouter un type de session demande aussi de modifier l'énumération `TypeSession` et la méthode `pour`.

#### Un exemple de diagramme de classe

![Diagramme de classes du patron Factory Method](uml/patron_factory_method.png)

Source : `uml/patron_factory_method.puml`.

Comment lire le diagramme :

- `Main` (**Client**) demande une session à `FabriqueSession` avec un code AAAAS.
- `FabriqueSession` (**Creator**) est abstraite. Sa méthode `fabriquer` est en italique : c'est la méthode de fabrication que chaque sous-classe doit écrire.
- Les trois **ConcreteCreator** héritent de `FabriqueSession` ; une note sous chacune donne son calendrier.
- En bas, la flèche « create » montre que la fabrique produit des objets `Session` (**Product**). Le type de la session est donné par l'énumération `TypeSession`.

#### Tests unitaires

Les tests sont dans `FabriqueSessionTest`.

1. **`chaqueTypeASaFabrique`** :
   On vérifie que `pour(HIVER)`, `pour(ETE)` et `pour(AUTOMNE)` retournent chacun la bonne fabrique concrète.

2. **`depuisCodeCreeLaBonneSession`** :
   On crée les sessions `20271`, `20262` et `20263` à partir de leur code. Pour chacune, on vérifie le type et les dates de début et de fin. Ce test couvre les trois fabriques concrètes.

3. **`sessionCreeeIdentiqueAuJeuDeDonnees`** :
   On crée l'automne 2026 avec la fabrique et on la compare à la session de la `Fixture`, créée à la main : même code, mêmes dates. On vérifie aussi qu'elle contient le 9 octobre 2026 et qu'elle appartient à l'année universitaire 2026-2027.

4. **`refuseLesCodesInvalides`** :
   On vérifie que les codes `20264` et `20260` (mauvais chiffre de session), `2026` et `202631` (mauvaise longueur), ainsi que l'année 999, sont refusés avec une `IllegalArgumentException`.

5. **`detecteUneFabriqueIncoherente`** :
   On crée une fausse fabrique qui annonce l'hiver mais produit un automne. On vérifie que `creerSession` lance une `IllegalStateException`. Ce test montre que la méthode `final` du Creator protège contre une sous-classe qui se tromperait.

## Patrons de conception de structuration

### Adapter

#### Discussion

**Le problème**

L'université a un vieux calendrier au Registrariat. On n'a pas le droit de le modifier. Dans notre projet, on le représente avec la classe `CalendrierRegistrariat`, dans le package `externe`.

Ce calendrier connaît toutes les sessions, mais il ne parle pas la même langue que notre application :

| | Notre application | Le calendrier du Registrariat |
|---|---|---|
| Une session | un objet `Session` (code `20263`) | un texte `"A2026"` |
| Une date | un `LocalDate` | un texte `"2026-09-02"` |
| Aucune session | une `IllegalStateException` | `null` |

Nos services d'inscription et de facturation travaillent avec l'interface `SessionService`. Ils ne peuvent donc pas utiliser ce calendrier tel quel.

**La solution**

On ajoute une classe entre les deux : `CalendrierRegistrariatAdapter`. Elle implémente `SessionService`, donc nos services peuvent l'utiliser comme avant. À l'intérieur, elle garde le calendrier et lui pose les questions à notre place. Son rôle est de traduire :

- la date du jour (`LocalDate`) en texte pour le calendrier ;
- la réponse `"A2026"` en `Session` avec le code `20263` ;
- les dates en texte en `LocalDate` ;
- un `null` en `IllegalStateException`.

Les rôles du patron dans notre projet :

- **Client** : `InscriptionServiceImpl` et `FacturationServiceImpl` ;
- **Target** (l'interface attendue) : `SessionService` ;
- **Adapter** (la classe du milieu) : `CalendrierRegistrariatAdapter` ;
- **Adaptee** (la classe à adapter) : `CalendrierRegistrariat`.

**Exemple d'utilisation** (dans `Main`)

    CalendrierRegistrariat calendrier = new CalendrierRegistrariat();
    calendrier.publierTrimestre("A2026", "2026-09-02", "2026-12-21");
    SessionService sessionService = new CalendrierRegistrariatAdapter(calendrier, horloge);
    InscriptionService inscriptions =
            new InscriptionServiceImpl(depotInscriptions, groupes, sessionService, horloge);

Le service d'inscription reçoit l'adaptateur comme n'importe quel `SessionService`. Il ne sait pas qu'il parle au calendrier du Registrariat. Le programme affiche exactement les mêmes résultats qu'avant.

**Ce que ça apporte**

- On n'a touché ni au calendrier ni aux services.
- Toute la traduction se trouve dans une seule classe.
- Si le Registrariat change de système, on écrit un nouvel adaptateur et le reste du code ne bouge pas.

Le seul inconvénient : on ajoute une classe de plus au projet.

#### Un exemple de diagramme de classe

![Diagramme de classes du patron Adapter](uml/patron_adapter.png)

Source : `uml/patron_adapter.puml`.

Comment lire le diagramme :

- En haut, les deux services (**Client**) utilisent seulement l'interface `SessionService` (**Target**).
- Au milieu, deux classes implémentent cette interface : l'ancienne `SessionServiceImpl` et notre **Adapter** `CalendrierRegistrariatAdapter`. On peut donc utiliser l'une ou l'autre.
- En bas, l'adaptateur délègue le travail au `CalendrierRegistrariat` (**Adaptee**), qui reste dans son propre package.

#### Tests unitaires

Les tests sont dans `CalendrierRegistrariatAdapterTest`. Avant chaque test, on ajoute quatre trimestres dans le calendrier : E2026, A2026, H2027 et E2027. La date du jour est fixée au 9 octobre 2026, donc la session en cours est l'automne 2026.

1. **`lesTrimestresDeviennentDesSessions`** :
   On demande les sessions de l'année 2026-2027. On vérifie qu'on reçoit trois sessions : 20263, 20271 et 20272, avec les bonnes dates. E2026 fait partie de l'année d'avant, donc il ne doit pas apparaître. Ce test vérifie la traduction des trois lettres (A, H et E).

2. **`aucuneSessionEntreDeuxTrimestres`** :
   On met la date au 25 décembre, entre deux sessions. Le calendrier retourne `null`. On vérifie que l'adaptateur lance une `IllegalStateException`, comme le fait `SessionServiceImpl`.

3. **`lesServicesMarchentAvecLAdaptateur`** :
   On donne l'adaptateur aux vrais services d'inscription et de facturation. Alice (300 $) et Chen (2 700 $) s'inscrivent à INF5153. On vérifie que le total est de 3 000 $. Ce test montre le but du patron : les services fonctionnent avec l'adaptateur sans aucune modification.

### Decorator

#### Discussion

**Le problème**

À l'université, on ne peut pas s'inscrire ou abandonner un cours n'importe quand. Il y a trois dates à respecter :

| Règle | Exemple pour l'automne 2026 (début le 2 septembre) |
|---|---|
| Ouverture des inscriptions | on peut s'inscrire à partir du 3 août |
| Date limite d'inscription | on peut s'inscrire jusqu'au 16 septembre |
| Date limite d'abandon | on peut abandonner jusqu'au 1er novembre |

Notre `InscriptionServiceImpl` ne vérifiait aucune de ces dates. Mais ces règles ne s'appliquent pas à tout le monde : l'étudiant qui passe par le portail doit les respecter, alors que le personnel du Registrariat doit pouvoir faire des exceptions, par exemple une inscription en retard.

On avait deux mauvaises options :

- ajouter les règles dans `InscriptionServiceImpl` : le Registrariat serait bloqué lui aussi ;
- créer une sous-classe pour chaque combinaison de règles : avec 3 règles, on aurait jusqu'à 7 classes.

**La solution**

Avec le patron Decorator, chaque règle est dans sa propre petite classe qui « enveloppe » le service d'inscription. On empile seulement les règles dont on a besoin.

Chaque couche fait toujours la même chose :

- elle vérifie sa date ;
- si la date est dépassée, elle refuse avec une `RegleInscriptionException` ;
- sinon, elle passe l'appel à la couche d'en dessous.

Les délais sont donnés en nombre de jours par rapport au début de la session. Les mêmes classes marchent donc pour toutes les sessions.

Les rôles du patron dans notre projet :

- **Component** (l'interface commune) : `InscriptionService` ;
- **ConcreteComponent** (l'objet de base) : `InscriptionServiceImpl` ;
- **Decorator** (l'enveloppe de base) : `DecorateurInscription`, une classe abstraite qui garde le service enveloppé et lui passe tous les appels ;
- **ConcreteDecorator** (les règles) : `OuvertureInscriptions`, `DateLimiteInscription` et `DateLimiteAbandon`. Chacun redéfinit une seule méthode, `inscrire` ou `abandonner`.

**Exemple d'utilisation** (dans `Main`)

    InscriptionService inscriptions =
            new InscriptionServiceImpl(depotInscriptions, groupes, sessionService, horloge);
    ...
    InscriptionService portail = new DateLimiteAbandon(
            new DateLimiteInscription(
                    new OuvertureInscriptions(inscriptions, 30, horloge), 14, horloge), 60);

`inscriptions` est le service du Registrariat, sans dates limites. `portail` est le même service, entouré des trois règles. Le 9 octobre, quand on essaie d'inscrire un étudiant à l'automne par le portail, le programme affiche : « La date limite d'inscription a la session 20263 etait le 2026-09-16 ».

**Ce que ça apporte**

- On n'a touché ni à `InscriptionServiceImpl` ni à l'interface.
- Chaque règle est dans sa propre classe, facile à comprendre et à tester.
- On choisit les règles et les délais au moment de créer le service, sans écrire de nouvelle classe.
- Pour ajouter une règle, il suffit d'ajouter un décorateur.

Le seul inconvénient : `DecorateurInscription` doit relayer les 8 méthodes de l'interface, même si la plupart ne font que passer l'appel.

Ici, l'ordre des décorateurs n'a pas d'importance, parce que chacun vérifie une date différente.

#### Un exemple de diagramme de classe

![Diagramme de classes du patron Decorator](uml/patron_decorator.png)

Source : `uml/patron_decorator.puml`.

Comment lire le diagramme :

- En haut, `Main` (**Client**) utilise seulement l'interface `InscriptionService` (**Component**).
- `InscriptionServiceImpl` (**ConcreteComponent**) et `DecorateurInscription` (**Decorator**) implémentent toutes les deux cette interface.
- `DecorateurInscription` contient aussi un `InscriptionService` (la flèche « enveloppe ») : c'est ce qui permet d'empiler les couches.
- En bas, les trois **ConcreteDecorator** héritent de `DecorateurInscription` et redéfinissent seulement la méthode où ils ajoutent leur règle.

#### Tests unitaires

Les tests sont dans `DecorateurInscriptionTest`. Le service du Registrariat vient de la `Fixture`. Le portail est construit avec les trois décorateurs, avec les mêmes délais que dans `Main` : inscriptions du 3 août au 16 septembre et abandon jusqu'au 1er novembre pour l'automne 2026.

1. **`inscriptionAccepteeDansLaPeriode`** :
   On est le 10 septembre, dans les délais. Alice s'inscrit par le portail, et l'inscription est bien créée. Ce test montre que les trois couches laissent passer l'appel jusqu'au vrai service quand les dates sont respectées.

2. **`inscriptionRefuseeHorsPeriode`** :
   On est le 9 octobre. Le portail refuse l'inscription à l'automne (trop tard) et celle à l'hiver 2027 (pas encore ouvert). Ensuite, le Registrariat inscrit quand même Alice à l'automne. Ce test montre que le même service se comporte différemment selon qu'il est décoré ou non.

3. **`abandonRefuseApresLaDateLimite`** :
   Alice abandonne le 9 octobre : c'est accepté. Bob essaie d'abandonner le 1er décembre, après la limite : c'est refusé, et son inscription reste active.

Chaque décorateur est vérifié dans au moins un test, et les trois tests passent par la pile complète.

## Patrons de conception de comportement

### Observer

#### Discussion

**Le problème**

Quand une inscription est créée ou abandonnée, d'autres parties du système doivent réagir. Par exemple :

- garder un historique de toutes les inscriptions et de tous les abandons ;
- annoncer qu'une place s'est libérée dans un groupe-cours quand un étudiant abandonne.

La solution naïve serait d'écrire ces actions directement dans `InscriptionServiceImpl`. Le service deviendrait alors responsable de choses qui ne le regardent pas, et il faudrait le modifier chaque fois qu'on ajoute une nouvelle réaction (un courriel, une liste d'attente, des statistiques, etc.).

**La solution**

Avec le patron Observer, le service d'inscription devient un **sujet** qui garde une liste d'**observateurs**. Après chaque inscription ou abandon **réussi**, il parcourt la liste et avertit chaque observateur. Le service ne sait pas ce que font les observateurs : il connaît seulement l'interface `InscriptionObserver`.

Les observateurs sont avertis seulement si l'opération a réussi. Si une règle d'affaires refuse l'inscription (groupe complet, déjà 4 cours, etc.), une exception est lancée avant la notification, et personne n'est averti.

Les rôles du patron dans notre projet :

- **Subject** (l'interface du sujet) : `InscriptionSujet`, avec `ajouterObservateur` et `retirerObservateur` ;
- **ConcreteSubject** : `InscriptionServiceImpl`, qui garde la liste des observateurs et les avertit dans `inscrire` et `abandonner` ;
- **Observer** : `InscriptionObserver`, avec `inscriptionCreee` et `inscriptionAbandonnee` ;
- **ConcreteObserver** : `JournalInscriptions` (garde l'historique des événements) et `AvisPlaceLiberee` (publie un avis seulement lors d'un abandon).

On a mis les méthodes d'abonnement dans une interface séparée (`InscriptionSujet`) plutôt que dans `InscriptionService`. Ainsi, on n'a pas eu à modifier l'interface `InscriptionService` ni les décorateurs du patron Decorator.

**Exemple d'utilisation** (dans `Main`)

    InscriptionServiceImpl inscriptions =
            new InscriptionServiceImpl(depotInscriptions, groupes, sessionService, horloge);
    JournalInscriptions journal = new JournalInscriptions();
    AvisPlaceLiberee avisPlaces = new AvisPlaceLiberee();
    inscriptions.ajouterObservateur(journal);
    inscriptions.ajouterObservateur(avisPlaces);
    ...
    inscriptions.abandonner(chenHiver, LocalDate.now(horloge));

Le programme affiche ensuite le journal (quatre inscriptions et un abandon) et l'avis « Une place s'est liberee dans le groupe INF5153-20271-PK-1140 ».

**Lien avec les autres patrons**

Le patron fonctionne aussi avec le portail étudiant du patron Decorator : les décorateurs passent l'appel à `InscriptionServiceImpl`, qui avertit les observateurs. Si un décorateur refuse l'opération (date limite dépassée), l'appel n'arrive jamais au service et aucun observateur n'est averti.

**Ce que ça apporte**

- `InscriptionServiceImpl` ne dépend que de l'interface `InscriptionObserver`, pas des classes concrètes.
- Pour ajouter une nouvelle réaction, on écrit un nouvel observateur et on l'abonne. Le service ne change pas.
- On peut abonner ou désabonner un observateur pendant l'exécution.

Les inconvénients : les observateurs sont avertis l'un après l'autre, dans l'ordre d'abonnement, et une exception lancée par un observateur interromprait la notification des suivants. On parcourt une copie de la liste, donc un observateur peut se désabonner pendant une notification sans causer d'erreur.

#### Un exemple de diagramme de classe

![Diagramme de classes du patron Observer](uml/patron_observer.png)

Source : `uml/patron_observer.puml`.

Comment lire le diagramme :

- `InscriptionServiceImpl` (**ConcreteSubject**) implémente `InscriptionService` et `InscriptionSujet` (**Subject**).
- Il contient une liste de 0 ou plusieurs `InscriptionObserver` (**Observer**), qu'il avertit après chaque succès (la note sous la classe).
- En bas, `JournalInscriptions` et `AvisPlaceLiberee` (**ConcreteObserver**) implémentent l'interface et reçoivent l'`Inscription` concernée.
- `Main` (**Client**) crée les observateurs et les abonne au service.

#### Tests unitaires

Les tests sont dans `InscriptionObserverTest`. Avant chaque test, on crée la `Fixture` (on est le 9 octobre 2026) et on abonne un `JournalInscriptions` et un `AvisPlaceLiberee` au service d'inscription.

1. **`lesObservateursSontAvertis`** :
   Alice s'inscrit à INF5153, puis abandonne. On vérifie que le journal contient exactement deux entrées, dans l'ordre : l'inscription puis l'abandon. On vérifie aussi que l'avis de place libérée a reçu un seul message, pour l'abandon seulement. Ce test montre que chaque observateur reçoit les événements et réagit à sa façon.
2. **`aucuneNotificationSiLOperationEchoue`** :
   Le groupe INF5153-B n'a que 2 places. Alice et Bob s'y inscrivent, puis Chen essaie et reçoit une `RegleInscriptionException`. On vérifie que le journal n'a que 2 entrées. Ce test montre que les observateurs ne sont avertis que des opérations réussies.
3. **`ajoutEtRetraitDObservateurs`** :
   On abonne le journal une deuxième fois et on désabonne l'avis. Après une inscription et un abandon, le journal a 2 entrées (pas 4) et l'avis n'a rien reçu. Ce test vérifie `ajouterObservateur` et `retirerObservateur`.
4. **`notificationATraversLePortail`** :
   On enveloppe le service avec le décorateur `DateLimiteAbandon`. L'abandon d'Alice le 9 octobre est accepté, celui de Bob le 1er décembre est refusé. On vérifie qu'un seul avis a été publié. Ce test montre que les patrons Observer et Decorator fonctionnent ensemble.

### State

#### Discussion

Le patron State permet à une inscription de changer de comportement lorsqu’elle est abandonnée. `Inscription` joue le rôle de contexte et délègue à son état courant les opérations qui dépendent de son statut.

Une nouvelle inscription utilise `InscriptionActiveState`. Cet état valide la note et crée un `InscriptionAbandonneeState` si la date d’abandon est valide. `Inscription` adopte alors ce nouvel état, qui conserve la date d’abandon et refuse un deuxième abandon ou une nouvelle attribution de note. Une note attribuée avant l’abandon reste accessible dans `Inscription`.

#### Un exemple de diagramme de classe

![Diagramme de classes du patron State](uml/patron_state.png)

#### Tests unitaires

Dans `InscriptionTest`, `abandonnerRendLInscriptionInactive` vérifie qu’un abandon valide rend l’inscription inactive et conserve la date fournie. `onNePeutPasAbandonnerDeuxFois` vérifie qu’un deuxième abandon déclenche une `IllegalStateException`.

Le test `abandonConserveLaNoteEtInterditDeLaModifier` attribue une note de 87,5, abandonne l’inscription, puis tente de lui attribuer une note de 90. Il vérifie que la tentative déclenche une `IllegalStateException` et que la note initiale reste accessible.

## Conclusion
Les six patrons ont été intégrés à l’application de gestion des inscriptions. Builder et Factory Method organisent la création des groupes-cours et des sessions. Adapter et Decorator permettent d’utiliser le calendrier du Registrariat et d’appliquer les délais du portail étudiant. Observer et State séparent les notifications envoyées après une opération réussie des règles propres à chaque état d’une inscription.

La vérification de la version intégrée avec `mvn clean verify` a exécuté 72 tests sans échec. Elle a également généré le JAR de l’application.
