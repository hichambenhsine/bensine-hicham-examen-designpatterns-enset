package io.github.hichambenhsine.expedition;

import io.github.hichambenhsine.expedition.improvement.ExpeditionBuilder;
import io.github.hichambenhsine.expedition.model.Expedition;
import io.github.hichambenhsine.expedition.model.Site;
import io.github.hichambenhsine.expedition.model.TypeSite;
import io.github.hichambenhsine.expedition.pricing.TarifStandard;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExpeditionBuilderTest {

    @Test
    void construitUneExpeditionValide() {
        Site a = new Site("S1", "Casablanca", TypeSite.DEPOT);
        Site b = new Site("S2", "Rabat", TypeSite.CENTRE_DE_TRI);
        Site c = new Site("S3", "Kénitra", TypeSite.POINT_RELAIS);

        Expedition expedition = new ExpeditionBuilder()
                .avecId("EXP-01")
                .pourColis("COL-01", 2.0)
                .ajouterTroncon(a, b, 90, new TarifStandard())
                .ajouterTroncon(b, c, 45, new TarifStandard())
                .construire();

        assertEquals("EXP-01", expedition.getId());
        assertEquals("COL-01", expedition.getColis().getReference());
        assertEquals(2, expedition.getItineraire().size());
        assertTrue(expedition.estItineraireValide());
        assertEquals(26.8, expedition.estimerCout(), 0.0001);
    }

    @Test
    void refuseUnItineraireInvalide() {
        Site a = new Site("S1", "A", TypeSite.DEPOT);
        Site b = new Site("S2", "B", TypeSite.CENTRE_DE_TRI);
        Site c = new Site("S3", "C", TypeSite.CENTRE_DE_TRI);
        Site d = new Site("S4", "D", TypeSite.POINT_RELAIS);

        ExpeditionBuilder builder = new ExpeditionBuilder()
                .avecId("EXP-02")
                .pourColis("COL-02", 1.0)
                .ajouterTroncon(a, b, 10, new TarifStandard())
                .ajouterTroncon(c, d, 10, new TarifStandard());

        assertThrows(IllegalStateException.class, builder::construire);
    }

    @Test
    void refuseUneConstructionIncomplete() {
        ExpeditionBuilder sansId = new ExpeditionBuilder().pourColis("C1", 1.0);
        ExpeditionBuilder sansColis = new ExpeditionBuilder().avecId("E1");

        assertThrows(IllegalStateException.class, sansId::construire);
        assertThrows(IllegalStateException.class, sansColis::construire);
    }
}
