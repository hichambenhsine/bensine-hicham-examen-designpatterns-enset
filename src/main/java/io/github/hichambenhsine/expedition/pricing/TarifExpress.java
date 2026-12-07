package io.github.hichambenhsine.expedition.pricing;

public class TarifExpress implements PolitiqueTarifaire {
    @Override
    public double calculer(double poidsKg, double distanceKm) {
        return 10.0 + 0.12 * distanceKm + 2.0 * poidsKg;
    }

    @Override
    public String getNom() {
        return "Express";
    }
}
