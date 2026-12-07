package ma.enset.logistique.decorator;

import ma.enset.logistique.model.Troncon;

/**
 * PATTERN DECORATOR — Décorateur concret
 * Ajoute une option de manutention spéciale : +7 DH au coût du tronçon.
 */
public class OptionManutentionSpeciale extends TronconDecorator {

    private static final double SURCOÛT = 7.0;

    public OptionManutentionSpeciale(Troncon troncon) {
        super(troncon);
    }

    @Override
    public double calculerCout(double poidsKg) {
        return tronconDecore.calculerCout(poidsKg) + SURCOÛT;
    }

    @Override
    public String toString() {
        return tronconDecore.toString() + " + ManutentionSpéciale(+7 DH)";
    }
}
