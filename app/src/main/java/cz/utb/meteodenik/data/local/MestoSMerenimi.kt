package cz.utb.meteodenik.data.local

import androidx.room.Embedded
import androidx.room.Relation

/** NOT an @Entity — only the shape of a query result: a city plus all its measurements. */
data class MestoSMerenimi(
    @Embedded val mesto: MestoEntity,
    @Relation(parentColumn = "id", entityColumn = "mesto_id")
    val mereni: List<ZaznamEntity>
)
