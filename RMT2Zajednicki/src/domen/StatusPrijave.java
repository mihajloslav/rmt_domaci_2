package domen;

/**
 * @author mihajlo
 * @student Mihajlo Ranđelović 2023/0206
 * @predmet Računarske mreže i telekomunikacije
 * @fakultet Fakultet organizacionih nauka
 */
public enum StatusPrijave {
    U_OBRADI,       // Normalna prijava
    ZAKLJUCANA,     // Manje od 24h do smene
    ZAVRSENA        // Smena je prošla
}
