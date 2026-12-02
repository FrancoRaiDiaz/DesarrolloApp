package com.example.sqlite.data.model

import com.example.sqlite.data.local.entity.TrasladoEntity

// DTO: así viaja un traslado entre la app y el microservicio (JSON)
data class TrasladoRemoto(
    val id: Long,
    val vehiculoId: Int,
    val destino: String,
    val kmInicio: Double,
    val kmFin: Double? = null,
    val latitudInicio: Double? = null,
    val longitudInicio: Double? = null,
    val timestampInicio: String? = null,
    val timestampFin: String? = null,
    val observaciones: String? = null,
    val totalPeajes: Double? = null
)

// Convierte la entidad local (Room) al DTO que se envía al servidor
fun TrasladoEntity.aRemoto(totalPeajes: Double? = null) = TrasladoRemoto(
    id = id,
    vehiculoId = vehiculoId,
    destino = destino,
    kmInicio = kmInicio,
    kmFin = kmFin,
    latitudInicio = latitudInicio,
    longitudInicio = longitudInicio,
    timestampInicio = timestampInicio,
    timestampFin = timestampFin,
    observaciones = observaciones,
    totalPeajes = totalPeajes
)
