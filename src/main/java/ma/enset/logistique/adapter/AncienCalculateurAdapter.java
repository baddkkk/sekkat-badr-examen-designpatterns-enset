package ma.enset.logistique.adapter;

import ma.enset.logistique.strategy.PolitiqueTarifaire;

public class AncienCalculateurAdapter implements PolitiqueTarifaire {

    private final AncienCalculateur ancienCalculateur;

    public AncienCalculateurAdapter(AncienCalculateur ancienCalculateur) {
        this.ancienCalculateur = ancienCalculateur;
    }

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        // Conversion kg → grammes, arrondi au gramme le plus proche
        int poidsGrammes = (int) Math.round(poidsKg * 1000);
        // Appel à l'ancien calculateur
        int centimes = ancienCalculateur.prixCentimes(poidsGrammes, distanceKm);
        // Conversion centimes → DH
        return centimes / 100.0;
    }

    @Override
    public String toString() {
        return "AncienCalculateurAdapter [legacy adapté en PolitiqueTarifaire]";
    }
}
