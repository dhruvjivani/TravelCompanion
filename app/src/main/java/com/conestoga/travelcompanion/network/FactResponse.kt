package com.conestoga.travelcompanion.network

data class FactResponse(
    val fact: String?
)

data class CountryInfo(
    val name: CountryName,
    val capital: List<String>?,
    val population: Long,
    val area: Double,
    val flag: String
)

data class CountryName(
    val common: String,
    val official: String
)
