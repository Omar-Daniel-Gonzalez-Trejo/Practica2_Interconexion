package main;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClienteRedSocial {

    private static final String HOST = "localhost";
    private static final int PUERTO = 5000;

    public static void main(String[] args) {

        try (
            Socket socket = new Socket(HOST, PUERTO);
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter salida = new PrintWriter(
                    socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in)
        ) {

            System.out.println("Conectado al servidor.");

            // Hilo que escucha respuestas del servidor
            new Thread(() -> {
                String respuesta;
                try {
                    while ((respuesta = entrada.readLine()) != null) {
                        System.out.println("Servidor: " + respuesta);
                    }
                } catch (IOException e) {
                    System.out.println("Conexión cerrada.");
                }
            }).start();

            // Hilo principal envía publicaciones
            while (true) {
                System.out.print("Escribe una publicación: ");
                String publicacion = scanner.nextLine();
                salida.println(publicacion);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
