/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package domen;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author mihajlo
 * @student Mihajlo Ranđelović 2023/0206
 * @predmet Računarske mreže i telekomunikacije
 * @fakultet Fakultet organizacionih nauka
 */
public class Korisnik implements Serializable {
    private String username;
    private String password;
    private String ime;
    private String prezime;
    private String jmbg;
    private String email;
    private LocalDateTime datumRegistracije;
    private List<Prijava> prijave;
    private Set<Pozicija> dozvoljenePozicije; // Maksimalno 2 različite pozicije

    public Korisnik() {
        this.prijave = new ArrayList<>();
        this.dozvoljenePozicije = new HashSet<>();
        this.datumRegistracije = LocalDateTime.now();
    }

    public Korisnik(String username, String password, String ime, String prezime, String jmbg, String email) {
        this.username = username;
        this.password = password;
        this.ime = ime;
        this.prezime = prezime;
        this.jmbg = jmbg;
        this.email = email;
        this.prijave = new ArrayList<>();
        this.dozvoljenePozicije = new HashSet<>();
        this.datumRegistracije = LocalDateTime.now();
    }

    public List<Prijava> getPrijave() {
        return prijave;
    }

    public void setPrijave(List<Prijava> prijave) {
        this.prijave = prijave;
    }

    public Set<Pozicija> getDozvoljenePozicije() {
        return dozvoljenePozicije;
    }

    public void setDozvoljenePozicije(Set<Pozicija> dozvoljenePozicije) {
        this.dozvoljenePozicije = dozvoljenePozicije;
    }

    public LocalDateTime getDatumRegistracije() {
        return datumRegistracije;
    }

    public void setDatumRegistracije(LocalDateTime datumRegistracije) {
        this.datumRegistracije = datumRegistracije;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    @Override
    public String toString() {
        return "Korisnik{" +
                "username='" + username + '\'' +
                ", ime='" + ime + '\'' +
                ", prezime='" + prezime + '\'' +
                ", jmbg='" + jmbg + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
