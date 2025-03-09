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

##  http://localhost:8181

### Information Autres 

⚠️Attention, nous avons remarqué que de temps en temps lors de la compilation, le dossier statique situé dans le backend/src/main/ressources/public pouvait poser problème dans la compilation, pourtant il suffit tout simplement de relancer la compilation classique pour pouvoir avancer.
A priori le problème est censé être réglé, mais nous préférons vous avertir dans tous les cas.