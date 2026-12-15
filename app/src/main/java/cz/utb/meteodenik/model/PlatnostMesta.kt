package cz.utb.meteodenik.model

private const val MAX_DELKA_NAZVU = 100

/**
 * One rule for every city that comes from outside: the geocoding response and MestaProvider.insert().
 * NaN is outside every range, so it is refused as well.
 */
fun jePlatneMesto(nazev: String, sirka: Double, delka: Double): Boolean =
    nazev.isNotBlank() && nazev.length <= MAX_DELKA_NAZVU && sirka in -90.0..90.0 && delka in -180.0..180.0
