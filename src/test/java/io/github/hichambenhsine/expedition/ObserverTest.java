package io.github.hichambenhsine.expedition;

import io.github.hichambenhsine.expedition.model.Colis;
import io.github.hichambenhsine.expedition.model.Expedition;
import io.github.hichambenhsine.expedition.model.Site;
import io.github.hichambenhsine.expedition.model.Troncon;
import io.github.hichambenhsine.expedition.model.TypeSite;
import io.github.hichambenhsine.expedition.observer.ServiceInformationClient;
import io.github.hichambenhsine.expedition.observer.TableauDeBord;
import io.github.hichambenhsine.expedition.pricing.TarifStandard;
import io.github.hichambenhsine.expedition.security.ContexteSecurite;
import io.github.hichambenhsine.expedition.security.Role;
import io.github.hichambenhsine.expedition.security.Utilisateur;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ObserverTest {

    @BeforeEach
    void setUp() {
        ContexteSecurite.connecter(new Utilisateur("agent", Role.AGENT));
    }

    @AfterEach
    void tearDown() {
        ContexteSecurite.deconnecter();
    }

    private Expedition expeditionValide() {
        Site a = new Site("S1", "A", TypeSite.DEPOT);
        Site b = new Site("S2", "B", TypeSite.CENTRE_DE_TRI);
        Expedition expedition = new Expedition("E1", new Colis("C1", 2.0));
        expedition.ajouterTroncon(new Troncon(a, b, 10, new TarifStandard()));
        return expedition;
    }

    @Test
    void observateursRecoiventLesNotificationsLorsDesTransitionsReussies() {
        Expedition expedition = expeditionValide();
        TableauDeBord tableau = new TableauDeBord();
        ServiceInformationClient service = new ServiceInformationClient();
        expedition.abonner(tableau);
        expedition.abonner(service);

        expedition.expedier();
        expedition.confirmerLivraison();

        assertEquals(2, tableau.getHistorique().size());
        assertEquals("Préparation", tableau.getHistorique().get(0).getAncienEtat());
        assertEquals("En transit", tableau.getHistorique().get(0).getNouvelEtat());
        assertEquals("En transit", tableau.getHistorique().get(1).getAncienEtat());
        assertEquals("Livrée", tableau.getHistorique().get(1).getNouvelEtat());

        assertEquals(2, service.getNotifications().size());
        assertTrue(service.getNotifications().get(0).contains("En transit"));
        assertTrue(service.getNotifications().get(1).contains("Livrée"));
    }

    @Test
    void observateurDesabonneNeRecoitPlusDeNotification() {
        Expedition expedition = expeditionValide();
        TableauDeBord tableau = new TableauDeBord();
        expedition.abonner(tableau);
        expedition.expedier();
        expedition.desabonner(tableau);
        expedition.confirmerLivraison();

        assertEquals(1, tableau.getHistorique().size());
    }

    @Test
    void aucuneNotificationQuandTransitionEchoue() {
        Expedition expedition = new Expedition("E1", new Colis("C1", 2.0)); // itinéraire invalide
        TableauDeBord tableau = new TableauDeBord();
        ServiceInformationClient service = new ServiceInformationClient();
        expedition.abonner(tableau);
        expedition.abonner(service);

        assertThrows(IllegalStateException.class, expedition::expedier);

        assertTrue(tableau.getHistorique().isEmpty());
        assertTrue(service.getNotifications().isEmpty());
        assertEquals("Préparation", expedition.getNomEtat());
    }
}
