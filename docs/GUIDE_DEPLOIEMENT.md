
## 📋 GUIDE DE DÉPLOIEMENT COMPLET

### 🔧 PRÉREQUIS SYSTÈME

#### 1. Java Development Kit (JDK)
- **Version requise :** JDK 8 ou supérieur (recommandé : JDK 11 ou 17)
- **Téléchargement :**
    - Windows/Mac/Linux : [https://www.oracle.com/java/technologies/downloads/](https://www.oracle.com/java/technologies/downloads/)
    - Alternative OpenJDK : [https://adoptium.net/](https://adoptium.net/)

**Vérification de l'installation :**
```bash
java -version
javac -version
```

#### 2. PostgreSQL
- **Version requise :** PostgreSQL 12 ou supérieur
- **Téléchargement :** [https://www.postgresql.org/download/](https://www.postgresql.org/download/)

**Installation selon l'OS :**

**Windows :**
1. Télécharger l'installeur depuis postgresql.org
2. Exécuter l'installeur
3. Noter le mot de passe du superutilisateur `postgres`
4. Port par défaut : 5432

**Linux (Ubuntu/Debian) :**
```bash
sudo apt update
sudo apt install postgresql postgresql-contrib
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

**macOS :**
```bash
brew install postgresql
brew services start postgresql
```

#### 3. Driver JDBC PostgreSQL
- **Fichier :** `postgresql-42.6.2.jar` (ou version plus récente)
- **Téléchargement :** [https://jdbc.postgresql.org/download/](https://jdbc.postgresql.org/download/)
- **Emplacement :** À placer dans le dossier `lib/` du projet

---

### 📦 INSTALLATION ÉTAPE PAR ÉTAPE

#### ÉTAPE 1 : Configuration de PostgreSQL

1. **Se connecter à PostgreSQL :**
```bash
# Windows
psql -U postgres

# Linux/macOS
sudo -u postgres psql
```

2. **Modifier le mot de passe (si nécessaire) :**
```sql
ALTER USER postgres WITH PASSWORD 'votre_nouveau_password';
```

3. **Créer la base de données :**
```bash
# Depuis le terminal (pas dans psql)
psql -U postgres -f database/schema.sql
```

Ou dans `psql` :
```sql
\i C:/chemin/vers/database/schema.sql
```

4. **Insérer les données de test :**
```bash
psql -U postgres -d bibliotheque_db -f database/seed.sql
```

5. **Vérifier la création :**
```sql
\c bibliotheque_db
\dt  -- Liste les tables
SELECT * FROM vue_statistiques;
```

#### ÉTAPE 2 : Cloner le Projet

```bash
# Avec Git
git clone https://github.com/Mc-Jordan/bibliotheque-management.git
cd bibliotheque-management

# Ou télécharger le ZIP et l'extraire
```

#### ÉTAPE 3 : Configuration de la Connexion

Éditer `src/com/bibliotheque/utils/DatabaseConnection.java` :

```java
private static final String URL = "jdbc:postgresql://localhost:5432/bibliotheque_db";
private static final String USER = "postgres";
private static final String PASSWORD = "votre_password_ici"; // MODIFIER ICI
```

#### ÉTAPE 4 : Compilation et Exécution

**Option A : Ligne de commande**

```bash
# Windows
cd src
javac -cp ".;../lib/postgresql-42.6.2.jar" com/bibliotheque/**/*.java
java -cp ".;../lib/postgresql-42.6.2.jar" com.bibliotheque.Main

# Linux/macOS
cd src
javac -cp ".:../lib/postgresql-42.6.2.jar" com/bibliotheque/**/*.java
java -cp ".:../lib/postgresql-42.6.2.jar" com.bibliotheque.Main
```

**Option B : IntelliJ IDEA**

1. Ouvrir IntelliJ IDEA
2. File → Open → Sélectionner le dossier du projet
3. File → Project Structure → Libraries
4. Cliquer sur '+' → Java → Sélectionner `lib/postgresql-42.6.2.jar`
5. Clic droit sur `Main.java` → Run 'Main.main()'

**Option C : Eclipse**

1. File → Import → Existing Projects into Workspace
2. Sélectionner le dossier du projet
3. Clic droit sur le projet → Build Path → Add External JARs
4. Sélectionner `lib/postgresql-42.6.2.jar`
5. Clic droit sur `Main.java` → Run As → Java Application

**Option D : VS Code**

1. Installer l'extension "Extension Pack for Java"
2. Ouvrir le dossier du projet
3. Créer `.vscode/settings.json` :
```json
{
    "java.project.referencedLibraries": [
        "lib/**/*.jar"
    ]
}
```
4. Run → Run Without Debugging

---

### ✅ VÉRIFICATION DU FONCTIONNEMENT

Si tout est correctement configuré, vous devriez voir :

```
╔════════════════════════════════════════════════════════════╗
║                                                            ║
║     ██████  ██ ██████  ██      ██  ██████  ████████       ║
║     ██   ██ ██ ██   ██ ██      ██ ██    ██    ██          ║
║     ██████  ██ ██████  ██      ██ ██    ██    ██          ║
║     ██   ██ ██ ██   ██ ██      ██ ██    ██    ██          ║
║     ██████  ██ ██████  ███████ ██  ██████     ██          ║
║                                                            ║
║              SYSTÈME DE GESTION                            ║
║                                                            ║
╚════════════════════════════════════════════════════════════╝

Tentative de connexion à la base de données...
✓ Connexion à la base de données établie avec succès
✓ Connexion réussie !

========== MENU PRINCIPAL ==========
1. Gestion des Livres
2. Gestion des Membres
3. Gestion des Emprunts
4. Recherche
5. Statistiques
6. Quitter
====================================
Votre choix :
```

---

### 🐛 RÉSOLUTION DES PROBLÈMES COURANTS

#### Problème 1 : "Driver PostgreSQL introuvable"
**Solution :**
- Vérifier que `postgresql-42.6.2.jar` est dans le dossier `lib/`
- S'assurer que le JAR est ajouté au classpath
- Vérifier le chemin dans la commande de compilation

#### Problème 2 : "Connexion refusée"
**Solutions :**
- Vérifier que PostgreSQL est démarré :
  ```bash
  # Windows
  pg_ctl status
  
  # Linux
  sudo systemctl status postgresql
  ```
- Vérifier que le port 5432 est libre
- Vérifier le firewall

#### Problème 3 : "Mot de passe incorrect"
**Solution :**
- Vérifier le PASSWORD dans `DatabaseConnection.java`
- Réinitialiser le mot de passe si nécessaire :
  ```sql
  ALTER USER postgres WITH PASSWORD 'nouveau_password';
  ```

#### Problème 4 : "Base de données introuvable"
**Solution :**
- Vérifier que la base existe :
  ```bash
  psql -U postgres -l
  ```
- Recréer la base si nécessaire avec `schema.sql`

---

### 📂 STRUCTURE FINALE DU PROJET

```
bibliotheque-management/
├── src/
│   └── com/
│       └── bibliotheque/
│           ├── Main.java
│           ├── models/
│           ├── dao/
│           ├── services/
│           ├── utils/
│           └── ui/
├── database/
│   ├── schema.sql
│   ├── seed.sql
│   └── backup.sql (optionnel)
├── lib/
│   └── postgresql-42.6.2.jar
├── docs/
│   ├── UML_Classes.png
│   ├── GUIDE_DEPLOIEMENT.md
│   └── MANUEL_UTILISATEUR.md
├── ReadMe.html
├── README.md
├── .gitignore
└── lien_github.txt
```

---

### 🎯 TESTS À EFFECTUER

1. **Test de connexion :** Lancer l'application
2. **Test d'ajout :** Ajouter un livre, un membre
3. **Test d'emprunt :** Enregistrer un emprunt
4. **Test de retour :** Retourner un livre
5. **Test de recherche :** Rechercher par titre, auteur, catégorie
6. **Test de pénalités :** Retourner un livre en retard
7. **Test de statistiques :** Afficher les statistiques

---

### 📝 FICHIER .gitignore

```gitignore
# Fichiers compilés
*.class
*.jar (sauf lib/)
target/
build/
out/

# IDE
.idea/
*.iml
.vscode/
.settings/
.project
.classpath

# Système
.DS_Store
Thumbs.db

# Logs
*.log

# Fichiers temporaires
*.tmp
*.swp
*~
```

---

### 🔐 SÉCURITÉ

**Important :** Ne jamais committer les mots de passe dans Git !

Créer un fichier `config.properties` (ignoré par Git) :
```properties
db.url=jdbc:postgresql://localhost:5432/bibliotheque_db
db.user=postgres
db.password=votre_password
```

Modifier `DatabaseConnection.java` pour lire ce fichier.

---

### 📧 CONTACT ET SUPPORT

Pour toute question ou problème :
- Créer une issue sur GitHub
- Consulter la documentation
- Vérifier les logs d'erreur

---