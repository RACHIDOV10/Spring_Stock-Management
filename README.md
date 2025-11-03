1. Description du projet
Contexte fonctionnel :

 Ce projet s’inscrit dans le domaine de la gestion de stock d’entreprise. Il vise à permettre une gestion efficace des articles, fournisseurs et mouvements (entrées/sorties) afin d’assurer un suivi précis des stocks.

Objectif de l’application :

 Fournir une solution simple et intuitive pour suivre les niveaux de stock, prévenir les ruptures, et analyser les performances à travers un tableau de bord statistique.

Public cible / cas d’usage :

 L’application est destinée aux responsables de gestion de stock, administrateurs logistiques ou petites entreprises souhaitant digitaliser la gestion de leurs produits.

Fonctionnalité en une phrase :

 Une application web complète permettant la gestion, le suivi et l’analyse des stocks, fournisseurs et mouvements de manière centralisée.

2. Architecture technique
2.1 Stack technologique :

 Backend : Spring Boot 3.5.6

 Frameworks : Spring MVC, Spring Data JPA (Hibernate)

 Frontend : Thymeleaf, HTML, CSS, Bootstrap 5

 Base de données : MySQL

 Build Tool : Maven

2.2 Structure du code :

entity/ → contient les classes JPA (Article, Fournisseur, Mouvement)

repository/ → interfaces JPA pour l’accès aux données

service/ → logique métier (gestion du stock, calcul des indicateurs)

controller/ → contrôleurs Spring MVC pour gérer les routes et les vues

templates/ → fichiers HTML Thymeleaf (dashboard, formulaires, listes)

static/ → fichiers CSS, JS..

2.3 Diagramme d’architecture (flux global) 
# # #
<img width="2245" height="1587" alt="Arcitecture" src="https://github.com/user-attachments/assets/9e1cc0c8-f9eb-4867-931d-bbab0e398cd6" />

# # #
![do-a-spring-boot-thymeleaf-task-for-you](https://github.com/user-attachments/assets/cad8115b-40a5-47e6-a1cd-67a4948f27cd)

3. Fonctionnalités principales

CRUD complet sur les articles, fournisseurs et mouvements.

Suivi en temps réel du stock (mise à jour automatique après chaque mouvement).

Détection automatique du stock faible lorsque le stock ≤ seuil d’alerte.

Tableau de bord statistique affichant :

 -Valeur totale du stock.

 -Taux de rotation moyen.

 -Nombre de ruptures évitées.

Système d’alerte pour les articles à risque de rupture.

4. Modèle de données
4.1 Entités principales :
   Article(id, code, designation, categorie, stock, seuilAlerte, fournisseur).
   
   Mouvement(id, type, quantite, dateMvt, article).
   
   Fournisseur(id, nom, ville).
   
4.2 Relations :
   Un Mouvement référence un Article via @ManyToOne.
   
   Un Article référence un Fournisseur via @ManyToOne.
# # #
![Screenshot 2025-11-01 033434](https://github.com/user-attachments/assets/cc3798ee-34d4-4206-a35c-0c758851747a)

4.3 Configuration base de données

URL : jdbc:mysql://localhost:3306/GestionStock

server.port = 8082

Utilisateur : root

Mot de passe : 

DDL Auto : spring.jpa.hibernate.ddl-auto=update

5. Lancer le projet
5.1 Prérequis :

Java 17 ou version supérieure

Maven installé

MySQL en cours d’exécution

5.2 Installation

Cloner le projet :

git clone https://github.com/RACHIDOV10/Spring_Stock-Management.git

Configurer la base de données dans application.properties.

Lancer le projet avec :

mvn spring-boot:run

5.3 Accès

Page d’accueil : http://localhost:8082

Tableau de bord : http://localhost:8082/dashboard

# # #



https://github.com/user-attachments/assets/a48d477c-21f1-45db-9194-73a16594a53e

#
8. Auteurs / Encadrement

Étudiant : CHAIBI RACHID

Encadrant : Prof. Mohamed LACHGAR

Établissement : École Normale Supérieure de Marrakech

Module : Développement Web / Java Spring Boot

