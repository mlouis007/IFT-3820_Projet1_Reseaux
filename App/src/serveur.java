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

    private static String buildCopyFileName(String originalName) {
        int dot = originalName.lastIndexOf('.');
        if (dot > 0) {
            return originalName.substring(0, dot) + "_cp" + originalName.substring(dot);
        }
        return originalName + "_cp";
    }

    public static void main(String args[]) {

        int port = 1500;

        System.out.println("\n*** SERVEUR FTP ***\n");

        // Lecture du port (optionnel)
        if (args.length == 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (Exception e) {
                port = 1500;
            }
        }

        try {

            // Création serveur TCP
            ServerSocket server = new ServerSocket(port);
            System.out.println("Serveur en ecoute sur port " + port);

            // Boucle principale serveur
            while (true) {

                Socket socket = server.accept();
                System.out.println("[SERVEUR] Client connecte: " + socket.getRemoteSocketAddress());

                BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );

                PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true
                );

                // Message exige: envoye a chaque nouvelle connexion
                out.println("Connexion reussie. Bienvenue !");
                System.out.println("[SERVEUR] Message de bienvenue envoye");


                // Lecture commande client
                String cmd = in.readLine();
                System.out.println("[SERVEUR] Commande recue: " + cmd);

                // 1. TEST CONNEXION
                if ("1".equals(cmd)) {
                    out.println("Test de connexion OK");
                    System.out.println("[SERVEUR] Reponse test envoyee");
                }

                // 2. TRANSFERT FICHIER (STOP & WAIT)
                  else if ("2".equals(cmd)) {

                    out.println("READY");
                    System.out.println("[SERVEUR] READY envoye");

                    String sourceName = in.readLine();
                    if (sourceName == null || sourceName.trim().isEmpty()) {
                        sourceName = "test.txt";
                    }

                    String targetName = buildCopyFileName(sourceName.trim());
                    out.println("Copie distante: " + targetName);
                    System.out.println("[SERVEUR] Copie cible: " + targetName);

                    BufferedWriter writer = new BufferedWriter(
                        new FileWriter(targetName)
                    );

                    int cptTrame = 1;
                    boolean trame2Perdue = false;

                    // Lecture des trames
                    while (true) {

                        String line = in.readLine();
                        if (line == null || "EOF".equals(line)) break;

                        System.out.println("[SERVEUR] Trame recue: " + line);

                        // Simulation perte trame 2 (une seule fois)
                        if (cptTrame == 2 && !trame2Perdue) {
                            System.out.println("[SERVEUR] PERTE TRAME 2 (simulation)");
                            trame2Perdue = true;
                            continue;
                        }

                        // Extraction donnee: premier caractere = 0 (nouveau) ou 1 (retransmis)
                        if (line.isEmpty()) {
                            continue;
                        }
                        String data = line.substring(1);

                        writer.write(data);
                        writer.newLine();

                        // ACK envoyé au client
                        out.println("ACK|" + cptTrame);
                        System.out.println("[SERVEUR] ACK envoye: ACK|" + cptTrame);
                        cptTrame++;
                    }

                    writer.close();
                    System.out.println("Fichier recu complet");
                }

                // 3. LISTE REPERTOIRE
                else if ("3".equals(cmd)) {

                    File dir = new File(".");
                    File[] files = dir.listFiles();

                    StringBuilder liste = new StringBuilder();
                    if (files != null) {
                        for (File f : files) {
                            if (liste.length() > 0) {
                                liste.append("\t");
                            }
                            liste.append(f.getName());
                        }
                    }

                    out.println(liste.toString());
                    System.out.println("[SERVEUR] Liste repertoire envoyee");
                }

                // 4. QUITTER
                else if ("4".equals(cmd)) {
                    System.out.println("[SERVEUR] Requete quitter recue");
                }

                // Fermeture connexion client
                socket.close();
                System.out.println("[SERVEUR] Connexion fermee\n");
            }

        } catch (Exception e) {
            System.out.println("Erreur: " + e);
        }
    }
}
