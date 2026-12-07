package io.github.hichambenhsine.expedition.model;

import io.github.hichambenhsine.expedition.observer.EvenementExpedition;
import io.github.hichambenhsine.expedition.observer.ObservateurExpedition;
import io.github.hichambenhsine.expedition.state.EtatExpedition;
import io.github.hichambenhsine.expedition.state.EtatPreparation;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Expedition {
    private final String id;
    private final Colis colis;
    private final List<ITroncon> itineraire = new ArrayList<>();
    private final List<ObservateurExpedition> observateurs = new ArrayList<>();
    private EtatExpedition etat;

    public Expedition(String id, Colis colis) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de l'expédition est obligatoire");
        }
        if (colis == null) {
            throw new IllegalArgumentException("Le colis est obligatoire");
        }
        this.id = id;
        this.colis = colis;
        this.etat = new EtatPreparation();
    }

    public String getId() {
        return id;
    }

    public Colis getColis() {
        return colis;
    }

    public List<ITroncon> getItineraire() {
        return Collections.unmodifiableList(itineraire);
    }

    public List<ITroncon> getItineraireModifiable() {
        return itineraire;
    }

    public EtatExpedition getEtat() {
        return etat;
    }

    public String getNomEtat() {
        return etat.getNom();
    }

    public void changerEtat(EtatExpedition nouvelEtat) {
        this.etat = nouvelEtat;
    }

    public void ajouterTroncon(ITroncon troncon) {
        if (troncon == null) {
            throw new IllegalArgumentException("Le tronçon est obligatoire");
        }
        etat.ajouterTroncon(this, troncon);
    }

    public void retirerTroncon(int index) {
        etat.retirerTroncon(this, index);
    }

    public void remplacerTroncon(int index, ITroncon troncon) {
        if (troncon == null) {
            throw new IllegalArgumentException("Le tronçon est obligatoire");
        }
        etat.remplacerTroncon(this, index, troncon);
    }

    public void viderItineraire() {
        etat.viderItineraire(this);
    }

    public boolean estItineraireValide() {
        if (itineraire.isEmpty()) {
            return false;
        }
        for (int i = 0; i < itineraire.size() - 1; i++) {
            ITroncon courant = itineraire.get(i);
            ITroncon suivant = itineraire.get(i + 1);
            if (courant.getSiteArrivee() == null || suivant.getSiteDepart() == null) {
                return false;
            }
            if (!courant.getSiteArrivee().equals(suivant.getSiteDepart())) {
                return false;
            }
        }
        return true;
    }

    public double estimerCout() {
        if (!estItineraireValide()) {
            throw new IllegalStateException("Itinéraire invalide");
        }
        double total = 0.0;
        for (ITroncon troncon : itineraire) {
            total += troncon.calculerCout(colis.getPoids());
        }
        return total;
    }

    public void expedier() {
        etat.expedier(this);
    }

    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    public void abonner(ObservateurExpedition observateur) {
        if (observateur == null) {
            throw new IllegalArgumentException("L'observateur est obligatoire");
        }
        if (!observateurs.contains(observateur)) {
            observateurs.add(observateur);
        }
    }

    public void desabonner(ObservateurExpedition observateur) {
        observateurs.remove(observateur);
    }

    public List<ObservateurExpedition> getObservateurs() {
        return Collections.unmodifiableList(observateurs);
    }

    public void notifierObservateurs(String ancienEtat, String nouvelEtat) {
        EvenementExpedition evenement = new EvenementExpedition(this, ancienEtat, nouvelEtat, LocalDateTime.now());
        List<ObservateurExpedition> copie = new ArrayList<>(observateurs);
        for (ObservateurExpedition observateur : copie) {
            observateur.mettreAJour(evenement);
        }
    }
}
