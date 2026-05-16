# Ressources Client

## Menu

```text
1: Se connecter au serveur
2: Transferer un fichier au serveur
3: Lister le contenu du repertoire courant du serveur
4: Quitter l'application
```

## Option 1 - Se connecter au serveur

```text
Entrez votre option (1-4): 1
Vous avez choisi: 1

Entrez l'adresse IP du serveur: 127.0.0.1
Entrez le numero de port: 1500

Etablissement de connexion avec le serveur /127.0.0.1:1500
Serveur 127.0.0.1:1500 est maintenant connecte

Attente de confirmation du serveur...
Serveur: Connexion acceptee. Bienvenue Client /127.0.0.1:54340

Deconnexion du serveur. Attente de la confirmation...
Serveur: confirmation de deconnexion. Au revoir Client /127.0.0.1:54340
connexion fermee
```

## Option 2 - Transferer un fichier au serveur

```text
Entrez votre option (1-4): 2
Vous avez choisi: 2

Entrez l'adresse IP du serveur: 127.0.0.1
Entrez le numero de port: 1500

Etablissement de connexion avec le serveur /127.0.0.1:1500
Serveur 127.0.0.1:1500 est maintenant connecte

Attente de confirmation du serveur...
Serveur: Connexion acceptee. Bienvenue Client /127.0.0.1:54342

Entrez le nom du fichier a transferer: test.txt

Debut du transfert du fichier test.txt...
Envoi trame numero 1
Serveur: acquittement trame numero 1
Envoi trame numero 2
Expiration du temporisateur sans reception d'acquittement
Re-envoi de la trame 2, tentative 1
Serveur: acquittement de la retransmission de la trame numero 2 recu
Envoi trame numero 3
Serveur: acquittement trame numero 3
Envoi trame numero 4
Serveur: acquittement trame numero 4
Envoi trame numero 5
Expiration du temporisateur sans reception d'acquittement
Re-envoi de la trame 5, tentative 1
Serveur: acquittement de la retransmission de la trame numero 5 recu
Envoi trame numero 6
Serveur: acquittement trame numero 6
Envoi trame numero 7
Serveur: acquittement trame numero 7
Fichier test.txt transfere avec succes

Deconnexion du serveur. Attente de la confirmation...
Serveur: confirmation de deconnexion. Au revoir Client /127.0.0.1:54342
connexion fermee
```

## Option 3 - Lister le contenu du repertoire courant du serveur

```text
Entrez votre option (1-4): 3
Vous avez choisi: 3

Entrez l'adresse IP du serveur: 127.0.0.1
Entrez le numero de port: 1500

Etablissement de connexion avec le serveur /127.0.0.1:1500
Serveur 127.0.0.1:1500 est maintenant connecte

Attente de confirmation du serveur...
Serveur: Connexion acceptee. Bienvenue Client /127.0.0.1:54346
Attente de reponse serveur

Reponse recue:
3 repertoire(s) et 2 fichier(s) dans le repertoire courant du serveur:
.classpath    (fichier)
.project      (fichier)
.settings     (repertoire)
bin           (repertoire)
src           (repertoire)

Envoi acquittement au serveur

Deconnexion du serveur. Attente de la confirmation...
Serveur: confirmation de deconnexion. Au revoir Client /127.0.0.1:54346
connexion fermee
```

## Option 4 - Quitter l'application

```text
Entrez votre option (1-4): 4
Vous avez choisi: 4
Le programme va quitter. Au revoir.
```