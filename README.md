# Projet Dévéloppement Logiciel

## Membres du groupe L1F 

- Kyrian Balavoine 
- Lucas Rivoal

## Compatibilité du serveur

Ce projet a été testée sur divers environnement dont :
- Windows  >= 10
- Debian (version du CREMI)


## Compatibilité du cleint

Ce projet a été testée sur plusieurs naviguateur WEB dont :
- Google Chrome
- Microsoft Edge
- Safari
- Firefox

### Astuces + Information Complémentaire

Soucis connection SSH

```bash
sudo kill -9 $(sudo lsof -t -i:5432)
```

Lancement du serveur 

```bash
mvn clean install
mvn --projects backend spring-boot:run
```

⚠️ Le Serveur de notre projet se lance en port 8181, le fichier application.properties du dossier backend a été ajustée en conséquence

Utilisateur & Mot de passe base de données:
kbalavoine
H4550UL

### Information Autres 

⚠️ Attention nous avons remarqué que de temps en temps lors de la compilation le frontend pouvait planter en raison du dossier static située dans le backend/src/main/ressources/public, pour le regler il suffit tout simplement du delete ce dossier et de relancer la compilation classique