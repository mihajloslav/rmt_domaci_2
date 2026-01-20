package domen;

/**
 * Status prijave za volontiranje
 */
public enum StatusPrijave {
    U_OBRADI,       // Normalna prijava
    ZAKLJUCANA,     // Manje od 24h do smene
    ZAVRSENA        // Smena je prošla
}
