package ma.enset.logistique.decorator;

import ma.enset.logistique.model.Troncon;

/**
 * PATTERN DECORATOR — Décorateur concret
 * Ajoute une option de suivi renforcé : +3 DH au coût du tronçon.
 */
public class OptionSuiviRenforce extends TronconDecorator {

    private static final double SURCOÛT = 3.0;

    public OptionSuiviRenforce(Troncon troncon) {
        super(troncon);
    }

    @Override
    public double calculerCout(double poidsKg) {
        return tronconDecore.calculerCout(poidsKg) + SURCOÛT;
    }

    @Override
    public String toString() {
        return tronconDecore.toString() + " + SuiviRenforcé(+3 DH)";
    }
}
