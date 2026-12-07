# Améliorations proposées

Ce document propose des évolutions de conception pour renforcer l'extensibilité et la robustesse du système d'expéditions.

## Builder (implémenté)
**Problème.** La création d'une expédition valide nécessite plusieurs étapes (colis, tronçons, vérification de continuité) et peut produire des objets incomplets lors de l'assemblage manuel.

**Solution.** `ExpeditionBuilder` fournit une API fluide (`avecId`, `pourColis`, `ajouterTroncon`, `construire`) qui centralise l'assemblage et valide l'itinéraire avant de retourner l'objet. L'implémentation se trouve dans `src/main/java/io/github/hichambenhsine/expedition/improvement/ExpeditionBuilder.java` et est couverte par des tests JUnit 5.

**Bénéfice.** Construction lisible, validation centralisée, réduction des erreurs d'initialisation.

## Chain of Responsibility
**Problème.** Les règles de validation avant expédition peuvent se multiplier (poids maximal, continuité, zones interdites, matières dangereuses, horaires).

**Solution.** Mettre en place une chaîne de validateurs (`ValidationHandler`) avec des maillons concrets (`PoidsMaxHandler`, `ContinuiteItineraireHandler`, `RegleDouaniereHandler`). Chaque maillon valide un aspect puis délègue au suivant.

**Bénéfice.** Ajout/suppression de règles sans modifier la classe `Expedition`, meilleure testabilité unitaire des règles.

## Factory Method / Abstract Factory
**Problème.** L'instanciation des politiques tarifaires et des familles d'objets liés (sites/préconfigurations) peut se disperser dans l'IHM et les services.

**Solution.** Introduire une fabrique de politiques (`PolitiqueTarifaireFactory`) et, si nécessaire, une fabrique abstraite pour des configurations cohérentes (tarification + règles).

**Bénéfice.** Centralisation de la création, réduction du couplage aux classes concrètes, point unique d'évolution.

## Memento
**Problème.** En phase de préparation, l'utilisateur peut vouloir annuler/rétablir des modifications d'itinéraire.

**Solution.** Capturer des instantanés de l'itinéraire (`ItineraireMemento`) gérés par un historique (caretaker), sans exposer l'état interne d'`Expedition`.

**Bénéfice.** Support undo/redo propre, sans complexifier l'API métier.

## Composite
**Problème.** Certaines opérations logistiques portent sur des lots d'expéditions (expédition groupée) qui doivent être traitées de façon uniforme.

**Solution.** Introduire un composant commun (par exemple `ElementExpedition`) implémenté par `Expedition` et `LotExpeditions` (composite) pour agréger les coûts ou appliquer des opérations.

**Bénéfice.** Traitement uniforme des expéditions simples et groupées, extensibilité vers des structures hiérarchiques.
