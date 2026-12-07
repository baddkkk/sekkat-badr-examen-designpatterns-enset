package ma.enset.logistique.state;

import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Troncon;

/**
 * PATTERN STATE — Interface État
 * Chaque état de l'expédition implémente les opérations autorisées.
 * Les opérations non autorisées doivent être refusées sans changer l'état.
 */
public interface EtatExpedition {

    void ajouterTroncon(Expedition expedition, Troncon troncon);

    void expedier(Expedition expedition);

    void confirmerLivraison(Expedition expedition);

    String getNom();
}
