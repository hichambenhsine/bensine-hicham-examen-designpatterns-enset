package io.github.hichambenhsine.expedition.pricing;

public class AncienCalculateurAdapter implements PolitiqueTarifaire {
    private final AncienCalculateur ancienCalculateur;

    public AncienCalculateurAdapter(AncienCalculateur ancienCalculateur) {
        if (ancienCalculateur == null) {
            throw new IllegalArgumentException("L'ancien calculateur est obligatoire");
        }
        this.ancienCalculateur = ancienCalculateur;
    }

    @Override
    public double calculer(double poidsKg, double distanceKm) {
        int poidsGrammes = (int) Math.round(poidsKg * 1000.0);
        int centimes = ancienCalculateur.prixCentimes(poidsGrammes, distanceKm);
        return centimes / 100.0;
    }

    @Override
    public String getNom() {
        return "Ancien calculateur (adapté)";
    }
}
