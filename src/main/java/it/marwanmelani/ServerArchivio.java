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
        
        try (
            ServerSocket server = new ServerSocket(3000);
        ){
            System.out.println("il server è in ascolto");

            while (true) {
                Socket s = server.accept();
                System.out.println("il client si è connesso: "+ s.getInetAddress());
                ClientHandler ch = new ClientHandler(s);
                ch.start();
            }
            

        } catch (IOException e) {
            e.getMessage();
        }

    }
}



