# MeteoDeník

Semestrální projekt do předmětu vývoje mobilních aplikací pro Android (Kotlin, Jetpack Compose).

MeteoDeník bude jednoduchý deník počasí: uživatel si vybere svá města, aplikace k nim stáhne aktuální počasí a předpověď z veřejného API Open-Meteo (bez API klíče) a umožní zapisovat si vlastní denní záznamy o počasí. Města i záznamy se budou ukládat lokálně do databáze Room, nastavení (např. jednotky teploty) do DataStore. Aplikace bude mít seznam měst s detailem, architekturu MVVM se `StateFlow`, vkládání závislostí přes Hilt, vlastní ikonu a splash screen.

## Aktuální stav

- Obrazovka s textem „Meteo deník — Filip Dušek“ a tlačítkem „Zapsat dnešní počasí“.
- Po klepnutí na tlačítko se text změní na „Dnes bylo 21 °C a jasno.“
- Všechny texty jsou v `res/values/strings.xml` a čtou se přes `stringResource()`, barva textu je z motivu (`MaterialTheme.colorScheme.primary`).

## Technické údaje

- Package: `cz.utb.meteodenik`
- Minimální SDK: API 26, testováno na emulátoru s API 36
- Sestavení: Gradle (Kotlin DSL), verze knihoven v `gradle/libs.versions.toml`

## Autor

Filip Dušek
