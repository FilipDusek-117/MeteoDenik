# Lekce 04 – co udělal Claude

Všechny soubory jsou v podbalíčcích `cz.utb.meteodenik.cv04.*` a každé cvičení má vlastní commit. Kód jsem přeložil Kotlinem 2.2.10 (stejná verze jako v projektu) a spustil. Výstupy níže pocházejí z tohoto spuštění.

## Povinné

### 4.1 Dekompilační protokol – hotovo
- `cv04/pitva/Pitva.kt` obsahuje přesně kód ze zadání.
- `pitva-protokol.md` (v kořeni projektu) obsahuje tabulku pěti konstrukcí s přesnými podpisy z reálné dekompilace a odpovědi na pět otázek.
- Commit: `lekce 04: dekompilacni protokol`

### 4.2 Odjavovštění – hotovo
- `cv04/prehled/Prehled.kt`
- Commit výchozího stavu: `lekce 04: Prehled - vychozi stav` (77 řádků)
- Commit přepisu: `lekce 04: Prehled idiomaticky (77 -> 42 radku)`
- Splněné požadavky:
  - `data class Mesto(val nazev: String, val teplota: Double)`
  - extension `Double.jakoCelsia()` s `Locale.ROOT` a texty přes string template
  - `sealed interface StavPrehledu` se stavy `Nacita`, `Chyba`, `Prazdno`, `Hotovo(mesta)` a `when` bez `else`
  - `nejteplejsi()` je napsaná přes `maxByOrNull` a pro prázdný seznam vrátí `null`
  - v kódu není žádné `!!`, `for (i in 0 until …)` ani `.get(i)`
  - `class Prehled(private val mesta: List<Mesto>)`
- Výstup je doslova stejný jako u výchozí verze (ověřeno pomocí `diff`):
  ```
  Zlín: 21.4 C
  Brno: 23.0 C
  Otrokovice: 20.9 C
  Měst: 3
  Nejtepleji: Brno (23.0 C)
  ```

## Bonusová cvičení

### 4.3 Vlastní delegát – hotovo
- `cv04/delegaty/Delegaty.kt` obsahuje `HlidanyText` (loguje čtení i zápis, ořízne mezery, prázdný text odmítne přes `IllegalArgumentException`) a třídu `Nastaveni` s `jednotka`, `vychoziMesto` a `by lazy` pro `nazevZarizeni`. Blok `lazy` proběhne jen jednou.
- Dvě věty o `$$delegatedProperties` jsou v commit zprávě `lekce 04: vlastni delegat HlidanyText (cv. 4.3)`.

### 4.5 Datový model – hotovo
- `cv04/model/Model.kt` obsahuje `Mesto` (se `Souradnice` a `pripnute`), `Mereni` (s časem, vazbou na město přes `mestoId` a volitelnou poznámkou) a `sealed interface StavObrazovky` (`Nacita`, `Prazdno`, `Hotovo`, `Chyba(zprava)`).
- Dál jsou tam extension funkce `jakoCelsia()` a `prumernaTeplota()` a přechody `pridejMesto()` a `pridejMereni()` přes `copy()`. `main` předvádí přechody stavů.
- Pět vět odůvodnění je v `pitva-protokol.md`.

### 4.6 Pět chyb – hotovo
- `cv04/debug/Rozbito.kt` je už opravená verze a každá oprava má v kódu komentář.
- Tabulka pěti chyb (řádek – co – proč – jak) je v `pitva-protokol.md`.
- Commit: `lekce 04: datovy model (cv. 4.5) a pet chyb v Rozbito.kt (cv. 4.6)`

## Co jsem neudělal
- Cvičení 4.4: potřebuje emulátor a skutečný pád v Logcatu. V protokolu je pro něj připravená prázdná sekce.
- `git push`: nemám přístup k tvému GitHubu.
- Sestavení přes Gradle v Android Studiu jsem neověřil, protože na tomhle stroji není Android SDK. Kód jsem překládal samostatně.
- Tento soubor `cv4_README.md` a `.idea/markdown.xml` nejsou commitnuté.
