package niti;

import domen.Korisnik;
import domen.Prijava;
import domen.Pozicija;
import domen.Smena;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import logika.Controller;
import transfer.KlijentskiZahtev;
import transfer.ServerskiOdgovor;
import operacije.Operacije;

/**
 * @author mihajlo
 * @student Mihajlo Ranđelović 2023/0206
 * @predmet Računarske mreže i telekomunikacije
 * @fakultet Fakultet organizacionih nauka
 */
public class ObradaKlijentskihZahteva extends Thread {
    private Socket socket;
    private boolean kraj = false;
    private Korisnik ulogovaniKorisnik = null;
    private PokreniServer server;
    
    public ObradaKlijentskihZahteva(Socket socket, PokreniServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            posaljiOdgovor(new ServerskiOdgovor(true, 
                "Uspešno ste se povezali na server Australian Open 2026!"));
            
            while (!kraj) {
                KlijentskiZahtev zahtev = primiZahtev();
                
                if (zahtev == null) {
                    break;
                }
                
                ServerskiOdgovor odgovor = obradiZahtev(zahtev);
                posaljiOdgovor(odgovor);
                
                // Ako je logout, prekini
                if (zahtev.getOperacija() == Operacije.LOGOUT) {
                    break;
                }
            }
            
        } catch (Exception e) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName())
                .log(Level.SEVERE, "Greška u obradi klijenta", e);
        } finally {
            zatvoriKonekciju();
        }
    }
    
    private ServerskiOdgovor obradiZahtev(KlijentskiZahtev zahtev) {
        try {
            Controller controller = Controller.getInstance();
            
            switch (zahtev.getOperacija()) {
                case REGISTER:
                    return obradiRegistraciju(zahtev, controller);
                    
                case LOGIN:
                    return obradiLogin(zahtev, controller);
                    
                case PRIJAVA_VOLONTERA:
                    return obradiPrijavuVolontera(zahtev, controller);
                    
                case PREGLED_PRIJAVA:
                    return obradiPregledPrijava(zahtev, controller);
                    
                case IZMENA_PRIJAVE:
                    return obradiIzmenuPrijave(zahtev, controller);
                    
                case OTKAZIVANJE_PRIJAVE:
                    return obradiOtkazivanje(zahtev, controller);
                    
                case LOGOUT:
                    // Odjavi korisnika iz liste aktivnih
                    if (ulogovaniKorisnik != null) {
                        controller.odjaviKorisnika(ulogovaniKorisnik.getUsername());
                    }
                    ulogovaniKorisnik = null;
                    return new ServerskiOdgovor(true, "Uspešno ste se odjavili!");
                    
                default:
                    return new ServerskiOdgovor(null, "Nepoznata operacija!");
            }
            
        } catch (Exception e) {
            return new ServerskiOdgovor(null, "Greška: " + e.getMessage());
        }
    }
    
    private ServerskiOdgovor obradiRegistraciju(KlijentskiZahtev zahtev, Controller controller) {
        Korisnik korisnik = (Korisnik) zahtev.getParametar();
        String greska = controller.registrujKorisnika(korisnik);
        
        if (greska == null) {
            return new ServerskiOdgovor(true, "Uspešno ste se registrovali!");
        } else {
            return new ServerskiOdgovor(null, greska);
        }
    }
    
    private ServerskiOdgovor obradiLogin(KlijentskiZahtev zahtev, Controller controller) {
        Map<String, String> kredencijali = (Map<String, String>) zahtev.getParametar();
        String username = kredencijali.get("username");
        String password = kredencijali.get("password");
        
        ulogovaniKorisnik = controller.prijaviKorisnika(username, password);
        
        if (ulogovaniKorisnik != null) {
            return new ServerskiOdgovor(ulogovaniKorisnik, "Uspešno ste se prijavili!");
        } else {
            return new ServerskiOdgovor(null, "Pogrešno korisničko ime ili lozinka!");
        }
    }
    
    private ServerskiOdgovor obradiPrijavuVolontera(KlijentskiZahtev zahtev, Controller controller) {
        if (zahtev.getParametar() instanceof Prijava) {
            // Neprijavljeni korisnik - unosi sve podatke
            Prijava prijava = (Prijava) zahtev.getParametar();
            String greska = controller.prijaviVolontera(prijava, null);
            
            if (greska == null) {
                return new ServerskiOdgovor(prijava, 
                    "Uspešno ste prijavljeni! Proverite tekstualni fajl sa potvrdom.");
            } else {
                return new ServerskiOdgovor(null, greska);
            }
        } else {
            // Ulogovani korisnik - unosi samo datum, smenu i poziciju
            Map<String, Object> podaci = (Map<String, Object>) zahtev.getParametar();
            
            if (ulogovaniKorisnik == null) {
                return new ServerskiOdgovor(null, "Niste ulogovani!");
            }
            
            Prijava prijava = new Prijava();
            prijava.setJmbg(ulogovaniKorisnik.getJmbg());
            prijava.setEmail(ulogovaniKorisnik.getEmail());
            prijava.setIme(ulogovaniKorisnik.getIme());
            prijava.setPrezime(ulogovaniKorisnik.getPrezime());
            prijava.setDatumVolontiranja((LocalDateTime) podaci.get("datum"));
            prijava.setSmena((Smena) podaci.get("smena"));
            prijava.setPozicija((Pozicija) podaci.get("pozicija"));
            
            String greska = controller.prijaviVolontera(prijava, ulogovaniKorisnik);
            
            if (greska == null) {
                return new ServerskiOdgovor(prijava, 
                    "Uspešno ste prijavljeni! Proverite tekstualni fajl sa potvrdom.");
            } else {
                return new ServerskiOdgovor(null, greska);
            }
        }
    }
    
    /**
     * Pregled prijava
     */
    @SuppressWarnings("unchecked")
    private ServerskiOdgovor obradiPregledPrijava(KlijentskiZahtev zahtev, Controller controller) {
        if (ulogovaniKorisnik != null) {
            // Ulogovani korisnik
            List<Prijava> prijave = controller.pregledPrijava(
                ulogovaniKorisnik.getJmbg(), 
                ulogovaniKorisnik.getEmail());
            
            return new ServerskiOdgovor(prijave, "Lista prijava");
        }
        return new ServerskiOdgovor(null, "GREŠKA");
    }
    
    private ServerskiOdgovor obradiIzmenuPrijave(KlijentskiZahtev zahtev, Controller controller) {
        Map<String, Object> podaci = (Map<String, Object>) zahtev.getParametar();
        
        Long prijavaId = (Long) podaci.get("prijavaId");
        LocalDateTime noviDatum = (LocalDateTime) podaci.get("datum");
        Smena novaSmena = (Smena) podaci.get("smena");
        Pozicija novaPozicija = (Pozicija) podaci.get("pozicija");
        String jmbg;
        
        String greska = null;
        if (ulogovaniKorisnik != null) {
            jmbg = ulogovaniKorisnik.getJmbg();
            greska = controller.izmeniPrijavu(prijavaId, noviDatum, novaSmena, novaPozicija, jmbg);
        }
        if (greska == null) {
            return new ServerskiOdgovor(true, "Prijava uspešno izmenjena!");
        } else {
            return new ServerskiOdgovor(null, greska);
        }
    }
    
    private ServerskiOdgovor obradiOtkazivanje(KlijentskiZahtev zahtev, Controller controller) {
        Map<String, Object> podaci = (Map<String, Object>) zahtev.getParametar();
        
        Long prijavaId = (Long) podaci.get("prijavaId");
        String jmbg;
        
        if (ulogovaniKorisnik != null) {
            jmbg = ulogovaniKorisnik.getJmbg();
        } else {
            jmbg = (String) podaci.get("jmbg");
        }
        
        String greska = controller.otkaziPrijavu(prijavaId, jmbg);
        
        if (greska == null) {
            return new ServerskiOdgovor(true, "Prijava uspešno otkazana!");
        } else {
            return new ServerskiOdgovor(null, greska);
        }
    }
    
    /**
     * Prijem zahteva od klijenta
     */
    private KlijentskiZahtev primiZahtev() {
        try {
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            return (KlijentskiZahtev) ois.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName())
                .log(Level.WARNING, "Greška pri primanju zahteva", ex);
            return null;
        }
    }
    
    /**
     * Slanje odgovora klijentu
     */
    private void posaljiOdgovor(ServerskiOdgovor odgovor) {
        try {
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            oos.writeObject(odgovor);
            oos.flush();
        } catch (IOException ex) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName())
                .log(Level.WARNING, "Greška pri slanju odgovora", ex);
        }
    }
    
    /**
     * Zatvaranje konekcije
     */
    private void zatvoriKonekciju() {
        // Odjavi korisnika ako je bio prijavljen
        if (ulogovaniKorisnik != null) {
            Controller.getInstance().odjaviKorisnika(ulogovaniKorisnik.getUsername());
            ulogovaniKorisnik = null;
        }
        
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
                System.out.println("Klijent se diskonektovao: " + socket.getInetAddress());
            }
        } catch (IOException ex) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName())
                .log(Level.SEVERE, null, ex);
        }
    }

    public boolean isKraj() {
        return kraj;
    }

    public void setKraj(boolean kraj) {
        this.kraj = kraj;
        zatvoriKonekciju();
    }
}
