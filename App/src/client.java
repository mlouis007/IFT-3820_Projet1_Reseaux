import java.net.*;
import java.io.*;
import java.util.Scanner;

/*
 * CLIENT FTP SIMPLIFIE (STOP-AND-WAIT)
 */

public class client {

    private static BufferedReader openUploadFile(String fileName) throws FileNotFoundException {
        File local = new File(fileName);
        if (local.exists() && local.isFile()) {
            return new BufferedReader(new FileReader(local));
        }

        File inSrc = new File("src", fileName);
        if (inSrc.exists() && inSrc.isFile()) {
            return new BufferedReader(new FileReader(inSrc));
        }

        throw new FileNotFoundException(fileName + " introuvable");
    }

    public static void main(String args[]) {

        String host = "localhost";
        int port = 1500;

        System.out.println("\n*** CLIENT FTP ***\n");

        Scanner sc = new Scanner(System.in);

        if (args.length >= 2) {
            host = args[0];
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                port = 1500;
            }
        }

        while (true) {

            System.out.println("\n1.Test  2.Upload  3.List  4.Quit");
            System.out.print("> ");

            String choix = sc.nextLine().trim();
            String fileName = null;

            if (!("1".equals(choix) || "2".equals(choix) || "3".equals(choix) || "4".equals(choix))) {
                System.out.println("Option invalide");
                continue;
            }

            if ("4".equals(choix)) {
                System.out.println("Au revoir");
                break;
            }

            if ("2".equals(choix)) {
                System.out.print("Nom du fichier a transferer: ");
                fileName = sc.nextLine().trim();
                if (fileName.isEmpty()) fileName = "test.txt";
            }

            try (
                Socket socket = new Socket(host, port);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
            ) {

                System.out.println("[CLIENT] Connecte");

                String welcome = in.readLine();
                if (welcome != null) System.out.println("[SERVEUR] " + welcome);

                out.println(choix);

                // =========================
                // TEST CONNEXION
                // =========================
                if ("1".equals(choix)) {
                    System.out.println("[SERVEUR] " + in.readLine());
                }

                // =========================
                // UPLOAD STOP & WAIT
                // =========================
                else if ("2".equals(choix)) {

                    String ready = in.readLine();
                    System.out.println("[SERVEUR] " + ready);

                    out.println(fileName);

                    System.out.println("[SERVEUR] " + in.readLine());

                    try (BufferedReader file = openUploadFile(fileName)) {

                        String line;
                        int cptTrame = 1;
                        boolean ack5Lost = false;

                        while ((line = file.readLine()) != null) {

                            boolean ackReceived = false;
                            boolean firstSend = true;

                            while (!ackReceived) {

                                String trame = (firstSend ? "0" : "1") + line;
                                firstSend = false;

                                out.println(trame);
                                System.out.println("[CLIENT] Trame " + cptTrame + " envoyee");

                                try {
                                    socket.setSoTimeout(1000);
                                    String ack = in.readLine();

                                    // PERTE ACK 5 SIMULEE
                                    if (cptTrame == 5 && !ack5Lost) {
                                        System.out.println("[CLIENT] ACK 5 PERDU (simulation)");
                                        ack5Lost = true;
                                        continue;
                                    }

                                    System.out.println("[CLIENT] ACK recu: " + ack);
                                    ackReceived = true;

                                } catch (SocketTimeoutException e) {
                                    System.out.println("[CLIENT] Timeout -> retransmission trame " + cptTrame);
                                }
                            }

                            cptTrame++;
                        }

                        out.println("EOF");
                        System.out.println("[CLIENT] EOF envoye");
                    }
                }

                // =========================
                // LIST
                // =========================
                else if ("3".equals(choix)) {
                    System.out.println("[SERVEUR] " + in.readLine());
                }

            } catch (Exception e) {
                System.out.println("Erreur: " + e);
            } finally {
                System.out.println("[CLIENT] Connexion fermee\n");
            }
        }
    }
}
