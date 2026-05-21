import java.net.*;
import java.io.*;
import java.io.File;

// Classe serveur: demarre le serveur, recevoir les commandes client et executer les traitements associes.
public class serveur {

    // Role: generer le nom du fichier de sortie en ajoutant le suffixe _cp.
    private static String genererNomFichierCopie(String nomOriginal) {
        int point = nomOriginal.lastIndexOf('.');
        // Si le nom contient une extension, on insere _cp avant cette extension.
        if (point > 0) {
            return nomOriginal.substring(0, point) + "_cp" + nomOriginal.substring(point);
        }
        // Sinon, on ajoute simplement _cp a la fin du nom.
        return nomOriginal + "_cp";
    }

    // Role: demarrer le serveur, recevoir les commandes client et executer les traitements associes.
    public static void main(String args[]) {

        int port = 1500;

        System.out.println("port = 1500 (default)");

        // Si un argument est fourni, il est interprete comme numero de port.
        if (args.length == 1) {
            // Tentative de conversion de l'argument en entier.
            try {
                port = Integer.parseInt(args[0]);
            } catch (Exception e) {
                port = 1500;
            }
        }

        // Bloc principal du serveur: creation de la socket d'ecoute et boucle de service.
        try {

            ServerSocket server = new ServerSocket(port);
            System.out.println("Le serveur est en écoute sur le port " + port);

            // Boucle infinie: le serveur traite les clients les uns apres les autres.
            while (true) {

                // IP + port
                Socket socket = server.accept();
                System.out.println("[SERVEUR] Connexion du client: " + socket.getRemoteSocketAddress());

                BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );

                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                out.println("Connexion reussie. Bienvenue !");
                System.out.println("[SERVEUR] Message de bienvenue envoye.");

                String cmd = in.readLine();
                System.out.println("[SERVEUR] Commande recue: " + cmd);

                // TEST CONNEXION
                // Si la commande est 1, on renvoie juste un message de validation.
                if ("1".equals(cmd)) {
                    System.out.println("[SERVEUR] commande 1 choisie");
                    out.println("Test de connexion OK");
                }

                // UPLOAD STOP & WAIT
                // Si la commande est 2, on demarre la reception de fichier en Stop-and-Wait.
                else if ("2".equals(cmd)) {

                    System.out.println("[SERVEUR] commande 2 choisie");

                    out.println("READY");

                    String sourceName = in.readLine();
                    // Si le nom est vide, on applique un nom par defaut.
                    if (sourceName == null || sourceName.trim().isEmpty()) {
                        sourceName = "test.txt";
                    }
                    System.out.println("[SERVEUR] Nom du fichier recu: " + sourceName.trim());
                    System.out.println("[SERVEUR] Debut de reception du fichier.");

                    String targetName = genererNomFichierCopie(sourceName.trim());
                    out.println(targetName);

                    BufferedWriter writer = new BufferedWriter(
                        new FileWriter(targetName)
                    );

                    int cptTrame = 1;
                    boolean trame2Perdue = false;
                    boolean ack5Envoye = false;
                    String derniereDonneeEcrite = null;

                    // Stop-and-Wait: lecture successive des trames jusqu'au marqueur de fin EOF.
                    while (true) {

                        String line = in.readLine();

                        // Arret de reception quand la connexion est coupee ou quand EOF est recu.
                        if (line == null || "EOF".equals(line)) {
                            break;
                        }

                        System.out.println("[SERVEUR] Trame recue: " + line);

                        // Controle minimal de format: chaque trame doit contenir au moins 1 bit + donnees.
                        if (line.length() < 2) continue;

                        // PERTE TRAME 2 SIMULEE
                        // Simulation Stop-and-Wait: on ignore volontairement la trame 2 une seule fois.
                        // Cela force le client a retransmettre cette trame apres timeout.
                        if (cptTrame == 2 && !trame2Perdue) {
                            System.out.println("[SERVEUR] PERTE TRAME 2");
                            trame2Perdue = true;
                            continue;
                        }

                        String data = line.substring(1);

                        if (cptTrame == 2 && trame2Perdue) {
                            System.out.println("[SERVEUR] Retransmission de la trame 2 recue.");
                        }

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

                // LIST
                // Si la commande est 3, on construit puis envoie la liste des fichiers du repertoire courant.
                else if ("3".equals(cmd)) {

                    System.out.println("[SERVEUR] commande 3 choisie");
                    System.out.println("[SERVEUR] Generation de la liste des fichiers...");

                    // On utilise la classe File pour lister les fichiers du repertoire courant.
                    File dir = new File(".");
                    File[] files = dir.listFiles();

                    StringBuilder liste = new StringBuilder();

                    // Si le repertoire est lisible, on concatene les noms de fichiers avec tabulation.
                    if (files != null) {
                        for (File f : files) {
                            // Ajoute un separateur entre les noms a partir du deuxieme element.
                            if (liste.length() > 0) liste.append("\t");
                            liste.append(f.getName());
                        }
                    }

                    out.println(liste.toString());
                    System.out.println("[SERVEUR] Envoi de la liste vers le client.");
                    System.out.println("[SERVEUR] Taille envoyee: " + liste.length());
                    System.out.println("[SERVEUR] Attente d'acquittement du client...");
                    String ackList = in.readLine();
                    System.out.println("[SERVEUR] Reponse recue: " + ackList);
                    System.out.println("[SERVEUR] Fin de communication.");
                }

                // QUIT
                // Si la commande est 4, on journalise simplement la deconnexion.
                else if ("4".equals(cmd)) {
                    System.out.println("[SERVEUR] Client deconnexion");
                }

                System.out.println("[SERVEUR] Deconnexion du client...");
                socket.close();
                System.out.println("Client deconnecte.\n");
            }

        } catch (Exception e) {
            System.out.println("Erreur: " + e);
        }
    }
}
