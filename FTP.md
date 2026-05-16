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