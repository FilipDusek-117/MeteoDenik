package cz.utb.meteodenik.data.local

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi

// Entity <-> domain. toDomain() in data/remote maps network DTOs, doDomeny() maps database entities.

fun MestoEntity.doDomeny(): Mesto = Mesto(id = id, nazev = nazev, sirka = sirka, delka = delka)

fun ZaznamEntity.doDomeny(): MeteoZaznam = MeteoZaznam(
    cas = zmerenoV,
    teplotaC = teplotaC,
    vlhkostProcent = vlhkostProcent,
    rychlostVetruKmH = rychlostVetruKmH,
    // Not valueOf(): an unknown value in the database must not crash the app.
    stav = StavPocasi.entries.firstOrNull { it.name == kodStavu } ?: StavPocasi.NEZNAMY
)

/** Only the latest measurement of the city goes to the UI. */
fun MestoSMerenimi.doDomeny(): MestoSPocasim = MestoSPocasim(
    mesto = mesto.doDomeny(),
    pocasi = mereni.maxByOrNull { it.zmerenoV }?.doDomeny()
)

fun MeteoZaznam.naEntitu(mestoId: Int): ZaznamEntity = ZaznamEntity(
    mestoId = mestoId,
    zmerenoV = cas,
    teplotaC = teplotaC,
    vlhkostProcent = vlhkostProcent,
    rychlostVetruKmH = rychlostVetruKmH,
    kodStavu = stav.name
)
