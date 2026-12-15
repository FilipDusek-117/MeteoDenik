package cz.utb.meteodenik.data.local

import androidx.room.TypeConverter
import java.time.LocalDateTime

/** SQLite has no date type. ISO-8601 text ("2026-12-08T14:15") sorts the same way as time. */
class Prevodniky {
    @TypeConverter
    fun casNaText(cas: LocalDateTime?): String? = cas?.toString()

    @TypeConverter
    fun textNaCas(text: String?): LocalDateTime? = text?.let(LocalDateTime::parse)
}
