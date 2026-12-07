package ma.enset.logistique.observer;

import ma.enset.logistique.model.Expedition;

/**
 * PATTERN OBSERVER — Interface Observateur
 * Tout composant souhaitant être notifié des changements d'état
 * d'une expédition doit implémenter cette interface.
 */
public interface ObservateurExpedition {

    /**
     * Appelé à chaque changement d'état réussi de l'expédition.
     *
     * @param expedition l'expédition dont l'état a changé
     */
    void notifier(Expedition expedition);
}
