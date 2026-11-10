# Lekce 06 – žádost o polohu (cvičení 6.2)

## Čtyři stavy karty polohy

| Stav | Jak se do něj dostanu | Co je na obrazovce | Screenshot |
|---|---|---|---|
| `NEZNAMY` | první spuštění nebo po `pm clear-permission-flags` | tlačítko *Zjistit moji polohu*; po kliknutí systémový dialog | ![NEZNAMY](lekce-06-stav-neznamy.png) |
| `ODMITNUTO` | 1× *Don't allow* | tlačítko *Zjistit moji polohu*; po kliknutí **nejdřív moje vysvětlení** s tlačítkem *Pokračovat*, teprve potom dialog | ![ODMITNUTO](lekce-06-stav-odmitnuto.png) |
| `ODMITNUTO_NATRVALO` | 2× *Don't allow* | text, že bez polohy funguje všechno ostatní, + tlačítko *Otevřít nastavení*; žádný systémový dialog | ![ODMITNUTO_NATRVALO](lekce-06-stav-natrvalo.png) |
| `UDELENO` | *While using the app* / *Only this time*, nebo povolení v Nastavení a návrat Zpět | *Poloha je povolena* + souřadnice (*Jste na 49,2265, 17,6683*), případně text, že poloha zatím není známá | ![UDELENO](lekce-06-stav-udeleno.png) |

Reset mezi pokusy:

```
adb shell pm revoke cz.utb.meteodenik android.permission.ACCESS_COARSE_LOCATION
adb shell pm clear-permission-flags cz.utb.meteodenik android.permission.ACCESS_COARSE_LOCATION user-set user-fixed
adb emu geo fix 17.6683 49.2265
```

## Proč se trvalé zamítnutí vyhodnocuje v callbacku, a ne při startu

`shouldShowRequestPermissionRationale()` vrací `false` ve dvou situacích: když jsme se ještě nikdy
nezeptali a když uživatel zamítl natrvalo. Při startu aplikace tyto dva stavy nejde odlišit, takže
karta začíná vždy stavem `NEZNAMY` (nebo `UDELENO`, pokud kontrola `checkSelfPermission` projde).
Teprve v callbacku spouštěče víme jistě, že jsme se právě zeptali a uživatel řekl ne. Pokud je
`shouldShow…` v tu chvíli `false`, systém se už znovu nezeptá, a to je trvalé zamítnutí.

Návrat z Nastavení callback nevyvolá, proto karta při každém `ON_RESUME` oprávnění zkontroluje
znovu. Polohu čte funkce `nactiPosledniPolohu()`, která před každým čtením volá
`checkSelfPermission` a samotné `getLastKnownLocation()` obaluje `try/catch (SecurityException)`.
Výsledek `null` (emulátor bez fixu, telefon v metru) zobrazí text `poloha_neznama` ze zdrojů.

## Proč ACCESS_COARSE_LOCATION, a ne ACCESS_FINE_LOCATION

Přibližná poloha má podle dokumentace přesnost v řádu 3 km², přesná obvykle do 50 m
([Android Developers – Request location permissions](https://developer.android.com/develop/sensors-and-location/location/permissions)).
MeteoDeník potřebuje jen zjistit město, pro které má ukázat počasí, a na to 3 km² stačí. Přesná poloha
by o uživateli prozradila víc (ulici, dům), aniž by aplikace uměla cokoli navíc. Navíc zvyšuje
pravděpodobnost zamítnutí a přidává práci při kontrole na Google Play. Od Androidu 12 si
uživatel může přibližnou polohu vybrat i sám, takže aplikace s ní stejně musí počítat.
