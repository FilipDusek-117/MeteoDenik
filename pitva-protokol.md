# Pitva – protokol k lekci 04

## Cvičení 4.1 – Dekompilační protokol

Zdroj: `app/src/main/java/cz/utb/meteodenik/cv04/pitva/Pitva.kt`, Build › Assemble Project, Tools › Kotlin › Show Kotlin Bytecode › Decompile.

| # | Co jsem napsal (Kotlin) | Generovaný člen – přesný podpis (Java) | Řádků v Javě ručně |
|---|---|---|---|
| 1 | `data class Zapis(val mesto: String, val teplota: Double, val poznamka: String = "")` | `public final Zapis copy(String, double, String)`, `public static Zapis copy$default(Zapis, String, double, String, int, Object)`, `component1()`–`component3()`, `equals(Object)`, `hashCode()`, `toString()`, gettery `getMesto()`, `getTeplota()`, `getPoznamka()` + konstruktor `Zapis(String, double, String, int, DefaultConstructorMarker)` | cca 70 |
| 2 | `object Prevody { const val ABSOLUTNI_NULA …; fun naFahrenheita(…) }` | `public static final Prevody INSTANCE = new Prevody();`, `private Prevody()`, `public static final double ABSOLUTNI_NULA = -273.15;`, `public final double naFahrenheita(double)` | cca 10 |
| 3 | `fun Double.zaokrouhlenoNaDesetiny(): Double` | `public static final double zaokrouhlenoNaDesetiny(double $this$zaokrouhlenoNaDesetiny)` ve třídě `PitvaKt` | cca 5 |
| 4 | `fun prumer(zapisy: List<Zapis>, vyber: (Zapis) -> Double): Double` | `public static final double prumer(List<Zapis> zapisy, Function1<? super Zapis, Double> vyber)` – uvnitř `vyber.invoke(t)` | cca 15 |
| 5 | `suspend fun nactiPoZdrzeni(zapisy: List<Zapis>): List<Zapis>` | `public static final Object nactiPoZdrzeni(List<Zapis> zapisy, Continuation<? super List<Zapis>> $completion)` + vnitřní třída `PitvaKt$nactiPoZdrzeni$1 extends ContinuationImpl` s poli `L$0`, `result`, `label` | cca 40 |

### Otázky

**1. Kolik metod má dekompilovaná třída `Zapis` a které nemají ve zdrojáku ani náznak?**
Třída `Zapis` má 12 metod: 3 gettery (`getMesto`, `getTeplota`, `getPoznamka`), `component1`, `component2`, `component3`, `copy`, statickou `copy$default`, `toString`, `hashCode` a `equals`. Konstruktory jsou navíc dva. Na gettery ukazuje aspoň slovo `val`. Na zbylých devět metod (`component1–3`, `copy`, `copy$default`, `toString`, `hashCode`, `equals`) ukazuje jen slovo `data` před `class`, samotné metody v kódu vůbec nejsou.

**2. Proč má `Zapis` konstruktor navíc s parametry `int` a `DefaultConstructorMarker`?**
Souvisí to s výchozí hodnotou `poznamka: String = ""`. Java výchozí hodnoty parametrů nezná, a tak kompilátor přidá syntetický konstruktor. Ten dostane bitovou masku (`int`), podle které pozná, které argumenty volající vynechal. Když je nastavený bit `4` (třetí parametr), dosadí `""` a zavolá hlavní konstruktor. `DefaultConstructorMarker` je jen značka, aby se tenhle konstruktor nedal splést s ručně napsaným. Po smazání výchozí hodnoty syntetický konstruktor zmizí.

**3. Jaký je první parametr `zaokrouhlenoNaDesetiny` a co z toho plyne pro polymorfismus?**
Prvním parametrem je `double $this$zaokrouhlenoNaDesetiny`, tedy hodnota, na které funkci voláme. Extension funkce je obyčejná statická metoda ve třídě `PitvaKt` a do třídy `Double` se nic nepřidá. Statická metoda se vybírá už při překladu podle deklarovaného typu, ne podle skutečného typu objektu za běhu. Extension funkce proto není polymorfní a nedá se přepsat přes `override`.

**4. Jaký typ má druhý parametr `prumer` a co to říká o funkci jako hodnotě?**
Druhý parametr má typ `Function1<? super Zapis, Double>`. JVM nemá „typ funkce“, a tak lambda je objekt, který implementuje rozhraní `Function1` s jedinou metodou `invoke`. V dekompilátu je to vidět na `vyber.invoke(t)`. Kvůli generikám se výsledek navíc vrací zabalený (`Number`) a rozbaluje se přes `.doubleValue()`.

**5. Co se stalo s návratovým typem `nactiPoZdrzeni` a proč je tam `switch`?**
Návratový typ se změnil na `Object` a přibyl poslední parametr `Continuation`. Funkce totiž vrací buď skutečný výsledek, nebo značku `COROUTINE_SUSPENDED`, když se uspí na `delay`. Kompilátor z funkce udělal stavový automat: pole `label` v pokračování si pamatuje, kde funkce skončila. `switch (label)` pak při obnovení skočí na správné místo, buď `case 0` (začátek, volá `delay`), nebo `case 1` (pokračování po `delay`, vrátí `zapisy` uložené v `L$0`).

## Cvičení 4.4 – Platformní typ (stack trace)

_Zatím nevyplněno – pád je potřeba vyvolat na emulátoru._

## Cvičení 4.5 – Datový model MeteoDeníku

Kód: `app/src/main/java/cz/utb/meteodenik/cv04/model/Model.kt`

1. **Proč sealed interface, a ne `enum`:** Každý stav nese jiná data (`Hotovo` seznam měst a měření, `Chyba` zprávu), kdežto hodnoty `enum` mají všechny stejný tvar a jsou to jediné instance.
2. **Proč data class, a ne obyčejná class:** Město i měření jsou čistá data, takže chci zadarmo porovnání podle obsahu (`equals`/`hashCode`), čitelný `toString` při ladění a `copy()` pro vytvoření upravené kopie.
3. **Proč immutabilní stav:** Nový stav vzniká přes `copy()`, a tak se nikdo nemůže starého stavu dotknout zpoza rohu. Compose (a později `StateFlow`) navíc pozná změnu jednoduše tak, že dostane jiný objekt.
4. **Co při pátém stavu:** Přidám ho do `sealed interface StavObrazovky` a kompilátor mi pak nahlásí každý `when`, který ho neobsluhuje (`popis`, `pridejMesto`, `pridejMereni`). Díky tomu nikde nemám `else` a na nic nezapomenu.
5. **Co nemá jít do `equals()`:** Třeba `pripnute` u `Mesto`, protože Zlín připnutý a nepřipnutý je pořád stejné město. Zajistil bych to přesunem vlastnosti z primárního konstruktoru do těla třídy (`var pripnute = false`), ovšem s vědomím, že `copy()` ji pak nepřenese.

## Cvičení 4.6 – Pět chyb v jednom souboru

Kód: `app/src/main/java/cz/utb/meteodenik/cv04/debug/Rozbito.kt`. Čísla řádků odpovídají rozbité verzi ze zadání (bez prázdných řádků).

| Řádek | Co je špatně | Proč je to špatně | Jak jsem to opravil |
|---|---|---|---|
| 2–4 | `teplota` je v těle `data class Mereni`, ne v primárním konstruktoru | `equals`/`hashCode`/`toString`/`copy` berou jen vlastnosti z primárního konstruktoru, a tak `Mereni("Zlín", 21.0) == Mereni("Zlín", -7.0)` vypíše `true` (tichá chyba) | `data class Mereni(val mesto: String, val teplota: Double = 0.0)` |
| 14–18 | `when` nad sealed interface má `else -> ""` | `Chyba` vrací prázdný text a po přidání dalšího stavu kompilátor nic nehlásí (chyba „do budoucna“) | `else` smazán, doplněna větev `is Stav.Chyba -> "Chyba: ${stav.zprava}"` |
| 11 / 13 | Člen `Formatovac.popis()` i extension `Formatovac.popis()` se stejným podpisem | Člen má vždy přednost a extension se nikdy nezavolá (žluté varování „Extension is shadowed by a member“), takže se vypisuje bez teploty | Členská funkce odstraněna, zůstala extension s teplotou |
| 28 | `teploty["Praha"]!!` | Klíč v mapě není, `get` vrátí `null` a `!!` za běhu spadne na `NullPointerException` | `teploty["Praha"] ?: "neznámá teplota"` |
| 29 | `stahni()` (suspend) se volá z obyčejného `main()` | Chyba překladu: „suspend function … can only be called from a coroutine or another suspend function“ | `fun main() = runBlocking { … }` |

Výstup opravené verze:

```
Jsou stejné? false
Praha: neznámá teplota
Hotovo, záznamů: 1
Zlín: 21.0 °C
```
