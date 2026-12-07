package io.github.hichambenhsine.expedition.decorator;

import io.github.hichambenhsine.expedition.model.ITroncon;

public class OptionManutentionSpeciale extends OptionTronconDecorator {
    public OptionManutentionSpeciale(ITroncon tronconDecore) {
        super(tronconDecore);
    }

    @Override
    protected String getLibelleOption() {
        return "Manutention spéciale";
    }

    @Override
    protected double getSurcout() {
        return 7.0;
    }
}
