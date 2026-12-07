package ma.enset.logistique.observer;

import ma.enset.logistique.model.Expedition;

public class TableauDeBord implements ObservateurExpedition {

    @Override
    public void notifier(Expedition expedition) {
        System.out.printf("[TABLEAU DE BORD] Expédition %s → nouvel état : %s%n",
                expedition.getId(),
                expedition.getEtatCourant());
    }
}
