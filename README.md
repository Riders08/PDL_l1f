# Projet Dévéloppement Logiciel - Groupe L1F

## Membres du groupe L1F 

- Kyrian Balavoine 
- Lucas Rivoal

## Accéder à la base de données via phpPgAdmin 

Aller sur le site ci-dessous:

https://services.emi.u-bordeaux.fr/pgsql/phppgadmin/

Veuiller entrer les informations suivantes
```bash
Utilisateur : kbalavoine
Mot de passe : H4550UL
```

Une fois connecté, rendez-vous dans la base de données : 

kbalavoine

Puis vous pourrez retrouver notre table dans le schéma public

## Compatibilité du serveur

Ce projet a été testé sur divers environnements dont :
- Windows  >= 10
- Debian (version du CREMI)
- Ubuntu ≥ 20.04

Ce projet n'a pas été testé sous macOS, nous ne confirmons donc pas que le projet se lance sur ce type d'environnement.

## Compatibilité du client

Ce projet a été testé sur plusieurs navigateurs WEB dont :
- Google Chrome
- Firefox
- Microsoft Edge


Ce projet n'a pas été testé sur le navigateur Safari, nous ne confirmons donc pas que le projet se lance sur ce navigateur.

### Astuces + Information Complémentaire

Si vous cherchez à créer un tunnel SSH classique nous vous recommandons très fortement d'entrer cette commande ci-dessous pour ne pas avoir de problème de connection ou encore un problème de mise à jour

```bash
sudo kill -9 $(sudo lsof -t -i:5432)
```
ou si au cremi
```bash
kill -9 $(lsof -t -i:8181)
```

⚠️ Le Serveur de notre projet se lance en port 8181, le fichier application.properties du dossier backend a été ajustée en conséquence.

### Lancement du serveur 

En général, pour lancer le projet, il suffit d'entrer la commande suivante :

```bash
mvn --projects backend spring-boot:run
```

Bien sûr, si vous n'avez pas compilé, veuillez effectuer cette commande plus tôt :

```bash
mvn clean compile
```

Si vous voulez exécuter essentiellement les tests dans ce cas :

```bash
mvn clean test 
```

Et pour nettoyer, on peut bien sûr : 

```bash
mvn clean
```

Une fois le serveur lancé, il suffit de se rendre sur l'adresse suivante :

#### Lancement du Frontend uniquement

Si vous voulez juste voir la partie frontend vous pouvez:

```bash
cd frontend; npm run dev
```

##  http://localhost:8181

Mais attention en faisant de cette façon, vous n'aurez pas la base de données donc pas d'image. 

De plus, il faudra se rendre à l'adresse suivante:

##  http://localhost:5173

### Lancement du serveur avec Maj automatique

Si l'on souhaite travailler sur le projet, il peut être énervant de re-compiler le projet à chaque fois, "C'EST IMMENSEMENT CHIANT", selon les dires du leader Kyrian Balavoine.

Donc, pour se faire on peut faire:

```bash
mvn clean compile
```

Suivi du lancement du projet classique :

```bash
mvn --projects backend spring-boot:run
```

Puis en utilisant un deuxieme terminal, lancer un :

```bash
cd frontend; npm run dev
```

Cette façon est très utile pour avoir un gain de temps de travail, en revanche ça peut-être un petit lourd si vous le faite à distance du Cremi, car pour cela il faudra donc trois terminal d'ouvert à la fois.

### Information Autres 

⚠️Attention, nous avons remarqué que de temps en temps lors de la compilation, le dossier statique situé dans le backend/src/main/ressources/public pouvait poser problème dans la compilation, pourtant il suffit tout simplement de relancer la compilation classique pour pouvoir avancer.
A priori le problème est censé être réglé, mais nous préférons vous avertir dans tous les cas.

## Ce que nous n'avons pas réussi à implémenter 

### BESOIN 4

De par le fait que le besoin 4 n'a pas été implémenté correctement, le besoin 9 et 11 en sont automatiquement impactés, mais une version du code est tout de même proposée en conséquence.

### Besoin 15 

L'intégration continue n'est pas entièrement implémentée 

Il arrive à gérer :
- le versionnage,
- la gestion des tickets,
- la compilation de l’application

Mais ne parvient pas à générer les tests, le problème étant que nous n'arrivons pas à générer la clé SSH.


## Objectif Extension

### Générale

- Mise en place Utilisateur/Administrateur

### Backend

- Finalisation de l'histogramme et de la similarité 
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Griser de cette image
- Ajout d'une méthode qui permet de modifier la luminosité de l'image(modification selectionable à l'utilisateur, concretement un bouton l'utilisateur selectionne lui-même la valeur de modification) 

### Frontend

- Reconstruction de la charte graphique
- Mise en place fonte graphique pour tous type d'ajout de la partie extension

### Autres

- Création d'une connexion locale 
- Ajout like dislike(a voir vu a changement), commentaire 
