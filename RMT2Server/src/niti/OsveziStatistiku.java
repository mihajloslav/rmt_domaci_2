/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package niti;

import forme.ServerskaForma;

/**
 * @author mihajlo
 * @student Mihajlo Ranđelović 2023/0206
 * @predmet Računarske mreže i telekomunikacije
 * @fakultet Fakultet organizacionih nauka
 */
public class OsveziStatistiku extends Thread{
    private ServerskaForma sf;
    private boolean kraj = false;

    public OsveziStatistiku(ServerskaForma sf) {
        this.sf = sf;
    }
    
    @Override
    public void run() {
        while(!kraj){
            try {
                sf.prikaziStatistiku();
                Thread.sleep(5000);
            } catch (InterruptedException ex) {
                System.getLogger(OsveziStatistiku.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        
        }
    }

    public boolean isKraj() {
        return kraj;
    }

    public void setKraj(boolean kraj) {
        this.kraj = kraj;
    }
    
    
    
}
