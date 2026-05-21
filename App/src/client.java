import java.net.*;
import java.io.*;
import java.util.Scanner;

/*
 * CLIENT FTP SIMPLIFIE (STOP-AND-WAIT)
 */

// Classe client: affiche un menu, envoie les commandes au serveur et execute les echanges reseau.
public class client {

    // Role: ouvrir le fichier a envoyer depuis le repertoire courant, sinon depuis src/.
    private static BufferedReader openUploadFile(String fileName) throws FileNotFoundException {
        // Répertoire courant
        File local = new File(fileName);
        // Si le fichier existe dans le repertoire courant, on l'utilise directement.
        if (local.exists() && local.isFile()) {
            return new BufferedReader(new FileReader(local));
        }

        // Répertoire parent (src/)
        File inSrc = new File("src", fileName);
        // Sinon, on tente une seconde recherche dans src/.
        if (inSrc.exists() && inSrc.isFile()) {
            return new BufferedReader(new FileReader(inSrc));
        }

        throw new FileNotFoundException(fileName + " introuvable");
    }

    // Role: afficher le menu, envoyer la commande au serveur et executer les echanges reseau.
    public static void main(String args[]) {

        String host = "localhost";
        int port = 1500;

        System.out.println("\n*** CLIENT FTP ***\n");

        Scanner sc = new Scanner(System.in);

        // Si l'utilisateur fournit des arguments, ils remplacent host/port par defaut.
        if (args.length >= 2) {
            host = args[0];
            // Tentative de conversion du port fourni en argument.
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                port = 1500;
            }
        }

        // Boucle principale du client: on reaffiche le menu tant que l'utilisateur ne quitte pas.
        while (true) {

            System.out.println("******Bienvenue*******");
            System.out.println("Menu :");
            System.out.println("1 : Tester la connexion au serveur");
            System.out.println("2 : Transferer un fichier vers le serveur");
            System.out.println("3 : Lister le contenu du repertoire courant du serveur");
            System.out.println("4 : Quitter l'application");
            System.out.print("Entrez votre option (1-4): ");

            String choix = sc.nextLine().trim();
            String fileName = null;

            System.out.println("Vous avez choisi: " + choix);

            // Verification de saisie: seules les options 1 a 4 sont autorisees.
            if (!("1".equals(choix) || "2".equals(choix) || "3".equals(choix) || "4".equals(choix))) {
                System.out.println("Option invalide");
                continue;
            }

            // Option 4: sortie explicite de l'application cliente.
            if ("4".equals(choix)) {
                System.out.println("Le programme va quitter. Au revoir.");
                break;
            }

            System.out.print("Entrez l'adresse IP du serveur (defaut: " + host + "): ");
            String inputHost = sc.nextLine().trim();
            if (!inputHost.isEmpty()) {
                host = inputHost;
            }

            System.out.print("Entrez le port du serveur (defaut: " + port + "): ");
            String inputPort = sc.nextLine().trim();
            if (!inputPort.isEmpty()) {
                try {
                    port = Integer.parseInt(inputPort);
                } catch (NumberFormatException e) {
                    System.out.println("Port invalide. Utilisation du port " + port + ".");
                }
            }

            // Option 2: demander le nom du fichier a transferer.
            if ("2".equals(choix)) {
                System.out.print("Nom du fichier a transferer: ");
                fileName = sc.nextLine().trim();
                // Si aucun nom n'est saisi, utiliser le fichier par defaut.
                if (fileName.isEmpty()) fileName = "test.txt";
                System.out.println("Debut du transfert du fichier: " + fileName);
            }

            // Bloc reseau principal: ouverture socket + flux d'entree/sortie avec fermeture automatique.
            try (
                Socket socket = new Socket(host, port);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
            ) {

                System.out.println("[CLIENT] Etablissement de la connexion a " + host + ":" + port + "...");
                System.out.println("[CLIENT] Connexion etablie.");
                System.out.println("[CLIENT] Attente de confirmation du serveur...");

                String welcome = in.readLine();
                // Afficher le message de bienvenue serveur seulement s'il a bien ete recu.
                if (welcome != null) System.out.println("[CLIENT] Message de bienvenue recu: " + welcome);

                out.println(choix);

                // TEST CONNEXION
                // Si l'option 1 est choisie, on demande juste une confirmation au serveur.
                if ("1".equals(choix)) {
                    System.out.println("[CLIENT] Test de connexion en cours...");
                    System.out.println("[SERVEUR] " + in.readLine());
                }

                // UPLOAD STOP & WAIT
                // Si l'option 2 est choisie, on lance un transfert fichier en Stop-and-Wait.
                else if ("2".equals(choix)) {

                    String ready = in.readLine();
                    System.out.println("[CLIENT] Reponse serveur: " + ready);

                    out.println(fileName);

                    System.out.println("[CLIENT] Nom du fichier de sortie cote serveur: " + in.readLine());

                    // Ouvre le fichier source et garantit sa fermeture en fin de transfert.
                    try (BufferedReader file = openUploadFile(fileName)) {

                        String line;
                        int cptTrame = 1;
                        boolean ack5Lost = false;

                        // Stop-and-Wait: envoi ligne par ligne jusqu'a la fin du fichier.
                        while ((line = file.readLine()) != null) {

                            boolean ackReceived = false;
                            boolean firstSend = true;

                            // Stop-and-Wait: tant que l'ACK n'est pas recu, on retransmet la meme trame.
                            while (!ackReceived) {

                                String trame = (firstSend ? "0" : "1") + line;
                                firstSend = false;

                                out.println(trame);
                                System.out.println("[CLIENT] Trame " + cptTrame + " envoyee: " + trame);

                                // Attend l'ACK avec timeout pour declencher une retransmission si besoin.
                                try {
                                    socket.setSoTimeout(1000);
                                    String ack = in.readLine();

                                    // Simulation Stop-and-Wait: on simule une perte de l'ACK 5 une seule fois.
                                    // Le client ne valide pas la trame et la renvoie au tour suivant.
                                    if (cptTrame == 5 && !ack5Lost) {
                                        System.out.println("[CLIENT] ACK 5 perdu (simulation).");
                                        System.out.println("[CLIENT] Retransmission de la trame 5.");
                                        ack5Lost = true;
                                        continue;
                                    }

                                    System.out.println("[CLIENT] ACK recu: " + ack);
                                    ackReceived = true;

                                } catch (SocketTimeoutException e) {
                                    System.out.println("[CLIENT] Temporisateur expire pour la trame " + cptTrame + ".");
                                    System.out.println("[CLIENT] Retransmission de la trame " + cptTrame + ".");
                                }
                            }

                            cptTrame++;
                        }

                        out.println("EOF");
                        System.out.println("[CLIENT] EOF envoye.");
                        System.out.println("[CLIENT] Transfert termine avec succes.");
                    }
                }

                // LIST
                // Si l'option 3 est choisie, on affiche la liste retournee par le serveur.
                else if ("3".equals(choix)) {
                    System.out.println("[CLIENT] Attente de la reponse serveur...");
                    String rawList = in.readLine();
                    System.out.println("[CLIENT] Liste du repertoire courant du serveur:");

                    if (rawList == null || rawList.trim().isEmpty()) {
                        System.out.println("- (Aucun fichier)");
                    } else {
                        String[] items = rawList.split("\\t");
                        for (String item : items) {
                            if (!item.trim().isEmpty()) {
                                System.out.println("- " + item);
                            }
                        }
                    }

                    out.println("ACK_LIST");
                    System.out.println("[CLIENT] Acquittement envoye au serveur.");
                }

            } catch (Exception e) {
                System.out.println("Erreur: " + e);
            } finally {
                System.out.println("[CLIENT] Deconnexion du serveur...");
                System.out.println("[CLIENT] Deconnexion confirmee.\n");
            }
        }
    }
}
