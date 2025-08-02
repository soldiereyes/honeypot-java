package br.com.honeypot;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class PortListener implements Runnable {

    private final int port;

    public PortListener(int port) {
        this.port = port;
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Escutando a porta" + port);

            while (true) {
                Socket connection = serverSocket.accept();
                String ipClient = connection.getInetAddress().getHostAddress();
                int portClient = connection.getPort();

                try {
                    String banner = generateFalseBanner(port);
                    connection.getOutputStream().write((banner + "\n").getBytes());
                } catch (IOException e) {
                    System.err.println("Erro ao enviar banner: " + e.getMessage());
                }

                String payloadReceived = capturePayload(connection);

                ConnectionLogger.log(ipClient, portClient,  payloadReceived);
                connection.close();
            }
        } catch (IOException e) {
            System.out.println("Erro na porta: " + port + ": " + e.getMessage());
        }
    }

    private String generateFalseBanner(int port) {
        switch (port) {
            case 2222:
                return "SSH-2.0-OpenSSH_8.2p1 Ubuntu-4ubuntu0.4";
            case 8080:
                return "HTTP/1.1 200 OK\r\nServer: Apache/2.4.41 (Ubuntu)";
            case 3306:
                return "5.7.29-0ubuntu0.18.04.1";
            default:
                return "Serviço desconhecido";
        }
    }

    private String capturePayload(Socket connection) {
        StringBuilder payload = new StringBuilder();

        try {
            connection.setSoTimeout(5000);

            int data;
            long lastInput = System.currentTimeMillis();
            long maxTimeInput = 1000;

            while ((System.currentTimeMillis() - lastInput) < maxTimeInput) {
                data = connection.getInputStream().read();
                if (data == -1) break;
                lastInput = System.currentTimeMillis();
                payload.append((char) data);

                if (data == '\n') break;
            }
        } catch (IOException e) {
            System.err.println("Erro ao enviar comando: " + e.getMessage());
        }
        return payload.toString().trim();
    }
}

