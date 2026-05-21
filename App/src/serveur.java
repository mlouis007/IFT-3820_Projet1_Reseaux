import java.net.*;
import java.io.*;
import java.io.File;

public class serveur {

    private static String genererNomFichierCopie(String nomOriginal) {
        int point = nomOriginal.lastIndexOf('.');
        if (point > 0) {
            return nomOriginal.substring(0, point) + "_cp" + nomOriginal.substring(point);
        }
        return nomOriginal + "_cp";
    }

    public static void main(String args[]) {

        int port = 1500;

        System.out.println("\n*** SERVEUR FTP ***\n");

        if (args.length == 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (Exception e) {
                port = 1500;
            }
        }

        try {

            ServerSocket server = new ServerSocket(port);
            System.out.println("Serveur en ecoute sur port " + port);

            while (true) {

                Socket socket = server.accept();
                System.out.println("[SERVEUR] Client connecte: " + socket.getRemoteSocketAddress());

                BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );

                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                out.println("Connexion reussie. Bienvenue !");
                System.out.println("[SERVEUR] Welcome envoye");

                String cmd = in.readLine();
                System.out.println("[SERVEUR] Commande recue: " + cmd);

                // =========================
                // TEST CONNEXION
                // =========================
                if ("1".equals(cmd)) {
                    out.println("Test de connexion OK");
                }

                // =========================
                // UPLOAD STOP & WAIT
                // =========================
                else if ("2".equals(cmd)) {

                    out.println("READY");

                    String sourceName = in.readLine();
                    if (sourceName == null || sourceName.trim().isEmpty()) {
                        sourceName = "test.txt";
                    }

                    String targetName = genererNomFichierCopie(sourceName.trim());
                    out.println(targetName);

                    BufferedWriter writer = new BufferedWriter(
                        new FileWriter(targetName)
                    );

                    int cptTrame = 1;
                    boolean trame2Perdue = false;

                    while (true) {

                        String line = in.readLine();

                        if (line == null || "EOF".equals(line)) {
                            break;
                        }

                        System.out.println("[SERVEUR] Trame recue: " + line);

                        if (line.length() < 2) continue;

                        // =========================
                        // PERTE TRAME 2 SIMULEE
                        // =========================
                        if (cptTrame == 2 && !trame2Perdue) {
                            System.out.println("[SERVEUR] PERTE TRAME 2");
                            trame2Perdue = true;
                            continue;
                        }

                        String data = line.substring(1);

                        writer.write(data);
                        writer.newLine();

                        out.println("ACK|" + cptTrame);
                        System.out.println("[SERVEUR] ACK envoye: " + cptTrame);

                        cptTrame++;
                    }

                    writer.close();
                    System.out.println("[SERVEUR] Fichier recu complet");
                }

                // =========================
                // LIST
                // =========================
                else if ("3".equals(cmd)) {

                    File dir = new File(".");
                    File[] files = dir.listFiles();

                    StringBuilder liste = new StringBuilder();

                    if (files != null) {
                        for (File f : files) {
                            if (liste.length() > 0) liste.append("\t");
                            liste.append(f.getName());
                        }
                    }

                    out.println(liste.toString());
                    System.out.println("[SERVEUR] Liste envoyee");
                }

                // =========================
                // QUIT
                // =========================
                else if ("4".equals(cmd)) {
                    System.out.println("[SERVEUR] Client deconnexion");
                }

                socket.close();
                System.out.println("[SERVEUR] Connexion fermee\n");
            }

        } catch (Exception e) {
            System.out.println("Erreur: " + e);
        }
    }
}
