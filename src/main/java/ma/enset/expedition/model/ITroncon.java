package ma.enset.expedition.model;

import ma.enset.expedition.pricing.PolitiqueTarifaire;

public interface ITroncon {
    Site getSiteDepart();
    Site getSiteArrivee();
    double getDistance();
    PolitiqueTarifaire getPolitiqueTarifaire();
    void setPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire);
    double calculerCout(double poidsKg);
    String decrire();
}
