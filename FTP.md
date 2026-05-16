# Projet FTP simplifie en Java

## Objectif

Developper une application client-serveur en mode console, fondee sur le mecanisme Stop-and-Wait.

## Fichiers principaux

- client.java
- serveur.java

## Menu client

1. Tester la connexion au serveur
2. Transferer un fichier vers le serveur
3. Lister le contenu du repertoire courant du serveur
4. Quitter l'application

## Exigences de transfert (Stop-and-Wait)

- Le fichier est lu ligne par ligne.
- Chaque ligne correspond a une trame.
- Chaque trame doit recevoir un acquittement (ACK).
- Le client utilise un temporisateur de 1000 ms par trame.
- En cas d'expiration du temporisateur, la trame est retransmise.
- Chaque trame est prefixee par un indicateur :
  - 0 : premiere transmission
  - 1 : retransmission
- Le serveur retire le prefixe avant d'ecrire les donnees dans le fichier.

## Pertes a simuler

- Perte de la 2e trame cote serveur.
- Perte de l'ACK de la 5e trame cote client.

## Regle de nommage du fichier destination

- Exemple : test.txt devient test_cp.txt.

## Journalisation obligatoire

- Ouverture et fermeture de connexion.
- Envoi et reception de trames.
- Envoi et reception d'ACK.
- Expiration du temporisateur.
- Retransmissions.


## IFT 1810 - JAVA

### Objectifs pedagogiques

- But du programme : mettre en pratique les fonctions en Java.
- But du cours : maitriser les instructions d'affichage et de lecture, l'affectation, les operateurs, les structures conditionnelles (`if`, `switch`) et les boucles de repetition.

### Structure attendue

- Sections clairement delimitees.
- Methodes bien isolees.
- Methode `main` claire et sequentielle.
- Commentaires pedagogiques utiles et concis.

### Style de developpement

- Application en mode console uniquement.
- Affichages propres et lisibles.
- Noms de variables explicites.
- Approche KISS : simple et rigoureuse.

### Bonnes pratiques Java

- Utilisation de classes personnalisees.
- Separation claire entre constructeurs et methodes.
- Journalisation avec `System.out.println` et `printf`.
- Boucles et conditions simples, sans complexite inutile.

### Application au projet FTP

Classes envisagees :

- `Client`
- `Serveur`

Methodes envisagees :

```text
testerConnexion()
transfererFichier()
listerRepertoire()
envoyerTrame()
recevoirTrame()
envoyerACK()
```

Etiquettes de logs recommandees :

```text
[CLIENT]
[SERVEUR]
[ACK]
[TIMEOUT]
[RETRANSMISSION]
```

## La couche Transport

### Role principal

- La couche Transport encapsule les donnees en segments.
- Elle permet la communication entre deux machines distantes via TCP ou UDP.
- TCP est un protocole oriente connexion et fiable (numerotation des paquets, acquittements, retransmissions).

### Etablissement d'une connexion TCP (three-way handshake)

1. Le client (A) envoie un paquet SYN au serveur.

   SYN; Seq: 1000, Ack: 0

2. Le serveur (B) repond avec un paquet SYN-ACK.

   SYN-ACK; Seq: 2000, Ack: 1001

3. Le client (A) renvoie un paquet ACK. La session est alors etablie.

   ACK; Seq: 1001, Ack: 2001

### Modele en couches

| Domaine | Couche | Unite de donnee |
| --- | --- | --- |
| Applications | 7 - Application | Donnee |
| Systeme d'exploitation | 6 - Presentation | Donnee |
| Systeme d'exploitation | 5 - Session | Donnee |
| Systeme d'exploitation | 4 - Transport | Segment |
| Systeme d'exploitation | 3 - Reseau | Paquet |
| Materiel | 2 - Liaison de donnees | Trame |
| Materiel | 1 - Physique | Bit |

### Flux de communication

- Emetteur : 7 -> 1
- Recepteur : 1 -> 7

### Resume des domaines

- Applications : couche 7
- Systeme d'exploitation : couches 6 a 3
- Materiel : couches 2 a 1

### Dispositifs reseau

#### Hub (Couche 1)

- Connecte plusieurs dispositifs.
- Diffuse les donnees (bits) a tous les ports.
- Utilise principalement les liaisons physiques du reseau local.

#### Switch (Couche 2)

- Connecte plusieurs segments de reseau.
- Transmet les trames selon les adresses MAC.
- Reduit les diffusions inutiles sur le reseau local.

#### Routeur (Couche 3)

- Achemine les paquets IP entre reseaux differents.
- Peut filtrer certains types de trafic (routeur filtrant).

#### Load Balancer (Repartiteur de charge)

- Peut etre logiciel ou materiel.
- Repartit le trafic entre plusieurs serveurs.
- Ameliore la performance et la disponibilite du service.
