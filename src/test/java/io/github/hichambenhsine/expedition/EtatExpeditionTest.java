package io.github.hichambenhsine.expedition;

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

class EtatExpeditionTest {

    private Site a;
    private Site b;
    private Site c;

    @BeforeEach
    void setUp() {
        ContexteSecurite.connecter(new Utilisateur("agent", Role.AGENT));
        a = new Site("S1", "Casablanca", TypeSite.DEPOT);
        b = new Site("S2", "Rabat", TypeSite.CENTRE_DE_TRI);
        c = new Site("S3", "Kénitra", TypeSite.POINT_RELAIS);
    }

    @AfterEach
    void tearDown() {
        ContexteSecurite.deconnecter();
    }

    private Expedition expeditionValide() {
        Expedition expedition = new Expedition("E1", new Colis("C1", 2.0));
        expedition.ajouterTroncon(new Troncon(a, b, 90, new TarifStandard()));
        expedition.ajouterTroncon(new Troncon(b, c, 45, new TarifStandard()));
        return expedition;
    }

    @Test
    void cycleDeVieNominal() {
        Expedition expedition = expeditionValide();
        assertEquals("Préparation", expedition.getNomEtat());

        expedition.expedier();
        assertEquals("En transit", expedition.getNomEtat());

        expedition.confirmerLivraison();
        assertEquals("Livrée", expedition.getNomEtat());
    }

    @Test
    void expedierRefuseSiItineraireInvalideEtEtatInchange() {
        Expedition expedition = new Expedition("E1", new Colis("C1", 2.0));
        assertThrows(IllegalStateException.class, expedition::expedier);
        assertEquals("Préparation", expedition.getNomEtat());
    }

    @Test
    void modificationItineraireAutoriseeUniquementEnPreparation() {
        Expedition expedition = expeditionValide();
        expedition.expedier();

        assertThrows(IllegalStateException.class, () -> expedition.ajouterTroncon(new Troncon(a, b, 10, new TarifStandard())));
        assertThrows(IllegalStateException.class, () -> expedition.retirerTroncon(0));
        assertThrows(IllegalStateException.class, () -> expedition.remplacerTroncon(0, new Troncon(a, b, 10, new TarifStandard())));
        assertThrows(IllegalStateException.class, expedition::viderItineraire);
        assertEquals(2, expedition.getItineraire().size());
        assertEquals("En transit", expedition.getNomEtat());
    }

    @Test
    void transitionsIllegalesLeventExceptionEtEtatInchange() {
        Expedition expedition = expeditionValide();

        assertThrows(IllegalStateException.class, expedition::confirmerLivraison);
        assertEquals("Préparation", expedition.getNomEtat());

        expedition.expedier();
        assertThrows(IllegalStateException.class, expedition::expedier);
        assertEquals("En transit", expedition.getNomEtat());

        expedition.confirmerLivraison();
        assertThrows(IllegalStateException.class, expedition::expedier);
        assertThrows(IllegalStateException.class, expedition::confirmerLivraison);
        assertEquals("Livrée", expedition.getNomEtat());
    }
}
