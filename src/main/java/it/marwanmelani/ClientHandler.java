package it.marwanmelani;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler extends Thread{
    
    Socket s;

    public ClientHandler(Socket s){
        this.s=s;
    }
    
    @Override
    public void run() {

        try (
            BufferedReader in = new BufferedReader(
            new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(
            new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);
        ){
            String richiesta = in.readLine();
            System.out.println(GestisciRisposta(richiesta));

        } catch (IOException e) {
            e.getMessage();
        }
    }

    public String GestisciRisposta(String richiesta){
    richiesta = richiesta.trim();

    if (richiesta.isEmpty()) {
            return "ERRORE;Sintassi non valida";
        } else {
            String[] parti = richiesta.split("\\s+");
        }
        
        
        
        return "a";
    }
    
}
