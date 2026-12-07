package ma.enset.logistique;

import ma.enset.logistique.adapter.AncienCalculateur;
import ma.enset.logistique.adapter.AncienCalculateurAdapter;
import ma.enset.logistique.builder.ExpeditionBuilder;
import ma.enset.logistique.command.CommandeAjouterTroncon;
import ma.enset.logistique.command.CommandeExpedier;
import ma.enset.logistique.command.GestionnaireCommandes;
import ma.enset.logistique.decorator.OptionManutentionSpeciale;
import ma.enset.logistique.decorator.OptionSuiviRenforce;
import ma.enset.logistique.factory.PolitiqueTarifaireFactory;
import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.observer.ServiceInfoClient;
import ma.enset.logistique.observer.TableauDeBord;
import ma.enset.logistique.security.SessionUtilisateur;
import ma.enset.logistique.strategy.TarifExpress;
import ma.enset.logistique.strategy.TarifStandard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExpeditionTest {

    private Site casablanca;
    private Site rabat;
    private Site kenitra;
    private Colis colis;

    @BeforeEach
    void setUp() {
        casablanca = new Site("CSB", "Casablanca", Site.TypeSite.DEPOT);
        rabat      = new Site("RBT", "Rabat",      Site.TypeSite.CENTRE_DE_TRI);
        kenitra    = new Site("KNT", "Kénitra",    Site.TypeSite.POINT_RELAIS);
        colis      = new Colis("REF-001", 5.0); // 5 kg
    }

    // ----------------------------------------------------------------
    // Tests du modèle de base
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Colis avec poids négatif doit lever une exception")
    void testColisPoidsInvalide() {
        assertThrows(IllegalArgumentException.class, () -> new Colis("REF-X", -1.0));
    }

    @Test
    @DisplayName("Tronçon avec distance négative doit lever une exception")
    void testTronconDistanceInvalide() {
        assertThrows(IllegalArgumentException.class, () -> new Troncon(casablanca, rabat, -10));
    }

    // ----------------------------------------------------------------
    // Tests STRATEGY — calcul du coût
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Tarif standard : 5 + 0.08×d + 1.50×p")
    void testTarifStandard() {
        Troncon t = new Troncon(casablanca, rabat, 90);
        t.setPolitique(new TarifStandard());
        // 5 + 0.08×90 + 1.50×5 = 5 + 7.2 + 7.5 = 19.7
        assertEquals(19.7, t.calculerCout(5.0), 0.001);
    }

    @Test
    @DisplayName("Tarif express : 10 + 0.12×d + 2×p")
    void testTarifExpress() {
        Troncon t = new Troncon(casablanca, rabat, 90);
        t.setPolitique(new TarifExpress());
        // 10 + 0.12×90 + 2×5 = 10 + 10.8 + 10 = 30.8
        assertEquals(30.8, t.calculerCout(5.0), 0.001);
    }

    // ----------------------------------------------------------------
    // Tests ADAPTER
    // ----------------------------------------------------------------

    @Test
    @DisplayName("AncienCalculateurAdapter doit convertir centimes → DH")
    void testAdapter() {
        AncienCalculateur legacy = new AncienCalculateur();
        AncienCalculateurAdapter adapter = new AncienCalculateurAdapter(legacy);
        double cout = adapter.calculerCout(5.0, 90.0);
        // prixCentimes(5000, 90) = 400 + 7×90 + 120×5 = 400 + 630 + 600 = 1630 centimes = 16.30 DH
        assertEquals(16.30, cout, 0.001);
    }

    // ----------------------------------------------------------------
    // Tests DECORATOR
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Option suivi renforcé ajoute 3 DH")
    void testDecoratorSuiviRenforce() {
        Troncon t = new Troncon(casablanca, rabat, 90);
        t.setPolitique(new TarifStandard()); // 19.7 DH
        Troncon tDecore = new OptionSuiviRenforce(t);
        assertEquals(22.7, tDecore.calculerCout(5.0), 0.001);
    }

    @Test
    @DisplayName("Option manutention spéciale ajoute 7 DH")
    void testDecoratorManutention() {
        Troncon t = new Troncon(casablanca, rabat, 90);
        t.setPolitique(new TarifStandard()); // 19.7 DH
        Troncon tDecore = new OptionManutentionSpeciale(t);
        assertEquals(26.7, tDecore.calculerCout(5.0), 0.001);
    }

    @Test
    @DisplayName("Options cumulables : suivi + manutention")
    void testDecoratorCumul() {
        Troncon t = new Troncon(casablanca, rabat, 90);
        t.setPolitique(new TarifStandard()); // 19.7 DH
        Troncon tDecore = new OptionManutentionSpeciale(new OptionSuiviRenforce(t));
        // 19.7 + 3 + 7 = 29.7
        assertEquals(29.7, tDecore.calculerCout(5.0), 0.001);
    }

    // ----------------------------------------------------------------
    // Tests STATE — cycle de vie
    // ----------------------------------------------------------------

    @Test
    @DisplayName("État initial est Préparation")
    void testEtatInitial() {
        Expedition exp = new Expedition(colis);
        assertEquals("Préparation", exp.getEtatCourant());
    }

    @Test
    @DisplayName("expedier() passe à En Transit si itinéraire valide")
    void testTransitionEnTransit() {
        SessionUtilisateur.connecter("agent1", SessionUtilisateur.Role.AGENT);
        Expedition exp = new Expedition(colis);
        exp.ajouterTroncon(new Troncon(casablanca, rabat, 90));
        exp.expedier();
        assertEquals("En Transit", exp.getEtatCourant());
        SessionUtilisateur.deconnecter();
    }

    @Test
    @DisplayName("confirmerLivraison() passe à Livrée depuis En Transit")
    void testTransitionLivree() {
        SessionUtilisateur.connecter("agent1", SessionUtilisateur.Role.AGENT);
        Expedition exp = new Expedition(colis);
        exp.ajouterTroncon(new Troncon(casablanca, rabat, 90));
        exp.expedier();
        exp.confirmerLivraison();
        assertEquals("Livrée", exp.getEtatCourant());
        SessionUtilisateur.deconnecter();
    }

    @Test
    @DisplayName("ajouterTroncon() refusé si état != Préparation")
    void testAjoutTronconEnTransitRefuse() {
        SessionUtilisateur.connecter("agent1", SessionUtilisateur.Role.AGENT);
        Expedition exp = new Expedition(colis);
        exp.ajouterTroncon(new Troncon(casablanca, rabat, 90));
        exp.expedier(); // → En Transit
        int avant = exp.getTroncons().size();
        exp.ajouterTroncon(new Troncon(rabat, kenitra, 45)); // doit être refusé
        assertEquals(avant, exp.getTroncons().size());
        SessionUtilisateur.deconnecter();
    }

    @Test
    @DisplayName("expedier() refusé si itinéraire vide")
    void testExpedititionSansItineraire() {
        SessionUtilisateur.connecter("agent1", SessionUtilisateur.Role.AGENT);
        Expedition exp = new Expedition(colis);
        exp.expedier(); // itinéraire vide → doit rester en Préparation
        assertEquals("Préparation", exp.getEtatCourant());
        SessionUtilisateur.deconnecter();
    }

    // ----------------------------------------------------------------
    // Tests OBSERVER
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Les observateurs sont notifiés au changement d'état")
    void testObserver() {
        SessionUtilisateur.connecter("agent1", SessionUtilisateur.Role.AGENT);
        Expedition exp = new Expedition(colis);
        TableauDeBord tdb = new TableauDeBord();
        ServiceInfoClient sic = new ServiceInfoClient();
        exp.abonner(tdb);
        exp.abonner(sic);
        exp.ajouterTroncon(new Troncon(casablanca, rabat, 90));
        exp.expedier(); // doit notifier tdb et sic
        assertEquals("En Transit", exp.getEtatCourant());
        SessionUtilisateur.deconnecter();
    }

    @Test
    @DisplayName("Un observateur désabonné ne reçoit plus de notifications")
    void testDesabonnement() {
        SessionUtilisateur.connecter("agent1", SessionUtilisateur.Role.AGENT);
        Expedition exp = new Expedition(colis);
        TableauDeBord tdb = new TableauDeBord();
        exp.abonner(tdb);
        exp.desabonner(tdb);
        exp.ajouterTroncon(new Troncon(casablanca, rabat, 90));
        exp.expedier(); // tdb ne doit pas être appelé
        assertEquals("En Transit", exp.getEtatCourant());
        SessionUtilisateur.deconnecter();
    }

    // ----------------------------------------------------------------
    // Tests SECURITY (AOP)
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Un CLIENT ne peut pas expédier")
    void testSecuriteClientNePeutPasExpedier() {
        SessionUtilisateur.connecter("client1", SessionUtilisateur.Role.CLIENT);
        Expedition exp = new Expedition(colis);
        exp.ajouterTroncon(new Troncon(casablanca, rabat, 90));
        exp.expedier(); // doit être refusé par SecurityAspect
        assertEquals("Préparation", exp.getEtatCourant());
        SessionUtilisateur.deconnecter();
    }

    @Test
    @DisplayName("Un AGENT peut expédier")
    void testSecuriteAgentPeutExpedier() {
        SessionUtilisateur.connecter("agent1", SessionUtilisateur.Role.AGENT);
        Expedition exp = new Expedition(colis);
        exp.ajouterTroncon(new Troncon(casablanca, rabat, 90));
        exp.expedier();
        assertEquals("En Transit", exp.getEtatCourant());
        SessionUtilisateur.deconnecter();
    }

    // ----------------------------------------------------------------
    // Tests ESTIMATION du coût global
    // ----------------------------------------------------------------

    @Test
    @DisplayName("estimerCout() somme les coûts des deux tronçons")
    void testEstimerCout() {
        Expedition exp = new Expedition(colis);
        Troncon t1 = new Troncon(casablanca, rabat,   90);
        Troncon t2 = new Troncon(rabat,      kenitra, 45);
        t1.setPolitique(new TarifStandard());
        t2.setPolitique(new TarifStandard());
        exp.ajouterTroncon(t1);
        exp.ajouterTroncon(t2);
        // t1 : 5 + 0.08×90 + 1.50×5 = 19.7
        // t2 : 5 + 0.08×45 + 1.50×5 = 5 + 3.6 + 7.5 = 16.1
        // total = 35.8
        assertEquals(35.8, exp.estimerCout(), 0.001);
    }

    @Test
    @DisplayName("estimerCout() lève une exception si itinéraire vide")
    void testEstimerCoutSansItineraire() {
        Expedition exp = new Expedition(colis);
        assertThrows(IllegalStateException.class, exp::estimerCout);
    }

    // ----------------------------------------------------------------
    // Tests BUILDER
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Builder construit une expédition avec tronçons et observateurs")
    void testBuilder() {
        Troncon t1 = new Troncon(casablanca, rabat, 90);
        Expedition exp = new ExpeditionBuilder()
                .colis(colis)
                .observateur(new TableauDeBord())
                .troncon(t1)
                .build();
        assertNotNull(exp);
        assertEquals(1, exp.getTroncons().size());
        assertEquals("Préparation", exp.getEtatCourant());
    }

    @Test
    @DisplayName("Builder sans colis lève une exception")
    void testBuilderSansColis() {
        assertThrows(IllegalStateException.class, () ->
                new ExpeditionBuilder().troncon(new Troncon(casablanca, rabat, 90)).build());
    }

    // ----------------------------------------------------------------
    // Tests FACTORY
    // ----------------------------------------------------------------

    @Test
    @DisplayName("Factory crée un TarifStandard")
    void testFactoryStandard() {
        var politique = PolitiqueTarifaireFactory.creer(PolitiqueTarifaireFactory.TypeTarif.STANDARD);
        // 5 + 0.08×90 + 1.50×5 = 19.7
        assertEquals(19.7, politique.calculerCout(5.0, 90.0), 0.001);
    }

    @Test
    @DisplayName("Factory crée un TarifExpress")
    void testFactoryExpress() {
        var politique = PolitiqueTarifaireFactory.creer(PolitiqueTarifaireFactory.TypeTarif.EXPRESS);
        // 10 + 0.12×90 + 2×5 = 30.8
        assertEquals(30.8, politique.calculerCout(5.0, 90.0), 0.001);
    }

    @Test
    @DisplayName("Factory crée un adapter Legacy")
    void testFactoryLegacy() {
        var politique = PolitiqueTarifaireFactory.creer(PolitiqueTarifaireFactory.TypeTarif.LEGACY);
        // prixCentimes(5000, 90) = 400 + 630 + 600 = 1630 → 16.30 DH
        assertEquals(16.30, politique.calculerCout(5.0, 90.0), 0.001);
    }

    // ----------------------------------------------------------------
    // Tests COMMAND
    // ----------------------------------------------------------------

    @Test
    @DisplayName("GestionnaireCommandes exécute et historise les commandes")
    void testCommand() {
        SessionUtilisateur.connecter("agent1", SessionUtilisateur.Role.AGENT);
        Expedition exp = new Expedition(colis);
        GestionnaireCommandes gestionnaire = new GestionnaireCommandes();

        gestionnaire.executer(new CommandeAjouterTroncon(exp, new Troncon(casablanca, rabat, 90)));
        gestionnaire.executer(new CommandeExpedier(exp));

        assertEquals(2, gestionnaire.getHistorique().size());
        assertEquals("En Transit", exp.getEtatCourant());
        SessionUtilisateur.deconnecter();
    }
}
