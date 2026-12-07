package ma.enset.logistique.factory;

import ma.enset.logistique.adapter.AncienCalculateur;
import ma.enset.logistique.adapter.AncienCalculateurAdapter;
import ma.enset.logistique.strategy.PolitiqueTarifaire;
import ma.enset.logistique.strategy.TarifExpress;
import ma.enset.logistique.strategy.TarifStandard;

/**
 * PATTERN FACTORY METHOD
 *
 * Problème résolu : centraliser la création des politiques tarifaires
 * et isoler les classes clientes de leurs noms concrets.
 * On peut ajouter un nouveau tarif (ex. TarifEconomique) sans
 * modifier le code qui utilise la factory.
 *
 * Rôle dans le modèle : point d'entrée unique pour obtenir
 * n'importe quelle PolitiqueTarifaire à partir d'un identifiant textuel.
 */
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
