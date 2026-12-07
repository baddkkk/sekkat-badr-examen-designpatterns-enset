package ma.enset.logistique.observer;

import ma.enset.logistique.model.Expedition;

public interface ObservateurExpedition {

    void notifier(Expedition expedition);
}
