# CareSync

Proiect pentru gestionarea activității unei clinici medicale,
realizat în Java cu Spring Boot și Maven.

## Etapa actuală

Aplicația implementează modelul domeniului, repository-uri în memorie,
servicii de domeniu și fluxuri de aplicație.

Această etapă nu include bază de date, API propriu sau interfață grafică.
Datele și sesiunile se pierd la oprirea aplicației.

## Funcționalități

- Conturi pentru pacienți, medici și administratori.
- Crearea, modificarea și dezactivarea conturilor.
- Autentificare cu parole stocate ca hash PBKDF2.
- Sesiuni în memorie, cu expirare după două ore.
- Crearea, anularea și reprogramarea consultațiilor.
- Verificarea disponibilității medicului, cabinetului și pacientului.
- Gestionarea cabinetelor, serviciilor medicale și programului medicilor.
- Gestionarea perioadelor de indisponibilitate.
- Înregistrarea diagnosticului și tratamentului.
- Consultarea istoricului medical conform regulilor de acces.
- Rapoarte despre programări și gradul de ocupare al cabinetelor.

## Structura proiectului

- `domain` — entități, obiecte valoare și reguli ale domeniului.
- `services` — servicii de domeniu și repository-uri în memorie.
- `application` — fluxuri, autentificare și verificări de acces.
- `commons` — utilitare.
- `src/test/java` — teste automate.

## Cerințe

- JDK 25
- Maven
- IntelliJ IDEA sau alt mediu compatibil cu Java

## Compilare și teste

Din directorul care conține `pom.xml`:

    mvn clean test

Ultima verificare: 88 de teste, fără eșecuri sau erori.

## Pornire

În IntelliJ IDEA, rulează clasa:

    ro.caresync.CareSyncApplication

Sau, folosind Maven:

    mvn spring-boot:run

Profilul `demo` este activat în `application.properties`.
Acesta creează trei conturi fictive, un cabinet, un serviciu medical,
programul unui medic și o programare pentru ziua următoare.

## Conturi demonstrative

| Rol | Email | Parolă |
|---|---|---|
| Administrator | admin@example.com | DemoAdmin123! |
| Pacient | pacient@example.com | DemoPacient123! |
| Medic | medic@example.com | DemoMedic123! |

Aceste conturi sunt exclusiv pentru demonstrație.
În etapa actuală, autentificarea este utilizată prin serviciile Java și teste.

## Reguli pentru căutarea intervalelor

- Opțiunile sunt generate din 15 în 15 minute, de la începutul perioadei.
- O căutare poate acoperi cel mult 31 de zile.
- Disponibilitatea se verifică din nou la confirmarea programării.
- La schimbarea serviciului se recalculează durata și tariful.
- La păstrarea aceluiași serviciu se păstrează durata și tariful rezervate.

## Testare

Testele acoperă scenarii pentru programări, consultații, roluri,
administrare, autentificare, expirarea sesiunilor și rapoarte.

Profilul `test` dezactivează inițializarea datelor demonstrative
în testul de încărcare a contextului Spring.