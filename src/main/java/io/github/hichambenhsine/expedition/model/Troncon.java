package io.github.hichambenhsine.expedition.model;

import io.github.hichambenhsine.expedition.pricing.PolitiqueTarifaire;

public class Troncon implements ITroncon {
    private final Site siteDepart;
    private final Site siteArrivee;
    private final double distance;
    private PolitiqueTarifaire politiqueTarifaire;

    public Troncon(Site siteDepart, Site siteArrivee, double distance, PolitiqueTarifaire politiqueTarifaire) {
        if (siteDepart == null || siteArrivee == null) {
            throw new IllegalArgumentException("Les sites de départ et d'arrivée sont obligatoires");
        }
        if (siteDepart.equals(siteArrivee)) {
            throw new IllegalArgumentException("Le site de départ doit être différent du site d'arrivée");
        }
        if (distance <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive");
        }
        if (politiqueTarifaire == null) {
            throw new IllegalArgumentException("La politique tarifaire est obligatoire");
        }
        this.siteDepart = siteDepart;
        this.siteArrivee = siteArrivee;
        this.distance = distance;
        this.politiqueTarifaire = politiqueTarifaire;
    }

    @Override
    public Site getSiteDepart() {
        return siteDepart;
    }

    @Override
    public Site getSiteArrivee() {
        return siteArrivee;
    }

    @Override
    public double getDistance() {
        return distance;
    }

    @Override
    public PolitiqueTarifaire getPolitiqueTarifaire() {
        return politiqueTarifaire;
    }

    @Override
    public void setPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire) {
        if (politiqueTarifaire == null) {
            throw new IllegalArgumentException("La politique tarifaire est obligatoire");
        }
        this.politiqueTarifaire = politiqueTarifaire;
    }

    @Override
    public double calculerCout(double poidsKg) {
        return politiqueTarifaire.calculer(poidsKg, distance);
    }

    @Override
    public String decrire() {
        return siteDepart.getNom() + " [" + siteDepart.getType() + "] --(" + distance + " km, " + politiqueTarifaire.getNom() + ")--> " + siteArrivee.getNom() + " [" + siteArrivee.getType() + "]";
    }
}
