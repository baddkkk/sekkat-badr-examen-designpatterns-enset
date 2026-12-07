package ma.enset.logistique.factory;

import ma.enset.logistique.adapter.AncienCalculateur;
import ma.enset.logistique.adapter.AncienCalculateurAdapter;
import ma.enset.logistique.strategy.PolitiqueTarifaire;
import ma.enset.logistique.strategy.TarifExpress;
import ma.enset.logistique.strategy.TarifStandard;


public class PolitiqueTarifaireFactory {

    public enum TypeTarif {
        STANDARD, EXPRESS, LEGACY
    }

    public static PolitiqueTarifaire creer(TypeTarif type) {
        return switch (type) {
            case STANDARD -> new TarifStandard();
            case EXPRESS  -> new TarifExpress();
            case LEGACY   -> new AncienCalculateurAdapter(new AncienCalculateur());
        };
    }
}
