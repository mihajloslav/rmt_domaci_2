package niti;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import logika.Controller;

/**
 * @author mihajlo
 * @student Mihajlo Ranđelović 2023/0206
 * @predmet Računarske mreže i telekomunikacije
 * @fakultet Fakultet organizacionih nauka
 */
public class PokreniServer extends Thread {
    private boolean kraj = false;
    private List<ObradaKlijentskihZahteva> klijenti;
    private final int port = 9000;
    private ServerSocket serverSocket;

    public PokreniServer() {
        klijenti = new ArrayList<>();
    }
    
    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Server je pokrenut na portu: " + port);
            
            while (!kraj) {
                try {
                    Socket s = serverSocket.accept();
                    System.out.println("Novi klijent se povezao: " + s.getInetAddress());
                    
                    ObradaKlijentskihZahteva klijent = new ObradaKlijentskihZahteva(s, this);
                    klijenti.add(klijent);
                    klijent.start();
                    
                } catch (IOException ex) {
                    if (!kraj) {
                        Logger.getLogger(PokreniServer.class.getName()).log(Level.SEVERE, null, ex);
                    }
                }
            }
            
        } catch (IOException ex) {
            Logger.getLogger(PokreniServer.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            zatvoriServer();
        }
    }
    
    public void zatvoriServer() {
        kraj = true;
        
        
        for (ObradaKlijentskihZahteva klijent : klijenti) {
            klijent.setKraj(true);
        }
        
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
                System.out.println("Server je zaustavljen.");
            } catch (IOException ex) {
                Logger.getLogger(PokreniServer.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    public boolean isKraj() {
        return kraj;
    }

    public void setKraj(boolean kraj) {
        this.kraj = kraj;
    }

    public List<ObradaKlijentskihZahteva> getKlijenti() {
        return klijenti;
    }
    
    
    
}
