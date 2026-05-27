# IFT3820 - Projet 1 Reseaux

Projet FTP simplifie en Java, en mode client-serveur console, base sur Stop-and-Wait.

## Structure du projet

```text
IFT3820_Projet1_Reseaux/
|-- App/
|   |-- README.md
|   |-- bin/
|   |   |-- client.class
|   |   `-- serveur.class
|   `-- src/
|       |-- client/
|       |   |-- client.java
|       |   `-- test.txt
|       `-- srv/
|           `-- serveur.java
|-- README.md
`-- ...
```

## Roles des fichiers

### client.java

Responsabilites :

* afficher le menu interactif ;
* demander l'adresse IP et le port ;
* ouvrir une connexion TCP par option ;
* envoyer la commande choisie ;
* transferer un fichier ligne par ligne (Stop-and-Wait) ;
* appliquer un temporisateur de 1000 ms ;
* retransmettre en cas d'expiration ;
* afficher les reponses du serveur ;
* fermer proprement la connexion.

### serveur.java

Responsabilites :

* ecouter en permanence sur le port configure ;
* accepter les connexions client ;
* traiter une commande par connexion ;
* envoyer un message de bienvenue ;
* recevoir un fichier avec Stop-and-Wait ;
* acquitter chaque trame recue ;
* simuler la perte de la deuxieme trame ;
* envoyer la liste du repertoire courant ;
* fermer proprement la connexion client.

## Protocole réseau

### Commandes client -> serveur

```text
1   Tester la connexion
2   Transferer un fichier
3   Lister le repertoire courant du serveur
4   Quitter le client
```

### Format des trames

```text
0<ligne>   Première transmission
1<ligne>   Retransmission
```

Exemple :

```text
0Bonjour serveur
1Bonjour serveur
```

Le serveur retire le premier caractere avant d'ecrire la ligne dans le fichier destination.

### Clarification sur le terme trame

Dans ce projet Java, le mot trame ne designe pas une vraie trame Ethernet.
Ici, une trame correspond a une ligne de texte transmise via TCP et lue avec readLine().

Cote serveur, le traitement est le suivant :

* recevoir les lignes envoyees par le client ;
* enlever le premier caractere (identifiant de trame) ;
* ecrire les donnees dans le fichier de destination ;
* envoyer un ACK (accuse de reception) ;
* simuler la perte et la retransmission (Stop-and-Wait).

Important :

* les vraies trames Ethernet (MAC, FCS, etc.) sont gerees automatiquement par le reseau ;
* ce projet realise une simulation pedagogique du comportement d'un protocole reseau au niveau applicatif.

En bref : ce code simule un protocole reseau avec des messages texte, pas des trames Ethernet reelles.

## Simulations obligatoires

* La deuxieme trame est perdue cote serveur lors de sa premiere reception.
* L'acquittement de la cinquieme trame est perdu cote client lors de sa premiere reception.

## Compilation

### Option A - Depuis le repertoire App

```bash
javac -d bin src/client/client.java src/srv/serveur.java
```

## Exécution

### Option A - Depuis le repertoire App

Lancer le serveur :

```bash
java -cp bin serveur 1500
```

Lancer le client dans un autre terminal :

```bash
java -cp bin client
```

Lancer le client dans un autre terminal :

```bash
java -cp App/bin client
```

## Notes

* test_cp.txt ne doit pas etre present dans la structure initiale : il est genere apres un transfert reussi.
* Le fichier de destination est cree dans src/srv (ou App/src/srv si le serveur est lance depuis la racine), au meme niveau que serveur.java.

## Validation

Verifier :

* l'option 1 etablit une connexion et recoit le message de bienvenue ;
* l'option 2 transfere test.txt vers test_cp.txt ;
* la trame 2 provoque une retransmission ;
* la trame 5 provoque une retransmission a cause de la perte simulee de l'ACK ;
* l'option 3 affiche le contenu du repertoire courant du serveur ;
* chaque connexion est fermee proprement.
