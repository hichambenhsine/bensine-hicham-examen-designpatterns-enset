package io.github.hichambenhsine.expedition;

import io.github.hichambenhsine.expedition.model.Colis;
import io.github.hichambenhsine.expedition.model.Expedition;
import io.github.hichambenhsine.expedition.model.Site;
import io.github.hichambenhsine.expedition.model.Troncon;
import io.github.hichambenhsine.expedition.model.TypeSite;
import io.github.hichambenhsine.expedition.pricing.TarifStandard;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationMetierTest {

    @Test
    void colisRefusePoidsNonPositif() {
        assertThrows(IllegalArgumentException.class, () -> new Colis("C1", 0));
        assertThrows(IllegalArgumentException.class, () -> new Colis("C1", -1));
        assertThrows(IllegalArgumentException.class, () -> new Colis(" ", 1));
    }

    @Test
    void tronconRefuseDistanceNonPositiveEtSitesInvalides() {
        Site a = new Site("S1", "A", TypeSite.DEPOT);
        Site b = new Site("S2", "B", TypeSite.CENTRE_DE_TRI);
        TarifStandard tarif = new TarifStandard();

        assertThrows(IllegalArgumentException.class, () -> new Troncon(a, b, 0, tarif));
        assertThrows(IllegalArgumentException.class, () -> new Troncon(a, b, -5, tarif));
        assertThrows(IllegalArgumentException.class, () -> new Troncon(a, a, 10, tarif));
        assertThrows(IllegalArgumentException.class, () -> new Troncon(null, b, 10, tarif));
        assertThrows(IllegalArgumentException.class, () -> new Troncon(a, b, 10, null));
    }

    @Test
    void itineraireInvalideQuandContinuiteCassee() {
        Site a = new Site("S1", "A", TypeSite.DEPOT);
        Site b = new Site("S2", "B", TypeSite.CENTRE_DE_TRI);
        Site c = new Site("S3", "C", TypeSite.CENTRE_DE_TRI);
        Site d = new Site("S4", "D", TypeSite.POINT_RELAIS);

        Expedition expedition = new Expedition("E1", new Colis("C1", 2.0));
        expedition.ajouterTroncon(new Troncon(a, b, 10, new TarifStandard()));
        expedition.ajouterTroncon(new Troncon(c, d, 10, new TarifStandard()));

        assertFalse(expedition.estItineraireValide());
        assertThrows(IllegalStateException.class, expedition::estimerCout);
    }

    @Test
    void itineraireValideQuandSitesChaines() {
        Site a = new Site("S1", "A", TypeSite.DEPOT);
        Site b = new Site("S2", "B", TypeSite.CENTRE_DE_TRI);
        Site c = new Site("S3", "C", TypeSite.POINT_RELAIS);

        Expedition expedition = new Expedition("E1", new Colis("C1", 2.0));
        expedition.ajouterTroncon(new Troncon(a, b, 10, new TarifStandard()));
        expedition.ajouterTroncon(new Troncon(b, c, 20, new TarifStandard()));

        assertTrue(expedition.estItineraireValide());
    }
}
