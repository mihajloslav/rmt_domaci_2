package forme;

import komunikacija.Komunikacija;
import domen.Korisnik;
import operacije.Operacije;
import transfer.KlijentskiZahtev;
import transfer.ServerskiOdgovor;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Forma za registraciju novog korisnika
 */
public class RegistracijaForma extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtPasswordPotvrda;
    private JTextField txtIme;
    private JTextField txtPrezime;
    private JTextField txtJMBG;
    private JTextField txtEmail;
    private JButton btnRegistruj;
    private JButton btnNazad;
    private LoginForma loginForma;
    
    public RegistracijaForma(LoginForma loginForma) {
        this.loginForma = loginForma;
        initComponents();
        setTitle("Registracija");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Naslov
        JLabel lblNaslov = new JLabel("REGISTRACIJA KORISNIKA");
        lblNaslov.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(lblNaslov, gbc);
        
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Username
        gbc.gridy = 1;
        panel.add(new JLabel("Korisničko ime:*"), gbc);
        gbc.gridx = 1;
        txtUsername = new JTextField(20);
        panel.add(txtUsername, gbc);
        
        // Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Lozinka:*"), gbc);
        gbc.gridx = 1;
        txtPassword = new JPasswordField(20);
        panel.add(txtPassword, gbc);
        
        // Password potvrda
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Potvrda lozinke:*"), gbc);
        gbc.gridx = 1;
        txtPasswordPotvrda = new JPasswordField(20);
        panel.add(txtPasswordPotvrda, gbc);
        
        // Ime
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Ime:*"), gbc);
        gbc.gridx = 1;
        txtIme = new JTextField(20);
        panel.add(txtIme, gbc);
        
        // Prezime
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(new JLabel("Prezime:*"), gbc);
        gbc.gridx = 1;
        txtPrezime = new JTextField(20);
        panel.add(txtPrezime, gbc);
        
        // JMBG
        gbc.gridx = 0;
        gbc.gridy = 6;
        panel.add(new JLabel("JMBG (13 cifara):*"), gbc);
        gbc.gridx = 1;
        txtJMBG = new JTextField(20);
        panel.add(txtJMBG, gbc);
        
        // Email
        gbc.gridx = 0;
        gbc.gridy = 7;
        panel.add(new JLabel("Email:*"), gbc);
        gbc.gridx = 1;
        txtEmail = new JTextField(20);
        panel.add(txtEmail, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        btnRegistruj = new JButton("Registruj se");
        btnRegistruj.addActionListener(this::btnRegistrujActionPerformed);
        buttonPanel.add(btnRegistruj);
        
        btnNazad = new JButton("Nazad");
        btnNazad.addActionListener(this::btnNazadActionPerformed);
        buttonPanel.add(btnNazad);
        
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);
        
        add(panel);
        pack();
    }
    
    private void btnRegistrujActionPerformed(ActionEvent evt) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String passwordPotvrda = new String(txtPasswordPotvrda.getPassword());
        String ime = txtIme.getText().trim();
        String prezime = txtPrezime.getText().trim();
        String jmbg = txtJMBG.getText().trim();
        String email = txtEmail.getText().trim();
        
        // Validacija
        if (username.isEmpty() || password.isEmpty() || ime.isEmpty() || 
            prezime.isEmpty() || jmbg.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Sva polja su obavezna!",
                "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!password.equals(passwordPotvrda)) {
            JOptionPane.showMessageDialog(this,
                "Lozinke se ne poklapaju!",
                "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            Komunikacija kom = Komunikacija.getInstance();
            
            if (!kom.isKonektovan() && !kom.poveziSe()) {
                JOptionPane.showMessageDialog(this,
                    "Ne mogu se povezati sa serverom!",
                    "Greška", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Korisnik korisnik = new Korisnik(username, password, ime, prezime, jmbg, email);
            
            KlijentskiZahtev zahtev = new KlijentskiZahtev(Operacije.REGISTER, korisnik);
            kom.posaljiZahtev(zahtev);
            
            ServerskiOdgovor odgovor = kom.primiOdgovor();
            
            if (odgovor.getOdgovor() != null) {
                JOptionPane.showMessageDialog(this, odgovor.getPoruka());
                loginForma.setVisible(true);
                this.dispose();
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
    
    private void btnNazadActionPerformed(ActionEvent evt) {
        loginForma.setVisible(true);
        this.dispose();
    }
}
