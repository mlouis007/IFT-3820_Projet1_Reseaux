import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class serveur {

    private static final int DEFAULT_PORT = 1500;

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        afficherBanniere();

        if (args.length == 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("port d'ecoute = 1500 (par defaut)");
                port = DEFAULT_PORT;
            }
        }

        System.out.println("Serveur en attente de clients sur le port " + port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            attendreConnexion(serverSocket);
        } catch (IOException e) {
            System.out.println("[SERVEUR][ERREUR] Arret du serveur: " + e.getMessage());
        }
    }

    private static void attendreConnexion(ServerSocket serverSocket) throws IOException {
        while (true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("nouvelle connexion acceptee " + clientSocket.getInetAddress() + ":" + clientSocket.getPort());
            traiterConnexion(clientSocket);
        }
    }

    private static void afficherBanniere() {
        System.out.println("\n\n*********************************");
        System.out.println("***********Serveur***************");
        System.out.println("*********************************\n");
    }

    /*
     * -------------------------------------------------------------------------
     * Gestion d'un client: une commande par connexion
     * -------------------------------------------------------------------------
     */
    private static void traiterConnexion(Socket clientSocket) {
        try (
            Socket socket = clientSocket;
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            String commandLine = in.readLine();
            if (commandLine == null || commandLine.isBlank()) {
                System.out.println("[SERVEUR] Commande vide. Fermeture connexion client.");
                return;
            }

            System.out.println("[SERVEUR] Commande recue: " + commandLine);
            traiterCommande(commandLine, in, out, socket);

            String disconnectMessage = in.readLine();
            if ("BYE".equals(disconnectMessage)) {
                String confirmation = "confirmation de deconnexion. Au revoir Client " + socket.getRemoteSocketAddress();
                out.println(confirmation);
                System.out.println("[SERVEUR] " + confirmation);
            }

        } catch (IOException e) {
            System.out.println("[SERVEUR][ERREUR] Probleme pendant le traitement client: " + e.getMessage());
        } finally {
            fermerConnexion();
        }
    }

    private static void traiterCommande(String commandLine, BufferedReader in, PrintWriter out, Socket socket) throws IOException {
        if ("1".equals(commandLine)) {
            System.out.println("[SERVEUR] commande 1 choisie");
            out.println("Connexion acceptee. Bienvenue Client " + socket.getRemoteSocketAddress());
            return;
        }

        if (commandLine.startsWith("2|")) {
            System.out.println("[SERVEUR] commande 2 choisie");
            recevoirFichier(commandLine, in, out);
            return;
        }

        if ("3".equals(commandLine)) {
            System.out.println("[SERVEUR] commande 3 choisie");
            envoyerListeRepertoire(in, out);
            return;
        }

        out.println("ERROR|Commande non supportee");
        System.out.println("[SERVEUR] Commande non supportee.");
    }

    /*
     * -------------------------------------------------------------------------
     * Option 2: reception Stop-and-Wait
     * Simulation obligatoire incluse:
     * - Perte de la trame 2 cote serveur (premiere reception uniquement)
     * -------------------------------------------------------------------------
     */
    private static void recevoirFichier(String commandLine, BufferedReader in, PrintWriter out) throws IOException {
        String[] cmdParts = commandLine.split("\\|", 3);
        if (cmdParts.length < 3) {
            out.println("ERROR|Commande 2 invalide");
            return;
        }

        String sourceName = cmdParts[1];
        String destinationName = cmdParts[2];
        File destinationFile = new File(destinationName);

        System.out.println("[SERVEUR][UPLOAD] Fichier source annonce: " + sourceName);
        System.out.println("[SERVEUR][UPLOAD] Fichier destination: " + destinationFile.getAbsolutePath());

        out.println("READY|" + destinationName);

        boolean frame2LossSimulated = false;
        boolean waitingRetransmissionOfFrame2 = false;
        int expectedFrameNumber = 1;

        try (BufferedWriter fileWriter = new BufferedWriter(new FileWriter(destinationFile, StandardCharsets.UTF_8))) {
            while (true) {
                String line = in.readLine();
                if (line == null) {
                    System.out.println("[SERVEUR][UPLOAD] Connexion fermee par le client avant EOF.");
                    break;
                }

                if ("EOF".equals(line)) {
                    System.out.println("[SERVEUR][UPLOAD] EOF recue.");
                    out.println("EOF_ACK");
                    System.out.println("[SERVEUR][UPLOAD] EOF_ACK envoye.");
                    break;
                }

                if (line.isEmpty()) {
                    System.out.println("[SERVEUR][UPLOAD] Message inattendu: " + line);
                    continue;
                }

                char txFlag = line.charAt(0);
                if (txFlag != '0' && txFlag != '1') {
                    System.out.println("[SERVEUR][UPLOAD] Format de trame invalide.");
                    continue;
                }

                String payload = line.substring(1);
                System.out.println("[SERVEUR][UPLOAD] Trame recue: numero_attendu=" + expectedFrameNumber + ", flag=" + txFlag);

                if (expectedFrameNumber == 2 && !frame2LossSimulated && txFlag == '0') {
                    frame2LossSimulated = true;
                    waitingRetransmissionOfFrame2 = true;
                    System.out.println("[SERVEUR][SIMULATION] Perte de la trame 2 cote serveur (ACK non envoye).");
                    continue;
                }

                if (txFlag == '1' && !waitingRetransmissionOfFrame2) {
                    System.out.println("[SERVEUR][UPLOAD] Trame duplicatee detectee -> ecriture ignoree.");
                    envoyerAcquittement(out, expectedFrameNumber - 1, true);
                    continue;
                }

                fileWriter.write(payload);
                fileWriter.newLine();
                fileWriter.flush();

                System.out.println("[SERVEUR][UPLOAD] Ecriture trame numero " + expectedFrameNumber + " terminee.");

                envoyerAcquittement(out, expectedFrameNumber, false);
                waitingRetransmissionOfFrame2 = false;
                expectedFrameNumber++;
            }
        }

        System.out.println("[SERVEUR][UPLOAD] Fin de communication. Fichier ferme.");
    }

    private static void envoyerAcquittement(PrintWriter out, int seq, boolean retransmission) {
        out.println("ACK|" + seq);
        if (retransmission) {
            System.out.println("[SERVEUR][UPLOAD] ACK retransmis (frame=" + seq + ")");
        } else {
            System.out.println("[SERVEUR][UPLOAD] ACK envoye (frame=" + seq + ")");
        }
    }

    /*
     * -------------------------------------------------------------------------
     * Option 3: lister le repertoire courant du serveur
     * -------------------------------------------------------------------------
     */
    private static void envoyerListeRepertoire(BufferedReader in, PrintWriter out) throws IOException {
        File currentDir = new File(".");
        File[] files = currentDir.listFiles();

        out.println("LIST_BEGIN");
        if (files != null) {
            for (File file : files) {
                String type = file.isDirectory() ? "repertoire" : "fichier";
                out.println("ITEM|" + file.getName() + "|" + type);
            }
        }
        out.println("LIST_END");

        System.out.println("[SERVEUR][LIST] Liste envoyee au client.");

        String ack = in.readLine();
        if (ack != null) {
            System.out.println("[SERVEUR][LIST] Message client apres liste: " + ack);
        }
    }

    private static void fermerConnexion() {
        System.out.println("[SERVEUR] Connexion client fermee. Retour en ecoute...");
    }
}
