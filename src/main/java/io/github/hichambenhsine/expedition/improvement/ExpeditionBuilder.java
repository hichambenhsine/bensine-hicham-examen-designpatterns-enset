package io.github.hichambenhsine.expedition.improvement;

import io.github.hichambenhsine.expedition.model.Colis;
import io.github.hichambenhsine.expedition.model.Expedition;
import io.github.hichambenhsine.expedition.model.ITroncon;
import io.github.hichambenhsine.expedition.model.Site;
import io.github.hichambenhsine.expedition.model.Troncon;
import io.github.hichambenhsine.expedition.pricing.PolitiqueTarifaire;

import java.util.ArrayList;
import java.util.List;

public class ExpeditionBuilder {
    private String id;
    private String referenceColis;
    private double poidsColis;
    private final List<ITroncon> troncons = new ArrayList<>();

    public ExpeditionBuilder avecId(String id) {
        this.id = id;
        return this;
    }

    public ExpeditionBuilder pourColis(String reference, double poidsKg) {
        this.referenceColis = reference;
        this.poidsColis = poidsKg;
        return this;
    }

    public ExpeditionBuilder ajouterTroncon(Site depart, Site arrivee, double distanceKm, PolitiqueTarifaire politiqueTarifaire) {
        this.troncons.add(new Troncon(depart, arrivee, distanceKm, politiqueTarifaire));
        return this;
    }

    public ExpeditionBuilder ajouterTroncon(ITroncon troncon) {
        if (troncon == null) {
            throw new IllegalArgumentException("Le tronçon est obligatoire");
        }
        this.troncons.add(troncon);
        return this;
    }

    public Expedition construire() {
        if (id == null || id.isBlank()) {
            throw new IllegalStateException("L'identifiant de l'expédition est obligatoire");
        }
        if (referenceColis == null || referenceColis.isBlank()) {
            throw new IllegalStateException("Le colis de l'expédition est obligatoire");
        }
        Expedition expedition = new Expedition(id, new Colis(referenceColis, poidsColis));
        for (ITroncon troncon : troncons) {
            expedition.ajouterTroncon(troncon);
        }
        if (!expedition.estItineraireValide()) {
            throw new IllegalStateException("Itinéraire invalide");
        }
        return expedition;
    }
}
