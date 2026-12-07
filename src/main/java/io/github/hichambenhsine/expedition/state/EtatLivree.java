package io.github.hichambenhsine.expedition.state;

import io.github.hichambenhsine.expedition.model.Expedition;
import io.github.hichambenhsine.expedition.model.ITroncon;

public class EtatLivree implements EtatExpedition {
    @Override
    public String getNom() {
        return "Livrée";
    }

    private void refuserModification() {
        throw new IllegalStateException("Modification de l'itinéraire interdite hors de l'état Préparation");
    }

    @Override
    public void ajouterTroncon(Expedition expedition, ITroncon troncon) {
        refuserModification();
    }

    @Override
    public void retirerTroncon(Expedition expedition, int index) {
        refuserModification();
    }

    @Override
    public void remplacerTroncon(Expedition expedition, int index, ITroncon troncon) {
        refuserModification();
    }

    @Override
    public void viderItineraire(Expedition expedition) {
        refuserModification();
    }

    @Override
    public void expedier(Expedition expedition) {
        throw new IllegalStateException("Impossible d'expédier une expédition déjà livrée");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("L'expédition est déjà livrée");
    }
}
