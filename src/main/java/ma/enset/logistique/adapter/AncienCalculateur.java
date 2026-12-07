package ma.enset.logistique.adapter;

public class AncienCalculateur {

    public int prixCentimes(int poidsGrammes, double distanceKm) {
        return (int) (400 + 7 * distanceKm + 120 * (poidsGrammes / 1000.0));
    }
}
