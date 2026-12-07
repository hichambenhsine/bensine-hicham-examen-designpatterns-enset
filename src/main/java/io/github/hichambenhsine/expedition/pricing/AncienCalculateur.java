package io.github.hichambenhsine.expedition.pricing;

public class AncienCalculateur {
    public int prixCentimes(int poidsGrammes, double distanceKm) {
        return (int) Math.round(400 + 7.0 * distanceKm + 0.14 * poidsGrammes);
    }
}
