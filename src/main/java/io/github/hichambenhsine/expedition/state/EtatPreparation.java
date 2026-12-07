package io.github.hichambenhsine.expedition.state;

import io.github.hichambenhsine.expedition.model.Expedition;
import io.github.hichambenhsine.expedition.model.ITroncon;

public class EtatPreparation implements EtatExpedition {
    @Override
    public String getNom() {
        return "Préparation";
    }

    @Override
    public void ajouterTroncon(Expedition expedition, ITroncon troncon) {
        expedition.getItineraireModifiable().add(troncon);
    }

    @Override
    public void retirerTroncon(Expedition expedition, int index) {
        expedition.getItineraireModifiable().remove(index);
    }

    @Override
    public void remplacerTroncon(Expedition expedition, int index, ITroncon troncon) {
        expedition.getItineraireModifiable().set(index, troncon);
    }

    @Override
    public void viderItineraire(Expedition expedition) {
        expedition.getItineraireModifiable().clear();
    }

    @Override
    public void expedier(Expedition expedition) {
        if (!expedition.estItineraireValide()) {
            throw new IllegalStateException("Itinéraire invalide : impossible d'expédier");
        }
        String ancien = getNom();
        expedition.changerEtat(new EtatEnTransit());
        expedition.notifierObservateurs(ancien, expedition.getEtat().getNom());
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("Impossible de confirmer la livraison depuis l'état Préparation");
    }
}
