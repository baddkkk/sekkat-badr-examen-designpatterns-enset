package ma.enset.logistique.strategy;

/**
 * PATTERN STRATEGY
 * Interface commune à toutes les politiques tarifaires.
 * Permet de remplacer la politique d'un tronçon sans modifier son code.
 */
public interface PolitiqueTarifaire {

    /**
     * Calcule le coût de base d'un tronçon.
     *
     * @param poidsKg    poids du colis en kilogrammes
     * @param distanceKm distance du tronçon en kilomètres
     * @return coût en dirhams (DH)
     */
    double calculerCout(double poidsKg, double distanceKm);
}
