/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package niti;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import transfer.KlijentskiZahtev;
import transfer.ServerskiOdgovor;
import operacije.Operacije;

/**
 *
 * @author mihajlo
 */
public class ObradaKlijentskihZahteva extends Thread{
    private Socket s;
    private boolean kraj = false;
    
    
    public ObradaKlijentskihZahteva(Socket socket) {
        this.s = socket;
    }

    @Override
    public void run() {
        while(!kraj){
            KlijentskiZahtev kz = (KlijentskiZahtev) primiZahtev();
            switch (kz.getOperacija()) {
                case Operacije.LOGIN:
                    
                    break;
                default:
                    throw new AssertionError();
            }
        
        }
    }
    
    
    
    
    private Object primiZahtev(){
        ObjectInputStream ois;
        try {
            ois = new ObjectInputStream(s.getInputStream());
            return ois.readObject();
        }catch (ClassNotFoundException ex) {
            System.getLogger(ObradaKlijentskihZahteva.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }catch (IOException ex) {
            System.getLogger(ObradaKlijentskihZahteva.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

        return null;
    }
    
    
    private void posaljiOdgovor(ServerskiOdgovor so){
        ObjectOutputStream oos = null;
        try {
            oos = new ObjectOutputStream(s.getOutputStream());
            oos.writeObject(so);
            oos.flush();
        } catch (IOException ex) {
            System.getLogger(ObradaKlijentskihZahteva.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        } finally {
            try {
                oos.close();
            } catch (IOException ex) {
                System.getLogger(ObradaKlijentskihZahteva.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        }
        
    }

    public boolean isKraj() {
        return kraj;
    }

    public void setKraj(boolean kraj) {
        this.kraj = kraj;
    }
}
