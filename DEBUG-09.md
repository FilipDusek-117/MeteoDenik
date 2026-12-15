# Lekce 09 – debug: čtyři chyby v jedné obrazovce (cvičení 9.6)

Cvičení běželo v dočasném balíčku `cz.utb.meteodenik.rozbite`, který je podle zadání po dokončení smazaný.
Rozbitý kód je v zadání lekce, opravený je na konci tohoto souboru.

| # | Příznak | Příčina | Oprava |
|---|---------|---------|--------|
| A | Pád hned po klepnutí: `FATAL EXCEPTION: main`, `android.os.NetworkOnMainThreadException`, ve stacku `StrictMode$AndroidBlockGuardPolicy.onNetwork` a `RozbityViewModel$nactiPredpoved$1.invokeSuspend` | `viewModelScope.launch` běží na `Dispatchers.Main.immediate` a blokující `URL.readText()` vlákno samo nepřepne. Chybí také `catch`, takže by aplikaci shodil i obyčejný výpadek sítě. | `withContext(Dispatchers.IO)` uvnitř funkce, která blokuje. `catch (e: IOException)` a `nacitaSe = false` v obou větvích. |
| B | Bez hlášky. Po klepnutí a Zpět se za 10 s v Logcatu přesto objeví `Hotovo, zapisuji do stavu obrazovky, ktera uz asi neexistuje`. V heap dumpu má `RozbityViewModel` číselnou hodnotu Depth. | `GlobalScope` nemá vlastníka, takže korutinu nikdo nezruší. Lambda drží přes `_stav` celý ViewModel, a to je únik paměti. | Uložení přes WorkManager (zdůvodnění níže). |
| C | Bez pádu. Po odchodu z obrazovky výpočet doběhne celý a pak se vypíše `Nepovedlo se: Job was cancelled`. | Zrušení je kooperativní a smyčka bez bodu pozastavení ho nezkontroluje. Obecný `catch` pak zrušení ohlásí jako chybu. Stav se navíc zapisuje uvnitř `withContext`, tedy ještě před kontrolou zrušení. | `ensureActive()` jednou za milion kroků, zápis stavu až za `withContext`, `CancellationException` se chytá první a posílá dál. |
| D | Bez výjimky. Varování `WM-WorkSpec`: `Interval duration lesser than minimum allowed value; Changed to 900000`. V Background Task Inspectoru přibude po každém klepnutí další `PrazdnyWorker`. | Dvě věci současně: interval 1 min je pod minimem 15 min a WorkManager ho tiše zvýší. `enqueue()` bez jména pokaždé založí novou úlohu. | Interval 15 min a `enqueueUniquePeriodicWork` s pevným jménem a politikou `UPDATE`. |

## Chyba B: dvě možné opravy

1. **`viewModelScope.launch`**: odstraní únik, protože korutina skončí s ViewModelem. Skončí s ním ale i ukládání, takže kdo hned odejde z obrazovky, o data přijde.
2. **`OneTimeWorkRequest` ve WorkManageru**: úloha je zapsaná v databázi, takže doběhne i po zavření obrazovky nebo restartu telefonu, a ViewModel nedrží.

Vybral jsem druhou. Funkce se jmenuje `ulozNaPozadi()` a uložení, které uživatel potvrdil, musí doběhnout. Ve `viewModelScope` zůstalo jen čekání na výsledek pro text „uloženo“, protože to patří obrazovce. Kdyby šlo o práci, jejíž výsledek po odchodu nikoho nezajímá (třeba načtení náhledu), byla by správně první oprava.

## Chyba C: co skončilo v `catch` a proč to škodí

Skončila v něm `CancellationException` (`Job was cancelled`). `withContext` ji vyhodí při návratu, protože korutina už byla zrušená. Není to selhání, ale způsob, jakým se korutina ukončuje. Obecný `catch (e: Exception)` z ní udělá falešnou chybu a po spolknutí by pokračoval i kód za `try/catch`, tedy práce pro obrazovku, která už neexistuje.

## Navíc: přetečení v C

Rozbitá verze vždy ukáže `součet 2147483647`, což je `Int.MAX_VALUE`. Skutečný součet 235 702 256 859 se do `Int` nevejde a `toInt()` ho tiše ořízne. Oprava: `toLong()`.

## Ověření

Mimo Android (spuštění obou ViewModelů na JVM s náhradou WorkManageru):

| # | Rozbitá verze | Opravená verze |
|---|---------------|----------------|
| A | nezkoušeno, zákaz sítě na hlavním vlákně je jen na Androidu | při chybě sítě se `nacitaSe` vrátí na `false` a zobrazí se chyba |
| B | po zrušení scope se log i zápis do stavu přesto provedly | `UlozWorker` doběhl, stav opuštěné obrazovky se nezměnil |
| C | po zrušení běžela ještě asi 88 ms, zapsala stav a ohlásila `Job was cancelled` | skončila asi za 2 ms, stav nezměnila, nic neohlásila |
| D | 3 klepnutí = 3 úlohy | 3 klepnutí = 1 úloha |

Na emulátoru:

| # | Co ověřit u opravené verze | Výsledek |
|---|----------------------------|----------|
| A | se sítí se vypíše začátek JSON, v letadlovém režimu text `Chyba: …`, bez pádu | neověřeno |
| B | klepnout a dát Zpět: za 10 s je v Logcatu `UlozWorker: saved` | ano, po Zpět se vypsalo `UlozWorker: saved` |
| C | klepnout a hned Zpět: v Logcatu není `Nepovedlo se` | ano, po Zpět se `Nepovedlo se` neobjevilo |
| D | 3 klepnutí: v Inspectoru jeden řádek `PrazdnyWorker`, v Logcatu žádné varování `WM-WorkSpec` | neověřeno |

U rozbité verze jsem na emulátoru viděl pád z chyby A. Příznaky B, C a D v první tabulce jsou převzaté ze zadání,
na emulátoru jsem je nepozoroval.

## Opravený kód

`RozbityStav` a `PrazdnyWorker` jsou beze změny ze zadání.

```kotlin
/** Fixed version of RozbityViewModel (exercise 9.6). No Hilt, the same as the broken one. */
class OpravenyViewModel : ViewModel() {

    private val _stav = MutableStateFlow(RozbityStav())
    val stav: StateFlow<RozbityStav> = _stav.asStateFlow()

    // FIX A: the blocking call switches to IO by itself; loading ends on success and on failure.
    fun nactiPredpoved() {
        viewModelScope.launch {
            _stav.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                val text = stahniPredpoved()
                _stav.update { it.copy(nacitaSe = false, vysledek = text.take(80)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                _stav.update { it.copy(nacitaSe = false, chyba = e.message ?: e.toString()) }
            }
        }
    }

    /** Main-safe: URL.readText() blocks its thread until the whole response arrives. */
    private suspend fun stahniPredpoved(): String = withContext(Dispatchers.IO) {
        URL("https://api.open-meteo.com/v1/forecast?latitude=49.2&longitude=17.7&current=temperature_2m").readText()
    }

    // FIX B: a confirmed save must finish even after the screen is gone, so it belongs to WorkManager.
    // Only the watching of its result belongs to the screen and dies with viewModelScope.
    fun ulozNaPozadi(context: Context) {
        val workManager = WorkManager.getInstance(context)
        val pozadavek = OneTimeWorkRequestBuilder<UlozWorker>().build()
        workManager.enqueue(pozadavek)
        viewModelScope.launch {
            workManager.getWorkInfoByIdFlow(pozadavek.id).first { it?.state?.isFinished == true }
            _stav.update { it.copy(vysledek = "uloženo") }
        }
    }

    // FIX C: the loop checks for cancellation, the state is written on the main thread after withContext,
    // and cancellation is never handled as an error.
    fun dlouhyVypocet() {
        viewModelScope.launch {
            try {
                val soucet = withContext(Dispatchers.Default) {
                    var soucet = 0.0
                    repeat(50_000_000) { i ->
                        if (i % 1_000_000 == 0) ensureActive()   // not in every step, it would slow the loop down
                        soucet += kotlin.math.sqrt(i.toDouble())
                    }
                    soucet
                }
                // toLong(): the sum does not fit into Int, toInt() would show Int.MAX_VALUE.
                _stav.update { it.copy(vysledek = "součet ${soucet.toLong()}", chyba = null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Computation failed", e)
                _stav.update { it.copy(chyba = e.message ?: e.toString()) }
            }
        }
    }

    // FIX D: an honest interval (15 minutes is the minimum) and a unique name, so taps do not pile up.
    fun naplanuj(context: Context) {
        val pozadavek = PeriodicWorkRequestBuilder<PrazdnyWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            JMENO_ULOHY,
            ExistingPeriodicWorkPolicy.UPDATE,
            pozadavek
        )
    }

    private companion object {
        const val TAG = "Opravene"
        const val JMENO_ULOHY = "rozbite-prazdna"
    }
}

/** Stands for a slow save; finishes even when the screen or the whole app is closed. */
class UlozWorker(c: Context, p: WorkerParameters) : CoroutineWorker(c, p) {
    override suspend fun doWork(): Result {
        delay(10_000)
        Log.i("Opravene", "UlozWorker: saved")
        return Result.success()
    }
}
```
