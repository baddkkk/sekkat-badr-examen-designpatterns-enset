package ma.enset.logistique.strategy;

/**
 * PATTERN STRATEGY — Stratégie concrète
 * Tarif express : 10 + 0.12 × d + 2 × p (en DH)
 */
public class TarifExpress implements PolitiqueTarifaire {

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        return 10.0 + 0.12 * distanceKm + 2.0 * poidsKg;
    }

    @Override
    public String toString() {
        return "TarifExpress [10 + 0.12×d + 2×p]";
    }
}
