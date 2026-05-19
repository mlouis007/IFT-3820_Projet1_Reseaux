import java.net.*;
import java.io.*;
import java.io.File;

/*
 * ==========================================================
 * SERVEUR FTP SIMPLIFIE (STOP-AND-WAIT)
 * ==========================================================
 * Rôle :
 * - Accepter un client TCP
 * - Traiter 3 commandes :
 *      1 → test connexion
 *      2 → transfert fichier
 *      3 → liste répertoire
 *      4 → quitter
 * ==========================================================
 */

public class serveur {

    public static void main(String args[]) {

        int port = 1500;

        System.out.println("\n*** SERVEUR FTP ***\n");

        // -----------------------------
        // Lecture du port (optionnel)
        // -----------------------------
        if (args.length == 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (Exception e) {
                port = 1500;
            }
        }

        try {
            // -----------------------------
            // Création serveur TCP
            // -----------------------------
            ServerSocket server = new ServerSocket(port);
            System.out.println("Serveur en ecoute sur port " + port);

            // -----------------------------
            // Boucle principale serveur
            // -----------------------------
            while (true) {

                Socket socket = server.accept();
                System.out.println("Client connecte");

                BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );

                PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true
                );

                // -----------------------------
                // Lecture commande client
                // -----------------------------
                String cmd = in.readLine();
                System.out.println("Commande recu: " + cmd);

                // =====================================================
                // 1. TEST CONNEXION
                // =====================================================
                if ("1".equals(cmd)) {
                    out.println("Connexion reussie. Bienvenue !");
                }

                // =====================================================
                // 2. TRANSFERT FICHIER (STOP & WAIT)
                // =====================================================
                else if ("2".equals(cmd)) {

                    out.println("READY");

                    BufferedWriter writer = new BufferedWriter(
                        new FileWriter("serveur_cp.txt")
                    );

                    int expected = 1;
                    boolean lostFrame2 = false;

                    // Lecture des trames
                    while (true) {

                        String line = in.readLine();
                        if (line == null || "EOF".equals(line)) break;

                        System.out.println("Trame recu: " + line);

                        // -----------------------------------------
                        // Simulation perte trame 2 (une seule fois)
                        // -----------------------------------------
                        if (expected == 2 && !lostFrame2) {
                            System.out.println("PERTE TRAME 2 (simulation)");
                            lostFrame2 = true;
                            continue;
                        }

                        // -----------------------------------------
                        // Extraction donnée (format: 0|data)
                        // -----------------------------------------
                        String data = line.substring(2);

                        writer.write(data);
                        writer.newLine();

                        // ACK envoyé au client
                        out.println("ACK|" + expected);
                        expected++;
                    }

                    writer.close();
                    System.out.println("Fichier recu complet");
                }

                // =====================================================
                // 3. LISTE REPERTOIRE
                // =====================================================
                else if ("3".equals(cmd)) {

                    File dir = new File(".");
                    File[] files = dir.listFiles();

                    if (files != null) {
                        for (File f : files) {
                            out.println(f.getName());
                        }
                    }

                    out.println("END");
                }

                // =====================================================
                // 4. QUITTER
                // =====================================================
                else if ("4".equals(cmd)) {
                    System.out.println("Client quitte");
                }

                // Fermeture connexion client
                socket.close();
                System.out.println("Connexion fermee\n");
            }

        } catch (Exception e) {
            System.out.println("Erreur: " + e);
        }
    }
}
