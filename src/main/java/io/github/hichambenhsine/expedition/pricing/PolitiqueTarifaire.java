package io.github.hichambenhsine.expedition.pricing;

public interface PolitiqueTarifaire {
    double calculer(double poidsKg, double distanceKm);
    String getNom();
}
