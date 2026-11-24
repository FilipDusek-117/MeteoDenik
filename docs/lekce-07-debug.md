# Lekce 07 – debug: čtyři chyby v jedné obrazovce (cvičení 7.6)

Opravený kód: `app/src/main/java/cz/utb/meteodenik/ui/RozbityMestaSeznam.kt`.

| # | Příznak | Vinný řádek | Proč | Oprava |
|---|---------|-------------|------|--------|
| A | Do pole nejde psát, klávesnice je venku, kurzor bliká, Logcat mlčí. Přidat nic nepřidá. | `var novyNazev = ""` | Obyčejná lokální proměnná, ne sledovaný stav. `onValueChange` ji sice přepíše, ale Compose o změně neví, takže nespustí rekompozici, a pole dál ukazuje `value = ""`. I kdyby rekompozice proběhla z jiného důvodu, řádek se provede znovu a proměnná je zase `""`. Tlačítko Přidat čte tutéž proměnnou: `isNotBlank()` je `false`, takže se nepřidá nic. | `var novyNazev by rememberSaveable { mutableStateOf("") }`. Pak funguje psaní, přidání i `novyNazev = ""` po přidání. Rozepsaný text navíc přežije otočení. |
| B | Barevná ploška „Počet měst“ těsně obepíná písmena a kolem ní je 8 dp nevybarvené mezery. | `.padding(8.dp).background(…)` | Modifikátory se aplikují v pořadí zápisu. Napřed se odsadí 8 dp (vnější mezera), teprve potom se vybarví to, co zbylo, a to je přesně velikost textu. Pod textem není žádné vnitřní odsazení. | Pozadí dát před vnitřní odsazení: `.padding(vertical = 8.dp).clip(RoundedCornerShape(8.dp)).background(secondaryContainer).padding(horizontal = 12.dp, vertical = 4.dp)`. Barva textu je `onSecondaryContainer`, aby k ploše ladila i v tmavém režimu. |
| C | Rozbalím „Ostrava“, smažu „Zlín“ a rozbalená je najednou „Olomouc“. | `items(mesta) { nazev -> var rozbaleno by remember { … } }` | `items()` bez `key` váže stav položky (`remember`) k její **pozici**. Rozbalená byla pozice 2 (Ostrava). Po smazání Zlína se všechno posune o jednu výš, na pozici 2 je teď Olomouc a zdědí `rozbaleno = true`. Ostrava je na pozici 1, kde bylo `false`. | `items(items = mesta, key = { it.id })`. Položky jsou teď `Mesto` s jedinečným `id`. Klíč podle názvu (`key = { it }`) by spadl na `Key "Brno" was already used`, jakmile by uživatel přidal druhé Brno. |
| D | Texty `"Název města"`, `"Přidat"`, `"Počet měst: …"`, `"Smazat"`, `"Teplotu doplníme v lekci 11"` jsou natvrdo v kódu. Lint v Compose mlčí. | každé `Text("…")` a `label = { Text("…") }` | Natvrdo zapsaný text nejde přeložit (`values-en` se nepoužije) a porušuje pravidlo z lekce 06. Počet navíc nemá správný tvar množného čísla. | `stringResource(R.string.mesto_pole_label)`, `mesto_pridat`, `mesto_smazat`, `mesto_teplota_pozdeji` a `pluralStringResource(R.plurals.mesta_pocet, n, n)`. Vše je i ve `values-en/strings.xml`. |

## Bonus: architektonická vada

Celá obrazovka byla jedna stavová funkce. Stav (`novyNazev`, `mesta`, `rozbaleno`) a vykreslení
byly smíchané dohromady, takže obrazovku nešlo dát do `@Preview` s konkrétními daty (třeba se
čtyřmi městy a rozbalenou Ostravou). Šlo ji vidět jen s výchozím stavem.

Oprava je stejná jako v praktickém průchodu:

- **`RozbityMestaSeznam`** (stavová) drží `novyNazev`, `mesta` a množinu `rozbalenaId`.
- **`RozbityMestaSeznamObsah`** (bezstavová) dostane hodnoty a události parametry a má náhled
  ve světlém i tmavém režimu.

Stav rozbalení je teď vytažený nahoru jako množina id. Chyba C by se tak neprojevila ani bez
`key`, ale `key` tam patří i tak, protože kvůli němu správně fungují animace a pozice posunu.
