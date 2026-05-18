import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class client {

    private static final int DEFAULT_TIMEOUT_MS = 1000;
    private static final int DEFAULT_PORT = 1500;
    private static final String DEFAULT_HOST = "127.0.0.1";
    private static boolean ack5LossSimulated = false;

    public static void main(String[] args) {
        ServerConfig defaultConfig = buildServerConfig(args);

        afficherBanniere();
        System.out.println("Serveur par defaut: " + defaultConfig.host + ":" + defaultConfig.port);
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        while (true) {
            afficherMenu();
            System.out.print("Entrez votre option (1-4): ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    testerConnexion(scanner, defaultConfig);
                    break;
                case "2":
                    transfererFichier(scanner, defaultConfig);
                    break;
                case "3":
                    listerRepertoire(scanner, defaultConfig);
                    break;
                case "4":
                    System.out.println("[CLIENT] Le programme va quitter. Au revoir.");
                    return;
                default:
                    System.out.println("[CLIENT][ERREUR] Option invalide. Reessayez.");
            }
        }
    }

    private static void afficherMenu() {
        System.out.println("\n================ MENU CLIENT ================");
        System.out.println("1: Se connecter au serveur");
        System.out.println("2: Transferer un fichier au serveur");
        System.out.println("3: Lister le contenu du repertoire courant du serveur");
        System.out.println("4: Quitter l'application");
        System.out.println("=============================================");
    }

    private static void afficherBanniere() {
        System.out.println("\n\n*********************************");
        System.out.println("***********Client****************");
        System.out.println("*********************************\n");
    }

    /*
     * -------------------------------------------------------------------------
     * Option 1: test de connexion
     * -------------------------------------------------------------------------
     */
    private static void testerConnexion(Scanner scanner, ServerConfig defaultConfig) {
        ServerConfig target = askServerConfig(scanner, defaultConfig);

        try (
            Socket socket = new Socket(target.host, target.port);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            System.out.println("Vous avez choisi: 1");
            System.out.println("Etablissement de connexion vers \\ " + target.host + ":" + target.port + ", veuillez patienter...");
            System.out.println("Serveur " + target.host + ":" + target.port + " est maintenant connecte");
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
     * Simulation obligatoire incluse:
     * - Perte de l'ACK de la trame 5 cote client
     * -------------------------------------------------------------------------
     */
    private static void transfererFichier(Scanner scanner, ServerConfig defaultConfig) {
        ServerConfig target = askServerConfig(scanner, defaultConfig);

        System.out.print("Entrez le nom du fichier a transferer: ");
        String sourceName = scanner.nextLine().trim();
        File sourceFile = new File(sourceName);
        if (!sourceFile.exists() || !sourceFile.isFile()) {
            System.out.println("[CLIENT][ERREUR] Fichier introuvable: " + sourceFile.getAbsolutePath());
            return;
        }

        String destinationName = buildCopyName(sourceFile.getName());

        try (
            Socket socket = new Socket(target.host, target.port);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader fileReader = new BufferedReader(new FileReader(sourceFile, StandardCharsets.UTF_8))
        ) {
            System.out.println("Vous avez choisi: 2");
            System.out.println("Etablissement de connexion vers \\ " + target.host + ":" + target.port + ", veuillez patienter...");
            System.out.println("Serveur " + target.host + ":" + target.port + " est maintenant connecte");
            out.println("2|" + sourceFile.getName() + "|" + destinationName);
            System.out.println("[CLIENT] commande 2 choisie");
            System.out.println("[CLIENT][UPLOAD] Commande envoyee: 2|" + sourceFile.getName() + "|" + destinationName);

            System.out.println("Attente de confirmation du serveur...");
            String ready = in.readLine();
            if (ready == null || !ready.startsWith("READY|")) {
                System.out.println("[CLIENT][ERREUR] Le serveur n'est pas pret pour l'upload.");
                return;
            }

            System.out.println("Serveur: Connexion acceptee. Bienvenue Client " + socket.getLocalAddress().toString() + ":" + socket.getLocalPort());
            System.out.println();
            System.out.println("Entrez le nom du fichier a transferer: " + sourceFile.getName());
            System.out.println();
            System.out.println("Debut du transfert du fichier " + sourceFile.getName() + "...");

            int seq = 1;
            String line;
            while ((line = fileReader.readLine()) != null) {
                boolean acked = false;
                int attempts = 0;
                boolean firstTransmission = true;

                while (!acked) {
                    String txFlag = firstTransmission ? "0" : "1";
                    envoyerTrame(out, seq, txFlag, line);
                    acked = attendreAcquittement(socket, in, seq, firstTransmission);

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

    private static void envoyerTrame(PrintWriter out, int seq, String txFlag, String payload) {
        String frame = txFlag + payload;
        out.println(frame);
        System.out.println("Envoi trame numero " + seq);
    }

    private static boolean attendreAcquittement(Socket socket, BufferedReader in, int seq, boolean firstTransmission) throws IOException {
        try {
            socket.setSoTimeout(DEFAULT_TIMEOUT_MS);
            String ack = in.readLine();

            if (ack == null) {
                throw new IOException("Connexion coupee pendant l'attente ACK.");
            }

            if (seq == 5 && !ack5LossSimulated && ackMatchesSequence(ack, seq)) {
                ack5LossSimulated = true;
                System.out.println("Expiration du temporisateur sans reception d'acquittement");
                return false;
            }

            if (ackMatchesSequence(ack, seq)) {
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

    private static boolean ackMatchesSequence(String ack, int seq) {
        return "ACK".equals(ack) || ("ACK|" + seq).equals(ack);
    }

    /*
     * -------------------------------------------------------------------------
     * Option 3: lister le repertoire courant du serveur
     * -------------------------------------------------------------------------
     */
    private static void listerRepertoire(Scanner scanner, ServerConfig defaultConfig) {
        ServerConfig target = askServerConfig(scanner, defaultConfig);

        try (
            Socket socket = new Socket(target.host, target.port);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            System.out.println("Vous avez choisi: 3");
            System.out.println("Etablissement de connexion vers \\ " + target.host + ":" + target.port + ", veuillez patienter...");
            System.out.println("Serveur " + target.host + ":" + target.port + " est maintenant connecte");
            out.println("3");
            System.out.println("[CLIENT] commande 3 choisie");
            System.out.println("Attente de confirmation du serveur...");

            String line;
            System.out.println("Serveur: Connexion acceptee. Bienvenue Client " + socket.getLocalAddress().toString() + ":" + socket.getLocalPort());
            System.out.println("Attente de reponse serveur");
            System.out.println();
            System.out.println("Reponse recue:");
            while ((line = in.readLine()) != null) {
                if ("LIST_BEGIN".equals(line)) {
                    continue;
                }
                if ("LIST_END".equals(line)) {
                    break;
                }

                if (line.startsWith("ITEM|")) {
                    String[] parts = line.split("\\|", 3);
                    if (parts.length == 3) {
                        String name = parts[1];
                        String type = parts[2];
                        System.out.println(name + "    (" + type + ")");
                    }
                }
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

    private static ServerConfig askServerConfig(Scanner scanner, ServerConfig defaultConfig) {
        String host = askHost(scanner, defaultConfig.host);
        int port = askPort(scanner, defaultConfig.port);
        return new ServerConfig(host, port);
    }

    private static String askHost(Scanner scanner, String defaultHost) {
        System.out.print("Entrez l'adresse IP du serveur (defaut " + defaultHost + "): ");
        String value = scanner.nextLine().trim();
        return value.isEmpty() ? defaultHost : value;
    }

    private static int askPort(Scanner scanner, int defaultPort) {
        while (true) {
            System.out.print("Entrez le numero de port (defaut " + defaultPort + "): ");
            String raw = scanner.nextLine().trim();
            if (raw.isEmpty()) {
                return defaultPort;
            }
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("[CLIENT][ERREUR] Port invalide. Reessayez.");
            }
        }
    }

    private static ServerConfig buildServerConfig(String[] args) {
        String host = DEFAULT_HOST;
        int port = DEFAULT_PORT;

        if (args.length == 2) {
            try {
                InetAddress parsedAddress = InetAddress.getByName(args[0]);
                host = parsedAddress.getHostAddress();
            } catch (UnknownHostException e) {
                System.out.println("adresse du serveur = " + DEFAULT_HOST + " (par defaut)");
            }

            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.out.println("port du serveur = " + DEFAULT_PORT + " (par defaut)");
                port = DEFAULT_PORT;
            }
        }

        return new ServerConfig(host, port);
    }

    private static String buildCopyName(String sourceName) {
        int dot = sourceName.lastIndexOf('.');
        if (dot > 0) {
            return sourceName.substring(0, dot) + "_cp" + sourceName.substring(dot);
        }
        return sourceName + "_cp";
    }

    private static void fermerConnexion(PrintWriter out, BufferedReader in) throws IOException {
        out.println("BYE");
        String confirmation = in.readLine();
        System.out.println(confirmation);
        System.out.println("connexion fermee");
    }

    private static final class ServerConfig {
        private final String host;
        private final int port;

        private ServerConfig(String host, int port) {
            this.host = host;
            this.port = port;
        }
    }
}
