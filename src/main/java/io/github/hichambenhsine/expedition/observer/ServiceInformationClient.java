package io.github.hichambenhsine.expedition.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ServiceInformationClient implements ObservateurExpedition {
    private final List<String> notifications = new ArrayList<>();

    @Override
    public void mettreAJour(EvenementExpedition evenement) {
        notifications.add("Notification client - expédition " + evenement.getExpedition().getId()
                + " : statut " + evenement.getNouvelEtat());
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    public void vider() {
        notifications.clear();
    }
}
