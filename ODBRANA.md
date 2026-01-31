# Domaći zadatak - Mrežno programiranje
## Australian Open 2026 - Sistem za prijavljivanje volontera

**Student:** Mihajlo Ranđelović 2023/0206  
**Predmet:** Računarske mreže i telekomunikacije  
**Fakultet:** Fakultet organizacionih nauka

---

## 📋 Sadržaj

1. [Struktura projekta](#struktura-projekta)
2. [Implementirane funkcionalnosti](#implementirane-funkcionalnosti)
3. [Pokretanje aplikacije](#pokretanje-aplikacije)
4. [Ključne klase i metode](#ključne-klase-i-metode)
5. [Tehnički detalji](#tehnički-detalji)
6. [Testiranje](#testiranje)

---

## 🏗️ Struktura projekta

Projekat se sastoji iz **3 odvojena modula**:

```
rmt_domaci_2/
├── RMT2Server/          # Serverska aplikacija
│   ├── src/
│   │   ├── forme/       # Serverska forma
│   │   ├── logika/      # Controller - centralna logika
│   │   └── niti/        # Thread-ovi za rad sa klijentima
│   └── prijave/         # Generisani tekstualni fajlovi
│
├── RMT2Klijent/         # Klijentska aplikacija
│   └── src/
│       ├── forme/       # GUI forme (Swing)
│       ├── komunikacija/# Komunikacija sa serverom
│       └── model/       # TableModel za prikaz podataka
│
└── RMT2Zajednicki/      # Deljeni kod
    └── src/
        ├── domen/       # Domenski objekti (Korisnik, Prijava, itd.)
        ├── operacije/   # Enum operacija
        └── transfer/    # KlijentskiZahtev i ServerskiOdgovor
```

---

## ✅ Implementirane funkcionalnosti

### **Osnovni zahtev (60%)**

#### 1. **Client-Server arhitektura**
- ✅ Klijent se povezuje na server (localhost:9000)
- ✅ Server šalje poruku dobrodošlice: *"Uspešno ste se povezali na server Australian Open 2026!"*
- ✅ Multi-threaded server - podržava više klijenata istovremeno

#### 2. **Prijava za volontiranje**
- ✅ Polja: Ime, Prezime, JMBG, Email, Datum, Smena, Pozicija
- ✅ **Validacija JMBG** - mora biti 13 cifara
- ✅ **Validacija Email** - regex pattern
- ✅ Generisanje tekstualnog fajla sa potvrdom u `prijave/` folderu

#### 3. **Ograničenja**
- ✅ Datum ne može biti pre sutrašnjeg dana
- ✅ Datum ne može biti posle finala (01.02.2026)
- ✅ **Maksimalno jedna prijava po danu** po korisniku
- ✅ **Maksimalno 2 različite pozicije** tokom turnira
- ✅ **Perzistentnost podataka** - `korisnici.dat` i `prijave.dat` fajlovi

#### 4. **Obrada grešaka**
- ✅ Try-catch blokovi u svim kritičnim metodama
- ✅ Provera da li je server aktivan
- ✅ Validacija unosa na klijentu i serveru

---

### **Dodatni zahtev 1 (10%) - Pregled prijava**

- ✅ Korisnik može videti sve svoje prijave po JMBG-u i Email-u
- ✅ **Statusi prijava:**
  - 🟢 **U OBRADI** - Više od 24h do smene
  - 🟡 **ZAKLJUČANA** - Manje od 24h do smene
  - 🔴 **ZAVRŠENA** - Smena je prošla

**Implementacija:** `azurirajStatusePrijava()` metoda dinamički računa status

---

### **Dodatni zahtev 2 (15%) - Registracija i login**

#### 1. **Registracija korisnika**
- ✅ Polja: Username, Password, Ime, Prezime, JMBG, Email
- ✅ **Jedinstveni username** - provera duplikata
- ✅ **Jedinstveni JMBG** - provera duplikata
- ✅ **Jedinstveni Email** - provera duplikata
- ✅ Validacija svih polja
- ✅ Perzistentnost u `korisnici.dat` fajlu

#### 2. **Login**
- ✅ Prijavljivanje sa username/password
- ✅ Provera kredencijala
- ✅ Praćenje aktivnih korisnika

#### 3. **Olakšana prijava za registrovane**
- ✅ Registrovani korisnik unosi **samo**: Datum, Smena, Pozicija
- ✅ Ime, Prezime, JMBG, Email se automatski popunjavaju

---

### **Dodatni zahtev 3 (15%) - Izmena i otkazivanje**

#### 1. **Izmena prijave**
- ✅ Korisnik može da izmeni datum, smenu i poziciju
- ✅ **Ograničenje:** Izmena samo ako je **više od 24h do smene**
- ✅ Provera ograničenja smena pri izmeni

#### 2. **Otkazivanje prijave**
- ✅ Brisanje prijave iz liste
- ✅ Perzistentnost promena

#### 3. **Ograničenja smena**
- ✅ **Maksimalno 3 večernje smene**
- ✅ **Maksimalno 5 popodnevnih smena**
- ✅ **Neograničeno jutarnjih smena**

**Implementacija:** Brojanje smena u `prijaviVolontera()` i `izmeniPrijavu()` metodama

---

### **🎁 BONUS - Guest Mode**

Dodatna funkcionalnost koja nije bila u zadatku:

#### 1. **Prijava bez registracije**
- ✅ Gost može da prijavi volontiranje bez naloga
- ✅ Unos JMBG-a direktno na formi
- ✅ **Validacija:** Gost ne može koristiti JMBG registrovanog korisnika
- ✅ Traži dodatno ime i prezime

#### 2. **Pregled svih prijava**
- ✅ Gost može da vidi **SVE prijave** u sistemu
- ✅ Nema mogućnost izmene/otkazivanja (disabled dugmad)

#### 3. **Povezivanje prijava pri registraciji**
- ✅ Ako se gost kasnije registruje sa istim JMBG-om
- ✅ Sistem automatski povezuje sve njegove guest prijave sa novim nalogom
- ✅ Informativna poruka: *"Pronađeno je i povezano X prijava(e)"*

---

## 🚀 Pokretanje aplikacije

### **1. Pokretanje servera**
```bash
cd RMT2Server
# Kompajliranje
javac -d build/classes -sourcepath src src/**/*.java
# Pokretanje
java -cp build/classes forme.ServerskaForma
```

**Šta radi:**
- Pokreće server na portu 9000
- Učitava postojeće podatke iz .dat fajlova
- Prikazuje serversku formu sa statistikom
- Čeka klijente

### **2. Pokretanje klijenta**
```bash
cd RMT2Klijent
# Kompajliranje
javac -d build/classes -sourcepath src -cp ../RMT2Zajednicki/build/classes src/**/*.java
# Pokretanje
java -cp build/classes:../RMT2Zajednicki/build/classes forme.LoginForma
```

**Šta radi:**
- Otvara Login formu
- Opcije: Prijavi se, Registruj se, Guest mode

---

## 🔑 Ključne klase i metode

### **Server - Controller.java**

Centralna logika aplikacije, singleton pattern.

#### Glavne metode:

```java
// Registracija
public synchronized String registrujKorisnika(Korisnik korisnik)
- Validacija svih podataka
- Provera duplikata (username, JMBG, email)
- Povezivanje guest prijava sa novim nalogom
- Perzistentnost

// Prijava volontera
public synchronized String prijaviVolontera(Prijava prijava, Korisnik korisnik)
- Validacija JMBG i Email
- Provera datuma (sutra <= datum <= 01.02.2026)
- Provera: max 1 prijava po danu
- Provera: max 2 različite pozicije
- Provera: ograničenja smena (3 večernje, 5 popodnevne)
- Generisanje tekstualnog fajla
- Perzistentnost

// Izmena prijave
public synchronized String izmeniPrijavu(...)
- Provera: više od 24h do smene
- Validacija novih podataka
- Provera ograničenja smena
- Perzistentnost

// Pregled prijava
public synchronized List<Prijava> pregledPrijava(String jmbg, String email)
- Ažuriranje statusa svih prijava
- Filtriranje po JMBG i Email

// Ažuriranje statusa
private void azurirajStatusePrijava()
- Računanje sati do smene
- Postavljanje statusa: U_OBRADI, ZAKLJUCANA, ZAVRSENA
```

### **Server - ObradaKlijentskihZahteva.java**

Thread za obradu pojedinačnog klijenta.

```java
public void run()
- Šalje poruku dobrodošlice
- Prima zahteve od klijenta
- Poziva odgovarajuće metode u Controller-u
- Šalje odgovor klijentu
- Zatvara konekciju pri LOGOUT ili disconnection

// Obrada operacija:
- LOGIN, REGISTER
- PRIJAVA_VOLONTERA
- PREGLED_PRIJAVA
- IZMENA_PRIJAVE, OTKAZIVANJE_PRIJAVE
- PROVERI_JMBG_REGISTROVAN (za guest mode)
- LOGOUT
```

### **Klijent - LoginForma.java**

Prva forma koja se otvara.

```java
- jButtonPrijaviSe → Login sa username/password
- jButtonRegistrujSe → Otvara RegistracijaForma
- jButtonGost → Guest mode (GlavnaForma sa null korisnik)
```

### **Klijent - GlavnaForma.java**

Glavna forma nakon login-a.

```java
public GlavnaForma(Korisnik korisnik)
- Ako je korisnik == null → Guest mode
- Prilagođava UI (tekst, disabled dugmad)
- Opcije:
  * Prijava za volontiranje → PrijavaVolonteraForma
  * Pregled prijava → PregledPrijavaForma
  * Odjavi se → Nazad na LoginForma
```

### **Klijent - PrijavaVolonteraForma.java**

Forma za prijavu na smenu.

```java
public PrijavaVolonteraForma(Korisnik korisnik)
- Guest mode: prikazuje JMBG polja (jLabelJMBG, txtJMBG)
- Registrovani: JMBG polja skrivena
- Guest: Validacija JMBG-a (ne sme biti od registrovanog korisnika)
- Guest: Unos imena i prezimena kroz dialoge
- Registrovani: Automatski popunjava podatke
```

---

## ⚙️ Tehnički detalji

### **1. Perzistentnost podataka**

```java
// Serijalizacija
private void sacuvajPodatke() {
    // korisnici.dat
    ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(KORISNICI_FILE));
    oos.writeObject(korisnici);
    
    // prijave.dat
    oos = new ObjectOutputStream(new FileOutputStream(PRIJAVE_FILE));
    oos.writeObject(prijave);
}

// Deserijalizacija
private void ucitajPodatke() {
    // Učitavanje iz .dat fajlova
    // Ako ne postoje, kreira prazne liste
}
```

**Posledice:**
- Svi podaci se čuvaju nakon gašenja servera
- Pri ponovnom pokretanju, sve prijave i korisnici se učitavaju

### **2. Thread safety - Synchronized**

```java
public synchronized String registrujKorisnika(...)
public synchronized String prijaviVolontera(...)
public synchronized List<Prijava> pregledPrijava(...)
public synchronized String izmeniPrijavu(...)
public synchronized String otkaziPrijavu(...)
```

**Zašto:**
- Više klijenata pristupa istim resursima (liste korisnika i prijava)
- Bez synchronized → race conditions, podaci se gube
- Sa synchronized → samo jedna nit može da izvršava metodu u isto vreme

### **3. Validacije**

#### JMBG:
```java
private String validirajJMBG(String jmbg) {
    if (jmbg == null || !jmbg.matches("\\d{13}")) {
        return "JMBG mora biti tačno 13 cifara!";
    }
    return null;
}
```

#### Email:
```java
private static final Pattern EMAIL_PATTERN = Pattern.compile(
    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
);

private String validirajEmail(String email) {
    if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
        return "Email format nije validan!";
    }
    return null;
}
```

### **4. Komunikacija (Socket)**

```java
// Slanje zahteva
public void posaljiZahtev(KlijentskiZahtev zahtev) {
    ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
    oos.writeObject(zahtev);
}

// Primanje odgovora
public ServerskiOdgovor primiOdgovor() {
    ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
    return (ServerskiOdgovor) ois.readObject();
}
```

### **5. Generisanje tekstualnih fajlova**

```java
private void generisiPotvrdu(Prijava prijava) {
    String fileName = "prijave/Prijava_" + prijava.getId() + "_" + prijava.getJmbg() + ".txt";
    PrintWriter writer = new PrintWriter(new FileWriter(fileName));
    
    writer.println("========================================");
    writer.println("   POTVRDA O PRIJAVI ZA VOLONTIRANJE");
    writer.println("   AUSTRALIAN OPEN 2026");
    writer.println("========================================");
    writer.println("ID Prijave: " + prijava.getId());
    writer.println("Ime: " + prijava.getIme());
    // ... ostali podaci
}
```

**Rezultat:** Fajl se kreira u `prijave/` folderu, npr: `Prijava_1_1234567891111.txt`

---

## 🧪 Testiranje

### **Test scenario 1: Registracija i prijava**

1. Pokreni server
2. Pokreni klijenta
3. Klikni "Registruj se"
4. Unesi podatke:
   - Username: marko123
   - Password: test123
   - Ime: Marko
   - Prezime: Marković
   - JMBG: 1234567891111
   - Email: marko@gmail.com
5. Očekivano: "Uspešno ste se registrovali!"
6. Login sa marko123/test123
7. Očekivano: Otvara se GlavnaForma

### **Test scenario 2: Prijava za volontiranje**

1. Nakon login-a, klikni "Prijava za volontiranje"
2. Unesi:
   - Datum: 25.01.2026
   - Smena: JUTARNJA
   - Pozicija: REDAR
3. Očekivano: "Uspešno ste prijavljeni!"
4. Proveri folder `prijave/` - mora biti nov .txt fajl

### **Test scenario 3: Ograničenja**

1. Pokušaj prijavu za **isti datum** ponovo
2. Očekivano: "Već imate prijavu za ovaj dan!"

3. Prijavi se 3 puta za VEČERNJE smene (različiti datumi)
4. Pokušaj 4. večernju smenu
5. Očekivano: "Možete biti u maksimalno 3 večernje smene!"

### **Test scenario 4: Izmena prijave**

1. Pregled prijava
2. Selektuj prijavu koja je za **2+ dana**
3. Klikni "Izmeni prijavu"
4. Promeni datum
5. Očekivano: "Prijava uspešno izmenjena!"

6. Selektuj prijavu koja je za **manje od 24h**
7. Pokušaj izmenu
8. Očekivano: "Prijava je zaključana!"

### **Test scenario 5: Guest mode**

1. Na LoginForma, klikni "Prijavi se kao gost"
2. U formi za prijavu, unesi JMBG: 9999999999999
3. Proveri validaciju - mora biti 13 cifara
4. Unesi ime i prezime kroz dialoge
5. Očekivano: Prijava kreirana

6. Pokušaj da gost koristi JMBG: 1234567891111 (Marko)
7. Očekivano: "Ovaj JMBG pripada već registrovanom korisniku!"

### **Test scenario 6: Povezivanje prijava**

1. Gost se prijavi sa JMBG: 8888888888888
2. Registruj novog korisnika sa istim JMBG-om: 8888888888888
3. Očekivano: "Pronađeno je i povezano 1 prijava(e)"
4. Login sa novim nalogom
5. Pregled prijava - treba da vidiš guest prijavu

### **Test scenario 7: Više klijenata**

1. Pokreni 3 klijenta istovremeno
2. Svi se registruju/prijavljuju
3. Svi kreiraju prijave
4. Očekivano: Server radi bez greške, svi dobijaju odgovore

---

## 📊 Statistike

- **Linija koda:** ~2500+
- **Broj klasa:** 20+
- **Broj metoda:** 80+
- **Thread-ova:** 1 glavni + N za klijente
- **Fajlova za perzistentnost:** 2 (.dat)
- **Operacija:** 8 tipova

---

## 🎓 Zaključak

Projekat u potpunosti implementira sve zahteve iz zadatka:
- ✅ Osnovni zahtev (60%)
- ✅ Dodatni zahtev 1 (10%)
- ✅ Dodatni zahtev 2 (15%)
- ✅ Dodatni zahtev 3 (15%)
- 🎁 **Bonus:** Guest mode funkcionalnost

**Aplikacija je:**
- Thread-safe (synchronized metode)
- Otporna na greške (try-catch, validacije)
- Perzistentna (serijalizacija)
- Proširiva (dobra arhitektura)
- Testirana (kompajlira bez greške)

---

**Spremno za odbranu! 🚀**
