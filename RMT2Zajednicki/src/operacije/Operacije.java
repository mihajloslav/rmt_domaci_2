package operacije;

/**
 * @author mihajlo
 * @student Mihajlo Ranđelović 2023/0206
 * @predmet Računarske mreže i telekomunikacije
 * @fakultet Fakultet organizacionih nauka
 */
public enum Operacije {
    LOGIN,                      // Prijavljivanje korisnika
    REGISTER,                   // Registracija novog korisnika
    PRIJAVA_VOLONTERA,          // Prijava za volontiranje
    PREGLED_PRIJAVA,            // Pregled svih prijava korisnika
    IZMENA_PRIJAVE,             // Izmena postojeće prijave
    OTKAZIVANJE_PRIJAVE,        // Otkazivanje prijave
    PROVERI_JMBG_REGISTROVAN,   // Provera da li JMBG pripada registrovanom korisniku
    LOGOUT                      // Odjavljivanje korisnika
}
