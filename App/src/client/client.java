import java.net.*;
import java.io.*;
import java.util.Scanner;

/*
 * Client FTP simplifie avec protocole Stop-and-Wait
 * Utilisation : lancer le client, saisir l'adresse et le port du serveur,
 * puis choisir une option du menu
 */
public class client {

    // Repertoire local de base pour les fichiers a transferer sur le serveur
    private static final String UPLOAD_DIRECTORY = "src/client";

    public static void main(String args[]) {

        String adresseParDefaut = "127.0.0.1";
        int portParDefaut = 1500;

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

        System.out.println("\n*** CLIENT FTP ***\n");

        Scanner sc = new Scanner(System.in);

        Socket socketClient = null;
        BufferedReader input = null;
        PrintWriter out = null;

        while (true) {

            System.out.println("******Bienvenue*******");
            System.out.println("Menu :");
            System.out.println("1 : Tester la connexion au serveur");
            System.out.println("2 : Transferer un fichier vers le serveur");
            System.out.println("3 : Lister le contenu du repertoire courant du serveur");
            System.out.println("4 : Quitter l'application");
            System.out.print("Entrez votre option (1-4): ");

            String choixSaisi = sc.nextLine().trim();
            int choix;
            String nomFichier = null;

            try {
                choix = Integer.parseInt(choixSaisi);
            } catch (NumberFormatException e) {
                System.out.println("Option invalide");
                continue;
            }

            if (choix < 1 || choix > 4) {
                System.out.println("Option invalide");
                continue;
            }

            System.out.println("Vous avez choisi: " + choix);
            // Quitter l'application
            if (choix == 4) {
                System.out.println("Le programme va quitter. Au revoir.");
                sc.close();
                break;
            }

            if (choix == 2) {
                System.out.print("Nom du fichier a transferer: ");
                nomFichier = sc.nextLine().trim();
                if (nomFichier.isEmpty()) nomFichier = "test.txt";
                System.out.println("Debut du transfert du fichier: " + nomFichier);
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
                System.out.println("Adresse serveur invalide.");
                continue;
            }

            System.out.print("Entrez le port du serveur (defaut: " + portParDefaut + "): ");
            String portSaisi = sc.nextLine().trim();
            int port = portParDefaut;
            if (!portSaisi.isEmpty()) {
                try {
                    port = Integer.parseInt(portSaisi);
                } catch (NumberFormatException e) {
                    System.out.println("Port invalide.");
                    continue;
                }
            }

            try {
                System.out.println("Etablissement de connexion avec le serveur");
                socketClient = new Socket(adresseServeur, port);
                input = new BufferedReader(new InputStreamReader(socketClient.getInputStream()));
                out = new PrintWriter(socketClient.getOutputStream(), true);

                System.out.println("[CLIENT] Connexion etablie a " + adresseServeur.getHostAddress() + ":" + port + ".");
                System.out.println("Attente de confirmation du serveur...");
                String welcome = input.readLine();
                if (welcome != null) {
                    System.out.println("[CLIENT] Message de bienvenue recu: " + welcome);
                }

                out.println(choix);

                switch (choix) {
                    // Commande 1: Test de connexion
                    case 1:
                        String reponse = input.readLine();
                        if (reponse != null) {
                            System.out.println("[CLIENT] Reponse serveur: " + reponse);
                        }
                        break;

                    // Commande 2: Transferer un fichier vers le serveur
                    case 2:
                        String pret = input.readLine();
                        System.out.println("[CLIENT] Reponse serveur: " + pret);

                        out.println(nomFichier);

                        System.out.println("[CLIENT] Nom du fichier de sortie cote serveur: " + input.readLine());

                        try (BufferedReader file = openUploadFile(nomFichier)) {

                            String ligne;
                            int cptTrame = 1;
                            boolean ack5Lost = false;

                            while ((ligne = file.readLine()) != null) {

                                boolean ackReceived = false;
                                boolean firstSend = true;

                                while (!ackReceived) {

                                    // Ajouter le bit de sequence (0 ou 1) au debut de la trame
                                    String trame = (firstSend ? "0" : "1") + ligne;
                                    firstSend = false;

                                    out.println(trame);
                                    System.out.println("Envoi Trame numero " + cptTrame);

                                    try {
                                        socketClient.setSoTimeout(1000);
                                        String acquittement = input.readLine();

                                        if (cptTrame == 5 && !ack5Lost) {
                                            System.out.println("[CLIENT] ACK 5 perdu (simulation).");
                                            System.out.println("Re-envoi de la trame 5");
                                            ack5Lost = true;
                                            continue;
                                        }

                                        System.out.println("[CLIENT] ACK recu: " + acquittement);
                                        ackReceived = true;

                                    } catch (SocketTimeoutException e) {
                                        System.out.println("Expiration du temporisateur sans reception d'acquittement");
                                        System.out.println("Re-envoi de la trame " + cptTrame);
                                    }
                                }

                                cptTrame++;
                            }

                            out.println("EOF");
                            System.out.println("[CLIENT] EOF envoye.");
                            System.out.println("Fichier transfere avec succes");
                        }
                        break;

                    // Commande 3: Liste des fichiers du repertoire courant du serveur
                    case 3:
                        System.out.println("[CLIENT] Attente de la reponse serveur...");
                        System.out.println("[CLIENT] Liste du repertoire courant du serveur:");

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
                                System.out.println("- " + ligne);
                            }
                        }

                        out.println("ACK_LIST");
                        System.out.println("[CLIENT] ACK_LIST envoye au serveur.");
                        break;

                    default:
                        break;
                }

            // Gestion des exceptions et fermeture des flux et de la socket
            } catch (Exception e) {
                System.out.println("Erreur: " + e);
            } finally {
                try {
                    if (input != null) {
                        input.close();
                    }
                } catch (IOException e) {
                    System.out.println("Erreur fermeture input: " + e);
                }

                if (out != null) {
                    out.close();
                }

                try {
                    if (socketClient != null && !socketClient.isClosed()) {
                        socketClient.close();
                    }
                } catch (IOException e) {
                    System.out.println("Erreur fermeture socket: " + e);
                }

                socketClient = null;
                input = null;
                out = null;
                System.out.println("connexion fermee");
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
