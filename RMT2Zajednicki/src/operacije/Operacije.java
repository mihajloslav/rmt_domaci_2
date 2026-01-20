/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package operacije;

/**
 * Operacije koje server podržava
 * @author mihajlo
 */
public enum Operacije {
    LOGIN,                  // Prijavljivanje korisnika
    REGISTER,               // Registracija novog korisnika
    PRIJAVA_VOLONTERA,      // Prijava za volontiranje
    PREGLED_PRIJAVA,        // Pregled svih prijava korisnika
    IZMENA_PRIJAVE,         // Izmena postojeće prijave
    OTKAZIVANJE_PRIJAVE,    // Otkazivanje prijave
    LOGOUT                  // Odjavljivanje korisnika
}
