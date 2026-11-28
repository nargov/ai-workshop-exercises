# Module 6: Train tickets

A small service for booking train tickets. It has no database: the train schedules and the ticket
orders are CSV files in `data/`. It serves HTTP with the JDK's built-in server, so there's no framework.

## Run it

Run it from inside `module-6`, so it finds `data/`:

```bash
cd module-6
../mvnw -q compile exec:java -Dexec.mainClass=com.example.workshop.module6.TrainTicketApp
```

```bash
curl 'http://localhost:8089/trains?from=Dublin&to=Cork'
curl -X POST http://localhost:8089/orders -d 'trainId=T100&passenger=Your+Name&seats=2'
```

Booking writes to `data/orders.csv`. To reset it, run `git checkout module-6/data` from the repo root.

## Run the tests

```bash
./mvnw -pl module-6 test
```
