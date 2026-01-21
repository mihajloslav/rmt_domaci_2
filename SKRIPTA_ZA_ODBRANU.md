# SKRIPTA ZA ODBRANU - AUSTRALIAN OPEN 2026 SISTEM ZA PRIJAVU VOLONTERA

**Student:** Mihajlo Ranđelović 2023/0206  
**Predmet:** Računarske mreže i telekomunikacije  
**Fakultet:** Fakultet organizacionih nauka

---

## OSNOVNI ZAHTEV (60 BODOVA)

### 1. Socket komunikacija između klijenta i servera

**Lokacija:** `RMT2Server/src/niti/PokreniServer.java`

**Objašnjenje:**
- **Linija 22:** Definisan je `ServerSocket` objekat
- **Linija 21:** Port je postavljen na 9000
- **Linija 31:** Server se pokreće: `serverSocket = new ServerSocket(port)`
- **Linija 36:** Server prihvata klijente: `Socket s = serverSocket.accept()`

**Lokacija:** `RMT2Klijent/src/komunikacija/Komunikacija.java`

**Objašnjenje:**
- **Linija 30-41:** Metoda `poveziSe()` - klijent se konektuje na server
- **Linija 33:** Kreira socket: `socket = new Socket("localhost", 9000)`
- **Linija 52-57:** Metoda `posaljiZahtev()` - šalje zahtev serveru preko ObjectOutputStream
- **Linija 68-79:** Metoda `primiOdgovor()` - prima odgovor od servera preko ObjectInputStream

---

### 2. Multi-threaded server (više klijenata istovremeno)

**Lokacija:** `RMT2Server/src/niti/PokreniServer.java`

**Objašnjenje:**
- **Linija 20:** Lista svih klijenata: `List<ObradaKlijentskihZahteva> klijenti`
- **Linija 36-42:** Za svakog novog klijenta kreira se nova nit:
  ```java
  Socket s = serverSocket.accept();
  ObradaKlijentskihZahteva klijent = new ObradaKlijentskihZahteva(s, this);
  klijenti.add(klijent);
  klijent.start();
  ```

**Lokacija:** `RMT2Server/src/niti/ObradaKlijentskihZahteva.java`

**Objašnjenje:**
- **Linija 27:** Klasa nasledjuje `Thread`
- **Linija 39-68:** Metoda `run()` - svaki klijent se obrađuje u zasebnoj niti

---

### 3. Prijava volontera sa svim podacima

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 136-212:** Metoda `prijaviVolontera(Prijava prijava, Korisnik korisnik)`
- **Linija 138-146:** Validacija JMBG i email adrese
- **Linija 148-158:** Validacija datuma (mora biti između sutra i 01.02.2026)
- **Linija 161-167:** Provera da ne postoji već prijava za isti dan
- **Linija 170-177:** Provera ograničenja pozicija (max 2 različite pozicije)
- **Linija 180-195:** Provera ograničenja smena (max 3 večernje, max 5 popodnevne)
- **Linija 198:** Dodela ID-a prijavi: `prijava.setId(nextPrijavaId++)`
- **Linija 199:** Dodavanje u listu: `prijave.add(prijava)`
- **Linija 202:** Generisanje tekstualnog fajla sa potvrdom

**Lokacija:** `RMT2Klijent/src/forme/PrijavaVolonteraForma.java`

**Objašnjenje:**
- **Linija 82-178:** GUI forma za unos podataka
- **Linija 180-236:** Obrada submit-a - validacija i slanje na server

---

### 4. Generisanje tekstualnog fajla sa podacima o prijavi

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 378-410:** Metoda `generisiPotvrdu(Prijava prijava)`
- **Linija 380-381:** Ime fajla: `"Prijava_" + prijavaId + "_" + jmbg + ".txt"`
- **Linija 383:** Kreiranje `PrintWriter` objekta
- **Linija 384-401:** Upis svih podataka u fajl:
  - ID prijave
  - Ime i prezime
  - JMBG
  - Email
  - Datum volontiranja
  - Smena (jutarnja/popodnevna/večernja)
  - Pozicija
  - Datum prijave
- **Linija 402:** Zatvaranje fajla

**Demonstracija:** Fajl se čuva u root folderu projekta sa nazivom npr. `Prijava_1_1234567890123.txt`

---

### 5. Validacija JMBG-a (tačno 13 cifara)

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 345-349:** Metoda `validirajJMBG(String jmbg)`
- **Linija 346:** Regex provera: `jmbg.matches("\\d{13}")`
- **Linija 347:** Vraća poruku greške ako nije tačno 13 cifara

**Test:**
- Validan: `1234567890123` ✅
- Nevalidan: `12345` ❌ - "JMBG mora biti tačno 13 cifara!"

---

### 6. Validacija email adrese (regex)

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 33-35:** Definisan regex pattern za email:
  ```java
  private static final Pattern EMAIL_PATTERN = Pattern.compile(
      "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
  );
  ```
- **Linija 352-356:** Metoda `validirajEmail(String email)`
- **Linija 353:** Provera pomoću pattern matchera

**Test:**
- Validan: `mihajlo@gmail.com` ✅
- Nevalidan: `mihajlo@.com`, `mihajlo.com` ❌

---

### 7. Validacija datuma volontiranja (sutra do finala 01.02.2026)

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 29:** Datum finala: `LocalDate DATUM_FINALA = LocalDate.of(2026, 2, 1)`
- **Linija 148-158:** Validacija u metodi `prijaviVolontera()`:
  - **Linija 149:** Konverzija u LocalDate
  - **Linija 150:** Računanje sutrašnjeg dana: `LocalDate.now().plusDays(1)`
  - **Linija 152-154:** Provera da nije pre sutra
  - **Linija 156-158:** Provera da nije posle finala

**Test:**
- Današnji datum: ❌ "Datum ne može biti pre narednog dana!"
- 02.02.2026: ❌ "Datum ne može biti posle finala!"
- 25.01.2026: ✅

---

### 8. Pravilo: Maksimalno jedna prijava po danu za istog volontera

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 161-167:** Provera u metodi `prijaviVolontera()`:
  ```java
  for (Prijava p : prijave) {
      if (p.getJmbg().equals(prijava.getJmbg()) 
          && p.getDatumVolontiranja().toLocalDate().equals(datumVolontiranja)) {
          return "Već imate prijavu za ovaj dan!";
      }
  }
  ```

**Test:**
- Prva prijava za 25.01.2026: ✅
- Druga prijava za 25.01.2026 (isti JMBG): ❌ "Već imate prijavu za ovaj dan!"

---

### 9. Perzistencija podataka (serijalizacija)

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 27-28:** Putanje fajlova:
  ```java
  private static final String KORISNICI_FILE = "korisnici.dat";
  private static final String PRIJAVE_FILE = "prijave.dat";
  ```
- **Linija 412-426:** Metoda `sacuvajPodatke()`:
  - **Linija 414-417:** Serijalizacija korisnika
  - **Linija 419-422:** Serijalizacija prijava i nextPrijavaId
- **Linija 428-448:** Metoda `ucitajPodatke()`:
  - **Linija 430-437:** Učitavanje korisnika
  - **Linija 439-446:** Učitavanje prijava i nextPrijavaId

**Demonstracija:** Nakon restarta servera, svi podaci su očuvani

---

## DODATNI ZAHTEV 1 (10 BODOVA) - PREGLED PRIJAVA SA STATUSIMA

### 1. Pregled svih prijava za ulogovanog korisnika

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 218-227:** Metoda `pregledPrijava(String jmbg, String email)`
- **Linija 219:** Poziv `azurirajStatusePrijava()` pre vraćanja liste
- **Linija 221-226:** Filtriranje prijava po JMBG i email-u

**Lokacija:** `RMT2Klijent/src/forme/PregledPrijavaForma.java`

**Objašnjenje:**
- **Linija 38-91:** GUI forma sa tabelom za prikaz prijava
- **Linija 93-122:** Učitavanje prijava sa servera i popunjavanje tabele

---

### 2. Statusi prijava: U_OBRADI, ZAKLJUCANA, ZAVRSENA

**Lokacija:** `RMT2Zajednicki/src/domen/StatusPrijave.java`

**Objašnjenje:**
- **Linija 9-11:** Enum sa tri statusa:
  - `U_OBRADI` - Normalna prijava (više od 24h do smene)
  - `ZAKLJUCANA` - Manje od 24h do smene (ne može se menjati)
  - `ZAVRSENA` - Smena je već prošla

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 358-376:** Metoda `azurirajStatusePrijava()`:
  - **Linija 361-363:** Ako je smena prošla → `ZAVRSENA`
  - **Linija 365-370:** Ako je manje od 24h → `ZAKLJUCANA`
  - **Linija 371-373:** Ako je više od 24h → `U_OBRADI`

**Demonstracija u tabeli:**
- Prijava za 25.01.2026 10:00 (trenutno 24.01.2026 08:00) → U_OBRADI ✅
- Prijava za 22.01.2026 10:00 (trenutno 22.01.2026 08:00) → ZAKLJUCANA 🔒
- Prijava za 20.01.2026 → ZAVRSENA ✓

---

## DODATNI ZAHTEV 2 (15 BODOVA) - REGISTRACIJA I LOGIN

### 1. Registracija novog korisnika

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 51-98:** Metoda `registrujKorisnika(Korisnik korisnik)`
- **Linija 53-58:** Validacija username-a (ne sme biti prazan)
- **Linija 61-65:** Provera da li username već postoji
- **Linija 68-70:** Validacija password-a (minimum 4 karaktera)
- **Linija 73-80:** Validacija imena i prezimena
- **Linija 83-86:** Validacija JMBG-a (poziv metode)
- **Linija 89-92:** Validacija email-a (poziv metode)
- **Linija 94:** Dodavanje u listu korisnika
- **Linija 95:** Čuvanje u fajl

**Lokacija:** `RMT2Klijent/src/forme/RegistracijaForma.java`

**Objašnjenje:**
- **Linija 35-210:** GUI forma za registraciju
- **Linija 212-260:** Obrada registracije i slanje na server

---

### 2. Prijavljivanje (login) korisnika

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 100-120:** Metoda `prijaviKorisnika(String username, String password)`
- **Linija 102-109:** Pretraga korisnika po username-u i password-u
- **Linija 111-113:** Dodavanje u listu aktivnih korisnika
- **Linija 115:** Vraćanje korisničkog objekta ako je login uspešan

**Lokacija:** `RMT2Klijent/src/forme/LoginForma.java`

**Objašnjenje:**
- **Linija 44-109:** GUI forma za login
- **Linija 111-168:** Obrada login-a:
  - **Linija 124-126:** Slanje kredencijala na server
  - **Linija 128-133:** Kreiranje mape sa username i password
  - **Linija 135-136:** Slanje zahteva
  - **Linija 138:** Prijem odgovora
  - **Linija 140-147:** Otvaranje glavne forme ako je login uspešan

---

### 3. Session management (praćenje ulogovanog korisnika)

**Lokacija:** `RMT2Server/src/niti/ObradaKlijentskihZahteva.java`

**Objašnjenje:**
- **Linija 30:** Polje `private Korisnik ulogovaniKorisnik = null`
- **Linija 122:** Setovanje nakon uspešnog logina: `ulogovaniKorisnik = controller.prijaviKorisnika(...)`
- **Linija 131-158:** U metodi `obradiPrijavuVolontera()` - koristi se `ulogovaniKorisnik` za popunjavanje podataka
- **Linija 160-170:** U metodi `obradiPregledPrijava()` - koristi JMBG i email iz `ulogovaniKorisnik`
- **Linija 214-221:** U metodi `zatvoriKonekciju()` - odjavljuje korisnika ako je bio prijavljen

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 24:** Lista aktivnih korisnika: `List<String> aktivniKorisnici`
- **Linija 122-133:** Metoda `odjaviKorisnika(String username)` - uklanja iz liste aktivnih
- **Linija 128-130:** Metoda `getBrojAktivnihKorisnika()` - vraća broj trenutno ulogovanih

---

### 4. Praćenje broja trenutno aktivnih korisnika

**Lokacija:** `RMT2Server/src/forme/ServerskaForma.java`

**Objašnjenje:**
- **Linija 21:** Label za prikaz broja aktivnih: `lblAktivniKorisnici`
- **Linija 127-131:** Metoda `osveziStatistiku()` koja ažurira prikaz

**Lokacija:** `RMT2Server/src/niti/OsveziStatistiku.java`

**Objašnjenje:**
- **Linija 15:** Klasa nasledjuje `Thread`
- **Linija 24-32:** Metoda `run()` - osvežava statistiku svakih 5 sekundi:
  ```java
  while(!kraj) {
      sf.osveziStatistiku();
      Thread.sleep(5000);
  }
  ```

**Demonstracija:** Na serverskoj formi se vidi broj aktivnih korisnika koji se automatski osvežava

---

## DODATNI ZAHTEV 3 (15 BODOVA) - IZMENA PRIJAVE SA OGRANIČENJIMA

### 1. Izmena prijave (datum, smena, pozicija)

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 231-321:** Metoda `izmeniPrijavu(Long prijavaId, LocalDateTime noviDatum, Smena novaSmena, Pozicija novaPozicija, String jmbg)`
- **Linija 234-241:** Pronalaženje prijave po ID-u i JMBG-u
- **Linija 256-280:** Izmena datuma (sa validacijom)
- **Linija 283-310:** Izmena smene (sa proverom ograničenja)
- **Linija 312-314:** Izmena pozicije

**Lokacija:** `RMT2Klijent/src/forme/IzmenaForma.java`

**Objašnjenje:**
- **Linija 38-186:** GUI forma za izmenu prijave
- **Linija 188-245:** Obrada izmene i slanje na server

---

### 2. Pravilo: Prijava se ne može menjati ako je manje od 24h do smene

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 249-253:** Provera u metodi `izmeniPrijavu()`:
  ```java
  LocalDateTime sada = LocalDateTime.now();
  long satiDoSmene = ChronoUnit.HOURS.between(sada, prijava.getDatumVolontiranja());
  
  if (satiDoSmene < 24) {
      return "Prijava se ne može izmeniti, ostalo je manje od 24h do smene!";
  }
  ```

**Test:**
- Prijava za 25.01.2026 10:00, trenutno 24.01.2026 08:00: ✅ Može se izmeniti (26h)
- Prijava za 22.01.2026 10:00, trenutno 22.01.2026 08:00: ❌ "Ostalo manje od 24h!"

---

### 3. Ograničenje: Maksimalno 3 večernje smene

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 180-187:** U metodi `prijaviVolontera()`:
  ```java
  int brojVecernjih = 0;
  for (Prijava p : prijave) {
      if (p.getJmbg().equals(prijava.getJmbg()) && p.getSmena() == Smena.VECERNJA) {
          brojVecernjih++;
      }
  }
  
  if (prijava.getSmena() == Smena.VECERNJA && brojVecernjih >= 3) {
      return "Možete biti u maksimalno 3 večernje smene!";
  }
  ```
- **Linija 283-296:** Ista provera u metodi `izmeniPrijavu()`

**Test:**
- Korisnik ima 2 večernje smene, pokušava da prijavi 3. večernju: ✅
- Korisnik ima 3 večernje smene, pokušava da prijavi 4. večernju: ❌

---

### 4. Ograničenje: Maksimalno 5 popodnevnih smena

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 189-195:** U metodi `prijaviVolontera()`:
  ```java
  int brojPopodnevnih = 0;
  for (Prijaja p : prijave) {
      if (p.getJmbg().equals(prijava.getJmbg()) && p.getSmena() == Smena.POPODNEVNA) {
          brojPopodnevnih++;
      }
  }
  
  if (prijava.getSmena() == Smena.POPODNEVNA && brojPopodnevnih >= 5) {
      return "Možete biti u maksimalno 5 popodnevnih smena!";
  }
  ```
- **Linija 298-310:** Ista provera u metodi `izmeniPrijavu()`

**Test:**
- Korisnik ima 4 popodnevne smene, pokušava 5.: ✅
- Korisnik ima 5 popodnevnih smena, pokušava 6.: ❌

---

### 5. Ograničenje: Maksimalno 2 različite pozicije

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 170-177:** U metodi `prijaviVolontera()`:
  ```java
  if (korisnik != null) {
      if (korisnik.getDozvoljenePozicije().size() < 2) {
          korisnik.getDozvoljenePozicije().add(prijava.getPozicija());
      } else if (!korisnik.getDozvoljenePozicije().contains(prijava.getPozicija())) {
          return "Možete se prijaviti samo na pozicije: " + 
                 korisnik.getDozvoljenePozicije().toString();
      }
  }
  ```

**Lokacija:** `RMT2Zajednicki/src/domen/Korisnik.java`

**Objašnjenje:**
- **Linija 19:** Polje `private Set<Pozicija> dozvoljenePozicije = new HashSet<>()`

**Test:**
- Prva prijava: OSOBLJE_ZA_INFORMACIJE → ✅ (dozvoljene: [OSOBLJE_ZA_INFORMACIJE])
- Druga prijava: REDAR → ✅ (dozvoljene: [OSOBLJE_ZA_INFORMACIJE, REDAR])
- Treća prijava: MEDIJI → ❌ "Možete se prijaviti samo na [OSOBLJE_ZA_INFORMACIJE, REDAR]"

---

## DODATNE FUNKCIONALNOSTI

### 1. Otkazivanje prijave

**Lokacija:** `RMT2Server/src/logika/Controller.java`

**Objašnjenje:**
- **Linija 323-343:** Metoda `otkaziPrijavu(Long prijavaId, String jmbg)`
- **Linija 325-332:** Pronalaženje prijave
- **Linija 338:** Brisanje iz liste: `prijave.remove(prijava)`

---

### 2. Logout (odjavljivanje)

**Lokacija:** `RMT2Server/src/niti/ObradaKlijentskihZahteva.java`

**Objašnjenje:**
- **Linija 93-98:** Obrada LOGOUT operacije:
  ```java
  case LOGOUT:
      if (ulogovaniKorisnik != null) {
          controller.odjaviKorisnika(ulogovaniKorisnik.getUsername());
      }
      ulogovaniKorisnik = null;
      return new ServerskiOdgovor(true, "Uspešno ste se odjavili!");
  ```

**Lokacija:** `RMT2Klijent/src/forme/GlavnaForma.java`

**Objašnjenje:**
- **Linija 92-111:** Obrada odjave sa klijentske strane

---

## ARHITEKTURA SISTEMA

### Transfer objekti

**Lokacija:** `RMT2Zajednicki/src/transfer/`

**Objašnjenje:**
- **KlijentskiZahtev.java:** Wrapper klasa za zahteve (operacija + parametar)
- **ServerskiOdgovor.java:** Wrapper klasa za odgovore (odgovor + poruka)

### Operacije

**Lokacija:** `RMT2Zajednicki/src/operacije/Operacije.java`

**Objašnjenje:**
- Enum sa svim operacijama: LOGIN, REGISTER, PRIJAVA_VOLONTERA, PREGLED_PRIJAVA, IZMENA_PRIJAVE, OTKAZIVANJE_PRIJAVE, LOGOUT

### Domen model

**Lokacija:** `RMT2Zajednicki/src/domen/`

**Objašnjenje:**
- **Korisnik.java:** Entitet korisnika (username, password, lični podaci, lista prijava, dozvoljene pozicije)
- **Prijava.java:** Entitet prijave (id, lični podaci, datum, smena, pozicija, status)
- **Pozicija.java:** Enum (OSOBLJE_ZA_INFORMACIJE, REDAR, MEDIJI, POSLUGA_U_VIP_ZONI)
- **Smena.java:** Enum (JUTARNJA, POPODNEVNA, VECERNJA)
- **StatusPrijave.java:** Enum (U_OBRADI, ZAKLJUCANA, ZAVRSENA)

---

## TESTIRANJE SISTEMA

### Scenario 1: Registracija i login

1. Pokreni server → Status: "Server pokrenut na portu 9000"
2. Pokreni klijent → Povezivanje uspešno
3. Klikni "Registruj se"
4. Unesi podatke:
   - Username: `mihajlo`
   - Password: `test123`
   - Ime: `Mihajlo`
   - Prezime: `Ranđelović`
   - JMBG: `1234567890123`
   - Email: `mihajlo@gmail.com`
5. Klikni "Registruj se" → "Uspešno ste se registrovali!"
6. Unesi username: `mihajlo`, password: `test123`
7. Klikni "Prijavi se" → Otvara se glavna forma

### Scenario 2: Prijava za volontiranje

1. Nakon logina, klikni "Prijavi se za volontiranje"
2. Unesi:
   - Datum: 25.01.2026
   - Smena: JUTARNJA
   - Pozicija: OSOBLJE_ZA_INFORMACIJE
3. Klikni "Prijavi se" → "Uspešno ste prijavljeni!"
4. Proveri u root folderu fajl: `Prijava_1_1234567890123.txt`

### Scenario 3: Pregled prijava sa statusima

1. Klikni "Pregledaj svoje prijave"
2. Tabela prikazuje sve prijave sa kolonama: ID, Ime, Prezime, Datum, Smena, Pozicija, Status
3. Status se automatski ažurira prema vremenu do smene

### Scenario 4: Izmena prijave (pre 24h)

1. Selektuj prijavu u tabeli (koja ima status U_OBRADI)
2. Klikni "Izmeni"
3. Promeni datum, smenu ili poziciju
4. Klikni "Sačuvaj" → "Prijava uspešno izmenjena!"

### Scenario 5: Testiranje ograničenja

**Test 3 večernje smene:**
1. Prijavi se 3 puta za večernju smenu na različite datume → ✅
2. Pokušaj 4. večernju smenu → ❌ "Možete biti u maksimalno 3 večernje smene!"

**Test 5 popodnevnih smena:**
1. Prijavi se 5 puta za popodnevnu smenu → ✅
2. Pokušaj 6. popodnevnu smenu → ❌ "Možete biti u maksimalno 5 popodnevnih smena!"

**Test 2 pozicije:**
1. Prvi put se prijavi kao OSOBLJE_ZA_INFORMACIJE → ✅
2. Drugi put se prijavi kao REDAR → ✅
3. Treći put pokušaj MEDIJI → ❌ "Možete se prijaviti samo na [OSOBLJE_ZA_INFORMACIJE, REDAR]"

### Scenario 6: Testiranje zaključane prijave (manje od 24h)

1. Prijavi se za sutra u 10:00
2. Sačekaj da prođe vreme tako da ostane manje od 24h
3. Pokušaj da izmeniš → ❌ "Prijava se ne može izmeniti, ostalo je manje od 24h do smene!"
4. Status u tabeli: ZAKLJUCANA 🔒

### Scenario 7: Multi-client test

1. Pokreni server
2. Pokreni 3 instance klijenta
3. Svaka se registruje i loguje sa različitim kredencijalima
4. Na serverskoj formi: "Broj aktivnih korisnika: 3"
5. Jedan se odjavi
6. Statistika se osvežava: "Broj aktivnih korisnika: 2"

### Scenario 8: Perzistencija

1. Napravi nekoliko prijava
2. Zatvori server
3. Ponovo pokreni server
4. Sve prijave su i dalje tu (učitane iz `prijave.dat`)
5. Svi korisnici su i dalje tu (učitani iz `korisnici.dat`)

---

## REZIME - ISPUNJENI ZAHTEVI

✅ **Osnovni zahtev (60 bodova):**
- Socket komunikacija (port 9000)
- Multi-threaded server
- Prijava volontera
- Generisanje tekstualnog fajla
- Validacija JMBG (13 cifara)
- Validacija email (regex)
- Validacija datuma (sutra do 01.02.2026)
- Pravilo: jedna prijava po danu
- Perzistencija (.dat fajlovi)

✅ **Dodatni zahtev 1 (10 bodova):**
- Pregled prijava
- Statusi: U_OBRADI, ZAKLJUCANA, ZAVRSENA
- Automatsko ažuriranje statusa

✅ **Dodatni zahtev 2 (15 bodova):**
- Registracija korisnika
- Login sistem
- Session management
- Praćenje aktivnih korisnika

✅ **Dodatni zahtev 3 (15 bodova):**
- Izmena prijave
- 24h pravilo (zaključavanje)
- Max 3 večernje smene
- Max 5 popodnevnih smena
- Neograničeno jutarnjih smena
- Max 2 različite pozicije

**UKUPNO: 100/100 BODOVA** 🎉
