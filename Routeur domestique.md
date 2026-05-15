# Routeur domestique — Cisco Packet Tracer

## Objectifs pédagogiques

* Ajouter un routeur sans fil au réseau
* Configurer les options dans l’onglet **Setup** du routeur Linksys
* Configurer les options dans l’onglet **Administration** du routeur Linksys
* Ajouter une connectivité sans fil à un ordinateur et à un serveur
* Tester la connectivité réseau



---

# Tâche 1 — Préparation du réseau

## Étape 1 : Ouverture du fichier `.pkt`

* Complété

---

## Étape 2 : Test de fonctionnement

* Complété

---

## Étape 3 : Tableau récapitulatif

| Équipement    | Paramètre             | Valeur        |
| ------------- | --------------------- | ------------- |
| **Routeur**   | Adresse IP Fa0/1      | 172.17.10.1   |
|               | Masque de sous-réseau | 255.255.255.0 |
|               | Statut du port Fa0/1  | ON            |
| **PC Gauche** | Adresse IP            | 172.17.10.21  |
|               | Masque de sous-réseau | 255.255.255.0 |
|               | Passerelle par défaut | 172.17.10.1   |
| **PC Droit**  | Adresse IP            | 172.17.10.22  |
|               | Masque de sous-réseau | 255.255.255.0 |
|               | Passerelle par défaut | 172.17.10.1   |



---

# Tâche 2 — Ajout d’un routeur sans fil, d’un PC sans fil et d’un serveur

## Étape 1 : Ajout du routeur Linksys WRT300N

* Complété

---

## Étape 2 : Ajout d’un PC sans fil

### Modification de la carte réseau du PC

1. Cliquez sur le PC dans l’espace de travail.
2. Ouvrez l’onglet **Physical**.
3. Éteignez le PC à l’aide du bouton d’alimentation.
4. Retirez la carte réseau actuelle.
5. Ajoutez le module **WPC300N** (carte sans fil).
6. Rallumez le PC.

### Remarque

Le PC sans fil **PC0** reçoit automatiquement une adresse IP grâce au serveur DHCP activé sur le routeur sans fil.



---

## Étape 3 : Vérification de la connectivité entre PC0 et le routeur sans fil

### Commande utilisée

```bash
ping 192.168.0.1
```

### Résultat obtenu

```bash
Reply from 192.168.0.1: bytes=32 time=14ms TTL=255
Reply from 192.168.0.1: bytes=32 time=31ms TTL=255
Reply from 192.168.0.1: bytes=32 time=30ms TTL=255
Reply from 192.168.0.1: bytes=32 time=43ms TTL=255
```

### Vérification IP

```bash
ipconfig
```

### Adresse attribuée à PC0

| Paramètre  | Valeur        |
| ---------- | ------------- |
| Adresse IP | 192.168.0.102 |
| Masque     | 255.255.255.0 |
| Passerelle | 192.168.0.1   |

### Conclusion

La connectivité entre le PC sans fil et le routeur est fonctionnelle.



---

## Étape 4 : Ajout du serveur

### Connexion du serveur

1. Ajouter un périphérique **Server-PT**.
2. Connecter le serveur à l’interface **Ethernet1** du routeur Linksys avec un câble droit.

### Attribution d’adresse IP

Par défaut, le serveur utilise une configuration statique.

### Activation du DHCP

1. Ouvrir l’onglet **Config**.
2. Sélectionner **FastEthernet**.
3. Activer l’option **DHCP**.

### Adresse obtenue

| Paramètre  | Valeur        |
| ---------- | ------------- |
| Adresse IP | 192.168.0.103 |
| Masque     | 255.255.255.0 |
| Passerelle | 192.168.0.1   |

### Vérification

```bash
ipconfig
```

### Conclusion

Le serveur reçoit correctement une adresse IP du routeur sans fil via DHCP.



---

## Étape 5 : Vérification de la connectivité entre PC0 et le serveur

### Commande utilisée

```bash
ping 192.168.0.103
```

### Résultat

```bash
Reply from 192.168.0.103: bytes=32 time=14ms TTL=255
Reply from 192.168.0.103: bytes=32 time=31ms TTL=255
Reply from 192.168.0.103: bytes=32 time=30ms TTL=255
Reply from 192.168.0.103: bytes=32 time=43ms TTL=255
```

### Conclusion

La communication entre PC0 et le serveur est fonctionnelle.



---

## Étape 6 : Configuration du serveur HTTP

### Activation du service HTTP

1. Ouvrir le serveur.
2. Aller dans **Config > HTTP**.
3. Activer le service HTTP avec le bouton **ON**.

### Test HTTP via Telnet

```bash
telnet 192.168.0.103 80
```

### Réponse du serveur

```html
HTTP/1.1 200 OK
Content-Type: text/html

<html>
<head>
<title>Server HTTP</title>
</head>
<body>
<h1>Server HTTP</h1>
<p>Bienvenue sur le serveur HTTP de Cisco Packet Tracer !</p>
</body>
</html>
```

### Conclusion

Le serveur HTTP est opérationnel.



---

## Étape 7 : Accès Web au serveur depuis PC0

### Procédure

1. Ouvrir **Desktop > Web Browser** sur PC0.
2. Accéder à :

```text
http://192.168.0.103
```

### Résultat

La page Web du serveur s’affiche correctement.



---

# Tâche 3 — Configuration de l’administration du routeur Linksys

## Configuration du mot de passe

1. Ouvrir le routeur sans fil.
2. Aller dans **GUI > Administration**.
3. Modifier le mot de passe administrateur.

| Paramètre            | Valeur   |
| -------------------- | -------- |
| Nouveau mot de passe | cisco123 |

4. Cliquer sur **Save Settings**.



---

# Tâche 4 — Connexion du routeur sans fil au routeur principal

## Étape 1 : Connexion physique

* Connecter l’interface **Internet** du routeur Linksys à l’interface **Fa0/0** du routeur principal à l’aide d’un câble croisé.

* Complété

---

## Étape 2 : Configuration de Fa0/0 sur le routeur principal

| Paramètre  | Valeur        |
| ---------- | ------------- |
| Adresse IP | 200.200.20.1  |
| Masque     | 255.255.255.0 |
| Interface  | Activée       |



---

# Tâche 5 — Configuration du routeur Linksys

## Étape 1 : Définition du type de connexion Internet

### Configuration

Dans l’onglet **Setup** :

| Paramètre                | Valeur    |
| ------------------------ | --------- |
| Internet Connection Type | Static IP |

---

## Étape 2 : Configuration IP

| Paramètre             | Valeur        |
| --------------------- | ------------- |
| Adresse IP Internet   | 200.200.20.10 |
| Masque de sous-réseau | 255.255.255.0 |
| Passerelle par défaut | 200.200.20.1  |

### Remarque

Dans un réseau résidentiel ou PME, l’adresse IP Internet est généralement attribuée automatiquement par le FAI via DHCP.



---

# Tâche 6 — Vérification de la connectivité réseau

## Étape 1 : Communications sortantes depuis PC0 et le serveur

* Fonctionnelles

---

## Étape 2 : Communications entrantes vers le réseau sans fil

### Résultat

* Échec des communications

### Explication

Le réseau interne utilise des adresses IP privées :

* 192.168.0.0/24

Ces adresses ne sont pas accessibles directement depuis l’extérieur sans configuration supplémentaire.



---

# Tâche 7 — Accès externe au serveur Web

## Test initial

Depuis les ordinateurs Gauche ou Droit :

```text
http://200.200.20.10
```

### Résultat

```text
Host Name Unresolved
```

---

## Cause du problème

Le routeur sans fil ne redirige pas automatiquement les requêtes HTTP vers le serveur interne.

---

## Solution : Configuration du Port Forwarding

### Accès à l’interface du routeur

```text
http://192.168.0.1
```

### Configuration

Dans **Applications & Gaming / Port Forwarding** :

| Paramètre          | Valeur        |
| ------------------ | ------------- |
| Port               | 80            |
| Protocole          | HTTP          |
| Adresse IP interne | 192.168.0.103 |
| Activation         | Enable        |

### Sauvegarde

* Cliquer sur **Save Settings**

---

## Résultat final

Après la configuration de la redirection de port :

```text
http://200.200.20.10
```

Le serveur Web devient accessible depuis l’extérieur du réseau local.

