package org.example;

import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

public class ProduitImportController {

    @FXML private TextField txtDossierInput;
    @FXML private TextField txtDbProperties;
    @FXML private Button btnLireJson;
    @FXML private Button btnInsererDb;
    @FXML private TableView<Produit> tableProduits;
    @FXML private TableColumn<Produit, Number> colId;
    @FXML private TableColumn<Produit, String> colNom;
    @FXML private TableColumn<Produit, Number> colPrix;
    @FXML private TableColumn<Produit, String> colDescription;
    @FXML private TextArea txtLogs;

    private final ObservableList<Produit> produitsData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().id()));
        colNom.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().nom()));
        colPrix.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().prix()));
        colDescription.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().description()));

        tableProduits.setItems(produitsData);
    }

    @FXML
    private void onChoisirDossier() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Sélectionner le dossier contenant les fichiers JSON");

        File initialDir = new File(txtDossierInput.getText());
        if (initialDir.exists()) {
            chooser.setInitialDirectory(initialDir);
        }

        Window window = txtDossierInput.getScene().getWindow();
        File selected = chooser.showDialog(window);
        if (selected != null) {
            txtDossierInput.setText(selected.getPath());
        }
    }

    @FXML
    private void onLireJson() {
        String dossier = txtDossierInput.getText().trim();
        setControlsDisabled(true);
        log("Recherche des fichiers JSON dans : " + dossier);

        Task<List<Produit>> task = new Task<>() {
            @Override
            protected List<Produit> call() throws Exception {
                ReadDirectoryInput rdin = new ReadDirectoryInput(dossier);
                List<Path> paths = rdin.getPathJsons();
                Platform.runLater(() -> log(paths.size() + " fichier(s) JSON trouvé(s)."));
                return ParserJsonProduits.toProduits(paths);
            }
        };

        task.setOnSucceeded(e -> {
            List<Produit> resultats = task.getValue();
            produitsData.setAll(resultats);
            log("Succès : " + resultats.size() + " produit(s) chargé(s) et fichiers déplacés vers outputs/.");
            setControlsDisabled(false);
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            log("ERREUR lors du parsing : " + ex.getMessage());
            afficherAlerte(Alert.AlertType.ERROR, "Erreur de lecture JSON", ex.getMessage());
            setControlsDisabled(false);
        });

        new Thread(task).start();
    }

    @FXML
    private void onInsererDb() {
        if (produitsData.isEmpty()) return;

        String propsPath = txtDbProperties.getText().trim();
        List<Produit> aInserer = List.copyOf(produitsData);
        setControlsDisabled(true);
        log("Connexion à la base de données et insertion de " + aInserer.size() + " produit(s)...");

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                ConnectionProfile profile = new ConnectionProfile(propsPath);
                InsererProduitsDatabase ipd = new InsererProduitsDatabase(profile);
                ipd.inserer(aInserer);
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            log("Succès : Tous les produits ont été insérés en base de données !");
            produitsData.clear();
            setControlsDisabled(false);
            afficherAlerte(Alert.AlertType.INFORMATION, "Insertion réussie",
                    aInserer.size() + " produit(s) enregistré(s) dans MySQL.");
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            log("ERREUR SQL : " + ex.getMessage());
            afficherAlerte(Alert.AlertType.ERROR, "Erreur Base de Données", ex.getMessage());
            setControlsDisabled(false);
        });

        new Thread(task).start();
    }

    @FXML
    private void onViderListe() {
        produitsData.clear();
        btnInsererDb.setDisable(true);
        log("Liste vidée.");
    }

    private void setControlsDisabled(boolean disabled) {
        btnLireJson.setDisable(disabled);
        btnInsererDb.setDisable(disabled || produitsData.isEmpty());
    }

    private void log(String message) {
        txtLogs.appendText(message + "\n");
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String contenu) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(contenu);
        alert.showAndWait();
    }
}
