# Ressources Serveur

## Configuration

- Port d'ecoute par defaut: 1500

```text
Le serveur est en ecoute sur le port 1500
```

## Option 1 - Connexion client

```text
Connexion par /127.0.0.1:54340 acceptee
commande 1 choisie

Deconnexion du client...
Client deconnecte.
```

## Option 2 - Reception d'un fichier

```text
Connexion par /127.0.0.1:54342 acceptee
commande 2 choisie

Client: le nom du fichier est: test.txt

Debut reception du fichier test.txt

Trame numero 1 recue
Envoi d'acquittement...
Ecriture de la trame (7 octets) dans le fichier

Retransmission de trame numero 2 recue:
Envoi d'acquittement...
Ecriture de la trame (22 octets) dans le fichier

Trame numero 3 recue
Envoi d'acquittement...
Ecriture de la trame (4 octets) dans le fichier

Trame numero 4 recue
Envoi d'acquittement...
Ecriture de la trame (4 octets) dans le fichier

Trame numero 5 recue
Envoi d'acquittement...
Ecriture de la trame (7 octets) dans le fichier

Retransmission de trame numero 5 recue:
Envoi d'acquittement...
Trame deja ecrite dans le fichier, a ignorer

Trame numero 6 recue
Envoi d'acquittement...
Ecriture de la trame (3 octets) dans le fichier

Trame numero 7 recue
Envoi d'acquittement...
La trame est vide. Fin du fichier.
Fin de communication.
On ferme le fichier.

Deconnexion du client...
Client deconnecte.
```

## Option 3 - Lister le repertoire courant

```text
Connexion par /127.0.0.1:54346 acceptee
commande 3 choisie

Generation de la liste de fichiers du repertoire courant...
Envoi de la liste vers le client
Taille envoyee: 174
En attente d'acquittement du client...
Client: reponse recue
Fin de communication.

Deconnexion du client...
Client deconnecte.
```
