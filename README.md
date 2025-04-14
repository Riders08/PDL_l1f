# Projet Dévéloppement Logiciel - Groupe L1F

## Membres du groupe L1F 

- Kyrian Balavoine 
- Lucas Rivoal

# Avant tous 

Nous vous invitons à faire attention sous quel environnement vous travailler, car si vous travaillez au cremi ou à l'inverse sur machine à distance il faut rectifier le application.properties en conséquence. Vous aurez des informations complémentaires là-bas.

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

Si pour certains raison vous n'avez pas certains importations nous vous invitons à utiliser la commande suivante :

```bash
mvn clean install
```

Même si, a priori vous n'en avez pas besoin pour lancer ce projet(tous est sensé s'installer lors de la compilation).

Une fois le serveur lancé, il suffit de se rendre sur l'adresse suivante :

##  http://localhost:8181

#### Lancement du Frontend uniquement

Si vous voulez juste voir la partie frontend vous pouvez:

```bash
cd frontend; npm run dev
```

##  http://localhost:5173

Mais attention en faisant de cette façon, vous n'aurez pas la base de données donc pas d'image. 

### Lancement du serveur avec Maj automatique

Si l'on souhaite travailler sur le projet, il peut être énervant de re-compiler le projet à chaque fois:

Donc, pour remedier à cela, on peut faire:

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

De cette façon , vous pourrez vous rendre sur l'adresse 8181 tout en ayant la maj automatique ainsi que sur l'adresse 5173 avec maj automatique plus les images. Mais attention si vous vous rendez sur l'adresse 8181 et que vous modifier des elements liée au frontend, la mise à jour ne pourra s'effectuer autrement que de par un rédemarrage du backend.

### Information Autres 

⚠️Attention, nous avons remarqué que de temps en temps lors de la compilation, le dossier statique situé dans le backend/src/main/ressources/public pouvait poser problème dans la compilation, pourtant il suffit tout simplement de relancer la compilation classique pour pouvoir avancer.
A priori le problème est censé être réglé, mais nous préférons vous avertir dans tous les cas.

## Ce que nous n'avons pas réussi à implémenter, ou que nous n'avons pas fini d'implémenter

### Tests

Dans l'ensemble, une grande majorité des tests ont été codés mais nous n'avons pas le temps de pouvoir réaliser l'ensemble de tous les tests de toutes les fonctions, typiquement celle de UserDao par exemple.

### Base de données

Nous avons bien défini les utilisateurs dans une nouvelle base de données ainsi que l'intégration des commentaires et des likes, mais en revanche nous avons remarqué un problème que nous n'avons pas encore réussi à résoudre. En effet, si vous vous amusez à vous connecter en tant qu'utilisateur et que vous likez ou commentez, alors après une déconnexion et reconnexion cela ne sera pas sauvegardé, et ce malgré le fait que nous faisions plein d'updates.
Bien sûr, en raison de ce problème, les likes et commentaires présents dans le frontend en subissent les conséquences.

## Objectif Extension

### Générale

Nous souhaitions faire en sorte que notre projet soit disponible de façon local. Cette tache à été effectué et vous pouvez des a present la testé
Pour cela il faut avoir deux machines, l'une pour lancer le projet et la seconde qui doit se rendre sur l'adresse IPv4 de la machine qui lance le projet, 
typiquement si la machine 0.0.0.0 lance le projet alors on peut si rendre à l'adresse suivante:

http://0.0.0.0:8181/

Dans le application.properties, vous retrouvez divers informations, comme comment avoir son adresse IPv4.

### Backend

- Finalisation de l'histogramme
- Ajout like dislike, commentaire
- Creation d'un système compte Utilisateurs, avec client, administrateur

### Communication

- Finalisation de l'histogramme et de la similarité
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Griser de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le HSV de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le RGB de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Filtrage de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Negatif de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Contraste de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Pixel de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Luminosité de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Prewitt de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Sobel de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Sharpen de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Laplacian de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Miroir de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Rotate de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Extension de cette image
- Ajout d'une fonction qui peux prendre une image en argument est renvoie le Sepia de cette image

### Frontend

- Reconstruction de la charte graphique
- Rajout de divers fonctionalités(icon, faire en sorte que certains elements ne soit pas present ou pas possible sous certaines conditions + ajout d'evenements)
- Mise en place fonte graphique pour tous type d'ajout de la partie extension
