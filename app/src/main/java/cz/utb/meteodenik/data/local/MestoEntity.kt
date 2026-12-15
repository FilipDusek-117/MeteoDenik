package cz.utb.meteodenik.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Table of followed cities. The unique index lets the database itself refuse a second city of the same name. */
@Entity(
    tableName = "mesta",
    indices = [Index(value = ["nazev"], unique = true)]
)
data class MestoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,   // 0 = "let the database assign the id"
    @ColumnInfo(name = "nazev") val nazev: String,
    @ColumnInfo(name = "zem_sirka") val sirka: Double,   // column name is independent of the property name
    @ColumnInfo(name = "zem_delka") val delka: Double
)
