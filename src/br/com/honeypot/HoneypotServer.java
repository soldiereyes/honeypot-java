package br.com.honeypot;

public class HoneypotServer {
    public static void main(String[] args) {
        int[] ports = {2222, 8080, 3306};
        for (int porta : ports) {
            Thread thread = new Thread(new PortListener(porta));
            thread.start();
        }
        System.out.println("Honeypot escutando nas portas: 2222, 8080, 3306");
    }
}
