# Lekce 06 – debug: tři chyby v jedné obrazovce (cvičení 6.6)

Opravený kód: `app/src/main/java/cz/utb/meteodenik/cv06/debug/OpravenaPolohaKarta.kt`.

## Chyba 1 – manifest (při sestavení)

**Příčina:** `MainActivity` má `<intent-filter>` (MAIN/LAUNCHER), ale chybí jí `android:exported`.
Od API 31 je u komponent s intent-filtrem povinný a slučovač manifestů build zastaví.

**Hláška:**
```
Manifest merger failed : Apps targeting Android 12 and higher are required to specify
an explicit value for `android:exported` when the corresponding component has an intent
filter defined.
```

**Oprava:** `android:exported="true"` u spouštěcí aktivity (ostatní komponenty `"false"`).

## Chyba 2 – obsluha kliknutí (pád za běhu po kliknutí)

**Příčina:** `spoustec.launch()` jen zobrazí systémový dialog a hned se vrátí. Výsledek přijde
později v callbacku. Řádek s `getLastKnownLocation()` se tedy provede dřív, než uživatel
v dialogu cokoli zvolí, a tedy bez oprávnění. Na tom nic nezmění ani to, že ho uživatel nakonec
povolí. Deklarace v manifestu není souhlas.

**Hláška:**
```
java.lang.SecurityException: uid 10247 does not have android.permission.ACCESS_COARSE_LOCATION
or android.permission.ACCESS_FINE_LOCATION.
    at android.location.LocationManager.getLastKnownLocation(LocationManager.java:…)
```

**Oprava:** polohu číst až v callbacku po `povoleno == true`. Má-li aplikace oprávnění už
z dřívějška, číst rovnou. Před každým čtením zavolat `checkSelfPermission` a čtení obalit
`try/catch (SecurityException)`.

## Chyba 3 – `stringResource` (pád za běhu při zobrazení)

**Příčina:** text `poloha_souradnice` obsahuje dva zástupné symboly (`%1$.4f`, `%2$.4f`), ale
volání předává jen `p.latitude`. Kompilací to projde, protože `stringResource(id, vararg formatArgs: Any)`
přijme libovolný počet argumentů. Kompilátor nezná obsah XML a počet porovná až `String.format` za běhu.
Pád nastane ve chvíli, kdy je `poloha` poprvé nenulová a řádek se vykreslí.

**Hláška:**
```
java.util.MissingFormatArgumentException: Format specifier '%2$.4f'
    at java.util.Formatter.format(Formatter.java:2624)
    at android.content.res.Resources.getString(Resources.java:501)
```

**Oprava:** `stringResource(R.string.poloha_souradnice, p.latitude, p.longitude)`.
