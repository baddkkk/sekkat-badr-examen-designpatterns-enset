package ma.enset.logistique.command;

import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Troncon;

/**
 * PATTERN COMMAND — Commande concrète
 * Encapsule l'ajout d'un tronçon à une expédition.
 */
public class CommandeAjouterTroncon implements CommandeExpedition {

    private final Expedition expedition;
    private final Troncon    troncon;

    public CommandeAjouterTroncon(Expedition expedition, Troncon troncon) {
        this.expedition = expedition;
        this.troncon    = troncon;
    }

    @Override
    public void executer() {
        expedition.ajouterTroncon(troncon);
    }

    @Override
    public String description() {
        return "Ajouter tronçon : " + troncon;
    }
}
