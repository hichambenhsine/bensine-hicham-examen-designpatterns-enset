package ma.enset.expedition.decorator;

import ma.enset.expedition.model.ITroncon;

public class OptionSuiviRenforce extends OptionTronconDecorator {
    public OptionSuiviRenforce(ITroncon tronconDecore) {
        super(tronconDecore);
    }

    @Override
    protected String getLibelleOption() {
        return "Suivi renforcé";
    }

    @Override
    protected double getSurcout() {
        return 3.0;
    }
}
