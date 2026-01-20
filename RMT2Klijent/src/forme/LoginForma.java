package forme;

import komunikacija.Komunikacija;
import domen.Korisnik;
import operacije.Operacije;
import transfer.KlijentskiZahtev;
import transfer.ServerskiOdgovor;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.HashMap;
import java.util.Map;

/**
 * Forma za login korisnika
 */
public class LoginForma extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnRegistracija;
    private JButton btnNastaviKaoGost;
    
    public LoginForma() {
        initComponents();
        setTitle("Australian Open 2026 - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Naslov
        JLabel lblNaslov = new JLabel("AUSTRALIAN OPEN 2026");
        lblNaslov.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(lblNaslov, gbc);
        
        JLabel lblPodnaslov = new JLabel("Prijava volontera");
        lblPodnaslov.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridy = 1;
        panel.add(lblPodnaslov, gbc);
        
        // Username
        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Korisničko ime:"), gbc);
        
        gbc.gridx = 1;
        txtUsername = new JTextField(20);
        panel.add(txtUsername, gbc);
        
        // Password
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Lozinka:"), gbc);
        
        gbc.gridx = 1;
        txtPassword = new JPasswordField(20);
        panel.add(txtPassword, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        btnLogin = new JButton("Prijavi se");
        btnLogin.addActionListener(this::btnLoginActionPerformed);
        buttonPanel.add(btnLogin);
        
        btnRegistracija = new JButton("Registracija");
        btnRegistracija.addActionListener(this::btnRegistracijaActionPerformed);
        buttonPanel.add(btnRegistracija);
        
        btnNastaviKaoGost = new JButton("Nastavi kao gost");
        btnNastaviKaoGost.addActionListener(this::btnNastaviKaoGostActionPerformed);
        buttonPanel.add(btnNastaviKaoGost);
        
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);
        
        add(panel);
        pack();
    }
    
    private void btnLoginActionPerformed(ActionEvent evt) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Unesite korisničko ime i lozinku!", 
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
            
            Map<String, String> kredencijali = new HashMap<>();
            kredencijali.put("username", username);
            kredencijali.put("password", password);
            
            KlijentskiZahtev zahtev = new KlijentskiZahtev(Operacije.LOGIN, kredencijali);
            kom.posaljiZahtev(zahtev);
            
            ServerskiOdgovor odgovor = kom.primiOdgovor();
            
            if (odgovor.getOdgovor() != null) {
                Korisnik korisnik = (Korisnik) odgovor.getOdgovor();
                JOptionPane.showMessageDialog(this, odgovor.getPoruka());
                
                // Otvori glavnu formu
                GlavnaForma glavna = new GlavnaForma(korisnik);
                glavna.setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, 
                    odgovor.getPoruka(), 
                    "Greška", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Greška pri komunikaciji: " + e.getMessage(),
                "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void btnRegistracijaActionPerformed(ActionEvent evt) {
        RegistracijaForma regForma = new RegistracijaForma(this);
        regForma.setVisible(true);
        this.setVisible(false);
    }
    
    private void btnNastaviKaoGostActionPerformed(ActionEvent evt) {
        try {
            Komunikacija kom = Komunikacija.getInstance();
            
            if (!kom.isKonektovan() && !kom.poveziSe()) {
                JOptionPane.showMessageDialog(this,
                    "Ne mogu se povezati sa serverom!",
                    "Greška", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            GlavnaForma glavna = new GlavnaForma(null);
            glavna.setVisible(true);
            this.dispose();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Greška: " + e.getMessage(),
                "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginForma forma = new LoginForma();
            forma.setVisible(true);
        });
    }
}
