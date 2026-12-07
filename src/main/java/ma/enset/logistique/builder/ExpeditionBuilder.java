package ma.enset.logistique.builder;

import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.observer.ObservateurExpedition;

import java.util.ArrayList;
import java.util.List;

public class ExpeditionBuilder {

    private Colis colis;
    private final List<Troncon> troncons     = new ArrayList<>();
    private final List<ObservateurExpedition> observateurs = new ArrayList<>();

    public ExpeditionBuilder colis(Colis colis) {
        this.colis = colis;
        return this;
    }

    public ExpeditionBuilder troncon(Troncon troncon) {
        this.troncons.add(troncon);
        return this;
    }

    public ExpeditionBuilder observateur(ObservateurExpedition observateur) {
        this.observateurs.add(observateur);
        return this;
    }

    public Expedition build() {
        if (colis == null) throw new IllegalStateException("Le colis est obligatoire pour construire une expédition.");
        Expedition expedition = new Expedition(colis);
        observateurs.forEach(expedition::abonner);
        troncons.forEach(expedition::ajouterTroncon);
        return expedition;
    }
}
