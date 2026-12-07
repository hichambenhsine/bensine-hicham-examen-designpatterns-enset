package io.github.hichambenhsine.expedition.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TableauDeBord implements ObservateurExpedition {
    private final List<EvenementExpedition> historique = new ArrayList<>();

    @Override
    public void mettreAJour(EvenementExpedition evenement) {
        historique.add(evenement);
    }

    public List<EvenementExpedition> getHistorique() {
        return Collections.unmodifiableList(historique);
    }

    public void vider() {
        historique.clear();
    }
}
