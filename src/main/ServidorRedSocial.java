package main;

import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class ServidorRedSocial {

    private static final int PUERTO = 5000;

    // Pool para envío de notificaciones
    private static ExecutorService poolNotificaciones =
            Executors.newFixedThreadPool(5);

    public static void main(String[] args) {

        System.out.println("Servidor iniciado...");

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {

            while (true) {
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado: " + cliente.getInetAddress());

                // Hilo por cliente
                new Thread(new ManejadorCliente(cliente)).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static class ManejadorCliente implements Runnable {

        private Socket socket;

        public ManejadorCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {

            try (
                BufferedReader entrada = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                PrintWriter salida = new PrintWriter(
                        socket.getOutputStream(), true)
            ) {

                String mensaje;

                while ((mensaje = entrada.readLine()) != null) {

                    System.out.println("Publicación recibida: " + mensaje);

                    // Simulación de seguidores
                    String[] seguidores = {"Ana", "Luis", "Carlos", "Marta"};
                    
                    final String publicacionActual = mensaje;  // ← Variable final

                    for (String seguidor : seguidores) {
                        final String seguidorActual = seguidor; // recomendable también

                        poolNotificaciones.execute(() -> {
                            System.out.println("Notificando a " + seguidorActual +
                                    " sobre: " + publicacionActual);
                            try {
                                Thread.sleep(1000);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        });
                    }

                    salida.println("Publicación procesada correctamente.");
                }

            } catch (IOException e) {
                System.out.println("Cliente desconectado.");
            }
        }
    }
}
