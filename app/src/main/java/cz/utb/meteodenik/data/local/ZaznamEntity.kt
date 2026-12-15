package cz.utb.meteodenik.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDateTime

/**
 * One downloaded measurement of a city. The foreign key guarantees that mesto_id always points
 * to an existing city; CASCADE removes the measurements together with their city.
 */
@Entity(
    tableName = "zaznamy",
    foreignKeys = [ForeignKey(
        entity = MestoEntity::class,
        parentColumns = ["id"],
        childColumns = ["mesto_id"],
        onDelete = ForeignKey.CASCADE
    )],
    // Open-Meteo updates "current" every 15 minutes: the same city and time is the same measurement,
    // so a repeated refresh replaces the row instead of adding a duplicate. The index starts with
    // mesto_id, so it also serves the foreign key.
    indices = [Index(value = ["mesto_id", "zmereno_v"], unique = true)]
)
data class ZaznamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "mesto_id") val mestoId: Int,
    @ColumnInfo(name = "zmereno_v") val zmerenoV: LocalDateTime,   // stored as ISO-8601 text, see Prevodniky
    @ColumnInfo(name = "teplota_c") val teplotaC: Double,          // always °C; conversion belongs to the UI
    @ColumnInfo(name = "vlhkost_procent") val vlhkostProcent: Int,
    @ColumnInfo(name = "vitr_kmh") val rychlostVetruKmH: Double,
    @ColumnInfo(name = "kod_stavu") val kodStavu: String           // StavPocasi.name, not the ordinal
)
