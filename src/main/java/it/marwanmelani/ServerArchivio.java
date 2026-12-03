package it.marwanmelani;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ServerArchivio {
    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(3000)) {
            System.out.println("Server in ascolto sulla porta 3000");

            while (true) {
                try (Socket socket = server.accept()) {
                    gestisciConnessione(socket);
                } catch (IOException e) {
                    // Un errore su una connessione non ferma il server.
                    System.out.println("Errore nella connessione: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Impossibile avviare il server: " + e.getMessage());
        }
    }

    private static void gestisciConnessione(Socket socket) throws IOException {
        BufferedReader in = new BufferedReader(
            new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
        );

        PrintWriter out = new PrintWriter(
            new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
            true
        );

        String richiesta = in.readLine();

        // Il client può chiudere la connessione senza inviare una richiesta.
        if (richiesta == null) {
            return;
        }

        System.out.println("Richiesta ricevuta: " + richiesta);

        String pulita = richiesta.trim();

        if (pulita.isEmpty()) {
            inviaErrore(out, "ERR SYNTAX");
            return;
        }

        String[] parti = pulita.split("\\s+");

        if (!parti[0].equals("LEGGI")) {
            inviaErrore(out, "ERR UNKNOWNCMD");
            return;
        }

        if (parti.length != 2) {
            inviaErrore(out, "ERR SYNTAX");
            return;
        }

        String nomeFile = parti[1];

        if (!nomeFile.endsWith(".txt")
                || nomeFile.contains("/")
                || nomeFile.contains("\\")
                || nomeFile.contains("..")) {
            inviaErrore(out, "ERR SYNTAX");
            return;
        }

        Path percorso = Path.of("documenti", nomeFile);

        if (!Files.isRegularFile(percorso)) {
            inviaErrore(out, "ERR NOTFOUND");
            return;
        }

        // Apriamo il file prima di inviare OK FILE.
        try (BufferedReader lettoreFile =
                 Files.newBufferedReader(percorso, StandardCharsets.UTF_8)) {

            out.println("OK FILE");
            out.println();

            String riga;
            while ((riga = lettoreFile.readLine()) != null) {
                out.println(riga);
            }

        } catch (IOException e) {
            // Se OK FILE è già stato inviato, non aggiungiamo un secondo stato.
            if (out.checkError()) {
                System.out.println("Errore durante l'invio del file: " + e.getMessage());
            } else {
                inviaErrore(out, "ERR READ");
            }
        }
    }

    private static void inviaErrore(PrintWriter out, String stato) {
        out.println(stato);
        out.println();
    }
}

