package com.conestoga.travelcompanion.network

data class RcCountryInfo(
    val name: RcCountryName? = null,
    val capital: List<String>? = null,
    val population: Long? = null,
    val area: Double? = null
)
data class RcCountryName(
    val common: String? = null,
    val official: String? = null
)
