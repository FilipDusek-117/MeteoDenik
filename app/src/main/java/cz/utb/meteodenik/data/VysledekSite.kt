package cz.utb.meteodenik.data

/** Either data, or a reason why there are none. Never a silent null. */
sealed interface VysledekSite<out T> {
    data class Uspech<out T>(val data: T) : VysledekSite<T>
    data class Selhani(val duvod: DuvodSelhani) : VysledekSite<Nothing>
}

/**
 * Failure reasons NAMED FROM THE APP'S POINT OF VIEW, not by library exceptions.
 * The UI picks a text by them; the data layer knows no string resource.
 */
enum class DuvodSelhani {
    BEZ_PRIPOJENI,       // device offline or DNS failed
    SERVER_NEODPOVIDA,   // connection stalled, no response within the limit
    PRILIS_MNOHO_DOTAZU, // 429 — API rate limit exceeded
    CHYBA_POZADAVKU,     // 4xx — our mistake, retrying will not help
    CHYBA_SERVERU,       // 5xx — their mistake, retrying may help
    NEPLATNA_ODPOVED,    // something other than the expected JSON arrived
    JINA_CHYBA_SITE      // any other IOException
}
