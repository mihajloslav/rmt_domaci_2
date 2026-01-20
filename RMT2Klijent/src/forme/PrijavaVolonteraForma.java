package forme;

import domen.*;
import komunikacija.Komunikacija;
import operacije.Operacije;
import transfer.KlijentskiZahtev;
import transfer.ServerskiOdgovor;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Forma za prijavu za volontiranje
 */
public class PrijavaVolonteraForma extends JFrame {
    private Korisnik ulogovaniKorisnik;
    private JTextField txtIme;
    private JTextField txtPrezime;
    private JTextField txtJMBG;
    private JTextField txtEmail;
    private JTextField txtDatum;
    private JComboBox<Smena> cmbSmena;
    private JComboBox<Pozicija> cmbPozicija;
    private JButton btnPrijavi;
    private JButton btnZatvori;
    
    public PrijavaVolonteraForma(Korisnik korisnik) {
        this.ulogovaniKorisnik = korisnik;
        initComponents();
        setTitle("Prijava za volontiranje");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Naslov
        JLabel lblNaslov = new JLabel("PRIJAVA ZA VOLONTIRANJE");
        lblNaslov.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(lblNaslov, gbc);
        
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 1;
        
        // Ako nije ulogovan, treba da unese sve podatke
        if (ulogovaniKorisnik == null) {
            gbc.gridy = row++;
            panel.add(new JLabel("Ime:*"), gbc);
            gbc.gridx = 1;
            txtIme = new JTextField(20);
            panel.add(txtIme, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = row++;
            panel.add(new JLabel("Prezime:*"), gbc);
            gbc.gridx = 1;
            txtPrezime = new JTextField(20);
            panel.add(txtPrezime, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = row++;
            panel.add(new JLabel("JMBG (13 cifara):*"), gbc);
            gbc.gridx = 1;
            txtJMBG = new JTextField(20);
            panel.add(txtJMBG, gbc);
            
            gbc.gridx = 0;
            gbc.gridy = row++;
            panel.add(new JLabel("Email:*"), gbc);
            gbc.gridx = 1;
            txtEmail = new JTextField(20);
            panel.add(txtEmail, gbc);
        } else {
            // Prikaži info o ulogovanom korisniku
            JLabel lblInfo = new JLabel("<html>Prijavljujete se kao:<br>" +
                ulogovaniKorisnik.getIme() + " " + ulogovaniKorisnik.getPrezime() +
                "<br>JMBG: " + ulogovaniKorisnik.getJmbg() + "</html>");
            lblInfo.setFont(new Font("Arial", Font.ITALIC, 12));
            gbc.gridx = 0;
            gbc.gridy = row++;
            gbc.gridwidth = 2;
            panel.add(lblInfo, gbc);
            gbc.gridwidth = 1;
        }
        
        // Datum volontiranja
        gbc.gridx = 0;
        gbc.gridy = row++;
        panel.add(new JLabel("Datum volontiranja (dd.MM.yyyy):*"), gbc);
        gbc.gridx = 1;
        txtDatum = new JTextField(20);
        txtDatum.setToolTipText("Format: dd.MM.yyyy (npr. 25.01.2026)");
        panel.add(txtDatum, gbc);
        
        // Smena
        gbc.gridx = 0;
        gbc.gridy = row++;
        panel.add(new JLabel("Smena:*"), gbc);
        gbc.gridx = 1;
        cmbSmena = new JComboBox<>(Smena.values());
        panel.add(cmbSmena, gbc);
        
        // Pozicija
        gbc.gridx = 0;
        gbc.gridy = row++;
        panel.add(new JLabel("Pozicija:*"), gbc);
        gbc.gridx = 1;
        cmbPozicija = new JComboBox<>(Pozicija.values());
        panel.add(cmbPozicija, gbc);
        
        // Info tekst
        JLabel lblInfo2 = new JLabel("<html><i>Napomena: Možete biti u max. 3 večernje,<br>" +
            "5 popodnevne smene. Jutarnje su neograničene.</i></html>");
        lblInfo2.setFont(new Font("Arial", Font.PLAIN, 10));
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        panel.add(lblInfo2, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        btnPrijavi = new JButton("Prijavi se");
        btnPrijavi.addActionListener(this::btnPrijaviActionPerformed);
        buttonPanel.add(btnPrijavi);
        
        btnZatvori = new JButton("Zatvori");
        btnZatvori.addActionListener(evt -> dispose());
        buttonPanel.add(btnZatvori);
        
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);
        
        add(panel);
        pack();
    }
    
    private void btnPrijaviActionPerformed(ActionEvent evt) {
        try {
            // Validacija datuma
            String datumStr = txtDatum.getText().trim();
            if (datumStr.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Unesite datum volontiranja!",
                    "Upozorenje", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            LocalDate datum;
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
                datum = LocalDate.parse(datumStr, formatter);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Datum mora biti u formatu dd.MM.yyyy!",
                    "Greška", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            LocalDateTime datumVolontiranja = datum.atTime(9, 0); // Default vreme
            Smena smena = (Smena) cmbSmena.getSelectedItem();
            Pozicija pozicija = (Pozicija) cmbPozicija.getSelectedItem();
            
            Komunikacija kom = Komunikacija.getInstance();
            KlijentskiZahtev zahtev;
            
            if (ulogovaniKorisnik == null) {
                // Neprijavljeni korisnik - šalje sve podatke
                String ime = txtIme.getText().trim();
                String prezime = txtPrezime.getText().trim();
                String jmbg = txtJMBG.getText().trim();
                String email = txtEmail.getText().trim();
                
                if (ime.isEmpty() || prezime.isEmpty() || jmbg.isEmpty() || email.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                        "Sva polja su obavezna!",
                        "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                Prijava prijava = new Prijava();
                prijava.setIme(ime);
                prijava.setPrezime(prezime);
                prijava.setJmbg(jmbg);
                prijava.setEmail(email);
                prijava.setDatumVolontiranja(datumVolontiranja);
                prijava.setSmena(smena);
                prijava.setPozicija(pozicija);
                
                zahtev = new KlijentskiZahtev(Operacije.PRIJAVA_VOLONTERA, prijava);
                
            } else {
                // Ulogovani korisnik - šalje samo datum, smenu i poziciju
                Map<String, Object> podaci = new HashMap<>();
                podaci.put("datum", datumVolontiranja);
                podaci.put("smena", smena);
                podaci.put("pozicija", pozicija);
                
                zahtev = new KlijentskiZahtev(Operacije.PRIJAVA_VOLONTERA, podaci);
            }
            
            kom.posaljiZahtev(zahtev);
            ServerskiOdgovor odgovor = kom.primiOdgovor();
            
            if (odgovor.getOdgovor() != null) {
                JOptionPane.showMessageDialog(this, odgovor.getPoruka());
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    odgovor.getPoruka(),
                    "Greška", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Greška: " + e.getMessage(),
                "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }
}
