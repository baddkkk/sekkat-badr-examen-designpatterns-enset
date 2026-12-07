package ma.enset.logistique.state;

import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Troncon;

/**
 * PATTERN STATE — État concret : Livrée
 * État terminal : aucune opération n'est autorisée.
 */
public class EtatLivree implements EtatExpedition {

    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        System.out.println("[LIVRÉE] Opération refusée : expédition déjà livrée.");
    }

    @Override
    public void expedier(Expedition expedition) {
        System.out.println("[LIVRÉE] Opération refusée : expédition déjà livrée.");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        System.out.println("[LIVRÉE] Opération refusée : livraison déjà confirmée.");
    }

    @Override
    public String getNom() { return "Livrée"; }
}
