package ma.enset.expedition.decorator;

import ma.enset.expedition.model.ITroncon;
import ma.enset.expedition.model.Site;
import ma.enset.expedition.pricing.PolitiqueTarifaire;

public abstract class OptionTronconDecorator implements ITroncon {
    protected final ITroncon tronconDecore;

    protected OptionTronconDecorator(ITroncon tronconDecore) {
        if (tronconDecore == null) {
            throw new IllegalArgumentException("Le tronçon décoré est obligatoire");
        }
        this.tronconDecore = tronconDecore;
    }

    protected abstract String getLibelleOption();
    protected abstract double getSurcout();

    @Override
    public Site getSiteDepart() {
        return tronconDecore.getSiteDepart();
    }

    @Override
    public Site getSiteArrivee() {
        return tronconDecore.getSiteArrivee();
    }

    @Override
    public double getDistance() {
        return tronconDecore.getDistance();
    }

    @Override
    public PolitiqueTarifaire getPolitiqueTarifaire() {
        return tronconDecore.getPolitiqueTarifaire();
    }

    @Override
    public void setPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire) {
        tronconDecore.setPolitiqueTarifaire(politiqueTarifaire);
    }

    @Override
    public double calculerCout(double poidsKg) {
        return tronconDecore.calculerCout(poidsKg) + getSurcout();
    }

    @Override
    public String decrire() {
        return tronconDecore.decrire() + " + " + getLibelleOption();
    }
}
