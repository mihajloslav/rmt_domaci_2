package domen;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author mihajlo
 * @student Mihajlo Ranđelović 2023/0206
 * @predmet Računarske mreže i telekomunikacije
 * @fakultet Fakultet organizacionih nauka
 */
public class Prijava implements Serializable {
    private Long id;
    private String jmbg;
    private String email;
    private String ime;
    private String prezime;
    private LocalDateTime datumVolontiranja;
    private Smena smena;
    private Pozicija pozicija;
    private LocalDateTime datumPrijave;
    private StatusPrijave status;

    public Prijava() {
        this.datumPrijave = LocalDateTime.now();
        this.status = StatusPrijave.U_OBRADI;
    }

    public Prijava(Long id, String jmbg, String email, String ime, String prezime, 
                   LocalDateTime datumVolontiranja, Smena smena, Pozicija pozicija) {
        this.id = id;
        this.jmbg = jmbg;
        this.email = email;
        this.ime = ime;
        this.prezime = prezime;
        this.datumVolontiranja = datumVolontiranja;
        this.smena = smena;
        this.pozicija = pozicija;
        this.datumPrijave = LocalDateTime.now();
        this.status = StatusPrijave.U_OBRADI;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getJmbg() {
        return jmbg;
    }

    public void setJmbg(String jmbg) {
        this.jmbg = jmbg;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public String getPrezime() {
        return prezime;
    }

    public void setPrezime(String prezime) {
        this.prezime = prezime;
    }

    public LocalDateTime getDatumVolontiranja() {
        return datumVolontiranja;
    }

    public void setDatumVolontiranja(LocalDateTime datumVolontiranja) {
        this.datumVolontiranja = datumVolontiranja;
    }

    public Smena getSmena() {
        return smena;
    }

    public void setSmena(Smena smena) {
        this.smena = smena;
    }

    public Pozicija getPozicija() {
        return pozicija;
    }

    public void setPozicija(Pozicija pozicija) {
        this.pozicija = pozicija;
    }

    public LocalDateTime getDatumPrijave() {
        return datumPrijave;
    }

    public void setDatumPrijave(LocalDateTime datumPrijave) {
        this.datumPrijave = datumPrijave;
    }

    public StatusPrijave getStatus() {
        return status;
    }

    public void setStatus(StatusPrijave status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Prijava{" +
                "id=" + id +
                ", ime='" + ime + '\'' +
                ", prezime='" + prezime + '\'' +
                ", jmbg='" + jmbg + '\'' +
                ", email='" + email + '\'' +
                ", datumVolontiranja=" + datumVolontiranja +
                ", smena=" + smena +
                ", pozicija=" + pozicija +
                ", datumPrijave=" + datumPrijave +
                ", status=" + status +
                '}';
    }
}
