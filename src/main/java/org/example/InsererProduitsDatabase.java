package org.example;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class InsererProduitsDatabase {
    private ConnectionProfile profile;

    public InsererProduitsDatabase(ConnectionProfile profile) {
        this.profile = profile;
    }

    public void inserer(List<Produit> produits) throws SQLException {
        try (Connection conn = profile.openConnection()) {
            for (var produit : produits) {
                String sql = "INSERT INTO produit VALUES (?, ?, ?, ?)";

                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setInt(1, produit.id());
                    stmt.setString(2, produit.nom());
                    stmt.setDouble(3, produit.prix());
                    stmt.setString(4, produit.description());

                    stmt.executeUpdate();
                }
            }
        }
    }

    public static void main(String[] args) throws IOException, SQLException {
        ReadDirectoryInput rdin = new ReadDirectoryInput("src/main/resources/inputs");
        List<Path> paths = rdin.getPathJsons();

        List<Produit> produits = ParserJsonProduits.toProduits(paths);
        ConnectionProfile profile = new ConnectionProfile("src/main/resources/db/db.properties");

        InsererProduitsDatabase ipd = new InsererProduitsDatabase(profile);
        ipd.inserer(produits);
    }
}
