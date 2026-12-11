# Krav — rimfrost-service-identitet-prenumeration

Denna service tillhandahåller en generell subscribe/unsubscribe-mekanism mot identitetsdata.
När en användare kompletterar en uppgift på Mina sidor uppdateras identitetsdata i
rimfrost-extern. Regler som behöver reagera på sådana förändringar — primärt kompletteringsregler
— kan via denna service prenumerera på ändringar för en eller flera identiteter. När en
förändring sker levereras ett `IdentitetUppdateradEvent` över Kafka, så att regeln kan påverka
sitt utfall, avsluta OUL-uppgiften, uppdatera Mimer och skicka svar tillbaka till processen.

## 1. Funktionella krav

### IDPREN-FR-01 — Prenumerationshantering

- **IDPREN-FR-01.1** Servicen ska exponera `POST /prenumerationer` för att registrera en
  prenumeration på identitetsförändringar. Anropet ska acceptera ett `CreatePrenumerationRequest`
  med fälten `prenumerationId` (UUID, klient-valt), `identiteter` (lista med minst ett `Idtyp`
  med `typId` och `varde`) samt `replyTo` (Kafka-topic dit `IdentitetUppdateradEvent` levereras).
  Returnerar HTTP 201 vid framgång och HTTP 400 vid ogiltig förfrågan.
- **IDPREN-FR-01.2** Servicen ska exponera `DELETE /prenumerationer/{prenumerationId}` för att
  avregistrera en befintlig prenumeration. Returnerar HTTP 204 vid framgång.
- **IDPREN-FR-01.3** En prenumeration ska knytas till prenumerantens `replyTo`-topic, som
  angavs vid registreringen. Servicen ska inte ha hårdkodad kännedom om sina konsumenters
  Kafka-topics.
- **IDPREN-FR-01.4** Servicen ska vara regeltyps-agnostisk — den ska kunna användas av
  godtyckliga regler.
- **IDPREN-FR-01.5** Om `POST /prenumerationer` anropas med ett `prenumerationId` som redan
  finns ska prenumerationen ersättas i sin helhet (full replace av `identiteter` och `replyTo`)
  och HTTP 201 returneras.
- **IDPREN-FR-01.6** Om `DELETE /prenumerationer/{prenumerationId}` anropas med ett
  `prenumerationId` som inte finns ska HTTP 404 returneras.

### IDPREN-FR-02 — Eventleverans vid förändring

- **IDPREN-FR-02.1** När identitetsdata förändras för en prenumererad identitet ska servicen
  publicera ett `IdentitetUppdateradEvent` på varje matchande prenumerants `replyTo`-topic —
  flera prenumeranter kan bevaka samma identitet och ska alla notifieras.
- **IDPREN-FR-02.2** `IdentitetUppdateradEvent` ska innehålla `prenumerationId` (UUID) som
  kopplar leveransen till den ursprungliga prenumerationen. Eventet ska inte innehålla det
  uppdaterade datat — mottagaren ansvarar för att hämta aktuell information via lämpligt
  gränssnitt.

### IDPREN-FR-03 — Testendpoint för manuell eventtrigger

- **IDPREN-FR-03.1** Servicen ska exponera `POST /test/identitet-data-changed` för manuell
  testning och demos i Kubernetes-miljö. Endpointen definieras i
  `rimfrost-service-identitet-prenumeration-test-openapi` (0.1.0) och accepterar ett
  `TriggerRequest` med det obligatoriska fältet `individ` av typen `Idtyp` (`typId` och `varde`,
  båda strängar), t.ex. `{"individ":{"typId":"…","varde":"…"}}`.
- **IDPREN-FR-03.2** Vid anrop ska servicen söka upp alla aktiva prenumerationer där någon av
  `identiteter` matchar den givna individen (samma `typId` och `varde`) och publicera ett
  `IdentitetUppdateradEvent` på respektive prenumerants `replyTo`-topic.
  Returnerar HTTP 204 oavsett om några prenumerationer matchades.
- **IDPREN-FR-03.3** Om `individ`, `individ.typId` eller `individ.varde` saknas i anropet ska
  HTTP 400 returneras.

---

## 2. Icke-funktionella krav

### IDPREN-NFR-02 — Observerbarhet

- **IDPREN-NFR-02.1** Servicen ska logga subscribe- och unsubscribe-anrop med `prenumerationId`
  och `replyTo`-topic.
- **IDPREN-NFR-02.2** Servicen ska logga när ett event levereras till en prenumerant.
