## Projet FTP

L’objectif est d’implémenter une version simplifiée d’un protocole de transfert de fichiers (FTP), fondée sur le mécanisme de communication **Stop-and-Wait**.

## Tâches

- Développer une application client-serveur en Java.
- Aucune interface graphique n’est requise : l’application doit fonctionner exclusivement en mode console.

## Application

L’application doit proposer un menu interactif comportant les options suivantes :

**Bienvenue**

Menu :
1. Tester la connexion au serveur
2. Transférer un fichier vers le serveur
3. Lister le contenu du répertoire courant du serveur
4. Quitter l’application

Faites votre choix >

## 1. Tester la connexion au serveur

L’objectif est d’établir une connexion avec un serveur à l’écoute en permanence sur un port donné.

Le client doit donc être configuré avec :
- l’adresse IP du serveur ;
- le numéro de port d’écoute.

Vous pouvez utiliser et adapter, si nécessaire, les classes d’exemple fournies dans les ressources du projet.

Les exemples de classes via https://docs.oracle.com/javase/8/docs/api/java/net/Socket.html peuvent être utiles pour la gestion de la connexion et des temporisateurs.

À chaque connexion réussie, le serveur doit envoyer le message suivant :

Connexion réussie. Bienvenue !


## 2. Transférer un fichier vers le serveur

Implémenter un transfert de fichier du client vers le serveur à l’aide d’une version simplifiée du protocole Stop-and-Wait.

Exigences de transfert :

- Le client doit d’abord demander le nom du fichier source (par exemple : test.txt).
- Avant l’envoi, le nom du fichier destination doit être dérivé en ajoutant le suffixe _cp (par exemple : test_cp.txt).
- La lecture du fichier doit s’effectuer ligne par ligne ; chaque ligne est considérée comme une trame.
- Toute trame reçue doit faire l’objet d’un acquittement par le serveur.
- Côté client, un temporisateur de 1000 ms doit être associé à chaque trame transmise.
- À l’expiration du temporisateur, la trame correspondante doit être considérée comme perdue et retransmise.

Identification des trames :

- Chaque trame doit être préfixée par un caractère de contrôle :
- 0 pour une première transmission ;
- 1 pour une retransmission après perte.
- Le serveur doit retirer ce caractère de contrôle avant d’écrire les données dans le fichier de destination.

Pertes à simuler :

- la perte de la deuxième trame au niveau du serveur ;
- la perte de l’acquittement de la cinquième trame au niveau du client.

## 3. Lister le contenu du répertoire courant du serveur

Cette option doit permettre d’afficher, côté client, la liste des fichiers présents dans le répertoire courant du serveur.

Le serveur doit :

- construire une chaîne de caractères contenant les noms des fichiers locaux ;
- transmettre cette chaîne au client.

Le client doit afficher la liste reçue de manière lisible.

## 4. Quitter l’application

Cette option met fin à l’exécution de l’application.

## Exigences générales

- Les consoles du client et du serveur doivent journaliser les événements significatifs (ouverture et fermeture de connexion, envoi et réception de messages, expiration de temporisateur, etc.).
- La connexion doit être fermée proprement à la fin du traitement de chaque option du menu.


## Fichiers fournis

Deux fichiers Java d'exemple sont fournis pour établir une connexion simple entre un client et un serveur :

- exemple_client.java
- exemple_serveur.java

Procédure de test recommandée :

1. Exécuter d'abord exemple_serveur.java.
2. Pendant que le serveur est en cours d'exécution, lancer exemple_client.java sur la même machine.
3. Vérifier que la connexion client-serveur est correctement établie.

## Rappel d'exécution

### Lancer le serveur

```bash
javac serveur.java
java serveur <numero_du_port>
```

### Lancer le client

```bash
javac client.java
java client
```

## Référence suggérée

La documentation de la classe Socket en Java peut être utile, notamment pour la gestion de la temporisation :

- https://docs.oracle.com/javase/8/docs/api/java/net/Socket.html

## Licence

Ce projet est distribué sous la [licence MIT](LICENSE).

Copyright © 2026 Michecarde LOUIS.

Ce dépôt a été réalisé dans le cadre du cours **IFT3820 — Réseaux** à l’Université de Montréal. Toute reproduction ou soumission de ce projet, en tout ou en partie, comme travail personnel peut constituer une violation des règles d’intégrité académique.

Pour plus d’information, consultez la [présentation officielle de la licence MIT](https://opensource.org/license/mit).

