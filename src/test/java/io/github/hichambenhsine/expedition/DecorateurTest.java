package io.github.hichambenhsine.expedition;

import io.github.hichambenhsine.expedition.decorator.OptionManutentionSpeciale;
import io.github.hichambenhsine.expedition.decorator.OptionSuiviRenforce;
import io.github.hichambenhsine.expedition.model.Colis;
import io.github.hichambenhsine.expedition.model.Expedition;
import io.github.hichambenhsine.expedition.model.ITroncon;
import io.github.hichambenhsine.expedition.model.Site;
import io.github.hichambenhsine.expedition.model.Troncon;
import io.github.hichambenhsine.expedition.model.TypeSite;
import io.github.hichambenhsine.expedition.pricing.TarifStandard;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DecorateurTest {

    @Test
    void optionsCumulablesAjoutentLeurSurcout() {
        Site a = new Site("S1", "A", TypeSite.DEPOT);
        Site b = new Site("S2", "B", TypeSite.CENTRE_DE_TRI);
        Troncon base = new Troncon(a, b, 100.0, new TarifStandard());

        ITroncon suivi = new OptionSuiviRenforce(base);
        ITroncon manutention = new OptionManutentionSpeciale(base);
        ITroncon cumule = new OptionManutentionSpeciale(new OptionSuiviRenforce(base));

        double coutBase = base.calculerCout(2.0);
        assertEquals(coutBase + 3.0, suivi.calculerCout(2.0), 0.0001);
        assertEquals(coutBase + 7.0, manutention.calculerCout(2.0), 0.0001);
        assertEquals(coutBase + 10.0, cumule.calculerCout(2.0), 0.0001);
    }

    @Test
    void estimationInclutLesOptionsDuTroncon() {
        Site a = new Site("S1", "A", TypeSite.DEPOT);
        Site b = new Site("S2", "B", TypeSite.CENTRE_DE_TRI);
        Troncon base = new Troncon(a, b, 100.0, new TarifStandard());

        Expedition expedition = new Expedition("E1", new Colis("C1", 2.0));
        expedition.ajouterTroncon(new OptionManutentionSpeciale(new OptionSuiviRenforce(base)));

        assertEquals(26.0, expedition.estimerCout(), 0.0001); // 16.0 + 10
    }
}
