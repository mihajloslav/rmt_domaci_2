package logika;

import domen.Korisnik;
import domen.Prijava;
import domen.Pozicija;
import domen.Smena;
import domen.StatusPrijave;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
/**
 * @author mihajlo
 * @student Mihajlo Ranđelović 2023/0206
 * @predmet Računarske mreže i telekomunikacije
 * @fakultet Fakultet organizacionih nauka
 */

public class Controller {
    private static Controller instance;
    private List<Korisnik> korisnici = new ArrayList<>();
    private List<Prijava> prijave = new ArrayList<>();
    private List<String> aktivniKorisnici = new ArrayList<>(); // Lista trenutno prijavljenih username-ova
    private Long nextPrijavaId = 1L;
    
    private static final String KORISNICI_FILE = "korisnici.dat";
    private static final String PRIJAVE_FILE = "prijave.dat";
    private static final LocalDa1te DATUM_FINALA = LocalDate.of(2026, 2, 3);
    
    // Email regex pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    private Controller() {
        ucitajPodatke();
    }
    
    public static Controller getInstance() {
        if (instance == null) {
            instance = new Controller();
        }
        return instance;
    }
    
    /**
     * Vraća: null ako je uspešno, poruku greške ako nije
     * Format uspešnog odgovora: "SUCCESS|<broj_povezanih_prijava>"
     */
    public synchronized String registrujKorisnika(Korisnik korisnik) {
        try {
            if (korisnik.getUsername() == null || korisnik.getUsername().trim().isEmpty()) {
                return "Username ne može biti prazan!";
            }
            
            for (Korisnik k : korisnici) {
                if (k.getUsername().equals(korisnik.getUsername())) {
                    return "Username već postoji!";
                }
            }
            
            if (korisnik.getPassword() == null || korisnik.getPassword().length() < 4) {
                return "Password mora imati najmanje 4 karaktera!";
            }
            
            if (korisnik.getIme() == null || korisnik.getIme().trim().isEmpty()) {
                return "Ime ne može biti prazno!";
            }
            
            if (korisnik.getPrezime() == null || korisnik.getPrezime().trim().isEmpty()) {
                return "Prezime ne može biti prazno!";
            }
            
            String greska = validirajJMBG(korisnik.getJmbg());
            if (greska != null) {
                return greska;
            }
            
            greska = validirajEmail(korisnik.getEmail());
            if (greska != null) {
                return greska;
            }
            
            // Provera da li JMBG već postoji među REGISTROVANIM korisnicima
            for (Korisnik k : korisnici) {
                if (k.getJmbg().equals(korisnik.getJmbg())) {
                    return "JMBG već postoji u sistemu!";
                }
            }
            
            // Provera da li email već postoji
            for (Korisnik k : korisnici) {
                if (k.getEmail().equalsIgnoreCase(korisnik.getEmail())) {
                    return "Email adresa već postoji u sistemu!";
                }
            }
            
            // Dodaj korisnika
            korisnici.add(korisnik);
            
            // VAŽNO: Poveži postojeće guest prijave sa novim nalogom
            // Ako gost prijavi volontiranje pre registracije, pri registraciji
            // treba da se te prijave automatski povežu sa novim nalogom
            int brojPovezanihPrijava = 0;
            for (Prijava p : prijave) {
                if (p.getJmbg().equals(korisnik.getJmbg())) {
                    // Ažuriraj email i ostale podatke ako se razlikuju
                    p.setEmail(korisnik.getEmail());
                    p.setIme(korisnik.getIme());
                    p.setPrezime(korisnik.getPrezime());
                    brojPovezanihPrijava++;
                }
            }
            
            sacuvajPodatke();
            
            if (brojPovezanihPrijava > 0) {
                System.out.println("INFO: Povezano " + brojPovezanihPrijava + 
                    " prijava(e) sa novim nalogom za JMBG: " + korisnik.getJmbg());
                // Vraćamo specijalni format da bi server mogao da pošalje informativnu poruku
                return "SUCCESS|" + brojPovezanihPrijava;
            }
            
            return null; // Uspeh bez povezanih prijava
            
        } catch (Exception e) {
            return "Greška pri registraciji: " + e.getMessage();
        }
    }
    
    public Korisnik prijaviKorisnika(String username, String password) {
        for (Korisnik k : korisnici) {
            if (k.getUsername().equals(username) && k.getPassword().equals(password)) {
                // Dodaj u listu aktivnih ako već nije
                if (!aktivniKorisnici.contains(username)) {
                    aktivniKorisnici.add(username);
                    System.out.println("Korisnik '" + username + "' se prijavio. Aktivnih: " + aktivniKorisnici.size());
                }
                return k;
            }
        }
        return null;
    }
    
    public void odjaviKorisnika(String username) {
        if (username != null && aktivniKorisnici.remove(username)) {
            System.out.println("Korisnik '" + username + "' se odjavio. Aktivnih: " + aktivniKorisnici.size());
        }
    }
    
    /**
     * Proverava da li JMBG pripada već registrovanom korisniku
     * @param jmbg JMBG za proveru
     * @return true ako JMBG pripada registrovanom korisniku, false inače
     */
    public synchronized boolean daLiJMBGPripadaRegistrovanomKorisniku(String jmbg) {
        for (Korisnik k : korisnici) {
            if (k.getJmbg().equals(jmbg)) {
                return true;
            }
        }
        return false;
    }

    public int getBrojAktivnihKorisnika() {
        return aktivniKorisnici.size();
    }
    
    public synchronized String prijaviVolontera(Prijava prijava, Korisnik korisnik) {
        try {
            String greska = validirajJMBG(prijava.getJmbg());
            if (greska != null) return greska;
            
            greska = validirajEmail(prijava.getEmail());
            if (greska != null) return greska;
            
            LocalDate datumVolontiranja = prijava.getDatumVolontiranja().toLocalDate();
            LocalDate sutra = LocalDate.now().plusDays(1);
            
            if (datumVolontiranja.isBefore(sutra)) {
                return "Datum volontiranja ne može biti pre narednog dana!";
            }
            
            if (datumVolontiranja.isAfter(DATUM_FINALA)) {
                return "Datum volontiranja ne može biti posle finala (01.02.2026)!";
            }
            
            // Provera maksimalno jedna prijava po danu
            for (Prijava p : prijave) {
                if (p.getJmbg().equals(prijava.getJmbg()) 
                    && p.getDatumVolontiranja().toLocalDate().equals(datumVolontiranja)) {
                    return "Već imate prijavu za ovaj dan!";
                }
            }
            
            // Provera ograničenja pozicija (maksimalno 2 različite)
            if (korisnik != null) {
                if (korisnik.getDozvoljenePozicije().size() < 2) {
                    korisnik.getDozvoljenePozicije().add(prijava.getPozicija());
                } else if (!korisnik.getDozvoljenePozicije().contains(prijava.getPozicija())) {
                    return "Možete se prijaviti samo na pozicije: " + 
                           korisnik.getDozvoljenePozicije().toString();
                }
            }
            
            // Provera ograničenja smena
            int brojVecernjih = 0;
            for (Prijava p : prijave) {
                if (p.getJmbg().equals(prijava.getJmbg()) && p.getSmena() == Smena.VECERNJA) {
                    brojVecernjih++;
                }
            }
            
            if (prijava.getSmena() == Smena.VECERNJA && brojVecernjih >= 3) {
                return "Možete biti u maksimalno 3 večernje smene!";
            }
            
            int brojPopodnevnih = 0;
            for (Prijava p : prijave) {
                if (p.getJmbg().equals(prijava.getJmbg()) && p.getSmena() == Smena.POPODNEVNA) {
                    brojPopodnevnih++;
                }
            }
            
            if (prijava.getSmena() == Smena.POPODNEVNA && brojPopodnevnih >= 5) {
                return "Možete biti u maksimalno 5 popodnevnih smena!";
            }
            
            // Dodaj prijavu
            prijava.setId(nextPrijavaId++);
            prijave.add(prijava);
            
            // Generiši tekstualni fajl
            generisiPotvrdu(prijava);
            
            sacuvajPodatke();
            return null; // Uspeh
            
        } catch (Exception e) {
            return "Greška pri prijavi: " + e.getMessage();
        }
    }
    
    public synchronized List<Prijava> pregledPrijava(String jmbg, String email) {
        azurirajStatusePrijava();
        
        List<Prijava> rezultat = new ArrayList<>();
        for (Prijava p : prijave) {
            // Ako je email null (gost), proveravamo samo JMBG
            if (email == null) {
                if (p.getJmbg().equals(jmbg)) {
                    rezultat.add(p);
                }
            } else {
                // Za registrovane korisnike proveravamo i JMBG i email
                if (p.getJmbg().equals(jmbg) && p.getEmail().equals(email)) {
                    rezultat.add(p);
                }
            }
        }
        return rezultat;
    }
    
    public synchronized List<Prijava> pregledSvihPrijava() {
        azurirajStatusePrijava();
        return new ArrayList<>(prijave); // Vraća kopiju liste svih prijava
    }
    
    public synchronized String izmeniPrijavu(Long prijavaId, LocalDateTime noviDatum, 
                                            Smena novaSmena, Pozicija novaPozicija, 
                                            String jmbg) {
        try {
            Prijava prijava = null;
            for (Prijava p : prijave) {
                if (p.getId().equals(prijavaId) && p.getJmbg().equals(jmbg)) {
                    prijava = p;
                    break;
                }
            }
            
            if (prijava == null) {
                return "Prijava nije pronađena!";
            }
            
            // Provera da li je prijava zaključana
            LocalDateTime sada = LocalDateTime.now();
            long satiDoSmene = ChronoUnit.HOURS.between(sada, prijava.getDatumVolontiranja());
            
            if (satiDoSmene < 24) {
                return "Prijava se ne može izmeniti, ostalo je manje od 24h do smene!";
            }
            
            if (noviDatum != null) {
                LocalDate noviDatumDate = noviDatum.toLocalDate();
                LocalDate sutra = LocalDate.now().plusDays(1);
                
                if (noviDatumDate.isBefore(sutra)) {
                    return "Datum volontiranja ne može biti pre narednog dana!";
                }
                
                if (noviDatumDate.isAfter(DATUM_FINALA)) {
                    return "Datum volontiranja ne može biti posle finala (01.02.2026)!";
                }
                
                // Provera da li već postoji prijava za novi datum
                for (Prijava p : prijave) {
                    if (!p.getId().equals(prijavaId) 
                        && p.getJmbg().equals(jmbg)
                        && p.getDatumVolontiranja().toLocalDate().equals(noviDatumDate)) {
                        return "Već imate prijavu za taj dan!";
                    }
                }
                
                prijava.setDatumVolontiranja(noviDatum);
            }
            
            // Provera ograničenja smena
            if (novaSmena != null && novaSmena != prijava.getSmena()) {
                int brojVecernjih = 0;
                for (Prijava p : prijave) {
                    if (!p.getId().equals(prijavaId) 
                        && p.getJmbg().equals(jmbg)
                        && p.getSmena() == Smena.VECERNJA) {
                        brojVecernjih++;
                    }
                }
                
                if (novaSmena == Smena.VECERNJA && brojVecernjih >= 3) {
                    return "Možete biti u maksimalno 3 večernje smene!";
                }
                
                int brojPopodnevnih = 0;
                for (Prijava p : prijave) {
                    if (!p.getId().equals(prijavaId) 
                        && p.getJmbg().equals(jmbg)
                        && p.getSmena() == Smena.POPODNEVNA) {
                        brojPopodnevnih++;
                    }
                }
                
                if (novaSmena == Smena.POPODNEVNA && brojPopodnevnih >= 5) {
                    return "Možete biti u maksimalno 5 popodnevnih smena!";
                }
                
                prijava.setSmena(novaSmena);
            }
            
            if (novaPozicija != null) {
                prijava.setPozicija(novaPozicija);
            }
            
            sacuvajPodatke();
            return null; // Uspeh
            
        } catch (Exception e) {
            return "Greška pri izmeni: " + e.getMessage();
        }
    }
    
    public synchronized String otkaziPrijavu(Long prijavaId, String jmbg) {
        try {
            Prijava prijava = null;
            for (Prijava p : prijave) {
                if (p.getId().equals(prijavaId) && p.getJmbg().equals(jmbg)) {
                    prijava = p;
                    break;
                }
            }
            
            if (prijava == null) {
                return "Prijava nije pronađena!";
            }
            
            prijave.remove(prijava);
            sacuvajPodatke();
            return null; // Uspeh
            
        } catch (Exception e) {
            return "Greška pri otkazivanju: " + e.getMessage();
        }
    }
    
    private String validirajJMBG(String jmbg) {
        if (jmbg == null || !jmbg.matches("\\d{13}")) {
            return "JMBG mora biti tačno 13 cifara!";
        }
        return null;
    }
    

    private String validirajEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            return "Email adresa nije validna!";
        }
        return null;
    }
    
    private void azurirajStatusePrijava() {
        LocalDateTime sada = LocalDateTime.now();
        
        for (Prijava p : prijave) {
            if (p.getDatumVolontiranja().isBefore(sada)) {
                p.setStatus(StatusPrijave.ZAVRSENA);
            } else {
                long satiDoSmene = ChronoUnit.HOURS.between(sada, p.getDatumVolontiranja());
                if (satiDoSmene < 24) {
                    p.setStatus(StatusPrijave.ZAKLJUCANA);
                } else {
                    p.setStatus(StatusPrijave.U_OBRADI);
                }
            }
        }
    }
    
    private void generisiPotvrdu(Prijava prijava) {
    try {
        File folder = new File("prijave");
        if (!folder.exists()) {
            folder.mkdirs(); 
        }

        String fileName = "prijave/Prijava_" + prijava.getId() + "_" +
                          prijava.getJmbg() + ".txt";

        PrintWriter writer = new PrintWriter(new FileWriter(fileName));

        writer.println("========================================");
        writer.println("   POTVRDA O PRIJAVI ZA VOLONTIRANJE");
        writer.println("   AUSTRALIAN OPEN 2026");
        writer.println("========================================");
        writer.println();

        writer.println("ID Prijave: " + prijava.getId());
        writer.println("Ime: " + prijava.getIme());
        writer.println("Prezime: " + prijava.getPrezime());
        writer.println("JMBG: " + prijava.getJmbg());
        writer.println("Email: " + prijava.getEmail());
        writer.println("Datum volontiranja: " +
                prijava.getDatumVolontiranja().toLocalDate());
        writer.println("Smena: " + prijava.getSmena());
        writer.println("Pozicija: " + prijava.getPozicija());
        writer.println("Datum prijave: " + prijava.getDatumPrijave());

        writer.println();
        writer.println("========================================");
        writer.close();

    } catch (IOException e) {
        System.err.println("Greška pri generisanju potvrde: " + e.getMessage());
    }
}

    
    private void sacuvajPodatke() {
        try {
            ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(KORISNICI_FILE));
            oos.writeObject(korisnici);
            oos.close();
            
            oos = new ObjectOutputStream(new FileOutputStream(PRIJAVE_FILE));
            oos.writeObject(prijave);
            oos.writeObject(nextPrijavaId);
            oos.close();
            
        } catch (IOException e) {
            System.err.println("Greška pri čuvanju podataka: " + e.getMessage());
        }
    }
    
    private void ucitajPodatke() {
        try {
            File file = new File(KORISNICI_FILE);
            if (file.exists()) {
                ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(file));
                korisnici = (List<Korisnik>) ois.readObject();
                ois.close();
            }
            
            // Učitavanje prijava
            file = new File(PRIJAVE_FILE);
            if (file.exists()) {
                ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(file));
                prijave = (List<Prijava>) ois.readObject();
                nextPrijavaId = (Long) ois.readObject();
                ois.close();
            }
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Greška pri učitavanju podataka: " + e.getMessage());
        }
    }
    
    public List<Korisnik> getKorisnici() {
        return korisnici;
    }
    
    public List<Prijava> getPrijave() {
        return prijave;
    }
    public Long getNextPrijavaId() {
        return nextPrijavaId;
    }

    public void setNextPrijavaId(Long nextPrijavaId) {
        this.nextPrijavaId = nextPrijavaId;
    }
}
