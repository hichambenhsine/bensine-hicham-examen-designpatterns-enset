package io.github.hichambenhsine.expedition.model;

public class Colis {
    private final String reference;
    private final double poids;

    public Colis(String reference, double poids) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La référence du colis est obligatoire");
        }
        if (poids <= 0) {
            throw new IllegalArgumentException("Le poids du colis doit être strictement positif");
        }
        this.reference = reference;
        this.poids = poids;
    }

    public String getReference() {
        return reference;
    }

    public double getPoids() {
        return poids;
    }
}
