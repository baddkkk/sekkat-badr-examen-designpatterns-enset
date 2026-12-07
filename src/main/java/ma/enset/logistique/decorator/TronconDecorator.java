package ma.enset.logistique.decorator;

import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.strategy.PolitiqueTarifaire;

/**
 * PATTERN DECORATOR — Composant abstrait
 * Permet d'ajouter dynamiquement des options cumulables à un Troncon
 * sans modifier la classe Troncon.
 */
public abstract class TronconDecorator extends Troncon {

    protected final Troncon tronconDecore;

    public TronconDecorator(Troncon troncon) {
        super(troncon.getSiteDepart(), troncon.getSiteArrivee(), troncon.getDistanceKm());
        this.setPolitique(troncon.getPolitique());
        this.tronconDecore = troncon;
    }

    /**
     * Chaque décorateur doit surcharger cette méthode
     * pour ajouter son surcoût au coût du tronçon décoré.
     */
    @Override
    public double calculerCout(double poidsKg) {
        return tronconDecore.calculerCout(poidsKg);
    }

    @Override
    public String toString() {
        return tronconDecore.toString();
    }
}
