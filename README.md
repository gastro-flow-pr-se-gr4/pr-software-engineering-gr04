# pr-software-engineering-gr04

## Starten

1. Docker Desktop starten.
2. Datenbank starten: `docker compose up -d`
3. ApiServer in IntelliJ starten.
4. App starten: `mvn javafx:run`

Die REST-API ist unter `http://127.0.0.1:8090/api` erreichbar.

Beim Start des Backends werden die Tabellen aus
`src/main/resources/db/orders.sql` und
`src/main/resources/db/products.sql` angelegt,
falls diese noch nicht vorhanden sind.

## REST-API Bestellungen

| Methode | Adresse | Zweck |
|---|---|---|
| GET | `/api/orders` | Alle Bestellungen |
| GET | `/api/orders?open=true` | Offene Bestellungen |
| GET | `/api/orders?active=true` | Aktive Bestellungen |
| GET | `/api/orders?overview=true` | Offene und heutige Bestellungen |
| GET | `/api/orders?date=2026-12-07` | Bestellungen eines bestimmten Tages |
| GET | `/api/orders/{id}` | Einzelne Bestellung |
| POST | `/api/orders` | Bestellung anlegen |
| POST | `/api/orders/{id}/status` | Bestellstatus ändern |
| POST | `/api/orders/{id}/cancel` | Bestellung stornieren |
| POST | `/api/orders/{id}/pay` | Einzelne Bestellung bezahlen |
| GET | `/api/tables/occupied` | Belegte Tische |
| GET | `/api/tables/{nr}/bill` | Rechnung eines Tisches |
| POST | `/api/tables/{nr}/pay` | Tisch abkassieren |

## Bestellablauf

Eine Bestellung durchläuft folgende Status:

NEU → IN_ZUBEREITUNG → FERTIG → SERVIERT

Sobald eine Bestellung bezahlt und serviert wurde,
wird sie automatisch auf ABGESCHLOSSEN gesetzt.

Nicht bezahlte und noch nicht abgeschlossene
Bestellungen können storniert werden.

Ein Tisch wird freigegeben, sobald keine aktiven
Bestellungen mehr vorhanden sind.

Die Gangsteuerung ist derzeit noch nicht integriert.

## Datenbankmigration

Falls bereits eine ältere Datenbank vorhanden ist,
muss die Tabellenstruktur einmalig angepasst werden.

Vor der Anpassung das Backend beenden und die
Datenbank sichern. Docker muss weiterhin laufen.

### 1. Verbindung zur Datenbank herstellen

```powershell
docker exec -it gastroflow-db psql -U gastroflow -d gastroflow
```

### 2. Tabellenstruktur überprüfen

```sql
\d order_items
```

### 3. Fehlende Spalten ergänzen

Falls product_id fehlt:

```sql
ALTER TABLE order_items
ADD COLUMN IF NOT EXISTS product_id UUID;
```

Falls unit_price vorhanden ist und price noch nicht existiert:

```sql
ALTER TABLE order_items
RENAME COLUMN unit_price TO price;
```

Falls position vorhanden ist:

```sql
ALTER TABLE order_items
ALTER COLUMN position DROP NOT NULL;
```

### 4. Datenbankverbindung schließen

```sql
\q
```

Anschließend kann das Backend wieder gestartet werden.

Bei einer neuen Datenbank sind diese manuellen
Anpassungen nicht notwendig.

Bestehende Bestellungen werden durch diese
Anpassungen nicht gelöscht.

## Tests ausführen

```powershell
mvn test
```