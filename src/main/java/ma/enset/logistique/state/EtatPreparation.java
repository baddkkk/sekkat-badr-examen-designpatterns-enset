package ma.enset.logistique.state;

import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Troncon;

/**
 * PATTERN STATE — État concret : Préparation
 * Seul état qui autorise la modification de l'itinéraire.
 * Peut passer à En Transit via expedier() si l'itinéraire est valide.
 */
public class EtatPreparation implements EtatExpedition {

    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        expedition.getItineraire().add(troncon);
        System.out.println("[PRÉPARATION] Tronçon ajouté : " + troncon);
    }

    @Override
    public void expedier(Expedition expedition) {
        if (!expedition.itineraireValide()) {
            System.out.println("[PRÉPARATION] Impossible d'expédier : itinéraire invalide ou vide.");
            return;
        }
        expedition.setEtat(new EtatEnTransit());
        expedition.notifierObservateurs();
        System.out.println("[PRÉPARATION → EN TRANSIT] Expédition lancée.");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        System.out.println("[PRÉPARATION] Opération refusée : confirmerLivraison() non autorisé en état Préparation.");
    }

    @Override
    public String getNom() { return "Préparation"; }
}
