package ma.enset.expedition.state;

import ma.enset.expedition.model.Expedition;
import ma.enset.expedition.model.ITroncon;

public class EtatEnTransit implements EtatExpedition {
    @Override
    public String getNom() {
        return "En transit";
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
        throw new IllegalStateException("L'expédition est déjà en transit");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        String ancien = getNom();
        expedition.changerEtat(new EtatLivree());
        expedition.notifierObservateurs(ancien, expedition.getEtat().getNom());
    }
}
