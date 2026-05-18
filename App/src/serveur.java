import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/*
 * ============================================================================
 * serveur.java
 * ----------------------------------------------------------------------------
 * Role:
 * - Ecouter en permanence sur un port TCP
 * - Traiter une commande client par connexion
 * - Gerer la reception de fichier en Stop-and-Wait
 * - Acquitter les trames et envoyer la liste de repertoire
 * ============================================================================
 */
/*
 * ============================================================================
 * Classe: serveur
 * ----------------------------------------------------------------------------
 * Classe principale cote serveur.
 * Cette classe ecoute les clients et traite une commande par connexion.
 * ============================================================================
 */
public class serveur {

    /* Port d'ecoute par defaut */
    private static final int DEFAULT_PORT = 1500;

    /*
     * -------------------------------------------------------------------------
    * Fonction principale
     * - Lit le port (optionnel)
     * - Cree le ServerSocket
     * - Lance la boucle d'acceptation des clients
     * -------------------------------------------------------------------------
     */
    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        System.out.println("\n\n*********************************");
        System.out.println("***********Serveur***************");
        System.out.println("*********************************\n");

        // Si un port est fourni en argument, on tente de l'utiliser.
        if (args.length == 1) {
            // Tentative de conversion du port texte vers entier.
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("port d'ecoute = 1500 (par defaut)");
                port = DEFAULT_PORT;
            }
        }

        System.out.println("Le serveur est en ecoute sur le port " + port);

        // Tentative d'ouverture du ServerSocket principal.
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            attendreConnexion(serverSocket);
        } catch (IOException e) {
            System.out.println("[SERVEUR][ERREUR] Arret du serveur: " + e.getMessage());
        }
    }

    /*
     * -------------------------------------------------------------------------
    * Fonction: attendreConnexion
     * Role: accepter les connexions clientes en boucle infinie.
     * -------------------------------------------------------------------------
     */
    private static void attendreConnexion(ServerSocket serverSocket) throws IOException {
        // Boucle serveur: accepte les clients un par un.
        while (true) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("Connexion par " + clientSocket.getInetAddress() + ":" + clientSocket.getPort() + " acceptee");
            traiterConnexion(clientSocket);
        }
    }

    /*
     * -------------------------------------------------------------------------
     * Gestion d'un client: une commande par connexion
      * Role:
      * - Lire la commande initiale (1, 2|..., 3)
      * - Executer l'option associee
      * - Attendre BYE puis confirmer la deconnexion
     * -------------------------------------------------------------------------
     */
    private static void traiterConnexion(Socket clientSocket) {
            // Tentative d'ouverture des flux reseau pour un client.
        try (
            Socket socket = clientSocket;
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            String commandLine = in.readLine();
                // Si aucune commande n'est recue, on ferme la connexion.
            if (commandLine == null || commandLine.trim().isEmpty()) {
                System.out.println("[SERVEUR] Commande vide. Fermeture connexion client.");
                return;
            }

            System.out.println("[SERVEUR] Commande recue: " + commandLine);
                // Option 1: test de connexion.
            if ("1".equals(commandLine)) {
                System.out.println("[SERVEUR] commande 1 choisie");
                out.println("Connexion reussie. Bienvenue !");
                }
                // Option 2: reception d'un fichier avec Stop-and-Wait.
                else if (commandLine.startsWith("2|")) {
                System.out.println("[SERVEUR] commande 2 choisie");
                out.println("Connexion reussie. Bienvenue !");
                recevoirFichier(commandLine, in, out);
                }
                // Option 3: envoi de la liste du repertoire serveur.
                else if ("3".equals(commandLine)) {
                System.out.println("[SERVEUR] commande 3 choisie");
                out.println("Connexion reussie. Bienvenue !");
                envoyerListeRepertoire(in, out);
            } else {
                out.println("ERROR|Commande non supportee");
                System.out.println("[SERVEUR] Commande non supportee.");
            }

            String disconnectMessage = in.readLine();
                // Le client termine la session applicative avec BYE.
            if ("BYE".equals(disconnectMessage)) {
                String confirmation = "confirmation de deconnexion. Au revoir Client " + socket.getRemoteSocketAddress();
                out.println(confirmation);
                System.out.println("[SERVEUR] " + confirmation);
            }

        } catch (IOException e) {
            System.out.println("[SERVEUR][ERREUR] Probleme pendant le traitement client: " + e.getMessage());
        } finally {
            System.out.println("[SERVEUR] Connexion client fermee. Retour en ecoute...");
        }
    }

    /*
     * -------------------------------------------------------------------------
     * Option 2: reception Stop-and-Wait
      * Role:
      * - Recevoir des trames 0/1 + payload
      * - Ecrire uniquement les nouvelles trames dans le fichier destination
      * - Envoyer ACK apres chaque trame valide
     * Simulation obligatoire incluse:
     * - Perte de la trame 2 cote serveur (premiere reception uniquement)
     * -------------------------------------------------------------------------
     */
    private static void recevoirFichier(String commandLine, BufferedReader in, PrintWriter out) throws IOException {
        String[] cmdParts = commandLine.split("\\|", 3);
        // Validation du format de commande 2.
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

        // Variables de controle Stop-and-Wait.
        boolean frame2LossSimulated = false;
        boolean waitingRetransmissionOfFrame2 = false;
        int expectedFrameNumber = 1;

        // Tentative d'ouverture du fichier destination.
        try (BufferedWriter fileWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(destinationFile), StandardCharsets.UTF_8))) {
            // Boucle de reception: une ligne reseau = une trame.
            while (true) {
                String line = in.readLine();
                // Si le client coupe la connexion, on arrete la reception.
                if (line == null) {
                    System.out.println("[SERVEUR][UPLOAD] Connexion fermee par le client avant EOF.");
                    break;
                }

                // EOF indique la fin du transfert de fichier.
                if ("EOF".equals(line)) {
                    System.out.println("[SERVEUR][UPLOAD] EOF recue.");
                    out.println("EOF_ACK");
                    System.out.println("[SERVEUR][UPLOAD] EOF_ACK envoye.");
                    break;
                }

                // Les lignes vides ne sont pas traitees comme trames utiles.
                if (line.isEmpty()) {
                    System.out.println("[SERVEUR][UPLOAD] Message inattendu: " + line);
                    continue;
                }

                char txFlag = line.charAt(0);
                // Validation du flag de transmission (0: premiere, 1: retransmission).
                if (txFlag != '0' && txFlag != '1') {
                    System.out.println("[SERVEUR][UPLOAD] Format de trame invalide.");
                    continue;
                }

                String payload = line.substring(1);
                System.out.println("[SERVEUR][UPLOAD] Trame recue: numero_attendu=" + expectedFrameNumber + ", flag=" + txFlag);

                // Simulation imposee: la premiere reception de la trame 2 est "perdue".
                if (expectedFrameNumber == 2 && !frame2LossSimulated && txFlag == '0') {
                    frame2LossSimulated = true;
                    waitingRetransmissionOfFrame2 = true;
                    System.out.println("[SERVEUR][SIMULATION] Perte de la trame 2 cote serveur (ACK non envoye).");
                    continue;
                }

                // Si une retransmission arrive hors contexte attendu, on renvoie l'ACK precedent.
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

    /*
     * -------------------------------------------------------------------------
    * Fonction: envoyerAcquittement
     * Role: envoyer un ACK normal ou un ACK retransmis.
     * -------------------------------------------------------------------------
     */
    private static void envoyerAcquittement(PrintWriter out, int seq, boolean retransmission) {
        out.println("ACK|" + seq);
        // Affichage specifique selon type d'ACK (normal ou retransmis).
        if (retransmission) {
            System.out.println("[SERVEUR][UPLOAD] ACK retransmis (frame=" + seq + ")");
        } else {
            System.out.println("[SERVEUR][UPLOAD] ACK envoye (frame=" + seq + ")");
        }
    }

    /*
     * -------------------------------------------------------------------------
     * Option 3: lister le repertoire courant du serveur
     * Role:
     * - Envoyer la liste des elements entre LIST_BEGIN et LIST_END
     * - Attendre un ACK de fin de liste provenant du client
     * -------------------------------------------------------------------------
     */
    private static void envoyerListeRepertoire(BufferedReader in, PrintWriter out) throws IOException {
        File currentDir = new File(".");
        File[] files = currentDir.listFiles();

        out.println("LIST_BEGIN");
        // Si le repertoire est lisible, on envoie tous ses elements.
        if (files != null) {
            for (File file : files) {
                String type = file.isDirectory() ? "repertoire" : "fichier";
                out.println("ITEM|" + file.getName() + "|" + type);
            }
        }
        out.println("LIST_END");

        System.out.println("[SERVEUR][LIST] Liste envoyee au client.");

        String ack = in.readLine();
        // Le client peut confirmer la bonne reception de la liste.
        if (ack != null) {
            System.out.println("[SERVEUR][LIST] Message client apres liste: " + ack);
        }
    }

}
