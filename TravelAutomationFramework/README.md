# Help: How to run tests

## Config file
Open `src/test/resources/config.properties`.
- `base.url`: base Skyscanner flights page (default provided)
- `browser`: `chrome` | `firefox` | `edge`
- `headless`: `true` | `false`
- `implicit.wait`: seconds
- `explicit.wait`: seconds

## Test data
- `FlightSearchTest` `@DataProvider` supplies source, destination, date.
- To run other pairs add rows to the provider or implement CSV reading.

## Fields explained
- `source`: City or airport text, e.g., `Bengaluru` or `BLR`
- `destination`: City or airport text, e.g., `Chennai` or `MAA`
- `date`: day number for next month. Set `-1` to select default (15th).

## How to run
```
mvn clean test
```
