# Système de gestion d'expéditions de colis

## Contexte
Ce projet implémente une application Java de gestion d'expéditions de colis dans un contexte logistique. Le domaine couvre les colis, les sites (dépôt, centre de tri, point relais), les tronçons de transport composant un itinéraire, ainsi que le cycle de vie d'une expédition.

## Problème traité
Une approche naïve placerait dans les mêmes classes les règles de tarification, l'intégration d'un ancien calculateur, les options de transport, les transitions d'état, les notifications et les contrôles transverses. Cette concentration de responsabilités rendrait le code difficile à faire évoluer et à tester.

Le projet répond à ce problème en séparant les responsabilités :
- le calcul tarifaire varie par stratégie (`TarifStandard`, `TarifExpress`) sans modifier `Troncon` ;
- un calculateur legacy est intégré par adaptateur (`AncienCalculateurAdapter`) ;
- les options de tronçon (suivi renforcé, manutention spéciale) sont composées dynamiquement par décorateur ;
- le cycle de vie de l'expédition est encapsulé par le patron State ;
- les acteurs intéressés sont notifiés par le patron Observer lors des transitions réussies ;
- la journalisation et le contrôle d'accès sont traités par AspectJ, sans polluer le code métier.

## Architecture
- `io.github.hichambenhsine.expedition.model` : domaine (`Colis`, `Site`, `TypeSite`, `ITroncon`, `Troncon`, `Expedition`).
- `io.github.hichambenhsine.expedition.pricing` : stratégies tarifaires et adaptateur legacy.
- `io.github.hichambenhsine.expedition.decorator` : options cumulables sur les tronçons.
- `io.github.hichambenhsine.expedition.state` : états de l'expédition.
- `io.github.hichambenhsine.expedition.observer` : observateurs et événements.
- `io.github.hichambenhsine.expedition.security` : utilisateur, rôle et contexte de sécurité.
- `io.github.hichambenhsine.expedition.aspect` : journalisation et contrôle d'accès AspectJ.
- `io.github.hichambenhsine.expedition.improvement` : builder d'expédition.
- `io.github.hichambenhsine.expedition.ui` : interface JavaFX.

## Structure du projet
```text
.
|-- pom.xml
|-- README.md
|-- docs/
|   |-- conception_patterns.md
|   |-- ameliorations_patterns.md
|   `-- diagrams/
|       |-- 01_modele_domaine.puml
|       |-- 02_tarification_options.puml
|       |-- 03_etat_observateurs.puml
|       |-- 03b_machine_etats.puml
|       |-- 04_aspects_aop.puml
|       `-- 05_ameliorations.puml
`-- src/
    |-- main/java/io/github/hichambenhsine/expedition/
    |   |-- model/
    |   |-- pricing/
    |   |-- decorator/
    |   |-- state/
    |   |-- observer/
    |   |-- security/
    |   |-- aspect/
    |   |-- improvement/
    |   `-- ui/
    `-- test/java/io/github/hichambenhsine/expedition/
```

## Diagrammes UML
Les diagrammes PlantUML sont disponibles dans `docs/diagrams/` :
- [01_modele_domaine.puml](docs/diagrams/01_modele_domaine.puml) : modèle de domaine.
- [02_tarification_options.puml](docs/diagrams/02_tarification_options.puml) : Strategy, Adapter et Decorator.
- [03_etat_observateurs.puml](docs/diagrams/03_etat_observateurs.puml) : State et Observer.
- [03b_machine_etats.puml](docs/diagrams/03b_machine_etats.puml) : machine d'états de l'expédition.
- [04_aspects_aop.puml](docs/diagrams/04_aspects_aop.puml) : aspects AspectJ et sécurité.
- [05_ameliorations.puml](docs/diagrams/05_ameliorations.puml) : améliorations proposées.

La justification détaillée des choix est disponible dans [docs/conception_patterns.md](docs/conception_patterns.md) et les pistes d'évolution dans [docs/ameliorations_patterns.md](docs/ameliorations_patterns.md).

## Prérequis
- Java 17 ou supérieur
- Maven 3.9+ (ou compatible)

## Compilation et tests
```bash
mvn clean test
```

## Lancement de l'interface JavaFX
```bash
mvn javafx:run
```

## Points de vérification fonctionnels
- Création d'un colis et d'une expédition avec itinéraire valide.
- Calcul du coût avec `TarifStandard`, `TarifExpress` ou l'adaptateur de l'ancien calculateur.
- Ajout d'options cumulables sur un tronçon (suivi renforcé, manutention spéciale).
- Transitions d'état contrôlées : `Préparation` -> `En transit` -> `Livrée`.
- Refus des opérations non autorisées (modification hors préparation, transition invalide, rôle non AGENT).
- Journalisation des appels métier et affichage des événements dans l'interface.
