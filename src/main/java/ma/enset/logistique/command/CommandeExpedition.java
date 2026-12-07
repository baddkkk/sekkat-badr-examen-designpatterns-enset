package ma.enset.logistique.command;


public interface CommandeExpedition {

    /** Exécute la commande. */
    void executer();

    /** Retourne une description lisible de la commande. */
    String description();
}
