import java.net.*;
import java.io.*;
import java.util.Scanner;

/**  client
 **  Compilation client:
 **  javac -d bin src/client/client.java
 **
 **  Utilisation:
 **  Lancer l'application avec la commande:
 **  java -cp bin client <adresse_ip_serveur> <port_destination>
 **  Choisir ensuite une option du menu et valider avec Entree.
 **  Quitter l'application en choisissant l'option 4.
 **/
public class client {

    // Repertoire local de base pour les fichiers a transferer sur le serveur
    private static final String UPLOAD_DIRECTORY = "src/client";

    public static void main(String args[]) {

        // Port et adresse par defaut si non fournis en argument
        String adresseParDefaut = "127.0.0.1";
        int portParDefaut = 1500;

        // si l'adresse IP du serveur et le port sont fournis en argument, on les utilise
        if (args.length >= 1 && args[0] != null && !args[0].trim().isEmpty()) {
            adresseParDefaut = args[0].trim();
        }
        if (args.length >= 2) {
            try {
                int portArg = Integer.parseInt(args[1].trim());
                if (portArg >= 1 && portArg <= 65535) {
                    portParDefaut = portArg;
                }
            } catch (NumberFormatException e) {
                portParDefaut = 1500;
            }
        }

        System.out.println("[CLIENT] *** CLIENT FTP ***");

        // initialisation du scanner pour la lecture des commandes utilisateur
        Scanner sc = new Scanner(System.in);

        // socket
        Socket socketClient = null;

        // input-output
        BufferedReader input = null;
        PrintWriter out = null;

        // boucle principale : affichage du menu et traitement des commandes
        while (true) {

            System.out.println("[CLIENT] ******Bienvenue*******");
            System.out.println("[CLIENT] Menu :");
            System.out.println("[CLIENT] 1 : Tester la connexion au serveur");
            System.out.println("[CLIENT] 2 : Transferer un fichier vers le serveur");
            System.out.println("[CLIENT] 3 : Lister le contenu du repertoire courant du serveur");
            System.out.println("[CLIENT] 4 : Quitter l'application");
            System.out.print("Entrez votre option (1-4): ");

            String choixSaisi = sc.nextLine().trim();
            int choix;
            String nomFichier = null;

            // lecture et validation de la commande utilisateur
            try {
                choix = Integer.parseInt(choixSaisi);
            } catch (NumberFormatException e) {
                System.out.println("[CLIENT] Option invalide.");
                continue;
            }

            if (choix < 1 || choix > 4) {
                System.out.println("[CLIENT] Option invalide.");
                continue;
            }

            System.out.println("[CLIENT] Vous avez choisi: " + choix);
            if (choix == 1) {
                System.out.println("[CLIENT] Option 1");
            } else if (choix == 2) {
                System.out.println("[CLIENT] Option 2");
            } else if (choix == 3) {
                System.out.println("[CLIENT] Option 3");
            } else if (choix == 4) {
                System.out.println("[CLIENT] Option 4");
            }
            // Quitter l'application
            if (choix == 4) {
                System.out.println("[CLIENT] Le programme va quitter. Au revoir !");
                sc.close();
                break;
            }

            if (choix == 2) {
                System.out.print("Entrez le nom du fichier a transferer: ");
                nomFichier = sc.nextLine().trim();
                if (nomFichier.isEmpty()) nomFichier = "test.txt";
                System.out.println("[CLIENT] Debut du transfert du fichier " + nomFichier + "...");
            }

            System.out.print("Entrez l'adresse IP du serveur (defaut: " + adresseParDefaut + "): ");
            String adresseSaisie = sc.nextLine().trim();
            if (adresseSaisie.isEmpty()) {
                adresseSaisie = adresseParDefaut;
            }

            InetAddress adresseServeur;
            try {
                adresseServeur = InetAddress.getByName(adresseSaisie);
            } catch (UnknownHostException e) {
                System.out.println("[CLIENT] Adresse serveur invalide.");
                continue;
            }

            System.out.print("Entrez le port du serveur (defaut: " + portParDefaut + "): ");
            String portSaisi = sc.nextLine().trim();
            int port = portParDefaut;
            if (!portSaisi.isEmpty()) {
                try {
                    port = Integer.parseInt(portSaisi);
                } catch (NumberFormatException e) {
                    System.out.println("[CLIENT] Port invalide.");
                    continue;
                }
            }

            // connexion au serveur et initialisation des flux de communication
            try {
                System.out.println("[CLIENT] Etablissement de connexion avec le serveur " + adresseServeur.getHostAddress() + ":" + port);
                socketClient = new Socket(adresseServeur, port);
                input = new BufferedReader(new InputStreamReader(socketClient.getInputStream()));
                out = new PrintWriter(socketClient.getOutputStream(), true);

                System.out.println("[CLIENT] Attente de confirmation du serveur...");
                String welcome = input.readLine();
                if (welcome != null) {
                    System.out.println("[CLIENT] Connexion reussie. " + welcome);
                }

                out.println(choix);

                // traitement de la commande choisie
                switch (choix) {
                    // Commande 1: Test de connexion
                    case 1:
                        String reponse = input.readLine();
                        if (reponse != null) {
                            System.out.println("[CLIENT] Reponse serveur : " + reponse);
                        }
                        break;

                    // Commande 2: Transferer un fichier vers le serveur
                    case 2:
                        String pret = input.readLine();
                        System.out.println("[CLIENT] Reponse serveur : " + pret);

                        out.println(nomFichier);

                        System.out.println("[CLIENT] Nom du fichier de sortie cote serveur : " + input.readLine());

                        try (BufferedReader file = openUploadFile(nomFichier)) {

                            String ligne;
                            int cptTrame = 1;
                            boolean ack5Lost = false;

                            while ((ligne = file.readLine()) != null) {

                                boolean ackReceived = false;
                                boolean firstSend = true;
                                int tentativeRetransmission = 0;

                                while (!ackReceived) {

                                    // Ajouter le bit de sequence (0 ou 1) au debut de la trame
                                    String trame = (firstSend ? "0" : "1") + ligne;
                                    firstSend = false;

                                    out.println(trame);
                                    System.out.println("[CLIENT] Envoi Trame numero " + cptTrame);

                                    try {
                                        socketClient.setSoTimeout(1000);
                                        String acquittement = input.readLine();

                                        if (cptTrame == 5 && !ack5Lost) {
                                            tentativeRetransmission++;
                                            System.out.println("[CLIENT] Expiration du temporisateur sans reception d'acquittement.");
                                            System.out.println("[CLIENT] Re-envoi de la trame " + cptTrame + ", tentative " + tentativeRetransmission + ".");
                                            ack5Lost = true;
                                            continue;
                                        }

                                        System.out.println("[CLIENT] ACK recu : " + acquittement);
                                        ackReceived = true;

                                    } catch (SocketTimeoutException e) {
                                        tentativeRetransmission++;
                                        System.out.println("[CLIENT] Expiration du temporisateur sans reception d'acquittement.");
                                        System.out.println("[CLIENT] Re-envoi de la trame " + cptTrame + ", tentative " + tentativeRetransmission + ".");
                                    }
                                }

                                cptTrame++;
                            }

                            out.println("EOF");
                            System.out.println("[CLIENT] Fichier " + nomFichier + " transfere avec succes.");
                        }
                        break;

                    // Commande 3: Liste des fichiers du repertoire courant du serveur
                    case 3:
                        System.out.println("[CLIENT] Attente de reponse serveur...");
                        System.out.println("[CLIENT] Reponse recue :");

                        StringBuilder lignesListe = new StringBuilder();
                        int nbRepertoires = 0;
                        int nbFichiers = 0;

                        while (true) {
                            String ligne = input.readLine();
                            if (ligne == null) {
                                System.out.println("[CLIENT] Connexion interrompue avant LIST_END.");
                                break;
                            }
                            if ("LIST_END".equals(ligne)) {
                                break;
                            }
                            if (!ligne.trim().isEmpty()) {
                                lignesListe.append(ligne).append("\n");
                                if (ligne.endsWith("(repertoire)")) {
                                    nbRepertoires++;
                                } else if (ligne.endsWith("(fichier)")) {
                                    nbFichiers++;
                                }
                            }
                        }

                        System.out.println("[CLIENT] " + nbRepertoires + " repertoire(s) et " + nbFichiers + " fichier(s) dans le repertoire courant du serveur :");
                        String[] lignes = lignesListe.toString().split("\\n");
                        for (String ligneListe : lignes) {
                            if (!ligneListe.trim().isEmpty()) {
                                System.out.println("[CLIENT] " + ligneListe);
                            }
                        }

                        out.println("ACK_LIST");
                        System.out.println("[CLIENT] Envoi acquittement au serveur.");
                        break;

                    default:
                        break;
                }

            // Gestion des exceptions et fermeture des flux et de la socket
            } catch (Exception e) {
                System.out.println("[CLIENT] Erreur: " + e);
            } finally {
                // fermeture de la connexion et reinitialisation des flux
                try {
                    if (input != null) {
                        input.close();
                    }
                } catch (IOException e) {
                    System.out.println("[CLIENT] Erreur fermeture input: " + e);
                }

                if (out != null) {
                    out.close();
                }

                try {
                    if (socketClient != null && !socketClient.isClosed()) {
                        socketClient.close();
                    }
                } catch (IOException e) {
                    System.out.println("[CLIENT] Erreur fermeture socket: " + e);
                }

                socketClient = null;
                input = null;
                out = null;
                System.out.println("[CLIENT] Connexion fermee.");
            }
        }
    }

    // Ouverture du fichier local a transferer
    private static BufferedReader openUploadFile(String nomFichier) throws FileNotFoundException {
        File dossierClient = new File(UPLOAD_DIRECTORY);
        File fichierUpload = new File(dossierClient, nomFichier);
        if (fichierUpload.exists() && fichierUpload.isFile()) {
            return new BufferedReader(new FileReader(fichierUpload));
        }

        throw new FileNotFoundException(fichierUpload.getPath() + " introuvable");
    }
}
