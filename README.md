# 🍽️ GestionRestaurant

[![Java Version](https://img.shields.io/badge/Java-17-orange.svg?style=flat-square&logo=java)](https://www.oracle.com/java/)
[![Maven](https://img.shields.io/badge/Maven-3.6.3+-blue.svg?style=flat-square&logo=apache-maven)](https://maven.apache.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0+-blue.svg?style=flat-square&logo=mysql)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-green.svg?style=flat-square)](LICENSE)

Une solution robuste et moderne pour la gestion complète d'un établissement de restauration. Conçue pour simplifier les opérations quotidiennes, de la prise de commande à la gestion des stocks.

![Aperçu du Dashboard](restaurant_management_dashboard.png)

---

## 🚀 Fonctionnalités Clés

- **📦 Gestion des Stocks** : Suivi en temps réel des ingrédients et alertes de stock bas.
- **📋 Prise de Commande** : Interface intuitive pour la saisie rapide des commandes clients.
- **💳 Facturation & Paiement** : Génération automatique de factures et support multi-paiements.
- **📊 Tableaux de Bord** : Visualisation des performances de vente et statistiques détaillées.
- **👥 Gestion du Personnel** : Suivi des horaires et des rôles des employés.

---

## 🛠️ Stack Technique

- **Langage** : Java 17
- **Build Tool** : Maven
- **Base de Données** : MySQL 8.3
- **Architecture** : MVC (Model-View-Controller)

---

## ⚙️ Installation & Configuration

### Prérequis
- [JDK 17+](https://www.oracle.com/java/technologies/downloads/)
- [Maven 3.6+](https://maven.apache.org/download.cgi)
- [MySQL Server](https://dev.mysql.com/downloads/installer/)

### Étapes d'Installation

1. **Clonage du projet**
   ```bash
   git clone https://github.com/votre-utilisateur/GestionRestaurant.git
   cd GestionRestaurant
   ```

2. **Configuration de la Base de Données**
   - Créez une base de données nommée `gestion_restaurant`.
   - Importez le fichier `database.sql` :
     ```bash
     mysql -u root -p gestion_restaurant < database.sql
     ```

3. **Compilation**
   ```bash
   mvn clean install
   ```

---

## 🖥️ Utilisation

Lancez l'application principale via Maven :
```bash
mvn exec:java -Dexec.mainClass="projet.gestionrestaurant.Main"
```
*(Note : Assurez-vous d'ajuster la classe principale dans le `pom.xml` ou via cette commande)*

---

## 🤝 Contribution

Les contributions sont les bienvenues ! N'hésitez pas à ouvrir une *Issue* ou à soumettre une *Pull Request*.

---

## 📄 Licence

Distribué sous la licence MIT. Voir `LICENSE` pour plus d'informations.

---

<p align="center">
  Développé avec ❤️ pour l'industrie de la restauration.
</p>
