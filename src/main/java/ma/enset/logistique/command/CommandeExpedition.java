package ma.enset.logistique.command;

/**
 * PATTERN COMMAND
 *
 * Interface de base pour toutes les commandes applicables à une expédition.
 * Permet d'encapsuler chaque opération comme un objet,
 * d'historiser les actions et de les rejouer.
 */
public interface CommandeExpedition {

    /** Exécute la commande. */
    void executer();

    /** Retourne une description lisible de la commande. */
    String description();
}
