# Australian Open 2026 - Sistem za prijavu volontera

## Opis projekta

Kompletan klijent-server sistem za prijavljivanje volontera na teniski turnir Australian Open 2026.

## Struktura projekta

- **RMT2Zajednicki** - Zajedničke klase (domen, transfer objekti, operacije)
- **RMT2Server** - Serverska aplikacija
- **RMT2Klijent** - Klijentska aplikacija

## Implementirane funkcionalnosti

### Osnovni zahtev (60%)
✅ Klijent se povezuje na server  
✅ Server šalje poruku o uspešnom povezivanju  
✅ Prijava za volontiranje sa svim obaveznim podacima  
✅ Generisanje tekstualnog fajla sa potvrdom prijave  
✅ Server radi sa više klijenata istovremeno (multithreading)  
✅ Obrada grešaka pri mrežnoj komunikaciji  
✅ Perzistentnost podataka (fajlovi korisnici.dat i prijave.dat)  
✅ Validacija datuma volontiranja (sutra - 01.02.2026)  
✅ Ograničenje: maksimalno jedna prijava po danu  
✅ Validacija JMBG-a (13 cifara)  
✅ Validacija email adrese  
✅ Ograničenje: maksimalno 2 različite pozicije po korisniku  

### Dodatni zahtev 1 (10%)
✅ Pregled svih prijava korisnika po JMBG i email  
✅ Status prijave (U obradi, Zaključana, Završena)  
✅ Automatsko određivanje statusa na osnovu vremena  

### Dodatni zahtev 2 (15%)
✅ Registracija korisnika (username, password, ime, prezime, JMBG, email)  
✅ Prijavljivanje korisnika (login)  
✅ Prijavljeni korisnik može da se prijavljuje za volontiranje  
✅ Prijavljeni korisnik može da vidi sve svoje prijave  
✅ Prijavljeni korisnik unosi samo datum, smenu i poziciju  
✅ Provera jedinstvenih username-a  
✅ Perzistentnost podataka  

### Dodatni zahtev 3 (15%)
✅ Izmena prijava  
✅ Otkazivanje prijava  
✅ Ograničenje: izmena samo 24h pre smene  
✅ Ograničenje: max 3 večernje smene  
✅ Ograničenje: max 5 popodnevnih smena  
✅ Ograničenje: neograničeno jutarnjih smena  

## Kako pokrenuti aplikaciju

### Pokretanje servera

1. Otvorite projekat **RMT2Server** u NetBeans-u
2. Pokrenite klasu `forme.ServerskaForma`
3. Kliknite na dugme "POKRENI SERVER"
4. Server se pokreće na portu **9000**

### Pokretanje klijenta

1. Otvorite projekat **RMT2Klijent** u NetBeans-u
2. Pokrenite klasu `forme.LoginForma`
3. Klijent se automatski povezuje na localhost:9000

## Korisničke opcije

### Kao gost (bez registracije):
- Prijava za volontiranje (unosi sve podatke)
- Pregled prijava (unosi JMBG i email)
- Otkazivanje prijava
- Izmena prijava

### Kao registrovani korisnik:
- Prijava na sistem (login)
- Prijava za volontiranje (unosi samo datum, smenu i poziciju)
- Pregled svih svojih prijava
- Otkazivanje prijava
- Izmena prijava

## Validacije i pravila

### JMBG
- Mora biti tačno 13 cifara

### Email
- Mora biti u validnom formatu (npr. ime@domen.com)

### Datum volontiranja
- Ne može biti pre sutrašnjeg dana
- Ne može biti posle 01.02.2026 (datum finala)

### Pozicije
- Osoblje za informacije
- Redar
- Mediji
- Posluga u VIP zoni
- **Ograničenje:** Korisnik može biti na maksimalno 2 različite pozicije tokom turnira

### Smene
- Jutarnja (neograničeno)
- Popodnevna (max 5 po korisniku)
- Večernja (max 3 po korisniku)

### Izmena prijave
- Moguća samo ako je ostalo više od 24h do smene
- Ne može se menjati ako je prijava zaključana ili završena

## Statusi prijava

- **U obradi** - Normalna prijava, ostalo više od 24h
- **Zaključana** - Ostalo manje od 24h do smene, ne može se menjati
- **Završena** - Smena je već prošla

## Perzistencija podataka

Svi podaci se čuvaju u fajlovima:
- `korisnici.dat` - Registrovani korisnici
- `prijave.dat` - Sve prijave za volontiranje
- `Prijava_[ID]_[JMBG].txt` - Potvrda prijave za svakog volontera

## Tehnologije

- **Java** (JDK 8+)
- **Java Swing** - GUI
- **Java Sockets** - Mrežna komunikacija
- **Java Serialization** - Perzistencija podataka
- **Multithreading** - Podrška za više klijenata

## Arhitektura

### Server
- **PokreniServer** - Glavna nit servera, prihvata klijente
- **ObradaKlijentskihZahteva** - Nit za svakog klijenta
- **Controller** - Singleton, biznis logika i validacije
- **ServerskaForma** - GUI za upravljanje serverom

### Klijent
- **Komunikacija** - Singleton, komunikacija sa serverom
- **LoginForma** - Prijavljivanje korisnika
- **RegistracijaForma** - Registracija novog korisnika
- **GlavnaForma** - Glavni meni
- **PrijavaVolonteraForma** - Prijava za volontiranje
- **PregledPrijavaForma** - Pregled i upravljanje prijavama
- **IzmenaForma** - Izmena postojeće prijave

## Obrada grešaka

✅ Try-catch blokovi za sve kritične operacije  
✅ Validacija svih ulaznih podataka  
✅ Informativne poruke o greškama  
✅ Graceful handling mrežnih problema  
✅ Logger za serverske greške  

## Napomene

- Port servera: **9000**
- Server mora biti pokrenut pre pokretanja klijenta
- Podaci se automatski čuvaju nakon svake operacije
- Server podržava više klijenata istovremeno
- Svaki klijent ima svoju nit na serveru

## Autor

mihajlo

## Datum

Januar 2026
