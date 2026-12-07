package ma.enset.logistique;

import ma.enset.logistique.adapter.AncienCalculateur;
import ma.enset.logistique.adapter.AncienCalculateurAdapter;
import ma.enset.logistique.decorator.OptionManutentionSpeciale;
import ma.enset.logistique.decorator.OptionSuiviRenforce;
import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.observer.ServiceInfoClient;
import ma.enset.logistique.observer.TableauDeBord;
import ma.enset.logistique.security.SessionUtilisateur;
import ma.enset.logistique.strategy.TarifExpress;
import ma.enset.logistique.strategy.TarifStandard;

public class Main {

    public static void main(String[] args) {

        System.out.println("=== SYSTÈME D'EXPÉDITION LOGISTIQUE ===\n");

        Site casablanca = new Site("CSB", "Casablanca", Site.TypeSite.DEPOT);
        Site rabat      = new Site("RBT", "Rabat",      Site.TypeSite.CENTRE_DE_TRI);
        Site kenitra    = new Site("KNT", "Kénitra",    Site.TypeSite.POINT_RELAIS);

        Colis colis = new Colis("REF-001", 5.0); // 5 kg
        System.out.println("Colis créé : " + colis);

        Expedition exp = new Expedition(colis);
        System.out.println("Expédition créée : " + exp);

        exp.abonner(new TableauDeBord());
        exp.abonner(new ServiceInfoClient());

        Troncon t1 = new Troncon(casablanca, rabat, 90);
        t1.setPolitique(new TarifStandard());

        Troncon t1Decore = new OptionManutentionSpeciale(new OptionSuiviRenforce(t1));


        Troncon t2 = new Troncon(rabat, kenitra, 45);
        t2.setPolitique(new TarifExpress());

        exp.ajouterTroncon(t1Decore);
        exp.ajouterTroncon(t2);

        System.out.printf("%nCoût estimé : %.2f DH%n", exp.estimerCout());

        System.out.println("\n--- Tentative par un CLIENT ---");
        SessionUtilisateur.connecter("client1", SessionUtilisateur.Role.CLIENT);
        exp.expedier();
        System.out.println("État après tentative client : " + exp.getEtatCourant());
        SessionUtilisateur.deconnecter();

        System.out.println("\n--- Expédition par un AGENT ---");
        SessionUtilisateur.connecter("agent1", SessionUtilisateur.Role.AGENT);
        exp.expedier();
        System.out.println("État : " + exp.getEtatCourant());

        System.out.println("\n--- Tentative d'ajout en transit ---");
        exp.ajouterTroncon(new Troncon(kenitra, casablanca, 100));

        System.out.println("\n--- Confirmation de livraison ---");
        exp.confirmerLivraison();
        System.out.println("État final : " + exp.getEtatCourant());

        System.out.println("\n--- Opérations sur expédition livrée (tout doit être refusé) ---");
        exp.expedier();
        exp.confirmerLivraison();

        SessionUtilisateur.deconnecter();

        System.out.println("\n--- Test Adapter (ancien calculateur) ---");
        AncienCalculateurAdapter adapter = new AncienCalculateurAdapter(new AncienCalculateur());
        Troncon tAdapter = new Troncon(casablanca, rabat, 90);
        tAdapter.setPolitique(adapter);
        System.out.printf("Coût via AncienCalculateur adapté : %.2f DH%n",
                tAdapter.calculerCout(5.0));

        System.out.println("\n=== FIN DE LA DÉMONSTRATION ===");
    }
}
