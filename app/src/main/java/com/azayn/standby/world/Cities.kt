package com.azayn.standby.world

data class City(val name: String, val zone: String, val latitude: Double, val longitude: Double)

val DefaultCities = setOf("New York", "London", "Dubai", "Tokyo", "Sydney")

val Cities = listOf(
    City("Honolulu", "Pacific/Honolulu", 21.3, -157.9),
    City("Los Angeles", "America/Los_Angeles", 34.1, -118.2),
    City("Denver", "America/Denver", 39.7, -105.0),
    City("Mexico City", "America/Mexico_City", 19.4, -99.1),
    City("Chicago", "America/Chicago", 41.9, -87.6),
    City("New York", "America/New_York", 40.7, -74.0),
    City("Toronto", "America/Toronto", 43.7, -79.4),
    City("Bogotá", "America/Bogota", 4.7, -74.1),
    City("São Paulo", "America/Sao_Paulo", -23.6, -46.6),
    City("Buenos Aires", "America/Argentina/Buenos_Aires", -34.6, -58.4),
    City("Reykjavík", "Atlantic/Reykjavik", 64.1, -21.9),
    City("London", "Europe/London", 51.5, -0.1),
    City("Lisbon", "Europe/Lisbon", 38.7, -9.1),
    City("Paris", "Europe/Paris", 48.9, 2.4),
    City("Berlin", "Europe/Berlin", 52.5, 13.4),
    City("Athens", "Europe/Athens", 38.0, 23.7),
    City("Istanbul", "Europe/Istanbul", 41.0, 29.0),
    City("Lagos", "Africa/Lagos", 6.5, 3.4),
    City("Cairo", "Africa/Cairo", 30.0, 31.2),
    City("Nairobi", "Africa/Nairobi", -1.3, 36.8),
    City("Cape Town", "Africa/Johannesburg", -33.9, 18.4),
    City("Dubai", "Asia/Dubai", 25.2, 55.3),
    City("Mumbai", "Asia/Kolkata", 19.1, 72.9),
    City("Bengaluru", "Asia/Kolkata", 13.0, 77.6),
    City("Bangkok", "Asia/Bangkok", 13.8, 100.5),
    City("Singapore", "Asia/Singapore", 1.4, 103.8),
    City("Hong Kong", "Asia/Hong_Kong", 22.3, 114.2),
    City("Seoul", "Asia/Seoul", 37.6, 127.0),
    City("Tokyo", "Asia/Tokyo", 35.7, 139.7),
    City("Sydney", "Australia/Sydney", -33.9, 151.2),
    City("Auckland", "Pacific/Auckland", -36.8, 174.8),
)
