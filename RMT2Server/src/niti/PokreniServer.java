/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package niti;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mihajlo
 */
public class PokreniServer extends Thread{
    private boolean kraj = false;
    private List<ObradaKlijentskihZahteva> klijenti;
    private final int port = 9000;

    public PokreniServer() {
        klijenti = new ArrayList<>();
    }
    
    @Override
    public void run() {
        
        try {
            ServerSocket ss = new ServerSocket(port);
            System.out.println("Server je pokrenut na portu: " + port);
            while(!kraj){
                Socket s = ss.accept();
                System.out.println("Novi klijent se povezao!!!");
                ObradaKlijentskihZahteva klijent = new ObradaKlijentskihZahteva(s);
                klijent.start();
                
                
            }
        } catch (IOException ex) {
            System.getLogger(ObradaKlijentskihZahteva.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public boolean isKraj() {
        return kraj;
    }

    public void setKraj(boolean kraj) {
        this.kraj = kraj;
    }
    
    
    
}
