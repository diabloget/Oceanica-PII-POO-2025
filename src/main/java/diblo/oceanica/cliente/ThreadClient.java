/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package diblo.oceanica.cliente;

import diblo.oceanica.models.commands.Command;
import java.io.IOException;
import java.io.EOFException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 
 * @author diego
 */
public class ThreadClient extends Thread{
    private Client client;
    
    private boolean isRunning = true;

    public ThreadClient(Client client) {
        this.client = client;

    }
    
    public void run (){
        
        Command comandoRecibido;
        while (isRunning){
            try {
                comandoRecibido = (Command) client.objectListener.readObject();
                // En lugar de solo mostrarlo, procesamos el comando en el cliente.
                comandoRecibido.processInClient(client);
            } catch (EOFException ex) {
                client.getApp().writeLog("Se ha perdido la conexión con el servidor.");
                isRunning = false; // Terminar el hilo si el servidor cierra la conexión.
            } catch (IOException ex) {
                client.getApp().writeLog("Error de I/O en el hilo del cliente: " + ex.getMessage());
                isRunning = false;
            } catch (ClassNotFoundException ex) {
                client.getApp().writeLog("Error de deserialización o clase no encontrada en el hilo del cliente: " + ex.getMessage());
            }
        }
        
    }
    
    

    
}
