package io.github.hichambenhsine.expedition.ui;

import io.github.hichambenhsine.expedition.aspect.AuditLogService;
import io.github.hichambenhsine.expedition.decorator.OptionManutentionSpeciale;
import io.github.hichambenhsine.expedition.decorator.OptionSuiviRenforce;
import io.github.hichambenhsine.expedition.decorator.OptionTronconDecorator;
import io.github.hichambenhsine.expedition.model.Colis;
import io.github.hichambenhsine.expedition.model.Expedition;
import io.github.hichambenhsine.expedition.model.ITroncon;
import io.github.hichambenhsine.expedition.model.Site;
import io.github.hichambenhsine.expedition.model.Troncon;
import io.github.hichambenhsine.expedition.model.TypeSite;
import io.github.hichambenhsine.expedition.observer.ObservateurExpedition;
import io.github.hichambenhsine.expedition.observer.ServiceInformationClient;
import io.github.hichambenhsine.expedition.observer.TableauDeBord;
import io.github.hichambenhsine.expedition.pricing.AncienCalculateur;
import io.github.hichambenhsine.expedition.pricing.AncienCalculateurAdapter;
import io.github.hichambenhsine.expedition.pricing.PolitiqueTarifaire;
import io.github.hichambenhsine.expedition.pricing.TarifExpress;
import io.github.hichambenhsine.expedition.pricing.TarifStandard;
import io.github.hichambenhsine.expedition.security.ContexteSecurite;
import io.github.hichambenhsine.expedition.security.Role;
import io.github.hichambenhsine.expedition.security.Utilisateur;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

public class MainController {
    private final BorderPane root = new BorderPane();
    private Expedition expedition;

    private final ComboBox<String> utilisateurCombo = new ComboBox<>();
    private final Label etatLabel = new Label("Aucune expédition");
    private final TextField refColisField = new TextField("COL-01");
    private final TextField poidsField = new TextField("2.0");
    private final TextField idExpeditionField = new TextField("EXP-01");

    private final TextField codeDepartField = new TextField("S1");
    private final TextField nomDepartField = new TextField("Casablanca");
    private final ComboBox<TypeSite> typeDepartCombo = new ComboBox<>();
    private final TextField codeArriveeField = new TextField("S2");
    private final TextField nomArriveeField = new TextField("Rabat");
    private final ComboBox<TypeSite> typeArriveeCombo = new ComboBox<>();
    private final TextField distanceField = new TextField("90");
    private final ComboBox<String> politiqueCombo = new ComboBox<>();

    private final ObservableList<String> itineraireItems = FXCollections.observableArrayList();
    private final ListView<String> itineraireList = new ListView<>(itineraireItems);
    private final ObservableList<String> tableauItems = FXCollections.observableArrayList();
    private final ListView<String> tableauList = new ListView<>(tableauItems);
    private final ObservableList<String> clientItems = FXCollections.observableArrayList();
    private final ListView<String> clientList = new ListView<>(clientItems);
    private final ObservableList<String> logItems = FXCollections.observableArrayList();
    private final ListView<String> logList = new ListView<>(logItems);
    private final TextArea coutArea = new TextArea();
    private final Label messageLabel = new Label();

    private final TableauDeBord tableauDeBord = new TableauDeBord();
    private final ServiceInformationClient serviceClient = new ServiceInformationClient();
    private boolean tableauAbonne = true;
    private boolean clientAbonne = true;
    private final Consumer<AuditLogService.EntreeLog> ecouteurLog;

    public MainController() {
        typeDepartCombo.getItems().addAll(TypeSite.values());
        typeDepartCombo.setValue(TypeSite.DEPOT);
        typeArriveeCombo.getItems().addAll(TypeSite.values());
        typeArriveeCombo.setValue(TypeSite.CENTRE_DE_TRI);
        politiqueCombo.getItems().addAll("Standard", "Express", "Ancien calculateur adapté");
        politiqueCombo.setValue("Standard");
        utilisateurCombo.getItems().addAll("AGENT (alice)", "CLIENT (bob)", "Non connecté");
        utilisateurCombo.setValue("AGENT (alice)");

        coutArea.setEditable(false);
        coutArea.setPrefRowCount(6);
        messageLabel.setWrapText(true);

        ObservateurExpedition observateurUiTableau = evenement -> {
            tableauDeBord.mettreAJour(evenement);
            Platform.runLater(this::rafraichirObservateurs);
        };
        ObservateurExpedition observateurUiClient = evenement -> {
            serviceClient.mettreAJour(evenement);
            Platform.runLater(this::rafraichirObservateurs);
        };

        ecouteurLog = entree -> Platform.runLater(() -> {
            logItems.add(0, entree.getDateHeure().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + " " + entree.getMessage());
            if (logItems.size() > 200) {
                logItems.remove(logItems.size() - 1);
            }
        });
        AuditLogService.ajouterEcouteur(ecouteurLog);

        construireUi();

        this.tableauDeBordUi = observateurUiTableau;
        this.serviceClientUi = observateurUiClient;

        appliquerContexteSecurite();
        creerExpedition();
    }

    private ObservateurExpedition tableauDeBordUi;
    private ObservateurExpedition serviceClientUi;

    public Parent creerVue() {
        return root;
    }

    private void construireUi() {
        root.setPadding(new Insets(10));
        root.setTop(construireBarreSecurite());
        root.setCenter(construireCentre());
        root.setBottom(construireBas());
    }

    private Parent construireBarreSecurite() {
        HBox barre = new HBox(10);
        barre.setPadding(new Insets(10));
        barre.setAlignment(Pos.CENTER_LEFT);
        barre.setStyle("-fx-background-color: #f3f4f6; -fx-border-color: #d1d5db;");
        Label titre = new Label("Sécurité :");
        Button appliquer = new Button("Appliquer");
        appliquer.setOnAction(e -> { appliquerContexteSecurite(); afficherInfo("Contexte de sécurité mis à jour."); });
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        etatLabel.setStyle("-fx-font-weight: bold; -fx-padding: 4 10 4 10; -fx-background-color: #e5e7eb;");
        barre.getChildren().addAll(titre, utilisateurCombo, appliquer, spacer, new Label("État :"), etatLabel);
        return barre;
    }

    private Parent construireCentre() {
        VBox gauche = new VBox(10);
        gauche.setPadding(new Insets(10));
        gauche.getChildren().addAll(construireCreationBloc(), construireTronconBloc(), construireActionsBloc());

        VBox droite = new VBox(10);
        droite.setPadding(new Insets(10));
        Label titre = new Label("Itinéraire");
        titre.setStyle("-fx-font-weight: bold;");
        itineraireList.setPrefHeight(260);
        droite.getChildren().addAll(titre, itineraireList, construireOptionsBloc());

        SplitPane split = new SplitPane(gauche, droite);
        split.setDividerPositions(0.55);
        return split;
    }

    private Parent construireCreationBloc() {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));
        grid.setStyle("-fx-border-color: #d1d5db;");
        Label titre = new Label("Création d'expédition et colis");
        titre.setStyle("-fx-font-weight: bold;");
        grid.add(titre, 0, 0, 4, 1);
        grid.add(new Label("ID expédition"), 0, 1);
        grid.add(idExpeditionField, 1, 1);
        grid.add(new Label("Référence colis"), 2, 1);
        grid.add(refColisField, 3, 1);
        grid.add(new Label("Poids (kg)"), 0, 2);
        grid.add(poidsField, 1, 2);
        Button creer = new Button("Créer / Réinitialiser l'expédition");
        creer.setOnAction(e -> creerExpedition());
        grid.add(creer, 2, 2, 2, 1);
        return grid;
    }

    private Parent construireTronconBloc() {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));
        grid.setStyle("-fx-border-color: #d1d5db;");
        Label titre = new Label("Ajout de tronçon");
        titre.setStyle("-fx-font-weight: bold;");
        grid.add(titre, 0, 0, 4, 1);

        grid.add(new Label("Départ (code / nom / type)"), 0, 1);
        grid.add(codeDepartField, 1, 1);
        grid.add(nomDepartField, 2, 1);
        grid.add(typeDepartCombo, 3, 1);

        grid.add(new Label("Arrivée (code / nom / type)"), 0, 2);
        grid.add(codeArriveeField, 1, 2);
        grid.add(nomArriveeField, 2, 2);
        grid.add(typeArriveeCombo, 3, 2);

        grid.add(new Label("Distance (km)"), 0, 3);
        grid.add(distanceField, 1, 3);
        grid.add(new Label("Politique tarifaire"), 2, 3);
        grid.add(politiqueCombo, 3, 3);

        Button ajouter = new Button("Ajouter le tronçon");
        ajouter.setOnAction(e -> ajouterTroncon());
        grid.add(ajouter, 3, 4);
        return grid;
    }

    private Parent construireOptionsBloc() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #d1d5db;");
        Label titre = new Label("Options et politique du tronçon sélectionné");
        titre.setStyle("-fx-font-weight: bold;");
        HBox boutons = new HBox(8);
        Button suivi = new Button("Ajouter suivi renforcé (+3 DH)");
        suivi.setOnAction(e -> appliquerOptionSuivi());
        Button manutention = new Button("Ajouter manutention spéciale (+7 DH)");
        manutention.setOnAction(e -> appliquerOptionManutention());
        Button retirer = new Button("Retirer la dernière option");
        retirer.setOnAction(e -> retirerDerniereOption());
        boutons.getChildren().addAll(suivi, manutention, retirer);

        HBox politiqueBox = new HBox(8);
        politiqueBox.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> nouvellePolitique = new ComboBox<>();
        nouvellePolitique.getItems().addAll("Standard", "Express", "Ancien calculateur adapté");
        nouvellePolitique.setValue("Standard");
        Button changerPolitique = new Button("Changer la politique");
        changerPolitique.setOnAction(e -> changerPolitique(nouvellePolitique.getValue()));
        Button supprimer = new Button("Supprimer le tronçon");
        supprimer.setOnAction(e -> supprimerTroncon());
        politiqueBox.getChildren().addAll(new Label("Nouvelle politique :"), nouvellePolitique, changerPolitique, supprimer);

        box.getChildren().addAll(titre, boutons, politiqueBox);
        return box;
    }

    private Parent construireActionsBloc() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #d1d5db;");
        Label titre = new Label("Actions et estimation");
        titre.setStyle("-fx-font-weight: bold;");
        HBox boutons = new HBox(8);
        Button estimer = new Button("Estimer le coût");
        estimer.setOnAction(e -> estimerCout());
        Button expedier = new Button("Expédier");
        expedier.setOnAction(e -> expedier());
        Button livrer = new Button("Confirmer livraison");
        livrer.setOnAction(e -> confirmerLivraison());
        boutons.getChildren().addAll(estimer, expedier, livrer);
        box.getChildren().addAll(titre, boutons, new Label("Détail du coût :"), coutArea, messageLabel);
        return box;
    }

    private Parent construireBas() {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        VBox obs = new VBox(10);
        obs.setPadding(new Insets(10));
        HBox actionsObs = new HBox(8);
        Button abonnerTableau = new Button("Abonner tableau de bord");
        abonnerTableau.setOnAction(e -> { tableauAbonne = true; rebrancherObservateurs(); afficherInfo("Tableau de bord abonné."); });
        Button desabonnerTableau = new Button("Désabonner tableau de bord");
        desabonnerTableau.setOnAction(e -> { tableauAbonne = false; rebrancherObservateurs(); afficherInfo("Tableau de bord désabonné."); });
        Button abonnerClient = new Button("Abonner service client");
        abonnerClient.setOnAction(e -> { clientAbonne = true; rebrancherObservateurs(); afficherInfo("Service client abonné."); });
        Button desabonnerClient = new Button("Désabonner service client");
        desabonnerClient.setOnAction(e -> { clientAbonne = false; rebrancherObservateurs(); afficherInfo("Service client désabonné."); });
        actionsObs.getChildren().addAll(abonnerTableau, desabonnerTableau, abonnerClient, desabonnerClient);

        HBox listes = new HBox(10);
        VBox tBox = new VBox(5, new Label("Tableau de bord"), tableauList);
        VBox cBox = new VBox(5, new Label("Service info client"), clientList);
        HBox.setHgrow(tBox, Priority.ALWAYS);
        HBox.setHgrow(cBox, Priority.ALWAYS);
        tBox.setMaxWidth(Double.MAX_VALUE);
        cBox.setMaxWidth(Double.MAX_VALUE);
        tableauList.setPrefHeight(180);
        clientList.setPrefHeight(180);
        listes.getChildren().addAll(tBox, cBox);
        obs.getChildren().addAll(actionsObs, listes);
        tabs.getTabs().add(new Tab("Observateurs", obs));

        VBox logs = new VBox(10);
        logs.setPadding(new Insets(10));
        logList.setPrefHeight(200);
        logs.getChildren().addAll(new Label("Logs AOP (journalisation)"), logList);
        tabs.getTabs().add(new Tab("Logs AOP", logs));

        tabs.setPrefHeight(280);
        return tabs;
    }

    private void appliquerContexteSecurite() {
        String choix = utilisateurCombo.getValue();
        if (choix == null || choix.startsWith("Non connecté")) {
            ContexteSecurite.deconnecter();
        } else if (choix.startsWith("AGENT")) {
            ContexteSecurite.connecter(new Utilisateur("alice", Role.AGENT));
        } else {
            ContexteSecurite.connecter(new Utilisateur("bob", Role.CLIENT));
        }
    }

    private void creerExpedition() {
        try {
            String id = idExpeditionField.getText().trim();
            String ref = refColisField.getText().trim();
            double poids = Double.parseDouble(poidsField.getText().trim());
            expedition = new Expedition(id, new Colis(ref, poids));
            tableauDeBord.vider();
            serviceClient.vider();
            rebrancherObservateurs();
            rafraichirTout();
            afficherInfo("Expédition créée. Ajoutez des tronçons puis estimez le coût.");
        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    private void rebrancherObservateurs() {
        if (expedition == null) return;
        expedition.desabonner(tableauDeBordUi);
        expedition.desabonner(serviceClientUi);
        if (tableauAbonne) expedition.abonner(tableauDeBordUi);
        if (clientAbonne) expedition.abonner(serviceClientUi);
        rafraichirObservateurs();
    }

    private void ajouterTroncon() {
        try {
            verifierExpedition();
            Site depart = new Site(codeDepartField.getText().trim(), nomDepartField.getText().trim(), typeDepartCombo.getValue());
            Site arrivee = new Site(codeArriveeField.getText().trim(), nomArriveeField.getText().trim(), typeArriveeCombo.getValue());
            double distance = Double.parseDouble(distanceField.getText().trim());
            ITroncon troncon = new Troncon(depart, arrivee, distance, creerPolitique(politiqueCombo.getValue()));
            expedition.ajouterTroncon(troncon);
            rafraichirItineraire();
            afficherInfo("Tronçon ajouté.");
        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    private PolitiqueTarifaire creerPolitique(String nom) {
        if ("Express".equals(nom)) return new TarifExpress();
        if ("Ancien calculateur adapté".equals(nom)) return new AncienCalculateurAdapter(new AncienCalculateur());
        return new TarifStandard();
    }

    private void estimerCout() {
        try {
            verifierExpedition();
            StringBuilder sb = new StringBuilder();
            double total = 0.0;
            for (int i = 0; i < expedition.getItineraire().size(); i++) {
                ITroncon t = expedition.getItineraire().get(i);
                double cout = t.calculerCout(expedition.getColis().getPoids());
                total += cout;
                sb.append(String.format(Locale.FRANCE, "%d. %s | coût: %.2f DH%n", i + 1, t.decrire(), cout));
            }
            sb.append(String.format(Locale.FRANCE, "TOTAL: %.2f DH", total));
            coutArea.setText(sb.toString());
            afficherInfo("Coût estimé avec succès.");
        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    private void expedier() {
        try {
            verifierExpedition();
            appliquerContexteSecurite();
            expedition.expedier();
            rafraichirTout();
            afficherInfo("Expédition passée en transit.");
        } catch (Exception ex) {
            afficherErreur(ex);
            rafraichirTout();
        }
    }

    private void confirmerLivraison() {
        try {
            verifierExpedition();
            appliquerContexteSecurite();
            expedition.confirmerLivraison();
            rafraichirTout();
            afficherInfo("Livraison confirmée.");
        } catch (Exception ex) {
            afficherErreur(ex);
            rafraichirTout();
        }
    }

    private void appliquerOptionSuivi() {
        modifierTronconSelectionne(t -> new OptionSuiviRenforce(t), "Option suivi renforcé ajoutée.");
    }

    private void appliquerOptionManutention() {
        modifierTronconSelectionne(t -> new OptionManutentionSpeciale(t), "Option manutention spéciale ajoutée.");
    }

    private void retirerDerniereOption() {
        modifierTronconSelectionne(t -> {
            if (t instanceof OptionTronconDecorator) {
                return ((OptionTronconDecorator) t).getTronconDecore();
            }
            throw new IllegalStateException("Aucune option à retirer sur ce tronçon");
        }, "Dernière option retirée.");
    }

    private void changerPolitique(String nomPolitique) {
        try {
            verifierExpedition();
            int index = indexSelectionne();
            ITroncon troncon = expedition.getItineraire().get(index);
            troncon.setPolitiqueTarifaire(creerPolitique(nomPolitique));
            rafraichirItineraire();
            afficherInfo("Politique tarifaire mise à jour.");
        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    private void supprimerTroncon() {
        try {
            verifierExpedition();
            int index = indexSelectionne();
            expedition.retirerTroncon(index);
            rafraichirItineraire();
            afficherInfo("Tronçon supprimé.");
        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    private void modifierTronconSelectionne(java.util.function.Function<ITroncon, ITroncon> transformation, String succes) {
        try {
            verifierExpedition();
            int index = indexSelectionne();
            ITroncon actuel = expedition.getItineraire().get(index);
            ITroncon nouveau = transformation.apply(actuel);
            expedition.remplacerTroncon(index, nouveau);
            rafraichirItineraire();
            afficherInfo(succes);
        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    private int indexSelectionne() {
        int index = itineraireList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            throw new IllegalStateException("Sélectionnez un tronçon dans l'itinéraire");
        }
        return index;
    }

    private void verifierExpedition() {
        if (expedition == null) {
            throw new IllegalStateException("Aucune expédition active");
        }
    }

    private void rafraichirTout() {
        rafraichirItineraire();
        rafraichirObservateurs();
    }

    private void rafraichirItineraire() {
        itineraireItems.clear();
        if (expedition == null) {
            etatLabel.setText("Aucune expédition");
            return;
        }
        for (int i = 0; i < expedition.getItineraire().size(); i++) {
            ITroncon t = expedition.getItineraire().get(i);
            itineraireItems.add(String.format(Locale.FRANCE, "%d. %s", i + 1, t.decrire()));
        }
        etatLabel.setText(expedition.getNomEtat());
    }

    private void rafraichirObservateurs() {
        tableauItems.clear();
        tableauDeBord.getHistorique().forEach(e -> tableauItems.add(e.toString()));
        clientItems.clear();
        clientItems.addAll(serviceClient.getNotifications());
    }

    private void afficherInfo(String message) {
        messageLabel.setStyle("-fx-text-fill: #166534;");
        messageLabel.setText(message);
    }

    private void afficherErreur(Exception ex) {
        messageLabel.setStyle("-fx-text-fill: #b91c1c;");
        messageLabel.setText(ex.getClass().getSimpleName() + " : " + ex.getMessage());
        rafraichirItineraire();
    }
}
