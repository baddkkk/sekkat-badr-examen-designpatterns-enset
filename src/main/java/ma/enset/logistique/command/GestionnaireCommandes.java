package ma.enset.logistique.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * PATTERN COMMAND — Invocateur (Invoker)
 *
 * Problème résolu : historiser toutes les opérations effectuées
 * sur les expéditions, permettre de les rejouer (audit, replay).
 *
 * Rôle dans le modèle : découple l'émetteur d'une action
 * (ex. UI, API) de son exécution réelle.
 */
public class GestionnaireCommandes {

    private final List<CommandeExpedition> historique = new ArrayList<>();

    /**
     * Exécute une commande et l'enregistre dans l'historique.
     */
    public void executer(CommandeExpedition commande) {
        commande.executer();
        historique.add(commande);
        System.out.println("[COMMANDE] Exécutée : " + commande.description());
    }

    /**
     * Rejoue toutes les commandes de l'historique dans l'ordre.
     */
    public void rejouer() {
        System.out.println("[COMMANDE] Replay de " + historique.size() + " commande(s)...");
        historique.forEach(CommandeExpedition::executer);
    }

    public List<CommandeExpedition> getHistorique() {
        return Collections.unmodifiableList(historique);
    }
}
