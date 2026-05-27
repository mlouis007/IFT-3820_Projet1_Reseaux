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
    private static final String UPLOAD_DIRECTORY = "/App/src/client";

    public static void main(String args[]) {

        // Initialisation des parametres reseau du client
        final String adresseParDefaut = "127.0.0.1";
        InetAddress adresseCourante;
        int port = 1500;

        System.out.println("\n*** CLIENT FTP ***\n");

        // Scanner pour la saisie utilisateur
        Scanner sc = new Scanner(System.in);

        // Variables de connexion et d'echange avec le serveur
        Socket socketClient = null;
        BufferedReader input = null;
        PrintWriter out = null;
        boolean connecte = false;

        // Initialisation de l'adresse locale par defaut
        try {
            adresseCourante = InetAddress.getByName(adresseParDefaut);
        } catch (UnknownHostException e) {
            System.out.println("Erreur: adresse locale introuvable.");
            return;
        }

        // Configuration initiale de l'adresse et du port a partir des arguments
        if (args.length >= 2) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                port = 1500;
            }

            try {
                adresseCourante = InetAddress.getByName(args[0]);
            } catch (UnknownHostException e) {
                System.out.println("Adresse serveur invalide. Utilisation de l'adresse par defaut.");
            }
        }

        // Boucle principale de gestion du menu client
        while (true) {

            System.out.println("******Bienvenue*******");
            System.out.println("Menu :");
            System.out.println("1 : Tester la connexion au serveur");
            System.out.println("2 : Transferer un fichier vers le serveur");
            System.out.println("3 : Lister le contenu du repertoire courant du serveur");
            System.out.println("4 : Quitter l'application");
            System.out.print("Entrez votre option (1-4): ");

            String choix = sc.nextLine().trim();
            String fileName = null;

            System.out.println("Vous avez choisi: " + choix);

            // Validation de l'option saisie
            if (!("1".equals(choix) || "2".equals(choix) || "3".equals(choix) || "4".equals(choix))) {
                System.out.println("Option invalide");
                continue;
            }


            // Option 4 : quitter
            // Fermeture propre de la connexion avant l'arret du client
            if ("4".equals(choix)) {
                try {
                    if (socketClient != null && !socketClient.isClosed()) {
                        socketClient.close();
                    }
                } catch (IOException e) {
                    System.out.println("Erreur lors de la fermeture de la connexion: " + e);
                }

                System.out.println("Le programme va quitter. Au revoir.");
                break;
            }

            // Verification prealable de la connexion pour les options 2 et 3
            if (("2".equals(choix) || "3".equals(choix)) && !connecte) {
                System.out.println("Veuillez d'abord vous connecter au serveur.");
                continue;
            }

            // Option 1 : connexion
            // Saisie ou mise a jour des parametres de connexion
            if ("1".equals(choix)) {
                System.out.print("Entrez l'adresse IP du serveur (defaut: " + adresseParDefaut + "): ");
                String inputHost = sc.nextLine().trim();
                if (!inputHost.isEmpty()) {
                    try {
                        adresseCourante = InetAddress.getByName(inputHost);
                    } catch (UnknownHostException e) {
                        System.out.println("Adresse serveur invalide. Conservation de l'adresse actuelle.");
                    }
                }

                System.out.print("Entrez le port du serveur (defaut: " + port + "): ");
                String inputPort = sc.nextLine().trim();
                if (!inputPort.isEmpty()) {
                    try {
                        port = Integer.parseInt(inputPort);
                    } catch (NumberFormatException e) {
                        System.out.println("Port invalide. Utilisation du port " + port + ".");
                    }
                }
            }

            // Option 2 : transfert
            // Selection du fichier a envoyer au serveur
            if ("2".equals(choix)) {
                System.out.print("Nom du fichier a transferer: ");
                fileName = sc.nextLine().trim();
                if (fileName.isEmpty()) fileName = "test.txt";
                System.out.println("Debut du transfert du fichier: " + fileName);
            }

            // Execution de l'option selectionnee
            try {

                // Option 1 : connexion
                // Etablissement de la connexion et initialisation des flux d'echange
                if ("1".equals(choix)) {
                    if (socketClient != null && !socketClient.isClosed()) {
                        socketClient.close();
                    }

                    socketClient = new Socket(adresseCourante, port);
                    input = new BufferedReader(new InputStreamReader(socketClient.getInputStream()));
                    out = new PrintWriter(socketClient.getOutputStream(), true);
                    connecte = true;

                    System.out.println("[CLIENT] Etablissement de la connexion a " + adresseCourante.getHostAddress() + ":" + port + "...");
                    System.out.println("[CLIENT] Connexion etablie.");
                    System.out.println("[CLIENT] Adresse distante : " + socketClient.getInetAddress().getHostAddress());
                    System.out.println("[CLIENT] Port distant : " + socketClient.getPort());
                    System.out.println("[CLIENT] Socket distante : " + socketClient.getRemoteSocketAddress());
                    System.out.println("[CLIENT] Attente de confirmation du serveur...");

                    String welcome = input.readLine();
                    if (welcome != null) System.out.println("[CLIENT] Message de bienvenue recu: " + welcome);
                }

                // Transmission de l'option au serveur pour les traitements deja connectes
                if (!"1".equals(choix)) {
                    out.println(choix);
                }

                // Option 2 : transfert
                // Envoi du fichier avec Stop-and-Wait
                if ("2".equals(choix)) {

                    String ready = input.readLine();
                    System.out.println("[CLIENT] Reponse serveur: " + ready);

                    out.println(fileName);

                    System.out.println("[CLIENT] Nom du fichier de sortie cote serveur: " + input.readLine());

                    try (BufferedReader file = openUploadFile(fileName)) {

                        String line;
                        int cptTrame = 1;
                        boolean ack5Lost = false;

                        // Stop-and-Wait : envoi ligne par ligne
                        while ((line = file.readLine()) != null) {

                            boolean ackReceived = false;
                            boolean firstSend = true;

                            // Tant que l'ACK n'est pas recu, on retransmet la trame
                            while (!ackReceived) {

                                String trame = (firstSend ? "0" : "1") + line;
                                firstSend = false;

                                out.println(trame);
                                System.out.println("[CLIENT] Trame " + cptTrame + " envoyee: " + trame);

                                try {
                                    socketClient.setSoTimeout(1000);
                                    String ack = input.readLine();

                                    // ACK / retransmission : perte simulee de l'ACK 5
                                    if (cptTrame == 5 && !ack5Lost) {
                                        System.out.println("[CLIENT] ACK 5 perdu (simulation).");
                                        System.out.println("[CLIENT] Retransmission de la trame 5.");
                                        ack5Lost = true;
                                        continue;
                                    }

                                    System.out.println("[CLIENT] ACK recu: " + ack);
                                    ackReceived = true;

                                } catch (SocketTimeoutException e) {
                                    System.out.println("[CLIENT] Temporisateur expire pour la trame " + cptTrame + ".");
                                    System.out.println("[CLIENT] Retransmission de la trame " + cptTrame + ".");
                                }
                            }

                            cptTrame++;
                        }

                        out.println("EOF");
                        System.out.println("[CLIENT] EOF envoye.");
                        System.out.println("[CLIENT] Transfert termine avec succes.");
                    }
                }

                // Option 3 : listing
                // Recuperation et affichage du contenu du repertoire courant du serveur
                else if ("3".equals(choix)) {
                    System.out.println("[CLIENT] Attente de la reponse serveur...");
                    String rawList = input.readLine();
                    System.out.println("[CLIENT] Liste du repertoire courant du serveur:");

                    if (rawList == null || rawList.trim().isEmpty()) {
                        System.out.println("- (Aucun fichier)");
                    } else {
                        String[] items = rawList.split("\\t");
                        for (String item : items) {
                            if (!item.trim().isEmpty()) {
                                System.out.println("- " + item);
                            }
                        }
                    }

                    out.println("ACK_LIST");
                    System.out.println("[CLIENT] Acquittement envoye au serveur.");
                }

            // Gestion des erreurs reseau et reinitialisation de l'etat de connexion
            } catch (Exception e) {
                connecte = false;
                try {
                    if (socketClient != null && !socketClient.isClosed()) {
                        socketClient.close();
                    }
                } catch (IOException closeException) {
                    System.out.println("Erreur lors de la fermeture de la connexion: " + closeException);
                }
                socketClient = null;
                input = null;
                out = null;
                System.out.println("Erreur: " + e);
            }
        }
    }

    // Ouverture du fichier local a transferer
    private static BufferedReader openUploadFile(String fileName) throws FileNotFoundException {
        File dossierClient = new File(UPLOAD_DIRECTORY);
        File fichierUpload = new File(dossierClient, fileName);
        if (fichierUpload.exists() && fichierUpload.isFile()) {
            return new BufferedReader(new FileReader(fichierUpload));
        }

        throw new FileNotFoundException(fichierUpload.getPath() + " introuvable");
    }
}
