package komunikacija;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;
import transfer.KlijentskiZahtev;
import transfer.ServerskiOdgovor;
/**
 * @author mihajlo
 * @student Mihajlo Ranđelović 2023/0206
 * @predmet Računarske mreže i telekomunikacije
 * @fakultet Fakultet organizacionih nauka
 */

public class Komunikacija {
    private static Komunikacija instance;
    private Socket socket;
    private boolean konektovan = false;
    
    private Komunikacija() {
    }
    
    public static Komunikacija getInstance() {
        if (instance == null) {
            instance = new Komunikacija();
        }
        return instance;
    }
    
    public boolean poveziSe(String host, int port) {
        try {
            socket = new Socket(host, port);
            konektovan = true;
            
            ServerskiOdgovor odgovor = primiOdgovor();
            if (odgovor != null) {
                System.out.println("Server: " + odgovor.getPoruka());
            }
            
            return true;
            
        } catch (IOException ex) {
            Logger.getLogger(Komunikacija.class.getName())
                .log(Level.SEVERE, "Greška pri povezivanju sa serverom", ex);
            konektovan = false;
            return false;
        }
    }
    
    public boolean poveziSe() {
        return poveziSe("localhost", 9000);
    }
    
    public ServerskiOdgovor primiOdgovor() {
        try {
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            return (ServerskiOdgovor) ois.readObject();
            
        } catch (IOException ex) {
            Logger.getLogger(Komunikacija.class.getName())
                .log(Level.SEVERE, "Greška pri primanju odgovora", ex);
            diskonektujSe();
            return null;
            
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(Komunikacija.class.getName())
                .log(Level.SEVERE, "Nepoznat tip odgovora", ex);
            return null;
        }
    }
    
    public void posaljiZahtev(KlijentskiZahtev zahtev) {
        try {
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            oos.writeObject(zahtev);
            oos.flush();
            
        } catch (IOException ex) {
            Logger.getLogger(Komunikacija.class.getName())
                .log(Level.SEVERE, "Greška pri slanju zahteva", ex);
            diskonektujSe();
        }
    }
    
    public void diskonektujSe() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
                System.out.println("Diskonektovan od servera.");
            }
            konektovan = false;
            
        } catch (IOException ex) {
            Logger.getLogger(Komunikacija.class.getName())
                .log(Level.SEVERE, "Greška pri diskonektovanju", ex);
        }
    }
    
    public boolean isKonektovan() {
        return konektovan && socket != null && !socket.isClosed();
    }
    
    public static void resetInstance() {
        if (instance != null) {
            instance.diskonektujSe();
            instance = null;
        }
    }
}
