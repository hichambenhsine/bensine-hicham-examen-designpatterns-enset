package io.github.hichambenhsine.expedition.state;

import io.github.hichambenhsine.expedition.model.Expedition;
import io.github.hichambenhsine.expedition.model.ITroncon;

public interface EtatExpedition {
    String getNom();
    void ajouterTroncon(Expedition expedition, ITroncon troncon);
    void retirerTroncon(Expedition expedition, int index);
    void remplacerTroncon(Expedition expedition, int index, ITroncon troncon);
    void viderItineraire(Expedition expedition);
    void expedier(Expedition expedition);
    void confirmerLivraison(Expedition expedition);
}
