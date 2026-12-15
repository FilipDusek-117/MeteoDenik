# MeteoDeník

Jednoduchý deník počasí pro Android. Uživatel si vybere svá města a aplikace k nim stahuje aktuální počasí z veřejného API [Open-Meteo](https://open-meteo.com/). Semestrální cvičební projekt do předmětu Mobilní technologie.

| Seznam měst | Detail města |
|---|---|
| <img src="docs/lekce-11/11-1-seznam-uspech.png" width="260" alt="Seznam měst s teplotou"> | <img src="docs/lekce-11/11-1-detail.png" width="260" alt="Detail města"> |

Snímky jsou z lekce 11. Od té doby na seznamu přibyl export, jednotky, historie a plánování aktualizací.

## Co aplikace umí

- Seznam měst s aktuální teplotou a stavem počasí, detail s vlhkostí, větrem a časem měření.
- Hledání a přidání města podle názvu, mazání města.
- Funguje i bez připojení: zobrazuje poslední stažená data z databáze a srozumitelnou hlášku o chybě.
- Přepínání °C / °F, volba se pamatuje.
- Aktualizace na pozadí jednou denně nebo na vyžádání.
- Export měst do CSV: sdílení do jiné aplikace nebo uložení do zařízení.
- Čeština a angličtina, světlý a tmavý režim.

## Technologie

- Kotlin, Jetpack Compose, Material 3, Navigation Compose
- MVVM se `StateFlow`, vkládání závislostí přes Hilt
- Retrofit, OkHttp a kotlinx.serialization pro síť
- Room (města a měření) a DataStore (nastavení)
- WorkManager pro práci na pozadí, `FileProvider` a vlastní `ContentProvider`

Verze knihoven jsou v `gradle/libs.versions.toml`. Minimální SDK je 26 (Android 8.0), cílové 36.

## Jak projekt sestavit

1. Naklonujte repozitář a otevřete ho v Android Studiu. Soubor `local.properties` s cestou k SDK si Studio vytvoří samo.
2. Volitelně do `local.properties` přidejte smyšlený klíč z cvičení 13.2. Bez něj se projekt sestaví také, Open-Meteo žádný klíč nepotřebuje.
   ```
   meteoApiKlic=demo-neni-to-pravy-klic-1234567890
   ```
3. Spusťte konfiguraci `app` na emulátoru nebo telefonu, případně z terminálu:
   ```
   ./gradlew assembleDebug
   ./gradlew assembleRelease
   ```

Release build prochází přes R8 a je nepodepsaný, takže ho bez vlastního podpisového klíče nejde nainstalovat.

## Bezpečnost

Výsledek bezpečnostního auditu, opravené nálezy a přijatá rizika jsou v [AUDIT.md](AUDIT.md).

## Autor

Filip Dušek
