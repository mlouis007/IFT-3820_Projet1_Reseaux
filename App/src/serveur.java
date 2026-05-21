import java.net.*;
import java.io.*;
import java.io.File;

/*
 * SERVEUR FTP SIMPLIFIE (STOP-AND-WAIT)
 * Rôle :
 * - Accepter un client TCP
 * - Traiter 4 commandes :
 *      1 - test connexion
 *      2 - transfert fichier
 *      3 - liste répertoire
 *      4 - quitter
 */

// Classe serveur : gère le serveur FTP simplifié
public class serveur {

    // Méthode extension de nom de fichier pour créer une copie
    private static String genererNomFichierCopie(String nomOriginal) {
        int point = nomOriginal.lastIndexOf('.');
        if (point > 0) {
            return nomOriginal.substring(0, point) + "_cp" + nomOriginal.substring(point);
        }
        return nomOriginal + "_cp";
    }

    // Fonction principale : démarre le serveur et traite les commandes clients
    public static void main(String args[]) {

        // Attribut : port d'écoute du serveur
        int port = 1500;

        System.out.println("\n*** SERVEUR FTP ***\n");

        // Vérification du port passé en argument
        if (args.length == 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (Exception e) {
                port = 1500;
            }
        }

        // Démarrage du serveur
        try {

            // Création du serveur TCP
            ServerSocket server = new ServerSocket(port);
            System.out.println("Serveur en ecoute sur port " + port);

            // Boucle principale du serveur : attend et traite les clients
            while (true) {

                // Socket client accepté
                Socket socket = server.accept();
                System.out.println("[SERVEUR] Client connecte: " + socket.getRemoteSocketAddress());

                // Flux d'entrée du client
                BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );
                // Flux de sortie vers le client
                PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true
                );

                // Message de bienvenue envoyé à chaque nouvelle connexion
                out.println("Connexion reussie. Bienvenue !");
                System.out.println("[SERVEUR] Message de bienvenue envoye");


                // Lecture de la commande du client
                String cmd = in.readLine();
                System.out.println("[SERVEUR] Commande recue: " + cmd);

                // Commande 1 : test de connexion
                if ("1".equals(cmd)) {
                    out.println("Test de connexion OK");
                    System.out.println("[SERVEUR] Reponse test envoyee");
                }

                // Commande 2 : transfert de fichier (stop & wait)
                else if ("2".equals(cmd)) {

                    out.println("READY");
                    System.out.println("[SERVEUR] READY envoye");

                    String sourceName = in.readLine();
                    if (sourceName == null || sourceName.trim().isEmpty()) {
                        sourceName = "test.txt";
                    }

                    // Nom du fichier cible (copie)
                    String targetName = genererNomFichierCopie(sourceName.trim());
                    out.println("Copie distante: " + targetName);
                    System.out.println("[SERVEUR] Copie cible: " + targetName);

                    // Writer pour écrire le fichier reçu
                    BufferedWriter writer = new BufferedWriter(
                        new FileWriter(targetName)
                    );

                    // Compteur de trames
                    int cptTrame = 1;
                    // Simulation de perte de trame 2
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

                // Commande 3 : liste du répertoire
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

                // Commande 4 : quitter
                else if ("4".equals(cmd)) {
                    System.out.println("[SERVEUR] Requete quitter recue");
                }

                // Fermeture de la connexion client
                socket.close();
                System.out.println("[SERVEUR] Connexion fermee\n");
            }

        } catch (Exception e) {
            System.out.println("Erreur: " + e);
        }
    }
}
