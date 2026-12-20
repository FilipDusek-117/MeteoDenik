# MeteoDeník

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
