import java.net.*;
import java.io.*;

/*
 * SERVEUR FTP SIMPLIFIE (STOP-AND-WAIT)
 * Utilisation : lancer le serveur, puis attendre les connexions des clients
 * sur le port choisi
 */
public class serveur {

    public static void main(String args[]) {
        // Port d'ecoute du serveur
        int port = 1500;

        System.out.println("port = 1500 (default)");

        // Configuration du port
        if (args.length == 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                port = 1500;
            }
        }

        // Ouverture du ServerSocket
        try (ServerSocket socketServeur = new ServerSocket(port)) {
            System.out.println("Le serveur est en écoute sur le port " + socketServeur.getLocalPort());

            // Boucle d'ecoute du serveur
            while (true) {
                Socket socketClient = socketServeur.accept();
                System.out.println("[SERVEUR] Connexion client acceptee.");
                System.out.println("[SERVEUR] IP client : " + socketClient.getInetAddress().getHostAddress());
                System.out.println("[SERVEUR] Port client : " + socketClient.getPort());
                System.out.println("[SERVEUR] Port serveur : " + socketClient.getLocalPort());
                System.out.println("[SERVEUR] Socket distante : " + socketClient.getRemoteSocketAddress());

                // Creation des flux input/output
                try {
                    BufferedReader input = new BufferedReader(
                        new InputStreamReader(socketClient.getInputStream())
                    );
                    PrintWriter out = new PrintWriter(socketClient.getOutputStream(), true);

                    out.println("Connexion reussie. Bienvenue !");
                    System.out.println("[SERVEUR] Message de bienvenue envoye.");

                    String cmd = input.readLine();
                    System.out.println("[SERVEUR] Commande recue: " + cmd);

                    // Option 1 : tester la connexion
                    if ("1".equals(cmd)) {
                        System.out.println("[SERVEUR] commande 1 choisie");
                        out.println("Test de connexion OK");
                    }

                    // Option 2 : recevoir un fichier
                    else if ("2".equals(cmd)) {
                        System.out.println("[SERVEUR] commande 2 choisie");

                        out.println("READY");

                        String sourceName = input.readLine();
                        if (sourceName == null || sourceName.trim().isEmpty()) {
                            sourceName = "test.txt";
                        }
                        System.out.println("[SERVEUR] Nom du fichier recu: " + sourceName.trim());
                        System.out.println("[SERVEUR] Debut de reception du fichier.");

                        String targetName = genererNomFichierCopie(sourceName.trim());
                        out.println(targetName);

                        // Transfert du fichier dans le même dossier que serveur.java
                        File dossierReception = resoudreDossierReception();
                        File fichierSortie = new File(dossierReception, targetName);
                        System.out.println("[SERVEUR] Fichier de sortie: " + fichierSortie.getPath());

                        BufferedWriter writer = new BufferedWriter(
                            new FileWriter(fichierSortie)
                        );

                        int cptTrame = 1;
                        boolean trame2Perdue = false;
                        boolean ack5Envoye = false;
                        String derniereDonneeEcrite = null;

                        // Stop-and-Wait : lecture successive des trames
                        while (true) {
                            String line = input.readLine();

                            if (line == null || "EOF".equals(line)) {
                                break;
                            }

                            System.out.println("[SERVEUR] Trame recue: " + line);

                            if (line.length() < 2) {
                                continue;
                            }

                            // Stop-and-Wait : perte volontaire de la trame 2
                            if (cptTrame == 2 && !trame2Perdue) {
                                System.out.println("[SERVEUR] PERTE TRAME 2");
                                trame2Perdue = true;
                                continue;
                            }

                            String data = line.substring(1);

                            if (cptTrame == 2 && trame2Perdue) {
                                System.out.println("[SERVEUR] Retransmission de la trame 2 recue.");
                            }

                            // ACK / retransmission : trame 5 deja ecrite
                            if (ack5Envoye && cptTrame == 6 && derniereDonneeEcrite != null && derniereDonneeEcrite.equals(data)) {
                                System.out.println("[SERVEUR] Retransmission de la trame 5 recue.");
                                System.out.println("[SERVEUR] Trame 5 retransmise deja ecrite: trame ignoree.");
                                out.println("ACK|5");
                                System.out.println("[SERVEUR] Envoi d'acquittement: ACK|5");
                                continue;
                            }

                            writer.write(data);
                            writer.newLine();
                            derniereDonneeEcrite = data;
                            System.out.println("[SERVEUR] Ecriture de la trame " + cptTrame + " dans le fichier.");

                            out.println("ACK|" + cptTrame);
                            System.out.println("[SERVEUR] Envoi d'acquittement: ACK|" + cptTrame);

                            if (cptTrame == 5) {
                                ack5Envoye = true;
                            }

                            cptTrame++;
                        }

                        System.out.println("[SERVEUR] Fin du fichier recue (EOF).");
                        writer.close();
                        System.out.println("[SERVEUR] Fermeture du fichier.");
                        System.out.println("[SERVEUR] Fichier recu complet.");
                    }

                    // Option 3 : lister le repertoire courant
                    else if ("3".equals(cmd)) {
                        System.out.println("[SERVEUR] commande 3 choisie");
                        System.out.println("[SERVEUR] Generation de la liste des fichiers...");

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
                        System.out.println("[SERVEUR] Envoi de la liste vers le client.");
                        System.out.println("[SERVEUR] Taille envoyee: " + liste.length());
                        System.out.println("[SERVEUR] Attente d'acquittement du client...");
                        String ackList = input.readLine();
                        System.out.println("[SERVEUR] Reponse recue: " + ackList);
                        System.out.println("[SERVEUR] Fin de communication.");
                    }

                    // Option 4 : quitter
                    else if ("4".equals(cmd)) {
                        System.out.println("[SERVEUR] Client deconnexion");
                    }

                } catch (IOException e) {
                    System.out.println("Erreur lors de la communication avec le client: " + e);
                } finally {
                    System.out.println("[SERVEUR] Deconnexion du client...");

                    // Fermeture de la socket client
                    try {
                        socketClient.close();
                    } catch (IOException e) {
                        System.out.println("Erreur lors de la fermeture de la socket: " + e);
                    }
                    System.out.println("Client deconnecte.\n");
                }
            }

        } catch (IOException e) {
            System.out.println("Erreur: " + e);
        }
    }

    // Generer le nom du fichier copier/tranférer sur le serveur
    private static String genererNomFichierCopie(String nomOriginal) {
        int point = nomOriginal.lastIndexOf('.');
        if (point > 0) {
            return nomOriginal.substring(0, point) + "_cp" + nomOriginal.substring(point);
        }
        return nomOriginal + "_cp";
    }

    // Ecrire les fichiers recus dans le meme dossier source que serveur.java
    private static File resoudreDossierReception() {
        File dossierApp = new File("src", "srv");
        if (dossierApp.exists() && dossierApp.isDirectory()) {
            return dossierApp;
        }

        File dossierRacine = new File("App/src/srv");
        if (dossierRacine.exists() && dossierRacine.isDirectory()) {
            return dossierRacine;
        }

        return new File(".");
    }

}
