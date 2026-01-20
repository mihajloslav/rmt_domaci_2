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
 * Forma za izmenu prijave
 */
public class IzmenaForma extends JFrame {
    private Long prijavaId;
    private Korisnik ulogovaniKorisnik;
    private PregledPrijavaForma parentForma;
    private JTextField txtDatum;
    private JComboBox<Smena> cmbSmena;
    private JComboBox<Pozicija> cmbPozicija;
    private JButton btnSacuvaj;
    private JButton btnOdustani;
    
    public IzmenaForma(Long prijavaId, Korisnik korisnik, PregledPrijavaForma parent) {
        this.prijavaId = prijavaId;
        this.ulogovaniKorisnik = korisnik;
        this.parentForma = parent;
        initComponents();
        setTitle("Izmena prijave");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parent);
    }
    
    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Naslov
        JLabel lblNaslov = new JLabel("IZMENA PRIJAVE");
        lblNaslov.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(lblNaslov, gbc);
        
        JLabel lblInfo = new JLabel("Unesite nove podatke (ostavite prazno ako ne menjate):");
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 12));
        gbc.gridy = 1;
        panel.add(lblInfo, gbc);
        
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Datum
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Novi datum (dd.MM.yyyy):"), gbc);
        gbc.gridx = 1;
        txtDatum = new JTextField(20);
        txtDatum.setToolTipText("Ostavite prazno ako ne menjate");
        panel.add(txtDatum, gbc);
        
        // Smena
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Nova smena:"), gbc);
        gbc.gridx = 1;
        cmbSmena = new JComboBox<>(Smena.values());
        cmbSmena.insertItemAt(null, 0);
        cmbSmena.setSelectedIndex(0);
        panel.add(cmbSmena, gbc);
        
        // Pozicija
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Nova pozicija:"), gbc);
        gbc.gridx = 1;
        cmbPozicija = new JComboBox<>(Pozicija.values());
        cmbPozicija.insertItemAt(null, 0);
        cmbPozicija.setSelectedIndex(0);
        panel.add(cmbPozicija, gbc);
        
        // Napomena
        JLabel lblNapomena = new JLabel("<html><i>Napomena: Prijava se može izmeniti<br>" +
            "maksimalno 24h pre datuma smene.</i></html>");
        lblNapomena.setFont(new Font("Arial", Font.PLAIN, 10));
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        panel.add(lblNapomena, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        btnSacuvaj = new JButton("Sačuvaj izmene");
        btnSacuvaj.addActionListener(this::btnSacuvajActionPerformed);
        buttonPanel.add(btnSacuvaj);
        
        btnOdustani = new JButton("Odustani");
        btnOdustani.addActionListener(evt -> dispose());
        buttonPanel.add(btnOdustani);
        
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);
        
        add(panel);
        pack();
    }
    
    private void btnSacuvajActionPerformed(ActionEvent evt) {
        try {
            String datumStr = txtDatum.getText().trim();
            Smena novaSmena = (Smena) cmbSmena.getSelectedItem();
            Pozicija novaPozicija = (Pozicija) cmbPozicija.getSelectedItem();
            
            // Proveri da li je bar nešto promenjeno
            if (datumStr.isEmpty() && novaSmena == null && novaPozicija == null) {
                JOptionPane.showMessageDialog(this,
                    "Niste uneli nikakve izmene!",
                    "Upozorenje", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            LocalDateTime noviDatum = null;
            if (!datumStr.isEmpty()) {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
                    LocalDate datum = LocalDate.parse(datumStr, formatter);
                    noviDatum = datum.atTime(9, 0);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this,
                        "Datum mora biti u formatu dd.MM.yyyy!",
                        "Greška", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            Komunikacija kom = Komunikacija.getInstance();
            Map<String, Object> podaci = new HashMap<>();
            podaci.put("prijavaId", prijavaId);
            if (noviDatum != null) podaci.put("datum", noviDatum);
            if (novaSmena != null) podaci.put("smena", novaSmena);
            if (novaPozicija != null) podaci.put("pozicija", novaPozicija);
            
            if (ulogovaniKorisnik == null) {
                // Gost mora da pošalje JMBG (može se uzeti iz parent forme)
                String jmbg = JOptionPane.showInputDialog(this, "Unesite vaš JMBG:");
                if (jmbg == null || jmbg.trim().isEmpty()) {
                    return;
                }
                podaci.put("jmbg", jmbg);
            }
            
            KlijentskiZahtev zahtev = new KlijentskiZahtev(Operacije.IZMENA_PRIJAVE, podaci);
            kom.posaljiZahtev(zahtev);
            
            ServerskiOdgovor odgovor = kom.primiOdgovor();
            
            if (odgovor.getOdgovor() != null) {
                JOptionPane.showMessageDialog(this, odgovor.getPoruka());
                parentForma.ucitajPrijave();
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
