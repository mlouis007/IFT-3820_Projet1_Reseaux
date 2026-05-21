import java.net.*;
import java.io.*;
import java.util.Scanner;

/*
 * ==========================================================
 * CLIENT FTP SIMPLIFIE (STOP-AND-WAIT)
 * ==========================================================
 * Rôle :
 * - Menu utilisateur (1 à 4)
 * - Communication avec serveur TCP
 * - Upload fichier avec ACK + timeout
 * - Simulation perte ACK 5
 * ==========================================================
 */
// Classe client : gère le client FTP simplifié
public class client {

    // Méthode utilitaire : ouvre le fichier à uploader sur le serveur
    private static BufferedReader openUploadFile(String fileName) throws FileNotFoundException {
        File local = new File(fileName);
        if (local.exists() && local.isFile()) {
            return new BufferedReader(new FileReader(local));
        }

        File inSrc = new File("src", fileName);
        if (inSrc.exists() && inSrc.isFile()) {
            return new BufferedReader(new FileReader(inSrc));
        }

        throw new FileNotFoundException(fileName + " introuvable (essayes: ./" + fileName + " puis ./src/" + fileName + ")");
    }

    // Fonction principale : lance le client et gère le menu utilisateur
    public static void main(String args[]) {

        // Attribut : adresse IP du serveur
        String host = "localhost";
        // Attribut : port du serveur
        int port = 1500;

        System.out.println("\n*** CLIENT FTP ***\n");

        // Scanner pour la saisie utilisateur
        Scanner sc = new Scanner(System.in);

        // Permet de specifier IP et port du serveur
        if (args.length >= 2) {
            host = args[0];
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.out.println("Port invalide, utilisation du port par defaut 1500");
                port = 1500;
            }
        } else {
            System.out.print("Adresse IP du serveur (defaut: localhost): ");
            String hostInput = sc.nextLine().trim();
            if (!hostInput.isEmpty()) {
                host = hostInput;
            }

            System.out.print("Port du serveur (defaut: 1500): ");
            String portInput = sc.nextLine().trim();
            if (!portInput.isEmpty()) {
                try {
                    port = Integer.parseInt(portInput);
                } catch (NumberFormatException e) {
                    System.out.println("Port invalide, utilisation du port par defaut 1500");
                    port = 1500;
                }
            }
        }

        // MENU PRINCIPAL
        while (true) {

            System.out.println("\n1.Test  2.Upload  3.List  4.Quit");
            System.out.print("> ");

            String choix = sc.nextLine().trim();
            String fileName = null;

            if (!("1".equals(choix) || "2".equals(choix) || "3".equals(choix) || "4".equals(choix))) {
                System.out.println("Option invalide");
                continue;
            }

            if ("2".equals(choix)) {
                System.out.print("Nom du fichier a transferer (ex: test.txt): ");
                fileName = sc.nextLine().trim();
                if (fileName.isEmpty()) {
                    fileName = "test.txt";
                }
            }

            // Connexion et communication avec le serveur
            try (
                Socket socket = new Socket(host, port);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
            ) {
                System.out.println("[CLIENT] Connexion etablie vers " + host + ":" + port);

                String welcome = in.readLine();
                if (welcome != null) {
                    System.out.println("[SERVEUR] " + welcome);
                }

                out.println(choix);
                System.out.println("[CLIENT] Commande envoyee: " + choix);

                // Commande 1 : test de connexion
                if ("1".equals(choix)) {
                    String reponse = in.readLine();
                    System.out.println("[SERVEUR] " + reponse);
                }

                // Commande 2 : upload de fichier (stop & wait)
                else if ("2".equals(choix)) {

                    String ready = in.readLine();
                    if (!"READY".equals(ready)) {
                        System.out.println("Serveur non pret pour l'upload");
                        continue;
                    }
                    System.out.println("[SERVEUR] READY");

                    out.println(fileName);
                    System.out.println("[CLIENT] Nom de fichier envoye: " + fileName);

                    String targetFile = in.readLine();
                    if (targetFile != null) {
                        System.out.println("[SERVEUR] " + targetFile);
                    }

                    // Lecture et envoi du fichier ligne par ligne
                    try (BufferedReader file = openUploadFile(fileName)) {
                        String line;
                        int cptTrame = 1;
                        boolean ack5Lost = false;

                        // Lecture fichier ligne par ligne
                        while ((line = file.readLine()) != null) {

                            boolean ackReceived = false;
                            boolean firstSend = true;

                            // STOP & WAIT : attendre ACK ou timeout
                            while (!ackReceived) {

                                // 0 = premiere transmission, 1 = retransmission
                                String trame = (firstSend ? "0" : "1") + line;
                                firstSend = false;

                                out.println(trame);
                                System.out.println("[CLIENT] Trame " + cptTrame + " envoyee: " + trame);

                                try {
                                    // Temporisateur de 1000 ms pour attendre l'ACK
                                    socket.setSoTimeout(1000);
                                    String ack = in.readLine();

                                    // Simulation perte ACK 5
                                    if (("ACK|" + cptTrame).equals(ack) && cptTrame == 5 && !ack5Lost) {
                                        System.out.println("[CLIENT] ACK 5 PERDU (simulation)");
                                        ack5Lost = true;
                                        continue;
                                    }

                                    System.out.println("[CLIENT] ACK recu: " + ack);
                                    ackReceived = true;

                                } catch (SocketTimeoutException e) {
                                    System.out.println("[CLIENT] Timeout 1000 ms -> retransmission trame " + cptTrame);
                                }
                            }

                            cptTrame++;
                        }

                        out.println("EOF");
                        System.out.println("[CLIENT] Fin de fichier envoyee (EOF)");
                    }
                }

                // Commande 3 : liste des fichiers du serveur
                else if ("3".equals(choix)) {
                    String liste = in.readLine();
                    System.out.println("[CLIENT] Liste du repertoire courant du serveur:");

                    if (liste == null || liste.isEmpty()) {
                        System.out.println("(Aucun fichier)");
                    } else {
                        String[] fichiers = liste.split("\\t");
                        for (String f : fichiers) {
                            if (!f.isEmpty()) {
                                System.out.println(f);
                            }
                        }
                    }
                }

                // Commande 4 : quitter
                else if ("4".equals(choix)) {
                    System.out.println("Au revoir");
                    break;
                }

            } catch (Exception e) {
                System.out.println("Erreur: " + e);
            } finally {
                System.out.println("[CLIENT] Connexion fermee\n");
            }
        }
    }
}
