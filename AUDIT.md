# Bezpečnostní audit – MeteoDeník (cvičení 13.1, 13.2 a 13.6)

Stav po lekci 13 (prosinec 2026). Kontrolovaný je kód, historie Gitu a manifest release varianty (slitý i s knihovnami). Cesty ke kódu jsou zkrácené od `app/src/main/java/cz/utb/meteodenik/`.

## Třináct bodů

| # | Bod | Nález | Závažnost | Oprava | Stav |
|---|---|---|---|---|---|
| 1 | Tajemství v kódu | `git grep -i` na key, secret, password, token a Bearer žádné tajemství nenašel, Open-Meteo klíč nevyžaduje. Smyšlený klíč z cvičení 13.2 je v kódu jen jako `BuildConfig.METEO_API_KLIC` (`data/remote/KlicInterceptor.kt`). Do `inputData` Workerů jde jen název města (`prace/Planovac.kt:50`). | střední (klíč je čitelný v APK) | Klíč v `local.properties` → `buildConfigField`. Hlavička s klíčem je v síťovém logu skrytá (`redactHeader` v `di/SitModul.kt:49`). | opraveno pro Git, v APK přijaté riziko (viz 13.2) |
| 2 | Tajemství v historii Gitu | `git log -p --all` na stejné vzory nic nenašel. `git log --all -- local.properties` je prázdný a soubor je v `.gitignore`. | N/A | – | ok |
| 3 | Exportovaná komponenta bez ochrany | Z vlastních komponent má `exported="true"` jen `MainActivity` (spouští ji launcher). `MestaProvider`, `FileProvider` i `InitializationProvider` mají `false`; dotaz na `MestaProvider` z adb skončil v lekci 10 `SecurityException`. Z knihoven jsou exportované `SystemJobService` (oprávnění `BIND_JOB_SERVICE`, má ho jen systém), `DiagnosticsReceiver` a `ProfileInstallReceiver` (oprávnění `DUMP`, jen systém a adb). Ostatní komponenty knihoven mají `false`. | N/A | – | ok |
| 4 | Intent redirection | Netýká se, protože aplikace žádný Intent z extra nečte. `startActivity` je na dvou místech a cíl volí vždy aplikace: nabídka sdílení (`ui/mesta/TlacitkoExportCsv.kt:40`) a nastavení aplikace (`ui/PolohaKarta.kt:155`). | N/A | – | ok |
| 5 | WebView s JavaScriptem | Netýká se, protože aplikace WebView nepoužívá. | N/A | – | ok |
| 6 | `addJavascriptInterface` | Netýká se ze stejného důvodu jako bod 5. | N/A | – | ok |
| 7 | SQL injekce | `data/local/MestoDao.kt` používá jen `@Query` s parametrem `:id`, nikde není `@RawQuery`, `rawQuery` ani `execSQL`. `MestaProvider.query()` parametry `selection`, `selectionArgs` a `sortOrder` ignoruje, takže text od volajícího se do SQL nedostane. | N/A | – | ok |
| 8 | Osobní údaje v logu | `HistorieWorker`, `HistorieZdroj` a `ZaznamUlozenReceiver` zapisovaly název města, a to i v release. Sledované město napovídá, kde uživatel žije, a k přečtení stačí bug report. Souřadnice se nelogují. Těla odpovědí loguje OkHttp jen v debug buildu (`di/SitModul.kt:45`). | nízká | Název města z hlášek odstraněn. | opraveno (7b84e72) |
| 9 | `debuggable="true"` v release | V manifestu release varianty atribut není, ručně se nikde nenastavuje. | N/A | – | ok |
| 10 | Nevalidovaný vstup | Rozbor pod tabulkou. Hodnoty z Open-Meteo a z `MestaProvider.insert()` se ukládaly bez kontroly rozsahu. | střední | Kontrola při převodu DTO (`data/remote/Mapovani.kt:23`) a společné pravidlo pro města (`model/PlatnostMesta.kt`). | opraveno (d13f0d2) |
| 11 | Task hijacking | V manifestu není `taskAffinity`, `allowTaskReparenting` ani `launchMode`. Na zařízeních starších než Android 11 přesto riziko zůstává, plnou opravu má až systém (Google doporučuje minSdk 30). | nízká (aplikace nemá přihlášení, není co vylákat) | minSdk 26 zůstává kvůli podpoře starších telefonů. | přijaté riziko |
| 12 | Nezabezpečený deep link | Netýká se, protože jediný intent filter aplikace je `MAIN`/`LAUNCHER`, žádný s `VIEW`. | N/A | – | ok |
| 13 | Zastaralé závislosti | `composeBom = "2026.02.01"` (`gradle/libs.versions.toml:11`) je z února. V APK je Compose UI 1.11.2 a Material 3 1.4.0, stabilní jsou 1.13.1 a 1.5.0. O známé zranitelnosti nevím. | střední (riziko roste s časem) | Zvýšit BOM, sestavit a projít obrazovky. Ostatní verze zkontrolovat podle žárovek ve Studiu. | odloženo, do obhajoby |

### Bod 10: kde do aplikace vstupují cizí data

| Vstup | Co by se stalo s hodnotou mimo rozsah | Teď |
|---|---|---|
| Předpověď z Open-Meteo | Teplota 9999 nebo vlhkost −5 by se uložila do Roomu a zobrazila jako skutečná. | Měření se zahodí jako `NEPLATNA_ODPOVED`, v databázi zůstanou poslední dobrá data. |
| Čas měření | Nečitelný čas skončí `NEPLATNA_ODPOVED` už od lekce 11. Platný čas z daleké budoucnosti by zůstal navždy „nejnovější“. | Neřeším: server je ověřený přes HTTPS a porovnání s hodinami telefonu by shodilo obnovu každému, kdo je má špatně. Přijaté riziko. |
| Hledání města | Město se šířkou 95 by se uložilo a každá další obnova by skončila chybou 4xx. | Vadný návrh se v seznamu neukáže. |
| `MestaProvider.insert()` | Totéž, navíc prázdný název. Zvenku provider volat nejde (`exported="false"`). | `IllegalArgumentException`. |
| Argument navigace `Detail(mestoId)` | Neznámé id nic nerozbije, obrazovka ukáže „Město nebylo nalezeno“. | Beze změny. |
| Extra hodnoty v intentech | `MainActivity` žádné nečte. `ZaznamUlozenReceiver` čte název města, ale nikde se neregistruje. | Beze změny. |
| Název města v CSV | Název začínající `=` by Excel mohl vyhodnotit jako vzorec. | Přijaté riziko: názvy pocházejí z Open-Meteo a soubor si otevírá sám uživatel. |

## Nálezy mimo třináct bodů

| # | Bod | Nález | Závažnost | Oprava | Stav |
|---|---|---|---|---|---|
| Z1 | Zálohy | Šablona nechala `allowBackup="true"` a `data_extraction_rules.xml` byl prázdný vzor. Do zálohy mohla odejít databáze `meteo.db`, DataStore i `files/export/`. | střední | `allowBackup="false"` a `dataExtractionRules`, které zakazují cloud i přenos na nový telefon. Cena: při výměně telefonu si uživatel přidá města znovu. | opraveno (9de6248) |
| Z2 | Sdílené soubory | `file_paths.xml` zpřístupňuje jen `files/export/`, databáze ani nastavení sdílet nejdou. Poslední `meteodenik.csv` v té složce ale po sdílení zůstává. | nízká | Soubor se každým exportem přepíše, obsahuje totéž co databáze vedle něj a po Z1 už nejde do zálohy. Smazat ho hned po sdílení nejde, příjemce ho čte až později. | rozsah ok, zbylý soubor přijaté riziko |
| Z3 | Nešifrovaný provoz | Adresy v `di/SitModul.kt` jsou `https://`, ale výchozí zákaz `http://` platí až od Androidu 9. Na Androidu 8.0 a 8.1 (minSdk 26) by omylem zapsaná adresa `http://` prošla. | střední | `res/xml/network_security_config.xml`: cleartext zakázaný, důvěra jen systémovým autoritám. `domain-config` pro domény Open-Meteo dnes nic nepřidává, jen by zákaz udržel, kdyby někdo uvolnil `base-config`. | opraveno (49771a1) |
| Z4 | Nevyužitá oprávnění | Manifest žádá `ACCESS_COARSE_LOCATION` a `POST_NOTIFICATIONS`. Karta polohy z lekce 06 ale není od lekce 07 na žádné obrazovce a o notifikace kód nikdy nežádá. | nízká | Kartu polohy zapojit, nebo obě oprávnění odebrat. | odloženo |

## Release build s R8

`optimization { enable = true }` v `app/build.gradle.kts`. Debug APK má 14,8 MB, release APK 2,0 MB. Vlastní `-keep` pravidla nejsou potřeba, knihovny si nesou svoje.

## Cvičení 13.2: proč to stále není bezpečné

Přesunem klíče do `local.properties` jsem vyřešil jediný problém: klíč není v Gitu, takže ho nezíská nikdo, kdo si repozitář naklonuje. Nevyřešil jsem to, že klíč je v APK. Gradle hodnotu při sestavení vloží do třídy `BuildConfig` a kompilátor ji odtud zkopíruje jako obyčejný text do `classes.dex`. Release APK jsem rozbalil jako ZIP a řetězec `demo-neni-to-pravy-klic-1234567890` v něm našel jedním příkazem, přestože R8 bylo zapnuté. Obfuskace totiž přejmenovává třídy, metody a pole, ale obsah řetězců nechává být, protože ho aplikace za běhu potřebuje přesně v této podobě. Ani zašifrování klíče by nepomohlo: aplikace by musela nést i klíč k rozšifrování a hotovou hlavičku `X-Api-Key` by si majitel telefonu stejně přečetl v provozu přes vlastní proxy. Jediné skutečné řešení je klíč na klientovi vůbec nemít. Drží ho můj server, aplikace volá jen ten server a po přihlášení dostane nanejvýš krátkodobý token. Kdyby takhle unikl opravdový klíč, první krok je zneplatnit ho u poskytovatele, ne mazat commit.

## Cvičení 13.6: pět zranitelností

**1. Tajemství v kódu (`ApiKonfigurace.PARTNERSKY_KLIC`).** Nález: klíč je zapsaný jako `const val`. Dopad: přečte ho každý, kdo má repozitář nebo APK, a může volat partnerské API na náš účet. Oprava: klíč zneplatnit, z aplikace odstranit a partnerské API volat přes vlastní server.

**2. Exportovaná komponenta (`NapovedaActivity`).** Nález: `exported="true"` bez oprávnění a bez důvodu. Dopad: nápovědu spustí jakákoli aplikace v telefonu a předá jí vlastní extra hodnoty, tím se otevírá cesta k vadě 5. Oprava: `exported="false"`.

**3. Síťová konfigurace.** Nález: `cleartextTrafficPermitted="true"` a důvěra certifikátům `src="user"`. Dopad: požadavek přes `http://` jde po síti čitelně a HTTPS rozšifruje každá proxy, jejíž certifikát je v telefonu nainstalovaný. Oprava: cleartext zakázat a věřit jen systémovým autoritám.

**4. Logování (`PrihlasovaciRepository`).** Nález: do Logcatu jde e-mail i přístupový token. Dopad: kdo získá bug report nebo přístup přes adb, může se do vypršení tokenu vydávat za uživatele. Oprava: logovat jen to, že přihlášení proběhlo.

**5. WebView (`NapovedaActivity`).** Nález: zapnutý JavaScript, most `AndroidMost` a adresa z `intent.getStringExtra("url")`. Dopad: spolu s vadou 2 stačí cizí aplikaci poslat vlastní adresu a její stránka zavolá `AndroidMost.vratUlozenyToken()`. Oprava: adresa pevně v kódu, JavaScript vypnutý, most zrušený.

**Navíc:** `allowBackup="true"` pošle do zálohy i `SharedPreferences` s tokenem. Oprava: `allowBackup="false"`.

Opravený kód:

```xml
<!-- AndroidManifest.xml -->
<application
    android:allowBackup="false"
    android:networkSecurityConfig="@xml/network_security_config"
    android:label="MeteoDeník">

    <activity
        android:name=".MainActivity"
        android:exported="true">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>

    <activity
        android:name=".ui.napoveda.NapovedaActivity"
        android:exported="false" />
</application>
```

```xml
<!-- res/xml/network_security_config.xml -->
<network-security-config>
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
</network-security-config>
```

```kotlin
// The partner key is gone: our own server holds it and calls the partner API.
object ApiKonfigurace {
    const val BASE_URL = "https://api.open-meteo.com/v1/"
}

@Singleton
class PrihlasovaciRepository @Inject constructor(
    private val api: PrihlasovaciApi
) {
    private var token: String? = null

    suspend fun prihlas(email: String, heslo: String): Boolean {
        token = api.prihlas(email, heslo).accessToken
        Log.d("Prihlaseni", "Login succeeded")
        return true
    }
}

class NapovedaActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val web = WebView(this)   // JavaScript stays off (default): a help page does not need it
        web.loadUrl(URL_NAPOVEDY)
        setContentView(web)
    }

    private companion object {
        const val URL_NAPOVEDY = "https://example.com/napoveda"
    }
}
```

V zadání je v manifestu `.NapovedaActivity`, třída je ale v balíčku `ui.napoveda`. Opravil jsem i to, jinak by aktivitu nešlo spustit.

## Co bych doplnil v produkci

1. **Vlastní server mezi aplikací a API.** Držel by klíč, hlídal limity pro jednotlivé uživatele a klíč by šel vyměnit bez nové verze aplikace.
2. **Přihlašování s krátkodobými tokeny.** Server by u každého požadavku ověřil, kdo volá a co smí. Obnovovací token by v telefonu chránil klíč v Android Keystore.
3. **Play Integrity API.** Server by poznal upravenou aplikaci nebo nedůvěryhodné zařízení. Verdikt musí vyhodnotit server, podmínku v aplikaci by útočník přepsal.
