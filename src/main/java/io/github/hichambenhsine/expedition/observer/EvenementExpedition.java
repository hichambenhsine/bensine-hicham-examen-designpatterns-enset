package io.github.hichambenhsine.expedition.observer;

import io.github.hichambenhsine.expedition.model.Expedition;
import java.time.LocalDateTime;

public class EvenementExpedition {
    private final Expedition expedition;
    private final String ancienEtat;
    private final String nouvelEtat;
    private final LocalDateTime dateHeure;

    public EvenementExpedition(Expedition expedition, String ancienEtat, String nouvelEtat, LocalDateTime dateHeure) {
        this.expedition = expedition;
        this.ancienEtat = ancienEtat;
        this.nouvelEtat = nouvelEtat;
        this.dateHeure = dateHeure;
    }

    public Expedition getExpedition() {
        return expedition;
    }

    public String getAncienEtat() {
        return ancienEtat;
    }

    public String getNouvelEtat() {
        return nouvelEtat;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    @Override
    public String toString() {
        return "[" + dateHeure + "] Expédition " + expedition.getId() + " : " + ancienEtat + " -> " + nouvelEtat;
    }
}
