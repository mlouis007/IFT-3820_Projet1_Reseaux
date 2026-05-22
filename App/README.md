# IFT3820 — Projet 1 Réseaux

Projet FTP simplifié en Java, en mode client-serveur console, basé sur le mécanisme Stop-and-Wait.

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

## Fichiers Java attendus

### client.java

Responsabilités :

* afficher le menu interactif ;
* demander l’adresse IP et le port du serveur ;
* ouvrir une connexion TCP pour chaque option ;
* envoyer la commande choisie au serveur ;
* transférer un fichier ligne par ligne avec Stop-and-Wait ;
* gérer un temporisateur de 1000 ms ;
* retransmettre une trame en cas d’expiration du temporisateur ;
* afficher les réponses du serveur ;
* fermer proprement la connexion.

### serveur.java

Responsabilités :

* écouter en permanence sur le port configuré ;
* accepter les connexions client ;
* traiter une commande par connexion ;
* envoyer un message de bienvenue ;
* recevoir un fichier avec Stop-and-Wait ;
* acquitter chaque trame reçue ;
* simuler la perte de la deuxième trame ;
* envoyer la liste du répertoire courant ;
* confirmer la déconnexion ;
* fermer proprement la connexion client.

## Protocole réseau

### Commandes client vers serveur

```text
1                         Tester la connexion
2|fichier_source|fichier_destination   Transférer un fichier
3                         Lister le répertoire courant du serveur
BYE                       Fermer proprement la connexion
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

Le serveur retire le premier caractère avant d’écrire la ligne dans le fichier destination.

## Simulations obligatoires

* La deuxième trame est perdue côté serveur lors de sa première réception.
* L’acquittement de la cinquième trame est perdu côté client lors de sa première réception.

## Compilation

### Option A - Depuis le repertoire `App`

```bash
javac -d bin src/client/client.java src/srv/serveur.java
```

### Option B - Depuis la racine `IFT3820_Projet1_Reseaux`

```bash
javac -d App/bin App/src/client/client.java App/src/srv/serveur.java
```

## Exécution

### Option A - Depuis le repertoire `App`

Lancer le serveur :

```bash
java -cp bin serveur 1500
```

Lancer le client dans un autre terminal :

```bash
java -cp bin client
```

### Option B - Depuis la racine `IFT3820_Projet1_Reseaux`

Lancer le serveur :

```bash
java -cp App/bin serveur 1500
```

Lancer le client dans un autre terminal :

```bash
java -cp App/bin client
```

## Notes

* `test_cp.txt` ne doit pas etre dans la structure initiale : il est genere apres un transfert reussi.
* Le fichier de destination est cree dans le repertoire de travail du serveur (le dossier depuis lequel la commande `java ... serveur` est lancee).

## Validation

À vérifier :

* l’option 1 établit une connexion et reçoit le message de bienvenue ;
* l’option 2 transfère `test.txt` vers `test_cp.txt` ;
* la trame 2 provoque une retransmission ;
* la trame 5 provoque une retransmission à cause de la perte simulée de l’ACK ;
* l’option 3 affiche le contenu du répertoire courant du serveur ;
* chaque connexion est fermée proprement.
