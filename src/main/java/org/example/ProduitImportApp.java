package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ProduitImportApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                ProduitImportApp.class.getResource("/produit-import-view.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Importateur de Produits JSON to MySQL");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
