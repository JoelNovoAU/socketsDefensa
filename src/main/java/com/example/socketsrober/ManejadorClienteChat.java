package com.example.socketsrober;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ManejadorClienteChat implements Runnable {

    private final Socket socket;
    private PrintWriter salida;
    private BufferedReader entrada;
    private String nombre;
    private String sala;

    public ManejadorClienteChat(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            salida = new PrintWriter(
                    socket.getOutputStream(), true
            );

            nombre = entrada.readLine();
            String comando = entrada.readLine();
            String[] partes = comando.split(":");
            sala=partes[1];

            ServidorChat.salas.putIfAbsent(
                    sala,
                    java.util.concurrent.ConcurrentHashMap.newKeySet()
            );

            ServidorChat.salas.get(sala).add(this);
            System.out.println("Cliente conectado: " + nombre);

            enviarSala( nombre + " se ha unido al chat");

            String mensaje;
            while ((mensaje = entrada.readLine()) != null) {

                if (mensaje.equalsIgnoreCase("salir")) {
                    enviarSala( nombre + " salió del chat");
                    break;
                }

                enviarSala(nombre + ": " + mensaje);
            }

        } catch (IOException e) {
            System.err.println("Error con cliente " + nombre);
        } finally {
            if (sala !=null){
                ServidorChat.salas.get(sala).remove(this);
            }
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }

    private void enviarSala(String mensaje) {
        for (ManejadorClienteChat cliente  : ServidorChat.salas.get(sala)) {
            cliente.salida.println(mensaje);
        }
    }
}