package ma.enset.logistique.observer;

import ma.enset.logistique.model.Expedition;

/**
 * PATTERN OBSERVER — Observateur concret
 * Service d'information client : simule l'envoi d'une notification au client.
 */
public class ServiceInfoClient implements ObservateurExpedition {

    @Override
    public void notifier(Expedition expedition) {
        System.out.printf("[SERVICE CLIENT] Votre colis %s est maintenant : %s%n",
                expedition.getColis().getReference(),
                expedition.getEtatCourant());
    }
}
