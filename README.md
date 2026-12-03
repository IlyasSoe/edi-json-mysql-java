# Importateur de produits JSON vers MySQL

Application Java qui lit des fichiers JSON contenant des produits, les affiche dans une interface JavaFX, puis les insère dans une base MySQL. Un mode console est également disponible.

## Fonctionnement

1. L'application parcourt un dossier (récursivement) à la recherche de fichiers `.json`.
2. Chaque fichier est converti en objets `Produit` avec Gson.
3. Un fichier valide est déplacé dans `outputs/`. Un fichier mal formé est déplacé dans `errors/` et une `MalFormedFileException` est levée.
4. Les produits chargés s'affichent dans un tableau. L'utilisateur peut alors les insérer en base ou vider la liste.

Les opérations longues (lecture, insertion) s'exécutent dans un `Task` JavaFX pour ne pas bloquer l'interface.

## Prérequis

- JDK 17 ou plus (le code utilise les `record` et `Stream.toList()`)
- JavaFX
- Gson
- Pilote JDBC MySQL (Connector/J)
- Un serveur MySQL accessible

## Structure du projet

```
src/main/java/org/example/
├── ProduitImportApp.java          application JavaFX
├── Launcher.java                  point d'entrée pour le lancement
├── ProduitImportController.java   contrôleur de l'interface
├── Produit.java                   record (id, nom, prix, description)
├── ReadDirectoryInput.java        recherche des fichiers JSON
├── ParserJsonProduits.java        lecture JSON et déplacement des fichiers
├── MalFormedFileException.java    exception pour JSON invalide
├── ConnectionProfile.java         lecture de db.properties et connexion JDBC
└── InsererProduitsDatabase.java   insertion en base (et mode console)

src/main/resources/
├── produit-import-view.fxml       vue de l'interface
├── db/db.properties               paramètres de connexion
├── inputs/                        fichiers JSON à traiter
├── outputs/                       fichiers traités avec succès
└── errors/                        fichiers rejetés
```

## Configuration

### Base de données

La table cible doit exister et respecter l'ordre des colonnes utilisé par la requête `INSERT INTO produit VALUES (?, ?, ?, ?)`. Exemple :

```sql
CREATE TABLE produit (
    id INT PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    prix DOUBLE NOT NULL,
    description TEXT
);
```

### Connexion

Créer le fichier `src/main/resources/db/db.properties` :

```properties
host=localhost
port=3306
database=ma_base
username=root
password=motdepasse
```

Ce fichier contient un mot de passe, il est préférable de l'ajouter au `.gitignore`.

### Format des fichiers JSON

Chaque fichier contient un tableau d'objets dont les champs correspondent au record `Produit` :

```json
[
  { "id": 1, "nom": "Clavier", "prix": 199.90, "description": "Clavier mécanique" },
  { "id": 2, "nom": "Souris", "prix": 89.00, "description": "Souris sans fil" }
]
```

Les dossiers `inputs/`, `outputs/` et `errors/` doivent exister avant le lancement, car les déplacements de fichiers ne les créent pas.

## Utilisation

### Interface graphique

Lancer `Launcher` (ou `ProduitImportApp`), puis :

1. Choisir le dossier contenant les JSON et le fichier `db.properties`.
2. Cliquer sur le bouton de lecture pour charger les produits dans le tableau.
3. Cliquer sur le bouton d'insertion pour les enregistrer en base.

La zone de logs en bas de la fenêtre indique le déroulement de chaque étape et les erreurs éventuelles.

### Mode console

Exécuter la méthode `main` de `InsererProduitsDatabase`. Elle lit les JSON de `src/main/resources/inputs` et les insère avec les paramètres de `db/db.properties`.

## Limites connues

- L'insertion n'est pas transactionnelle : si une ligne échoue (clé en double par exemple), les lignes déjà insérées restent en base.
- Un fichier JSON invalide interrompt le traitement des fichiers suivants.
- Les produits déjà lus ne sont pas annulés si un fichier ultérieur est rejeté, puisque les fichiers valides ont déjà été déplacés.

## Technologies

Java, JavaFX, Gson, JDBC, MySQL.
