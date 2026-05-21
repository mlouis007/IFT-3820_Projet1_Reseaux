import java.net.*;
import java.io.*;
import java.util.Scanner;

/*
 * CLIENT FTP SIMPLIFIE (STOP-AND-WAIT)
 * Utilisation : lancer le client, saisir l'adresse et le port du serveur,
 * puis choisir une option du menu.
 */
public class client {

    public static void main(String args[]) {

        // Variables reseau du client.
        InetAddress adresse;
        int port = 1500;

        System.out.println("\n*** CLIENT FTP ***\n");

        Scanner sc = new Scanner(System.in);

        try {
            adresse = InetAddress.getByName("localhost");
        } catch (UnknownHostException e) {
            System.out.println("Erreur: adresse locale introuvable.");
            return;
        }

        // Configuration adresse/port.
        if (args.length >= 2) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                port = 1500;
            }

            try {
                adresse = InetAddress.getByName(args[0]);
            } catch (UnknownHostException e) {
                System.out.println("Adresse serveur invalide. Utilisation de l'adresse par defaut.");
            }
        }

        // Menu principal du client.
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

            if (!("1".equals(choix) || "2".equals(choix) || "3".equals(choix) || "4".equals(choix))) {
                System.out.println("Option invalide");
                continue;
            }


            // Option 4 : quitter.
            if ("4".equals(choix)) {
                System.out.println("Le programme va quitter. Au revoir.");
                break;
            }

            System.out.print("Entrez l'adresse IP du serveur (defaut: " + adresse.getHostAddress() + "): ");
            String inputHost = sc.nextLine().trim();
            if (!inputHost.isEmpty()) {
                try {
                    adresse = InetAddress.getByName(inputHost);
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

            // Option 2 : saisir le fichier a transferer.
            if ("2".equals(choix)) {
                System.out.print("Nom du fichier a transferer: ");
                fileName = sc.nextLine().trim();
                if (fileName.isEmpty()) fileName = "test.txt";
                System.out.println("Debut du transfert du fichier: " + fileName);
            }

            // Connexion au serveur et creation des flux.
            try (
                Socket socketClient = new Socket(adresse, port);
                BufferedReader input = new BufferedReader(new InputStreamReader(socketClient.getInputStream()));
                PrintWriter out = new PrintWriter(socketClient.getOutputStream(), true)
            ) {

                System.out.println("[CLIENT] Etablissement de la connexion a " + adresse.getHostAddress() + ":" + port + "...");
                System.out.println("[CLIENT] Connexion etablie.");
                System.out.println("[CLIENT] Adresse distante : " + socketClient.getInetAddress().getHostAddress());
                System.out.println("[CLIENT] Port distant : " + socketClient.getPort());
                System.out.println("[CLIENT] Socket distante : " + socketClient.getRemoteSocketAddress());
                System.out.println("[CLIENT] Attente de confirmation du serveur...");

                String welcome = input.readLine();
                if (welcome != null) System.out.println("[CLIENT] Message de bienvenue recu: " + welcome);

                out.println(choix);

                // Option 1 : tester la connexion.
                if ("1".equals(choix)) {
                    System.out.println("[CLIENT] Test de connexion en cours...");
                    System.out.println("[SERVEUR] " + input.readLine());
                }

                // Option 2 : transferer un fichier.
                else if ("2".equals(choix)) {

                    String ready = input.readLine();
                    System.out.println("[CLIENT] Reponse serveur: " + ready);

                    out.println(fileName);

                    System.out.println("[CLIENT] Nom du fichier de sortie cote serveur: " + input.readLine());

                    try (BufferedReader file = openUploadFile(fileName)) {

                        String line;
                        int cptTrame = 1;
                        boolean ack5Lost = false;

                        // Stop-and-Wait : envoi ligne par ligne.
                        while ((line = file.readLine()) != null) {

                            boolean ackReceived = false;
                            boolean firstSend = true;

                            while (!ackReceived) {

                                String trame = (firstSend ? "0" : "1") + line;
                                firstSend = false;

                                out.println(trame);
                                System.out.println("[CLIENT] Trame " + cptTrame + " envoyee: " + trame);

                                try {
                                    socketClient.setSoTimeout(1000);
                                    String ack = input.readLine();

                                    // ACK / retransmission : perte simulee de l'ACK 5.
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

                // Option 3 : lister le repertoire courant.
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

            } catch (Exception e) {
                System.out.println("Erreur: " + e);
            } finally {
                System.out.println("[CLIENT] Deconnexion du serveur...");
                System.out.println("[CLIENT] Deconnexion confirmee.\n");
            }
        }
    }

    // Ouvrir le fichier a transferer.
    private static BufferedReader openUploadFile(String fileName) throws FileNotFoundException {
        File local = new File(fileName);
        if (local.exists() && local.isFile()) {
            return new BufferedReader(new FileReader(local));
        }

        File inSrc = new File("src", fileName);
        if (inSrc.exists() && inSrc.isFile()) {
            return new BufferedReader(new FileReader(inSrc));
        }

        throw new FileNotFoundException(fileName + " introuvable");
    }
}
