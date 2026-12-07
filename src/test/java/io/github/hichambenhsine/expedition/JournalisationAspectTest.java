package io.github.hichambenhsine.expedition;

import io.github.hichambenhsine.expedition.aspect.AuditLogService;
import io.github.hichambenhsine.expedition.model.Colis;
import io.github.hichambenhsine.expedition.model.Expedition;
import io.github.hichambenhsine.expedition.model.Site;
import io.github.hichambenhsine.expedition.model.Troncon;
import io.github.hichambenhsine.expedition.model.TypeSite;
import io.github.hichambenhsine.expedition.pricing.TarifStandard;
import io.github.hichambenhsine.expedition.security.ContexteSecurite;
import io.github.hichambenhsine.expedition.security.Role;
import io.github.hichambenhsine.expedition.security.Utilisateur;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JournalisationAspectTest {

    @BeforeEach
    void setUp() {
        AuditLogService.vider();
        ContexteSecurite.connecter(new Utilisateur("agent", Role.AGENT));
    }

    @AfterEach
    void tearDown() {
        ContexteSecurite.deconnecter();
    }

    @Test
    void journaliseUnAppelReussi() {
        Site a = new Site("S1", "A", TypeSite.DEPOT);
        Site b = new Site("S2", "B", TypeSite.CENTRE_DE_TRI);
        Troncon troncon = new Troncon(a, b, 10, new TarifStandard());
        Expedition expedition = new Expedition("E1", new Colis("C1", 2.0));
        expedition.ajouterTroncon(troncon);

        double cout = expedition.estimerCout();
        assertEquals(8.8, cout, 0.0001);

        boolean succes = AuditLogService.getEntrees().stream()
                .anyMatch(e -> e.getMethode().contains("estimerCout") && "SUCCES".equals(e.getIssue()));
        assertTrue(succes);
    }

    @Test
    void journaliseUneException() {
        Expedition expedition = new Expedition("E1", new Colis("C1", 2.0));
        assertThrows(IllegalStateException.class, expedition::estimerCout);

        boolean exception = AuditLogService.getEntrees().stream()
                .anyMatch(e -> e.getMethode().contains("estimerCout") && e.getIssue().contains("EXCEPTION"));
        assertTrue(exception);
    }
}
