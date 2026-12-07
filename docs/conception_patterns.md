# Conception et patrons de conception

## Contexte
Le projet modélise la gestion d'expéditions de colis. Une expédition regroupe un colis et un itinéraire ordonné de tronçons entre sites logistiques. Le système doit permettre de calculer un coût, de faire évoluer le cycle de vie de l'expédition, de notifier des acteurs métier et d'ajouter des préoccupations transverses sans alourdir le code métier.

## Problème
Une implémentation naïve concentrerait dans `Expedition` ou `Troncon` des règles hétérogènes : formules tarifaires variables, intégration d'un ancien calculateur incompatible, options commerciales cumulables, règles de transition d'état, notifications, journalisation et contrôle d'accès. Cette approche rendrait le code rigide, difficile à tester et coûteux à faire évoluer.

## Patrons appliqués

### Strategy (`pricing`)
`PolitiqueTarifaire` définit le contrat de calcul (`calculer(poidsKg, distanceKm)`). `TarifStandard` et `TarifExpress` encapsulent chacun leur formule. `Troncon` délègue le calcul à la stratégie courante, ce qui permet de remplacer la politique dynamiquement via `setPolitiqueTarifaire(...)`.

### Adapter (`pricing`)
`AncienCalculateur` expose une API legacy (`prixCentimes(int poidsGrammes, double distanceKm)`). `AncienCalculateurAdapter` implémente `PolitiqueTarifaire` et convertit les entrées/sorties (kg vers grammes arrondis au gramme, centimes vers dirhams) afin d'intégrer le composant existant sans modifier son code.

### Decorator (`decorator`)
`ITroncon` fournit un contrat commun pour `Troncon` et les décorateurs. `OptionTronconDecorator` délègue les informations structurelles au tronçon décoré et ajoute un surcoût. `OptionSuiviRenforce` (+3.0 DH) et `OptionManutentionSpeciale` (+7.0 DH) sont cumulables à l'exécution.

### State (`state`)
`EtatExpedition` encapsule les comportements dépendants de l'état (`ajouterTroncon`, `expedier`, `confirmerLivraison`, etc.). `Expedition` délègue à son état courant (`EtatPreparation`, `EtatEnTransit`, `EtatLivree`). Les transitions invalides lèvent `IllegalStateException` et laissent l'état inchangé.

### Observer (`observer`)
`Expedition` maintient une liste d'`ObservateurExpedition`. Après une transition réussie, elle publie un `EvenementExpedition`. `TableauDeBord` conserve l'historique des statuts et `ServiceInformationClient` enregistre les notifications client. Aucune notification n'est émise en cas d'échec.

### AspectJ (`aspect`, `security`)
`JournalisationAspect` intercepte les méthodes du modèle applicatif avec un advice `@Around` et journalise le nom de méthode et l'issue (SUCCES ou EXCEPTION) via `AuditLogService`, puis relance les exceptions. `ControleAccesAspect` vérifie le rôle `AGENT` dans `ContexteSecurite` avant `expedier()` et `confirmerLivraison()` ; en cas de refus, il lève `AccesRefuseException`. La précédence `JournalisationAspect, ControleAccesAspect` garantit la traçabilité des refus.

## Résultat
La conception sépare les responsabilités : le modèle porte les invariants métier, les patterns isolent les points de variation, et les aspects traitent les préoccupations transverses. Les tests JUnit 5 valident les règles métier, les patterns et le tissage AspectJ.
