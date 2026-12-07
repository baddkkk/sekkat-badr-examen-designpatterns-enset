package ma.enset.logistique.strategy;

/**
 * PATTERN STRATEGY — Stratégie concrète
 * Tarif standard : 5 + 0.08 × d + 1.50 × p (en DH)
 */
public class TarifStandard implements PolitiqueTarifaire {

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        return 5.0 + 0.08 * distanceKm + 1.50 * poidsKg;
    }

    @Override
    public String toString() {
        return "TarifStandard [5 + 0.08×d + 1.50×p]";
    }
}
