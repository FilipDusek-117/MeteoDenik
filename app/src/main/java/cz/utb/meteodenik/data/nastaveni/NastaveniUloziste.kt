package cz.utb.meteodenik.data.nastaveni

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** The delegate may exist only ONCE in the project for a given name. */
private val Context.nastaveniDataStore: DataStore<Preferences> by preferencesDataStore(name = "nastaveni")

enum class JednotkaTeploty { CELSIUS, FAHRENHEIT }

/** Interface so that a fake can be passed in tests — the same reason as for MeteoRepository. */
interface Nastaveni {
    val jednotka: Flow<JednotkaTeploty>
    suspend fun nastavJednotku(jednotka: JednotkaTeploty)
}

@Singleton
class NastaveniUloziste @Inject constructor(
    @ApplicationContext private val context: Context
) : Nastaveni {

    private object Klice {
        val JEDNOTKA = stringPreferencesKey("jednotka_teploty")
    }

    // An unreadable file must not crash the app: IOException -> empty settings, anything else is a bug.
    private val prefs: Flow<Preferences> = context.nastaveniDataStore.data
        .catch { chyba -> if (chyba is IOException) emit(emptyPreferences()) else throw chyba }

    override val jednotka: Flow<JednotkaTeploty> = prefs
        .map { p ->
            val ulozena = p[Klice.JEDNOTKA]
            JednotkaTeploty.entries.firstOrNull { it.name == ulozena } ?: JednotkaTeploty.CELSIUS
        }
        .distinctUntilChanged()   // DataStore emits after every write, even of another key

    override suspend fun nastavJednotku(jednotka: JednotkaTeploty) {
        context.nastaveniDataStore.edit { it[Klice.JEDNOTKA] = jednotka.name }
    }
}
