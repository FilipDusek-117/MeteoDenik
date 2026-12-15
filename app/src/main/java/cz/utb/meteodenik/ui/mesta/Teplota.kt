package cz.utb.meteodenik.ui.mesta

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.MeteoZaznam

// The database always holds °C; the conversion to the chosen unit happens here, in the UI.
// Switching the unit therefore recomputes the screen without touching the database or the network.

fun JednotkaTeploty.zCelsia(stupneC: Double): Double = when (this) {
    JednotkaTeploty.CELSIUS -> stupneC
    JednotkaTeploty.FAHRENHEIT -> stupneC * 9.0 / 5.0 + 32.0
}

@StringRes
fun JednotkaTeploty.symbol(): Int = when (this) {
    JednotkaTeploty.CELSIUS -> R.string.jednotka_celsius
    JednotkaTeploty.FAHRENHEIT -> R.string.jednotka_fahrenheit
}

/** "13,1 °C · polojasno" in the chosen unit. */
@Composable
fun teplotaAStav(pocasi: MeteoZaznam, jednotka: JednotkaTeploty): String =
    stringResource(
        R.string.mesto_teplota_stav,
        jednotka.zCelsia(pocasi.teplotaC),
        stringResource(jednotka.symbol()),
        stringResource(pocasi.stav.popis())
    )
