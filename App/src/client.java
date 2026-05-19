import java.net.*;
import java.io.*;
import java.util.Scanner;

/*
 * ==========================================================
 * CLIENT FTP SIMPLIFIE (STOP-AND-WAIT)
 * ==========================================================
 * Rôle :
 * - Menu utilisateur (1 à 4)
 * - Communication avec serveur TCP
 * - Upload fichier avec ACK + timeout
 * - Simulation perte ACK 5
 * ==========================================================
 */

public class client {

    public static void main(String args[]) {

        String host = "localhost";
        int port = 1500;

        System.out.println("\n*** CLIENT FTP ***\n");

        Scanner sc = new Scanner(System.in);

        try {
            // -----------------------------
            // Connexion serveur
            // -----------------------------
            Socket socket = new Socket(host, port);

            // Timeout pour Stop-and-Wait
            socket.setSoTimeout(1000);

            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true
            );

            // =====================================================
            // MENU PRINCIPAL
            // =====================================================
            while (true) {

                System.out.println("\n1.Test  2.Upload  3.List  4.Quit");
                System.out.print("> ");

                String choix = sc.nextLine();
                out.println(choix);

                // =================================================
                // 1. TEST CONNEXION
                // =================================================
                if ("1".equals(choix)) {
                    System.out.println(in.readLine());
                }

                // =================================================
                // 2. UPLOAD FICHIER (STOP & WAIT)
                // =================================================
                else if ("2".equals(choix)) {

                    BufferedReader file = new BufferedReader(
                        new FileReader("test.txt")
                    );

                    System.out.println(in.readLine()); // READY

                    String line;
                    int seq = 0;
                    boolean ack5Lost = false;

                    // Lecture fichier ligne par ligne
                    while ((line = file.readLine()) != null) {

                        String frame = seq + "|" + line;

                        boolean ackReceived = false;

                        // -----------------------------------------
                        // STOP & WAIT : attendre ACK ou timeout
                        // -----------------------------------------
                        while (!ackReceived) {

                            out.println(frame);
                            System.out.println("Envoye: " + frame);

                            try {
                                String ack = in.readLine();

                                // Simulation perte ACK 5
                                if ("ACK|5".equals(ack) && !ack5Lost) {
                                    System.out.println("ACK 5 PERDU (simulation)");
                                    ack5Lost = true;
                                    continue;
                                }

                                System.out.println("ACK recu: " + ack);
                                ackReceived = true;

                            } catch (SocketTimeoutException e) {
                                System.out.println("Timeout → retransmission");
                            }
                        }

                        // alternance 0 / 1
                        seq = 1 - seq;
                    }

                    file.close();
                    out.println("EOF");
                }

                // =================================================
                // 3. LISTE SERVEUR
                // =================================================
                else if ("3".equals(choix)) {

                    String line;
                    while (!(line = in.readLine()).equals("END")) {
                        System.out.println(line);
                    }
                }

                // =================================================
                // 4. QUITTER
                // =================================================
                else if ("4".equals(choix)) {
                    System.out.println("Au revoir");
                    break;
                }
            }

            socket.close();

        } catch (Exception e) {
            System.out.println("Erreur: " + e);
        }
    }
}
