package org.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ParserJsonProduits {
    private static final Gson gson = new GsonBuilder().create();
    private static final Type listProduits = new TypeToken<List<Produit>>() {}.getType();

    public static List<Produit> toProduits(List<Path> paths) throws IOException, MalFormedFileException {
        List<Produit> produits = new ArrayList<>();

        for (var path : paths) {
            String p = path.toString();
            String nom_fichier = path.getFileName().toString();

            try (Reader in = new FileReader(p)) {
                produits.addAll(gson.fromJson(in, listProduits));
            } catch (JsonParseException e) {
                Path destination = Path.of("src/main/resources/errors/" + nom_fichier);
                Files.move(path, destination);
                throw new MalFormedFileException("Erreur lors de traitement de fichier json");
            }

            Path destination = Path.of("src/main/resources/outputs/" + nom_fichier);
            Files.move(path, destination);
        }

        return produits;
    }

    public void main(String[] args) throws IOException {
        ReadDirectoryInput rdin = new ReadDirectoryInput("src/main/resources/inputs");
        List<Path> paths = rdin.getPathJsons();

        List<Produit> produits = toProduits(paths);
        produits.forEach(System.out::println);
    }
}
