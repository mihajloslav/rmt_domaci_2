package forme;

import domen.*;
import komunikacija.Komunikacija;
import operacije.Operacije;
import transfer.KlijentskiZahtev;
import transfer.ServerskiOdgovor;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Forma za pregled prijava korisnika
 */
public class PregledPrijavaForma extends JFrame {
    private Korisnik ulogovaniKorisnik;
    private JTable tablePrijave;
    private DefaultTableModel tableModel;
    private JButton btnIzmeni;
    private JButton btnOtkazi;
    private JButton btnOsvezi;
    private JButton btnZatvori;
    private JTextField txtJMBG;
    private JTextField txtEmail;
    private JButton btnPretrazi;
    
    public PregledPrijavaForma(Korisnik korisnik) {
        this.ulogovaniKorisnik = korisnik;
        initComponents();
        setTitle("Pregled prijava");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        ucitajPrijave();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Gornji panel
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblNaslov = new JLabel("PREGLED PRIJAVA");
        lblNaslov.setFont(new Font("Arial", Font.BOLD, 18));
        lblNaslov.setHorizontalAlignment(SwingConstants.CENTER);
        topPanel.add(lblNaslov, BorderLayout.NORTH);
        
        // Ako je gost, treba panel za unos JMBG i email
        if (ulogovaniKorisnik == null) {
            JPanel searchPanel = new JPanel(new FlowLayout());
            searchPanel.add(new JLabel("JMBG:"));
            txtJMBG = new JTextField(15);
            searchPanel.add(txtJMBG);
            searchPanel.add(new JLabel("Email:"));
            txtEmail = new JTextField(20);
            searchPanel.add(txtEmail);
            btnPretrazi = new JButton("Pretraži");
            btnPretrazi.addActionListener(this::btnPretraziActionPerformed);
            searchPanel.add(btnPretrazi);
            topPanel.add(searchPanel, BorderLayout.SOUTH);
        }
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        
        // Tabela
        String[] kolone = {"ID", "Ime", "Prezime", "Datum", "Smena", "Pozicija", "Status"};
        tableModel = new DefaultTableModel(kolone, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablePrijave = new JTable(tableModel);
        tablePrijave.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tablePrijave);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Donji panel sa dugmićima
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        btnIzmeni = new JButton("Izmeni prijavu");
        btnIzmeni.addActionListener(this::btnIzmeniActionPerformed);
        buttonPanel.add(btnIzmeni);
        
        btnOtkazi = new JButton("Otkaži prijavu");
        btnOtkazi.addActionListener(this::btnOtkaziActionPerformed);
        buttonPanel.add(btnOtkazi);
        
        btnOsvezi = new JButton("Osveži");
        btnOsvezi.addActionListener(evt -> ucitajPrijave());
        buttonPanel.add(btnOsvezi);
        
        btnZatvori = new JButton("Zatvori");
        btnZatvori.addActionListener(evt -> dispose());
        buttonPanel.add(btnZatvori);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        pack();
    }
    
    private void btnPretraziActionPerformed(ActionEvent evt) {
        ucitajPrijave();
    }
    
    @SuppressWarnings("unchecked")
    public void ucitajPrijave() {
        try {
            Komunikacija kom = Komunikacija.getInstance();
            KlijentskiZahtev zahtev;
            
            if (ulogovaniKorisnik != null) {
                // Ulogovani korisnik
                zahtev = new KlijentskiZahtev(Operacije.PREGLED_PRIJAVA, null);
            } else {
                // Gost - unosi JMBG i email
                String jmbg = txtJMBG.getText().trim();
                String email = txtEmail.getText().trim();
                
                if (jmbg.isEmpty() || email.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                        "Unesite JMBG i email!",
                        "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                Map<String, String> podaci = new HashMap<>();
                podaci.put("jmbg", jmbg);
                podaci.put("email", email);
                
                zahtev = new KlijentskiZahtev(Operacije.PREGLED_PRIJAVA, podaci);
            }
            
            kom.posaljiZahtev(zahtev);
            ServerskiOdgovor odgovor = kom.primiOdgovor();
            
            if (odgovor.getOdgovor() != null) {
                List<Prijava> prijave = (List<Prijava>) odgovor.getOdgovor();
                prikaziPrijave(prijave);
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
    
    private void prikaziPrijave(List<Prijava> prijave) {
        tableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        
        for (Prijava p : prijave) {
            Object[] red = {
                p.getId(),
                p.getIme(),
                p.getPrezime(),
                p.getDatumVolontiranja().format(formatter),
                p.getSmena(),
                p.getPozicija(),
                p.getStatus()
            };
            tableModel.addRow(red);
        }
    }
    
    private void btnIzmeniActionPerformed(ActionEvent evt) {
        int selectedRow = tablePrijave.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Izaberite prijavu!",
                "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Long prijavaId = (Long) tableModel.getValueAt(selectedRow, 0);
        StatusPrijave status = (StatusPrijave) tableModel.getValueAt(selectedRow, 6);
        
        if (status == StatusPrijave.ZAKLJUCANA) {
            JOptionPane.showMessageDialog(this,
                "Prijava je zaključana, ostalo je manje od 24h do smene!",
                "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (status == StatusPrijave.ZAVRSENA) {
            JOptionPane.showMessageDialog(this,
                "Prijava je završena, ne može se menjati!",
                "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        IzmenaForma forma = new IzmenaForma(prijavaId, ulogovaniKorisnik, this);
        forma.setVisible(true);
    }
    
    private void btnOtkaziActionPerformed(ActionEvent evt) {
        int selectedRow = tablePrijave.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Izaberite prijavu!",
                "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Long prijavaId = (Long) tableModel.getValueAt(selectedRow, 0);
        
        int potvrda = JOptionPane.showConfirmDialog(this,
            "Da li ste sigurni da želite da otkažete prijavu?",
            "Potvrda", JOptionPane.YES_NO_OPTION);
        
        if (potvrda == JOptionPane.YES_OPTION) {
            try {
                Komunikacija kom = Komunikacija.getInstance();
                Map<String, Object> podaci = new HashMap<>();
                podaci.put("prijavaId", prijavaId);
                
                if (ulogovaniKorisnik == null) {
                    // Gost - mora da pošalje JMBG
                    String jmbg = txtJMBG.getText().trim();
                    podaci.put("jmbg", jmbg);
                }
                
                KlijentskiZahtev zahtev = new KlijentskiZahtev(Operacije.OTKAZIVANJE_PRIJAVE, podaci);
                kom.posaljiZahtev(zahtev);
                
                ServerskiOdgovor odgovor = kom.primiOdgovor();
                
                if (odgovor.getOdgovor() != null) {
                    JOptionPane.showMessageDialog(this, odgovor.getPoruka());
                    ucitajPrijave();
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
}
