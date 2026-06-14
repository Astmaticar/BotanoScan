# Botanoscan 🌿

Botanoscan je moderna Android aplikacija namijenjena ljubiteljima biljaka. Koristi umjetnu inteligenciju za prepoznavanje biljaka, dijagnosticiranje bolesti te pruža savjete za njegu i pomaže u pronalaženju obližnjih vrtnih centara.

## Ključne značajke

- **AI Identifikacija**: Brzo prepoznavanje biljaka putem kamere ili slike iz galerije.
- **Dijagnoza bolesti**: AI analiza zdravlja biljke s konkretnim savjetima za liječenje (prevencija, biološke i kemijske metode).
- **Personalizirana kolekcija**: Svaki korisnik ima vlastitu bazu biljaka sinkroniziranu s profilom.
- **Dnevni zadaci**: Automatski generirani podsjetnici za zalijevanje, gnojenje i orezivanje na temelju potreba svake biljke.
- **Mapa vrtnih centara**: Prikaz provjerenih vrtnih centara diljem Hrvatske s mogućnošću navigacije.
- **Korisnički profili**: Sigurna prijava i registracija putem Firebase sustava uz mogućnost prilagodbe profilne slike.

## Tehnološki stog (Tech Stack)

- **Jezik**: Kotlin
- **UI Okvir**: Jetpack Compose (deklarativno sučelje)
- **Arhitektura**: MVVM (Model-View-ViewModel)
- **Lokalna baza**: Room Database
- **Backend**: Firebase (Authentication & Firestore)
- **Mrežna komunikacija**: Retrofit & OkHttp
- **API**: Plant.id (Identification & Health Assessment)
- **Mape**: osmdroid (OpenStreetMap)
- **Učitavanje slika**: Coil

## Arhitektura projekta

Aplikacija prati strogo odvajanje odgovornosti:
- **`ui/screens`**: Sadrži Compose ekrane i logiku prikaza.
- **`ui/viewmodels`**: Upravlja stanjem aplikacije i komunicira s repozitorijima/bazom.
- **`data/local`**: Definicija Room entiteta i DAO sučelja.
- **`data/api`**: Retrofit sučelja za komunikaciju s AI servisima.
- **`data/workers`**: WorkManager za pozadinske zadatke i notifikacije.

## Instalacija i postavljanje

1. Klonirajte repozitorij.
2. Dodajte vlastiti `google-services.json` u `app/` mapu (Firebase).
3. Postavite Plant.id API ključ u `PlantIdApi.kt`.
4. Pokrenite aplikaciju putem Android Studija.

## Literatura i izvori

U izradi projekta korišteni su sljedeći službeni izvori i dokumentacija:

1. **Google Android Developers Documentation** – Temelj za razvoj Kotlin koda, Jetpack Compose sučelja, Room baze podataka i WorkManager sustava.
2. **Firebase Documentation** – Vodiči za implementaciju sustava autentifikacije korisnika i Firestore baze podataka.
3. **Plant.id API Reference** – Tehnička specifikacija za integraciju AI modela za identifikaciju biljaka i dijagnostiku zdravlja.
4. **osmdroid Documentation** – Dokumentacija za rad s OpenStreetMap kartama i prikazom lokacija vrtnih centara.
5. **Retrofit & OkHttp Guides** – Dokumentacija za mrežnu komunikaciju i obradu HTTP zahtjeva.
6. **Coil Documentation** – Upute za optimizirano i asinkrono učitavanje slika s interneta.
7. **Material Design 3 Guidelines** – Smjernice za kreiranje modernog, pristupačnog i responzivnog dizajna.

---
*Izrađeno kao završni projekt iz kolegija Razvoj mobilnih aplikacija.*
