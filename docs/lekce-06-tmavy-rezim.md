# Lekce 06 – tmavý režim (cvičení 6.3)

Obě cesty jsou v `SeznamMestObrazovka.kt`: `RadekMestaPresZdroje` bere barvy přes `colorResource()`
z `values/colors.xml` a `values-night/colors.xml`, `RadekMesta` (použitý v aplikaci) je bere z
`MaterialTheme.colorScheme.surfaceVariant` a `primary`. Obě jsou vedle sebe v náhledech *Den* a *Noc*.

Pro Compose projekt je lepší cesta přes téma. Barvy jsou v jedné paletě (`lightColorScheme` /
`darkColorScheme`) a kontroluje je kompilátor. Navíc se nedá zapomenout barvu v jedné z variant, protože každá role má
v obou schématech hodnotu, zatímco chybějící název ve `values-night` tiše spadne na světlou barvu.
Téma se také stará o párové barvy (`surfaceVariant` / `onSurfaceVariant`), takže text na
pozadí zůstane čitelný, a dynamické barvy jde zapnout jedním parametrem. Kvalifikátor `-night` má smysl
hlavně pro XML části aplikace, které Compose nekreslí, třeba pro téma okna v manifestu
(`values-night/themes.xml`, aby při startu v tmavém režimu neproblikla bílá obrazovka).

Dynamické barvy (`dynamicColor`) jsou v `MeteoDenikTheme` vypnuté. Jinak by na API 31+ paleta z
tapety přebila vlastní barvy a změna by nebyla vidět.
