import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/*
 * ============================================================================
 * client.java
 * ----------------------------------------------------------------------------
 * Role:
 * - Afficher un menu console (options 1 a 4)
 * - Ouvrir une connexion TCP par option
 * - Transferer un fichier avec Stop-and-Wait
 * - Gerer les ACK, temporisateurs et retransmissions
 * ============================================================================
 */
/*
 * ============================================================================
 * Classe: client
 * ----------------------------------------------------------------------------
 * Classe principale cote client.
 * Cette classe pilote toutes les interactions utilisateur et reseau.
 * ============================================================================
 */
public class client {

    /* Temporisateur Stop-and-Wait (1000 ms) */
    private static final int DEFAULT_TIMEOUT_MS = 1000;
    /* Configuration serveur par defaut */
    private static final int DEFAULT_PORT = 1500;
    private static final String DEFAULT_HOST = "127.0.0.1";
    /* Simulation imposee: perte de l'ACK de la trame 5 cote client */
    private static boolean ack5LossSimulated = false;

    /*
     * -------------------------------------------------------------------------
    * Fonction principale
     * - Lit les arguments (host, port)
     * - Affiche la banniere
     * - Lance la boucle menu
     * -------------------------------------------------------------------------
     */
    public static void main(String[] args) {
        String defaultHost = DEFAULT_HOST;
        int defaultPort = DEFAULT_PORT;

        // Si l'utilisateur fournit host/port, on tente d'utiliser ces valeurs.
        if (args.length == 2) {
            // Tentative de resolution de l'adresse IP en argument.
            try {
                InetAddress parsedAddress = InetAddress.getByName(args[0]);
                defaultHost = parsedAddress.getHostAddress();
            } catch (UnknownHostException e) {
                System.out.println("adresse du serveur = " + DEFAULT_HOST + " (par defaut)");
            }

            // Tentative de lecture du port en argument.
            try {
                defaultPort = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.out.println("port du serveur = " + DEFAULT_PORT + " (par defaut)");
                defaultPort = DEFAULT_PORT;
            }
        }

        afficherBanniere();
        System.out.println("Serveur par defaut: " + defaultHost + ":" + defaultPort);
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8.name());

        // Boucle principale du menu client.
        while (true) {
            // Boucle interactive: une option du menu est traitee a la fois.
            afficherMenu();
            System.out.print("Entrez votre option (1-4): ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    testerConnexion(scanner, defaultHost, defaultPort);
                    break;
                case "2":
                    transfererFichier(scanner, defaultHost, defaultPort);
                    break;
                case "3":
                    listerRepertoire(scanner, defaultHost, defaultPort);
                    break;
                case "4":
                    System.out.println("[CLIENT] Le programme va quitter. Au revoir.");
                    return;
                default:
                    System.out.println("[CLIENT][ERREUR] Option invalide. Reessayez.");
            }
        }
    }

    /*
     * -------------------------------------------------------------------------
    * Fonction: afficherMenu
     * Role: afficher les 4 options du menu client.
     * -------------------------------------------------------------------------
     */
    private static void afficherMenu() {
        System.out.println("\n================ MENU CLIENT ================");
        System.out.println("1: Se connecter au serveur");
        System.out.println("2: Transferer un fichier au serveur");
        System.out.println("3: Lister le contenu du repertoire courant du serveur");
        System.out.println("4: Quitter l'application");
        System.out.println("=============================================");
    }

    /*
     * -------------------------------------------------------------------------
    * Fonction: afficherBanniere
     * Role: afficher l'entete visuelle du programme client.
     * -------------------------------------------------------------------------
     */
    private static void afficherBanniere() {
        System.out.println("\n\n*********************************");
        System.out.println("***********Client****************");
        System.out.println("*********************************\n");
    }

    /*
     * -------------------------------------------------------------------------
      * Option 1: test de connexion
      * Role:
      * - Ouvrir une connexion TCP
      * - Envoyer la commande "1"
      * - Afficher le message de bienvenue du serveur
      * - Fermer proprement la connexion
     * -------------------------------------------------------------------------
     */
    private static void testerConnexion(Scanner scanner, String defaultHost, int defaultPort) {
        String host = askHost(scanner, defaultHost);
        int port = askPort(scanner, defaultPort);

        // Tentative d'ouverture de session TCP pour l'option 1.
        try (
            Socket socket = new Socket(host, port);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            System.out.println("Vous avez choisi: 1");
            System.out.println("Etablissement de connexion vers \\ " + host + ":" + port + ", veuillez patienter...");
            System.out.println("Serveur " + host + ":" + port + " est maintenant connecte");
            out.println("1");
            System.out.println("[CLIENT] commande 1 choisie");

            System.out.println("Attente de confirmation du serveur...");
            String response = in.readLine();
            System.out.println("Serveur: " + response);

            fermerConnexion(out, in);
        } catch (IOException e) {
            System.out.println("[CLIENT][ERREUR] Echec de connexion: " + e.getMessage());
        }

        System.out.println("[CLIENT] Connexion fermee. Retour au menu.");
    }

    /*
     * -------------------------------------------------------------------------
      * Option 2: transfert Stop-and-Wait
      * Role:
      * - Envoyer la commande "2|source|destination"
      * - Envoyer chaque ligne du fichier comme une trame
      * - Attendre un ACK pour chaque trame
      * - Retransmettre en cas de timeout
     * Simulation obligatoire incluse:
     * - Perte de l'ACK de la trame 5 cote client
     * -------------------------------------------------------------------------
     */
    private static void transfererFichier(Scanner scanner, String defaultHost, int defaultPort) {
        String host = askHost(scanner, defaultHost);
        int port = askPort(scanner, defaultPort);

        System.out.print("Entrez le nom du fichier a transferer: ");
        String sourceName = scanner.nextLine().trim();
        File sourceFile = new File(sourceName);
        // Validation du fichier source avant de lancer le transfert.
        if (!sourceFile.exists() || !sourceFile.isFile()) {
            System.out.println("[CLIENT][ERREUR] Fichier introuvable: " + sourceFile.getAbsolutePath());
            return;
        }

        String destinationName = buildCopyName(sourceFile.getName());

        // Tentative d'ouverture de session TCP + fichier local pour l'upload.
        try (
            Socket socket = new Socket(host, port);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader fileReader = new BufferedReader(new InputStreamReader(new FileInputStream(sourceFile), StandardCharsets.UTF_8))
        ) {
            System.out.println("Vous avez choisi: 2");
            System.out.println("Etablissement de connexion vers \\ " + host + ":" + port + ", veuillez patienter...");
            System.out.println("Serveur " + host + ":" + port + " est maintenant connecte");
            out.println("2|" + sourceFile.getName() + "|" + destinationName);
            System.out.println("[CLIENT] commande 2 choisie");
            System.out.println("[CLIENT][UPLOAD] Commande envoyee: 2|" + sourceFile.getName() + "|" + destinationName);

            System.out.println("Attente de confirmation du serveur...");
            String welcome = in.readLine();
            System.out.println("Serveur: " + welcome);

            String ready = in.readLine();
            // Le serveur doit confirmer qu'il est pret a recevoir les trames.
            if (ready == null || !ready.startsWith("READY|")) {
                System.out.println("[CLIENT][ERREUR] Le serveur n'est pas pret pour l'upload.");
                return;
            }

            System.out.println();
            System.out.println("Entrez le nom du fichier a transferer: " + sourceFile.getName());
            System.out.println();
            System.out.println("Debut du transfert du fichier " + sourceFile.getName() + "...");

            int seq = 1;
            String line;
            // Lecture du fichier ligne par ligne: une ligne = une trame.
            while ((line = fileReader.readLine()) != null) {
                // Stop-and-Wait: la trame suivante est envoyee seulement apres ACK.
                boolean acked = false;
                int attempts = 0;
                boolean firstTransmission = true;

                // Boucle de retransmission tant que l'ACK n'est pas valide.
                while (!acked) {
                    String txFlag = firstTransmission ? "0" : "1";
                    envoyerTrame(out, seq, txFlag, line);
                    acked = attendreAcquittement(socket, in, seq, firstTransmission);

                    // Si pas d'ACK valide, on prepare une retransmission.
                    if (!acked) {
                        attempts++;
                        firstTransmission = false;
                        System.out.println("Re-envoi de la trame " + seq + ", tentative " + attempts);
                    }
                }

                seq++;
            }

            out.println("EOF");
            System.out.println("Fichier " + sourceFile.getName() + " transfere avec succes");

            socket.setSoTimeout(DEFAULT_TIMEOUT_MS);
            String eofAck = in.readLine();
            // Le serveur peut confirmer explicitement la fin de fichier.
            if (eofAck != null) {
                System.out.println();
                System.out.println("Deconnexion du serveur. Attente de la confirmation...");
                System.out.println("Serveur: " + eofAck);
            }

            fermerConnexion(out, in);

        } catch (IOException e) {
            System.out.println("[CLIENT][ERREUR] Echec transfert: " + e.getMessage());
        }

        System.out.println("[CLIENT] Connexion fermee. Retour au menu.");
    }

    /*
     * -------------------------------------------------------------------------
    * Fonction: envoyerTrame
     * Role: construire et envoyer une trame (flag 0/1 + payload).
     * -------------------------------------------------------------------------
     */
    private static void envoyerTrame(PrintWriter out, int seq, String txFlag, String payload) {
        String frame = txFlag + payload;
        out.println(frame);
        System.out.println("Envoi trame numero " + seq);
    }

    /*
     * Attend l'ACK associe a la trame envoyee.
     * Retourne true si l'ACK attendu est recu, false sinon.
     */
    private static boolean attendreAcquittement(Socket socket, BufferedReader in, int seq, boolean firstTransmission) throws IOException {
        // Phase d'attente d'acquittement avec temporisateur.
        try {
            socket.setSoTimeout(DEFAULT_TIMEOUT_MS);
            String ack = in.readLine();

            // Si la connexion est coupee, la trame est consideree non acquittee.
            if (ack == null) {
                throw new IOException("Connexion coupee pendant l'attente ACK.");
            }

            // Simulation imposee: on ignore la premiere reception de l'ACK de la trame 5.
            if (seq == 5 && !ack5LossSimulated && ackMatchesSequence(ack, seq)) {
                ack5LossSimulated = true;
                System.out.println("Expiration du temporisateur sans reception d'acquittement");
                return false;
            }

            // ACK attendu recu: la trame est validee.
            if (ackMatchesSequence(ack, seq)) {
                // Cas standard: premiere transmission de la trame.
                if (firstTransmission) {
                    System.out.println("Serveur: acquittement trame numero " + seq);
                } else {
                    System.out.println("Serveur: acquittement de la retransmission de la trame numero " + seq + " recu");
                }
                return true;
            }

            System.out.println("[CLIENT][UPLOAD] Message inattendu au lieu d'un ACK: " + ack);
            return false;
        } catch (SocketTimeoutException e) {
            System.out.println("Expiration du temporisateur sans reception d'acquittement");
            return false;
        }
    }

    /*
     * -------------------------------------------------------------------------
    * Fonction: ackMatchesSequence
     * Role: verifier si l'ACK recu correspond a la trame attendue.
     * -------------------------------------------------------------------------
     */
    private static boolean ackMatchesSequence(String ack, int seq) {
        return "ACK".equals(ack) || ("ACK|" + seq).equals(ack);
    }

    /*
     * -------------------------------------------------------------------------
     * Option 3: lister le repertoire courant du serveur
     * Role:
     * - Envoyer la commande "3"
     * - Recevoir les elements entre LIST_BEGIN et LIST_END
     * - Afficher un resume (repertoires/fichiers)
     * - Envoyer un ACK de fin de liste
     * -------------------------------------------------------------------------
     */
    private static void listerRepertoire(Scanner scanner, String defaultHost, int defaultPort) {
        String host = askHost(scanner, defaultHost);
        int port = askPort(scanner, defaultPort);

        // Tentative d'ouverture de session TCP pour l'option 3.
        try (
            Socket socket = new Socket(host, port);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            System.out.println("Vous avez choisi: 3");
            System.out.println("Etablissement de connexion vers \\ " + host + ":" + port + ", veuillez patienter...");
            System.out.println("Serveur " + host + ":" + port + " est maintenant connecte");
            out.println("3");
            System.out.println("[CLIENT] commande 3 choisie");
            System.out.println("Attente de confirmation du serveur...");

            String welcome = in.readLine();
            System.out.println("Serveur: " + welcome);

            String line;
            int directoryCount = 0;
            int fileCount = 0;
            List<String> entries = new ArrayList<String>();
            System.out.println("Attente de reponse serveur");
            System.out.println();
            System.out.println("Reponse recue:");
            // Lecture du flux de liste jusqu'au marqueur LIST_END.
            while ((line = in.readLine()) != null) {
                // Debut de liste: on ignore ce marqueur de protocole.
                if ("LIST_BEGIN".equals(line)) {
                    continue;
                }
                // Fin de liste: on sort de la boucle.
                if ("LIST_END".equals(line)) {
                    break;
                }

                // Traitement d'un element de repertoire au format ITEM|nom|type.
                if (line.startsWith("ITEM|")) {
                    String[] parts = line.split("\\|", 3);
                    // On verifie que le format recu est complet.
                    if (parts.length == 3) {
                        String name = parts[1];
                        String type = parts[2];
                        entries.add(name + "    (" + type + ")");
                        // Comptage des repertoires pour le resume final.
                        if ("repertoire".equals(type)) {
                            directoryCount++;
                        // Comptage des fichiers pour le resume final.
                        } else if ("fichier".equals(type)) {
                            fileCount++;
                        }
                    }
                }
            }

            System.out.println(directoryCount + " repertoire(s) et " + fileCount + " fichier(s) dans le repertoire courant du serveur:");
            for (String entry : entries) {
                System.out.println(entry);
            }

            out.println("LIST_ACK");
            System.out.println("Envoi acquittement au serveur");

            System.out.println();
            System.out.println("Deconnexion du serveur. Attente de la confirmation...");
            fermerConnexion(out, in);

        } catch (IOException e) {
            System.out.println("[CLIENT][ERREUR] Echec LIST: " + e.getMessage());
        }

        System.out.println("[CLIENT] Connexion fermee. Retour au menu.");
    }

    /*
     * -------------------------------------------------------------------------
    * Fonction: askHost
     * Role: lire l'adresse IP serveur (ou garder la valeur par defaut).
     * -------------------------------------------------------------------------
     */
    private static String askHost(Scanner scanner, String defaultHost) {
        System.out.print("Entrez l'adresse IP du serveur (defaut " + defaultHost + "): ");
        String value = scanner.nextLine().trim();
        return value.isEmpty() ? defaultHost : value;
    }

    /*
     * -------------------------------------------------------------------------
    * Fonction: askPort
     * Role: lire un port numerique valide (ou garder la valeur par defaut).
     * -------------------------------------------------------------------------
     */
    private static int askPort(Scanner scanner, int defaultPort) {
        // Boucle de saisie tant que le port n'est pas valide.
        while (true) {
            System.out.print("Entrez le numero de port (defaut " + defaultPort + "): ");
            String raw = scanner.nextLine().trim();
            // Entree vide: on garde le port par defaut.
            if (raw.isEmpty()) {
                return defaultPort;
            }
            // Tentative de conversion de la saisie en entier.
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("[CLIENT][ERREUR] Port invalide. Reessayez.");
            }
        }
    }

    /*
     * -------------------------------------------------------------------------
    * Fonction: buildCopyName
     * Role: construire le nom destination avec suffixe _cp.
     * -------------------------------------------------------------------------
     */
    private static String buildCopyName(String sourceName) {
        int dot = sourceName.lastIndexOf('.');
        // Si une extension existe, on insere _cp avant cette extension.
        if (dot > 0) {
            return sourceName.substring(0, dot) + "_cp" + sourceName.substring(dot);
        }
        return sourceName + "_cp";
    }

    /*
     * -------------------------------------------------------------------------
    * Fonction: fermerConnexion
     * Role: fermer proprement la session applicative (BYE + confirmation).
     * -------------------------------------------------------------------------
     */
    private static void fermerConnexion(PrintWriter out, BufferedReader in) throws IOException {
        out.println("BYE");
        String confirmation = in.readLine();
        System.out.println(confirmation);
        System.out.println("connexion fermee");
    }
}
