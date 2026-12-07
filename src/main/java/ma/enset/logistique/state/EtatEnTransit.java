package ma.enset.logistique.state;

import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Troncon;

/**
 * PATTERN STATE — État concret : En Transit
 * Autorise uniquement confirmerLivraison().
 */
public class EtatEnTransit implements EtatExpedition {

    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        System.out.println("[EN TRANSIT] Opération refusée : modification de l'itinéraire impossible en transit.");
    }

    @Override
    public void expedier(Expedition expedition) {
        System.out.println("[EN TRANSIT] Opération refusée : expédition déjà en cours.");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        expedition.setEtat(new EtatLivree());
        expedition.notifierObservateurs();
        System.out.println("[EN TRANSIT → LIVRÉE] Livraison confirmée.");
    }

    @Override
    public String getNom() { return "En Transit"; }
}
