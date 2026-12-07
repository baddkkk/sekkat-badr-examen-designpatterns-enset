package ma.enset.logistique.state;

import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Troncon;


public interface EtatExpedition {

    void ajouterTroncon(Expedition expedition, Troncon troncon);

    void expedier(Expedition expedition);

    void confirmerLivraison(Expedition expedition);

    String getNom();
}
