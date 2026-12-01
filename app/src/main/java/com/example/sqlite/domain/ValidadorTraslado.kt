package com.example.sqlite.domain

object ValidadorTraslado {
    fun esKilometrajeValido(kmInicio: Double, kmFinal: Double): Boolean {
        return kmInicio >= 0 && kmFinal >= kmInicio
    }

    fun calcularDistancia(kmInicio: Double, kmFinal: Double): Double {
        require(esKilometrajeValido(kmInicio, kmFinal)) {
            "El Km Final no puede ser menor al Km Inicial"
        }
        return kmFinal - kmInicio
    }

    fun calcularTotalPeajes(montos: List<Double>): Double = montos.filter { it > 0 }.sum()
}
