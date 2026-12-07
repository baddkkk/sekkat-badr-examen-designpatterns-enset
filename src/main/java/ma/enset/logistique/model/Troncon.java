package ma.enset.logistique.model;

import ma.enset.logistique.strategy.PolitiqueTarifaire;
import ma.enset.logistique.strategy.TarifStandard;

/**
 * Représente un tronçon reliant deux sites avec une distance positive (en km).
 * Utilise le PATTERN STRATEGY pour sa politique tarifaire.
 * Est la composante de base du PATTERN DECORATOR.
 */
public class Troncon {

    private final Site siteDepart;
    private final Site siteArrivee;
    private final double distanceKm;
    private PolitiqueTarifaire politique;

    public Troncon(Site siteDepart, Site siteArrivee, double distanceKm) {
        if (siteDepart == null)  throw new IllegalArgumentException("Le site de départ est obligatoire.");
        if (siteArrivee == null) throw new IllegalArgumentException("Le site d'arrivée est obligatoire.");
        if (distanceKm <= 0)     throw new IllegalArgumentException("La distance doit être strictement positive.");
        this.siteDepart  = siteDepart;
        this.siteArrivee = siteArrivee;
        this.distanceKm  = distanceKm;
        this.politique   = new TarifStandard(); // politique par défaut
    }

    // --- Strategy : on peut remplacer la politique à tout moment ---
    public void setPolitique(PolitiqueTarifaire politique) {
        if (politique == null) throw new IllegalArgumentException("La politique tarifaire ne peut pas être nulle.");
        this.politique = politique;
    }

    public PolitiqueTarifaire getPolitique() { return politique; }

    /**
     * Calcule le coût du tronçon selon la politique et le poids du colis.
     */
    public double calculerCout(double poidsKg) {
        return politique.calculerCout(poidsKg, distanceKm);
    }

    public Site getSiteDepart()  { return siteDepart;  }
    public Site getSiteArrivee() { return siteArrivee; }
    public double getDistanceKm() { return distanceKm; }

    @Override
    public String toString() {
        return String.format("Troncon{%s → %s, %.1f km, %s}",
                siteDepart.getNom(), siteArrivee.getNom(), distanceKm, politique);
    }
}
