package ma.enset.logistique.model;

import ma.enset.logistique.observer.ObservateurExpedition;
import ma.enset.logistique.state.EtatExpedition;
import ma.enset.logistique.state.EtatPreparation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Expedition {

    private final String id;
    private final Colis colis;
    private final List<Troncon> itineraire = new ArrayList<>();
    private EtatExpedition etatCourant;

    // PATTERN OBSERVER : liste des abonnés
    private final List<ObservateurExpedition> observateurs = new ArrayList<>();

    public Expedition(Colis colis) {
        if (colis == null) throw new IllegalArgumentException("Le colis est obligatoire.");
        this.id           = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.colis        = colis;
        this.etatCourant  = new EtatPreparation();
    }

    // Opérations métier (déléguées à l'état courant — PATTERN STATE)

    public void ajouterTroncon(Troncon troncon) {
        etatCourant.ajouterTroncon(this, troncon);
    }

    public void expedier() {
        etatCourant.expedier(this);
    }

    public void confirmerLivraison() {
        etatCourant.confirmerLivraison(this);
    }

    // Calcul du coût — PATTERN STRATEGY

    public double estimerCout() {
        if (!itineraireValide()) {
            throw new IllegalStateException("L'itinéraire est invalide ou vide.");
        }
        return itineraire.stream()
                .mapToDouble(t -> t.calculerCout(colis.getPoids()))
                .sum();
    }

    // Validation de l'itinéraire

    public boolean itineraireValide() {
        if (itineraire.isEmpty()) return false;
        for (int i = 0; i < itineraire.size() - 1; i++) {
            if (!itineraire.get(i).getSiteArrivee().getCode()
                    .equals(itineraire.get(i + 1).getSiteDepart().getCode())) {
                return false;
            }
        }
        return true;
    }

    // PATTERN OBSERVER

    public void abonner(ObservateurExpedition observateur) {
        if (!observateurs.contains(observateur)) {
            observateurs.add(observateur);
        }
    }

    public void desabonner(ObservateurExpedition observateur) {
        observateurs.remove(observateur);
    }

    public void notifierObservateurs() {
        for (ObservateurExpedition o : observateurs) {
            o.notifier(this);
        }
    }

    // Accesseurs internes (utilisés par les états)

    public void setEtat(EtatExpedition etat) {
        this.etatCourant = etat;
    }

    public List<Troncon> getItineraire() { return itineraire; }

    // Accesseurs publics

    public String getId()              { return id; }
    public Colis getColis()            { return colis; }
    public String getEtatCourant()     { return etatCourant.getNom(); }

    public List<Troncon> getTroncons() {
        return Collections.unmodifiableList(itineraire);
    }

    @Override
    public String toString() {
        return String.format("Expedition{id='%s', colis=%s, état='%s', tronçons=%d}",
                id, colis, etatCourant.getNom(), itineraire.size());
    }
}
