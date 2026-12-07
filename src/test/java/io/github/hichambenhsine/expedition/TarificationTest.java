package io.github.hichambenhsine.expedition;

import io.github.hichambenhsine.expedition.model.Colis;
import io.github.hichambenhsine.expedition.model.Expedition;
import io.github.hichambenhsine.expedition.model.Site;
import io.github.hichambenhsine.expedition.model.Troncon;
import io.github.hichambenhsine.expedition.model.TypeSite;
import io.github.hichambenhsine.expedition.pricing.AncienCalculateur;
import io.github.hichambenhsine.expedition.pricing.AncienCalculateurAdapter;
import io.github.hichambenhsine.expedition.pricing.TarifExpress;
import io.github.hichambenhsine.expedition.pricing.TarifStandard;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TarificationTest {

    @Test
    void tarifStandardCalculeLeCoutAttendu() {
        TarifStandard tarif = new TarifStandard();
        assertEquals(16.0, tarif.calculer(2.0, 100.0), 0.0001);
    }

    @Test
    void tarifExpressCalculeLeCoutAttendu() {
        TarifExpress tarif = new TarifExpress();
        assertEquals(26.0, tarif.calculer(2.0, 100.0), 0.0001);
    }

    @Test
    void adaptateurConvertitGrammesEtCentimesAvecArrondi() {
        AncienCalculateurAdapter adapter = new AncienCalculateurAdapter(new AncienCalculateur());
        double cout = adapter.calculer(1.2346, 10.0); // 1.2346 kg -> 1235 g
        // ancien: round(400 + 7*10 + 0.14*1235) = round(400 + 70 + 172.9) = round(642.9) = 643 centimes
        assertEquals(6.43, cout, 0.0001);
        assertEquals("Ancien calculateur (adapté)", adapter.getNom());
    }

    @Test
    void changementDynamiqueDePolitiqueSurTroncon() {
        Site a = new Site("S1", "A", TypeSite.DEPOT);
        Site b = new Site("S2", "B", TypeSite.CENTRE_DE_TRI);
        Troncon troncon = new Troncon(a, b, 100.0, new TarifStandard());
        Expedition expedition = new Expedition("E1", new Colis("C1", 2.0));
        expedition.ajouterTroncon(troncon);

        double coutStandard = expedition.estimerCout();
        troncon.setPolitiqueTarifaire(new TarifExpress());
        double coutExpress = expedition.estimerCout();

        assertEquals(16.0, coutStandard, 0.0001);
        assertEquals(26.0, coutExpress, 0.0001);
        assertTrue(coutExpress > coutStandard);
    }
}
