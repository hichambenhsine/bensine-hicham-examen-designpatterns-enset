package io.github.hichambenhsine.expedition;

import io.github.hichambenhsine.expedition.aspect.AuditLogService;
import io.github.hichambenhsine.expedition.model.Colis;
import io.github.hichambenhsine.expedition.model.Expedition;
import io.github.hichambenhsine.expedition.model.Site;
import io.github.hichambenhsine.expedition.model.Troncon;
import io.github.hichambenhsine.expedition.model.TypeSite;
import io.github.hichambenhsine.expedition.pricing.TarifStandard;
import io.github.hichambenhsine.expedition.security.AccesRefuseException;
import io.github.hichambenhsine.expedition.security.ContexteSecurite;
import io.github.hichambenhsine.expedition.security.Role;
import io.github.hichambenhsine.expedition.security.Utilisateur;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AspectSecuriteTest {

    @BeforeEach
    void setUp() {
        AuditLogService.vider();
        ContexteSecurite.deconnecter();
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
    void agentPeutExpedierEtConfirmer() {
        ContexteSecurite.connecter(new Utilisateur("agent", Role.AGENT));
        Expedition expedition = expeditionValide();

        expedition.expedier();
        expedition.confirmerLivraison();

        assertEquals("Livrée", expedition.getNomEtat());
    }

    @Test
    void clientNePeutPasExpedierEtEtatInchange() {
        ContexteSecurite.connecter(new Utilisateur("client", Role.CLIENT));
        Expedition expedition = expeditionValide();

        assertThrows(AccesRefuseException.class, expedition::expedier);
        assertEquals("Préparation", expedition.getNomEtat());
    }

    @Test
    void utilisateurNonConnecteNePeutPasConfirmer() {
        ContexteSecurite.connecter(new Utilisateur("agent", Role.AGENT));
        Expedition expedition = expeditionValide();
        expedition.expedier();

        ContexteSecurite.deconnecter();
        assertThrows(AccesRefuseException.class, expedition::confirmerLivraison);
        assertEquals("En transit", expedition.getNomEtat());
    }

    @Test
    void refusDAccesEstJournalise() {
        ContexteSecurite.connecter(new Utilisateur("client", Role.CLIENT));
        Expedition expedition = expeditionValide();

        assertThrows(AccesRefuseException.class, expedition::expedier);

        boolean logRefus = AuditLogService.getEntrees().stream()
                .anyMatch(e -> e.getMethode().contains("expedier") && e.getIssue().contains("AccesRefuseException"));
        assertTrue(logRefus);
    }
}
