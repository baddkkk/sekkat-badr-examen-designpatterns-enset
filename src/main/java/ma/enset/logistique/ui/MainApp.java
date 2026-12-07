package ma.enset.logistique.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import ma.enset.logistique.builder.ExpeditionBuilder;
import ma.enset.logistique.decorator.OptionManutentionSpeciale;
import ma.enset.logistique.decorator.OptionSuiviRenforce;
import ma.enset.logistique.factory.PolitiqueTarifaireFactory;
import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.observer.ObservateurExpedition;
import ma.enset.logistique.security.SessionUtilisateur;

/**
 * QUESTION 6 — Interface graphique JavaFX
 * Permet de créer une expédition, ajouter des tronçons,
 * estimer le coût et suivre les transitions d'état.
 */
public class MainApp extends Application {

    // ---- State ----
    private Expedition expeditionCourante;
    private final StringBuilder logBuffer = new StringBuilder();

    // ---- UI controls ----
    private Label lblEtat;
    private Label lblCout;
    private TextArea taLog;
    private TextField tfColisRef;
    private TextField tfColisPoidsKg;
    private TextField tfSiteDepCode;
    private TextField tfSiteDepNom;
    private TextField tfSiteArrCode;
    private TextField tfSiteArrNom;
    private TextField tfDistance;
    private ComboBox<String> cbTarif;
    private CheckBox cbSuivi;
    private CheckBox cbManutention;
    private ComboBox<String> cbRole;
    private Button btnCreerExpedition;
    private Button btnAjouterTroncon;
    private Button btnExpedier;
    private Button btnConfirmerLivraison;
    private Button btnEstimerCout;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Système d'Expédition Logistique — ENSET");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #1e1e2e;");

        root.setTop(buildHeader());
        root.setLeft(buildFormPanel());
        root.setCenter(buildStatusPanel());
        root.setBottom(buildLogPanel());

        Scene scene = new Scene(root, 950, 700);
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    // ----------------------------------------------------------------
    // Header
    // ----------------------------------------------------------------
    private HBox buildHeader() {
        HBox header = new HBox();
        header.setStyle("-fx-background-color: #313244; -fx-padding: 15;");
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("📦  Système d'Expédition Logistique");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));
        title.setTextFill(Color.web("#cdd6f4"));

        header.getChildren().add(title);
        return header;
    }

    // ----------------------------------------------------------------
    // Left panel — forms
    // ----------------------------------------------------------------
    private ScrollPane buildFormPanel() {
        VBox panel = new VBox(16);
        panel.setPadding(new Insets(16));
        panel.setPrefWidth(340);
        panel.setStyle("-fx-background-color: #181825;");

        panel.getChildren().addAll(
                buildRoleSection(),
                buildSeparator(),
                buildColisSection(),
                buildSeparator(),
                buildTronconSection(),
                buildSeparator(),
                buildActionsSection()
        );

        ScrollPane sp = new ScrollPane(panel);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: #181825; -fx-background-color: #181825;");
        return sp;
    }

    private VBox buildRoleSection() {
        VBox box = new VBox(8);
        Label title = sectionTitle("🔐 Session utilisateur");
        cbRole = new ComboBox<>();
        cbRole.getItems().addAll("AGENT", "CLIENT", "ADMIN");
        cbRole.setValue("AGENT");
        cbRole.setMaxWidth(Double.MAX_VALUE);
        styleComboBox(cbRole);
        cbRole.setOnAction(e -> {
            SessionUtilisateur.Role role = SessionUtilisateur.Role.valueOf(cbRole.getValue());
            SessionUtilisateur.connecter("utilisateur1", role);
            log("Session : rôle changé → " + role);
        });
        // Connect immediately
        SessionUtilisateur.connecter("utilisateur1", SessionUtilisateur.Role.AGENT);
        box.getChildren().addAll(title, cbRole);
        return box;
    }

    private VBox buildColisSection() {
        VBox box = new VBox(8);
        Label title = sectionTitle("📦 Nouveau colis");

        tfColisRef    = styledTextField("Référence (ex: REF-001)");
        tfColisPoidsKg = styledTextField("Poids en kg (ex: 5.0)");

        btnCreerExpedition = styledButton("Créer l'expédition", "#a6e3a1");
        btnCreerExpedition.setOnAction(e -> creerExpedition());

        box.getChildren().addAll(title, tfColisRef, tfColisPoidsKg, btnCreerExpedition);
        return box;
    }

    private VBox buildTronconSection() {
        VBox box = new VBox(8);
        Label title = sectionTitle("🛣️ Ajouter un tronçon");

        tfSiteDepCode = styledTextField("Code site départ (ex: CSB)");
        tfSiteDepNom  = styledTextField("Nom site départ (ex: Casablanca)");
        tfSiteArrCode = styledTextField("Code site arrivée (ex: RBT)");
        tfSiteArrNom  = styledTextField("Nom site arrivée (ex: Rabat)");
        tfDistance    = styledTextField("Distance en km (ex: 90)");

        cbTarif = new ComboBox<>();
        cbTarif.getItems().addAll("STANDARD", "EXPRESS", "LEGACY");
        cbTarif.setValue("STANDARD");
        cbTarif.setMaxWidth(Double.MAX_VALUE);
        styleComboBox(cbTarif);

        cbSuivi      = styledCheckBox("Option suivi renforcé (+3 DH)");
        cbManutention = styledCheckBox("Option manutention spéciale (+7 DH)");

        btnAjouterTroncon = styledButton("Ajouter le tronçon", "#89b4fa");
        btnAjouterTroncon.setOnAction(e -> ajouterTroncon());
        btnAjouterTroncon.setDisable(true);

        box.getChildren().addAll(title,
                tfSiteDepCode, tfSiteDepNom,
                tfSiteArrCode, tfSiteArrNom,
                tfDistance, cbTarif,
                cbSuivi, cbManutention,
                btnAjouterTroncon);
        return box;
    }

    private VBox buildActionsSection() {
        VBox box = new VBox(8);
        Label title = sectionTitle("⚙️ Actions");

        btnEstimerCout       = styledButton("💰 Estimer le coût", "#f9e2af");
        btnExpedier          = styledButton("🚚 Expédier", "#89dceb");
        btnConfirmerLivraison = styledButton("✅ Confirmer livraison", "#a6e3a1");

        btnEstimerCout.setDisable(true);
        btnExpedier.setDisable(true);
        btnConfirmerLivraison.setDisable(true);

        btnEstimerCout.setOnAction(e -> estimerCout());
        btnExpedier.setOnAction(e -> expedier());
        btnConfirmerLivraison.setOnAction(e -> confirmerLivraison());

        box.getChildren().addAll(title, btnEstimerCout, btnExpedier, btnConfirmerLivraison);
        return box;
    }

    // ----------------------------------------------------------------
    // Center panel — status
    // ----------------------------------------------------------------
    private VBox buildStatusPanel() {
        VBox panel = new VBox(16);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #1e1e2e;");

        Label titleEtat = sectionTitle("📋 État de l'expédition");

        lblEtat = new Label("Aucune expédition en cours");
        lblEtat.setFont(Font.font("System", FontWeight.BOLD, 16));
        lblEtat.setTextFill(Color.web("#cba6f7"));
        lblEtat.setPadding(new Insets(10));
        lblEtat.setStyle("-fx-background-color: #313244; -fx-background-radius: 8;");
        lblEtat.setMaxWidth(Double.MAX_VALUE);

        Label titleCout = sectionTitle("💰 Coût estimé");

        lblCout = new Label("— DH");
        lblCout.setFont(Font.font("System", FontWeight.BOLD, 16));
        lblCout.setTextFill(Color.web("#f9e2af"));
        lblCout.setPadding(new Insets(10));
        lblCout.setStyle("-fx-background-color: #313244; -fx-background-radius: 8;");
        lblCout.setMaxWidth(Double.MAX_VALUE);

        panel.getChildren().addAll(titleEtat, lblEtat, titleCout, lblCout);
        return panel;
    }

    // ----------------------------------------------------------------
    // Bottom panel — log
    // ----------------------------------------------------------------
    private VBox buildLogPanel() {
        VBox panel = new VBox(6);
        panel.setPadding(new Insets(10, 16, 16, 16));
        panel.setStyle("-fx-background-color: #181825;");

        Label title = sectionTitle("📜 Journal des événements");

        taLog = new TextArea();
        taLog.setEditable(false);
        taLog.setPrefHeight(160);
        taLog.setStyle(
            "-fx-control-inner-background: #11111b;" +
            "-fx-text-fill: #a6e3a1;" +
            "-fx-font-family: 'Monospaced';" +
            "-fx-font-size: 12;"
        );

        Button btnClear = styledButton("🗑 Effacer", "#f38ba8");
        btnClear.setOnAction(e -> { taLog.clear(); logBuffer.setLength(0); });
        btnClear.setPrefWidth(120);

        panel.getChildren().addAll(title, taLog, btnClear);
        return panel;
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------
    private void creerExpedition() {
        try {
            String ref   = tfColisRef.getText().trim();
            double poids = Double.parseDouble(tfColisPoidsKg.getText().trim());
            Colis colis  = new Colis(ref, poids);

            expeditionCourante = new ExpeditionBuilder()
                    .colis(colis)
                    .observateur((ObservateurExpedition) exp ->
                            log("[TABLEAU DE BORD] Expédition " + exp.getId() + " → " + exp.getEtatCourant()))
                    .observateur((ObservateurExpedition) exp ->
                            log("[SERVICE CLIENT] Colis " + exp.getColis().getReference() + " → " + exp.getEtatCourant()))
                    .build();

            updateEtat();
            lblCout.setText("— DH");
            btnAjouterTroncon.setDisable(false);
            btnEstimerCout.setDisable(false);
            btnExpedier.setDisable(false);
            btnConfirmerLivraison.setDisable(false);
            log("✅ Expédition créée — ID: " + expeditionCourante.getId() + " | Colis: " + ref + " | " + poids + " kg");
        } catch (NumberFormatException ex) {
            showAlert("Poids invalide", "Veuillez saisir un nombre valide pour le poids.");
        } catch (IllegalArgumentException ex) {
            showAlert("Erreur", ex.getMessage());
        }
    }

    private void ajouterTroncon() {
        if (expeditionCourante == null) return;
        try {
            Site depart  = new Site(
                    tfSiteDepCode.getText().trim(),
                    tfSiteDepNom.getText().trim(),
                    Site.TypeSite.DEPOT);
            Site arrivee = new Site(
                    tfSiteArrCode.getText().trim(),
                    tfSiteArrNom.getText().trim(),
                    Site.TypeSite.CENTRE_DE_TRI);
            double dist  = Double.parseDouble(tfDistance.getText().trim());

            Troncon troncon = new Troncon(depart, arrivee, dist);
            troncon.setPolitique(
                    PolitiqueTarifaireFactory.creer(
                            PolitiqueTarifaireFactory.TypeTarif.valueOf(cbTarif.getValue())));

            if (cbSuivi.isSelected())       troncon = new OptionSuiviRenforce(troncon);
            if (cbManutention.isSelected())  troncon = new OptionManutentionSpeciale(troncon);

            expeditionCourante.ajouterTroncon(troncon);
            log("🛣️ Tronçon ajouté : " + depart.getNom() + " → " + arrivee.getNom()
                    + " | " + dist + " km | Tarif: " + cbTarif.getValue()
                    + (cbSuivi.isSelected() ? " + SuiviRenforcé" : "")
                    + (cbManutention.isSelected() ? " + Manutention" : ""));
        } catch (NumberFormatException ex) {
            showAlert("Distance invalide", "Veuillez saisir un nombre valide pour la distance.");
        } catch (IllegalArgumentException ex) {
            showAlert("Erreur", ex.getMessage());
        }
    }

    private void estimerCout() {
        if (expeditionCourante == null) return;
        try {
            double cout = expeditionCourante.estimerCout();
            lblCout.setText(String.format("%.2f DH", cout));
            log("💰 Coût estimé : " + String.format("%.2f DH", cout));
        } catch (IllegalStateException ex) {
            showAlert("Estimation impossible", ex.getMessage());
        }
    }

    private void expedier() {
        if (expeditionCourante == null) return;
        expeditionCourante.expedier();
        updateEtat();
        log("🚚 expedier() appelé — État : " + expeditionCourante.getEtatCourant());
    }

    private void confirmerLivraison() {
        if (expeditionCourante == null) return;
        expeditionCourante.confirmerLivraison();
        updateEtat();
        log("✅ confirmerLivraison() appelé — État : " + expeditionCourante.getEtatCourant());
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------
    private void updateEtat() {
        if (expeditionCourante == null) return;
        String etat = expeditionCourante.getEtatCourant();
        lblEtat.setText("ID: " + expeditionCourante.getId() + "  |  État: " + etat);
        String color = switch (etat) {
            case "Préparation" -> "#f9e2af";
            case "En Transit"  -> "#89b4fa";
            case "Livrée"      -> "#a6e3a1";
            default            -> "#cdd6f4";
        };
        lblEtat.setTextFill(Color.web(color));
    }

    private void log(String message) {
        taLog.appendText(message + "\n");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private Label sectionTitle(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("System", FontWeight.BOLD, 13));
        lbl.setTextFill(Color.web("#cba6f7"));
        return lbl;
    }

    private TextField styledTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(
            "-fx-background-color: #313244;" +
            "-fx-text-fill: #cdd6f4;" +
            "-fx-prompt-text-fill: #6c7086;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 6 10;"
        );
        return tf;
    }

    private Button styledButton(String text, String color) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: #1e1e2e;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 8 12;"
        );
        return btn;
    }

    private CheckBox styledCheckBox(String text) {
        CheckBox cb = new CheckBox(text);
        cb.setTextFill(Color.web("#cdd6f4"));
        return cb;
    }

    private void styleComboBox(ComboBox<?> cb) {
        cb.setStyle(
            "-fx-background-color: #313244;" +
            "-fx-text-fill: #cdd6f4;"
        );
    }

    private Separator buildSeparator() {
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #45475a;");
        return sep;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
