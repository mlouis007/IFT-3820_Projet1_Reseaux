import java.net.*;
import java.io.*;

/*
 * SERVEUR FTP SIMPLIFIE (STOP-AND-WAIT)
 * Utilisation : lancer le serveur, puis attendre les connexions des clients
 * sur le port choisi
 */
public class serveur {

    public static void main(String args[]) {
        int port = 1500;

        if (args.length > 0) {
            try {
                int portArg = Integer.parseInt(args[0]);
                if (portArg >= 1 && portArg <= 65535) {
                    port = portArg;
                }
            } catch (NumberFormatException e) {
                port = 1500;
            }
        }

        try (ServerSocket socketServeur = new ServerSocket(port)) {
            System.out.println("Le serveur est en écoute sur le port " + socketServeur.getLocalPort());

            while (true) {
                Socket socketClient = socketServeur.accept();
                System.out.println("Connexion par " + socketClient.getRemoteSocketAddress() + " acceptee");

                try {
                    BufferedReader input = new BufferedReader(
                        new InputStreamReader(socketClient.getInputStream())
                    );
                    PrintWriter out = new PrintWriter(socketClient.getOutputStream(), true);

                    out.println("Connexion reussie. Bienvenue !");
                    System.out.println("[SERVEUR] Message de bienvenue envoye.");

                    String cmd = input.readLine();
                    System.out.println("[SERVEUR] Commande recue: " + cmd);

                    // Commande 1: Test de connexion
                    if ("1".equals(cmd)) {
                        System.out.println("[SERVEUR] commande 1 choisie");
                        out.println("Test de connexion OK");
                    }

                    // Commande 2: Reception d'un fichier du client
                    else if ("2".equals(cmd)) {
                        System.out.println("[SERVEUR] commande 2 choisie");

                        out.println("READY");

                        String srcNomFichier = input.readLine();
                        if (srcNomFichier == null || srcNomFichier.trim().isEmpty()) {
                            srcNomFichier = "test.txt";
                        }
                        System.out.println("[SERVEUR] Nom du fichier recu: " + srcNomFichier.trim());
                        System.out.println("[SERVEUR] Debut de reception du fichier.");

                        String cpNomFichierSrc = genererNomFichierCopie(srcNomFichier.trim());
                        out.println(cpNomFichierSrc);

                        File dossierReception = resoudreDossierReception();
                        File fichierSortie = new File(dossierReception, cpNomFichierSrc);
                        System.out.println("[SERVEUR] Fichier de sortie: " + fichierSortie.getPath());

                        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fichierSortie))) {
                            int numeroTrame = 1;
                            boolean perteTrame2Simulee = false;
                            String donneesTrame5 = null;

                            while (true) {
                                String ligne = input.readLine();

                                if (ligne == null || "EOF".equals(ligne)) {
                                    break;
                                }

                                System.out.println("Trame numero " + numeroTrame + " recue");

                                if (ligne.length() < 2) {
                                    continue;
                                }

                                // Suprimer le bit de sequence (0 ou 1) pour obtenir les donnees de la trame
                                String donnees = ligne.substring(1);

                                // Perte simulee de la trame 2
                                if (numeroTrame == 2 && !perteTrame2Simulee) {
                                    System.out.println("[SERVEUR] PERTE TRAME 2");
                                    perteTrame2Simulee = true;
                                    continue;
                                }

                                // Retransmission de la trame 5 deja ecrite
                                if (numeroTrame == 6 && donneesTrame5 != null && donneesTrame5.equals(donnees)) {
                                    System.out.println("[SERVEUR] Retransmission de la trame 5 ignoree.");
                                    out.println("ACK|5");
                                    continue;
                                }

                                writer.write(donnees);
                                writer.newLine();
                                System.out.println("[SERVEUR] Ecriture de la trame " + numeroTrame + " dans le fichier.");

                                out.println("ACK|" + numeroTrame);
                                System.out.println("Envoi d'acquittement...");

                                if (numeroTrame == 5) {
                                    donneesTrame5 = donnees;
                                }

                                numeroTrame++;
                            }
                        }

                        System.out.println("[SERVEUR] Fin du fichier recue (EOF).");
                        System.out.println("[SERVEUR] Fichier recu complet.");
                    }

                    // Commande 3: Liste des fichiers du repertoire courant
                    else if ("3".equals(cmd)) {
                        System.out.println("[SERVEUR] commande 3 choisie");
                        System.out.println("[SERVEUR] Generation de la liste des fichiers...");

                        File dir = new File(".");
                        File[] fichiers = dir.listFiles();

                        if (fichiers != null) {
                            for (File fichier : fichiers) {
                                String type = fichier.isDirectory() ? "repertoire" : "fichier";
                                out.println(fichier.getName() + " (" + type + ")");
                            }
                        }
                        out.println("LIST_END");

                        System.out.println("[SERVEUR] Envoi de la liste (ligne par ligne) vers le client.");
                        System.out.println("[SERVEUR] Attente d'acquittement du client...");
                        String acquittementListe = input.readLine();
                        if ("ACK_LIST".equals(acquittementListe)) {
                            System.out.println("[SERVEUR] ACK_LIST recu.");
                        } else {
                            System.out.println("[SERVEUR] Acquittement inattendu: " + acquittementListe);
                        }
                        System.out.println("[SERVEUR] Fin de communication.");
                    }

                    // Commande 4: Quitter l'application
                    else if ("4".equals(cmd)) {
                        System.out.println("[SERVEUR] commande 4 choisie");
                        System.out.println("[SERVEUR] Le client quitte l'application.");
                    }

                // Gestion des exceptions et fermeture de la socket client
                } catch (IOException e) {
                    System.out.println("Erreur lors de la communication avec le client: " + e);
                } finally {
                    System.out.println("Deconnexion du client...");

                    try {
                        socketClient.close();
                    } catch (IOException e) {
                        System.out.println("Erreur lors de la fermeture de la socket: " + e);
                    }
                    System.out.println("Client deconnecte.");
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

    // Repertoire de reception des fichiers sur le serveur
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
