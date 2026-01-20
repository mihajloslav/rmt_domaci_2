/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logika;

import domen.Korisnik;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author mihajlo
 */
public class Controller {
    private static Controller instance;
    List<Korisnik> korisnici = new ArrayList<>();
    private Controller(){
    }
    
    public static Controller getInstance(){
        if(instance == null)
            instance = new Controller();
        return instance;
    }
}
