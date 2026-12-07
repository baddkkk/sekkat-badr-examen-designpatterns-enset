package ma.enset.logistique.command;

import ma.enset.logistique.model.Expedition;

/**
 * PATTERN COMMAND — Commande concrète
 * Encapsule l'opération expedier() sur une expédition.
 */
public class CommandeExpedier implements CommandeExpedition {

    private final Expedition expedition;

    public CommandeExpedier(Expedition expedition) {
        this.expedition = expedition;
    }

    @Override
    public void executer() {
        expedition.expedier();
    }

    @Override
    public String description() {
        return "Expédier : " + expedition.getId();
    }
}
