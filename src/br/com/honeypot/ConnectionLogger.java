package br.com.honeypot;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;

public class ConnectionLogger {

    private static final String LOG_FILE = "logs/honeypot.log";

    public static void log(String ipClient, int portClient, String payload) {
        LocalDateTime timestamp = LocalDateTime.now();
        String message = "Conexão de " + ipClient + ":" + portClient + " em " + timestamp;

        if (!payload.isEmpty()) {
            message += " | Payload: \"" + payload + "\"";
        }

        System.out.println(message);

        try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            writer.println(message);
    } catch (IOException e) {
            System.err.println("Erro ao salvar log: " + e.getMessage());
        }
    }
}
