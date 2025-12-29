# ================================
# Initialisation arborescence projet Bibliothèque
# ================================

function Ensure-Directory {
    param ($path)
    if (-Not (Test-Path $path)) {
        New-Item -ItemType Directory -Path $path | Out-Null
        Write-Host "Dossier créé: $path"
    }
}

function Ensure-File {
    param ($path)
    if (-Not (Test-Path $path)) {
        New-Item -ItemType File -Path $path | Out-Null
        Write-Host "Fichier créé: $path"
    }
}

# ===== SRC =====
$baseSrc = "src/com/bibliotheque"

Ensure-Directory $baseSrc

# Models
Ensure-Directory "$baseSrc/models"
Ensure-File "$baseSrc/models/Livre.java"
Ensure-File "$baseSrc/models/Membre.java"
Ensure-File "$baseSrc/models/Emprunt.java"
Ensure-File "$baseSrc/models/Personne.java"

# DAO
Ensure-Directory "$baseSrc/dao"
Ensure-File "$baseSrc/dao/LivreDAO.java"
Ensure-File "$baseSrc/dao/MembreDAO.java"
Ensure-File "$baseSrc/dao/EmpruntDAO.java"

# DAO Interfaces
Ensure-Directory "$baseSrc/dao/interfaces"
Ensure-File "$baseSrc/dao/interfaces/ILivreDAO.java"
Ensure-File "$baseSrc/dao/interfaces/IMembreDAO.java"
Ensure-File "$baseSrc/dao/interfaces/IEmpruntDAO.java"

# Services
Ensure-Directory "$baseSrc/services"
Ensure-File "$baseSrc/services/BibliothequeService.java"
Ensure-File "$baseSrc/services/EmpruntService.java"
Ensure-File "$baseSrc/services/PenaliteService.java"
Ensure-File "$baseSrc/services/RechercheService.java"

# Utils
Ensure-Directory "$baseSrc/utils"
Ensure-File "$baseSrc/utils/DatabaseConnection.java"
Ensure-File "$baseSrc/utils/DateUtils.java"
Ensure-File "$baseSrc/utils/ValidationUtils.java"
Ensure-File "$baseSrc/utils/Logger.java"

# UI
Ensure-Directory "$baseSrc/ui"
Ensure-File "$baseSrc/ui/Menu.java"
Ensure-File "$baseSrc/ui/MenuHelper.java"

# Main
Ensure-File "$baseSrc/Main.java"

# ===== DATABASE =====
Ensure-Directory "database"
Ensure-File "database/schema.sql"
Ensure-File "database/seed.sql"
Ensure-File "database/procedures.sql"

# ===== DOCS =====
Ensure-Directory "docs"
Ensure-File "docs/UML_Classes.png"
Ensure-File "docs/GUIDE_DEPLOIEMENT.md"
Ensure-File "docs/MANUEL_UTILISATEUR.md"

# ===== LIB =====
Ensure-Directory "lib"
Ensure-File "lib/postgresql-42.6.0.jar"

# ===== ROOT FILES =====
Ensure-File "README.md"
Ensure-File ".gitignore"
Ensure-File "lien_github.txt"

Write-Host "`n✅ Arborescence vérifiée et complétée avec succès."
