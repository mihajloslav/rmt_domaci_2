package forme;

import domen.Korisnik;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Glavna forma aplikacije sa menijima
 */
public class GlavnaForma extends JFrame {
    private Korisnik ulogovaniKorisnik;
    private JLabel lblPozdrav;
    
    public GlavnaForma(Korisnik korisnik) {
        this.ulogovaniKorisnik = korisnik;
        initComponents();
        setTitle("Australian Open 2026 - Glavna");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Gornji panel sa pozdravom
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel lblNaslov = new JLabel("AUSTRALIAN OPEN 2026 - VOLONTIRANJE");
        lblNaslov.setFont(new Font("Arial", Font.BOLD, 20));
        lblNaslov.setHorizontalAlignment(SwingConstants.CENTER);
        topPanel.add(lblNaslov, BorderLayout.NORTH);
        
        if (ulogovaniKorisnik != null) {
            lblPozdrav = new JLabel("Dobrodošli, " + ulogovaniKorisnik.getIme() + " " + 
                                   ulogovaniKorisnik.getPrezime() + "!");
            lblPozdrav.setFont(new Font("Arial", Font.PLAIN, 14));
            lblPozdrav.setHorizontalAlignment(SwingConstants.CENTER);
            topPanel.add(lblPozdrav, BorderLayout.SOUTH);
        } else {
            lblPozdrav = new JLabel("Nastavljate kao gost");
            lblPozdrav.setFont(new Font("Arial", Font.ITALIC, 12));
            lblPozdrav.setHorizontalAlignment(SwingConstants.CENTER);
            topPanel.add(lblPozdrav, BorderLayout.SOUTH);
        }
        
        panel.add(topPanel, BorderLayout.NORTH);
        
        // Centralni panel sa dugmićima
        JPanel centerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        
        JButton btnPrijavaVolontera = new JButton("Prijava za volontiranje");
        btnPrijavaVolontera.setFont(new Font("Arial", Font.PLAIN, 14));
        btnPrijavaVolontera.setPreferredSize(new Dimension(250, 40));
        btnPrijavaVolontera.addActionListener(this::btnPrijavaVolonteraActionPerformed);
        gbc.gridy = 0;
        centerPanel.add(btnPrijavaVolontera, gbc);
        
        JButton btnPregledPrijava = new JButton("Pregled mojih prijava");
        btnPregledPrijava.setFont(new Font("Arial", Font.PLAIN, 14));
        btnPregledPrijava.setPreferredSize(new Dimension(250, 40));
        btnPregledPrijava.addActionListener(this::btnPregledPrijavaActionPerformed);
        gbc.gridy = 1;
        centerPanel.add(btnPregledPrijava, gbc);
        
        JButton btnOdjava = new JButton("Odjavi se");
        btnOdjava.setFont(new Font("Arial", Font.PLAIN, 14));
        btnOdjava.setPreferredSize(new Dimension(250, 40));
        btnOdjava.addActionListener(this::btnOdjavaActionPerformed);
        gbc.gridy = 2;
        centerPanel.add(btnOdjava, gbc);
        
        panel.add(centerPanel, BorderLayout.CENTER);
        
        add(panel);
        setSize(500, 400);
    }
    
    private void btnPrijavaVolonteraActionPerformed(ActionEvent evt) {
        PrijavaVolonteraForma forma = new PrijavaVolonteraForma(ulogovaniKorisnik);
        forma.setVisible(true);
    }
    
    private void btnPregledPrijavaActionPerformed(ActionEvent evt) {
        PregledPrijavaForma forma = new PregledPrijavaForma(ulogovaniKorisnik);
        forma.setVisible(true);
    }
    
    private void btnOdjavaActionPerformed(ActionEvent evt) {
        LoginForma login = new LoginForma();
        login.setVisible(true);
        this.dispose();
    }
}
