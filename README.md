# Gestion d'une Daara — Application Java Swing

Application de bureau pour la gestion d'une école coranique (daara) : maîtres, classes, talibés et suivi des progressions dans la mémorisation du Coran.

**Projet d'examen — ISI, Licence 2 Génie Logiciel**

## Technologies

| Composant | Technologie |
|---|---|
| Langage | Java 21 |
| Interface | Java Swing |
| Persistance | Hibernate (JPA / Jakarta Persistence) |
| Base de données | MySQL (configurable : PostgreSQL, Oracle) |
| Build | Maven |
| Architecture | MVC (Modèle / Vue / Contrôleur) |

## Fonctionnalités

Pour chacune des 4 entités (Maître, Classe, Talibé, Progression) :
- Lister dans une table en lecture seule
- Rechercher par critère (nom, libellé…) avec réinitialisation du filtre
- Ajouter avec validation des champs obligatoires
- Modifier (la clé n'est pas modifiable)
- Supprimer avec confirmation et respect des contraintes de relation
- Exporter la liste affichée au format CSV (UTF-8)

Règles métier :
- Un maître ne peut pas être supprimé s'il encadre au moins une classe
- Une classe ne peut pas être supprimée si elle contient au moins un talibé
- Supprimer un talibé supprime automatiquement ses progressions (cascade)
- Une progression exige une sourate non vide et un nombre de versets positif
- Les rattachements (maître, classe, talibé) se font par liste déroulante

## Architecture (packages)

```
sn.l2gl.baba.daara
├── model
│   ├── models      # entités JPA : Maitre, Classe, Talibe, Progression (+ enum Niveau)
│   └── dao         # Dao<T,ID> générique + un DAO par entité (requêtes HQL)
├── controller      # un contrôleur par entité (écouteurs, validation, JOptionPane)
├── view            # un JPanel par entité + AppDaara (fenêtre + menu)
├── exception       # hiérarchie DaaraException
└── util            # HibernateUtil (SessionFactory) + CsvExporter
```

## Installation

### Prérequis
- JDK 21
- MySQL (ou PostgreSQL / Oracle)
- Maven (ou l'intégration Maven d'IntelliJ IDEA)

### 1. Configurer la base

Adapter `src/main/resources/hibernate.cfg.xml` (utilisateur, mot de passe, URL). La base est créée automatiquement au premier lancement (`createDatabaseIfNotExist=true`) et les tables via `hbm2ddl.auto=update`.

Pour changer de SGBD, seul ce fichier change (dialecte, pilote, URL).

### 2. Compiler

```bash
mvn clean compile
```

### 3. Lancer

Exécuter la classe `AppDaara` (package `view`), ou :

```bash
mvn exec:java -Dexec.mainClass="sn.l2gl.baba.daara.view.AppDaara"
```

## Remarque IntelliJ IDEA

Le projet utilise Lombok. Activer **Settings → Build → Compiler → Annotation Processors → Enable annotation processing**, et installer le plugin Lombok si nécessaire.
