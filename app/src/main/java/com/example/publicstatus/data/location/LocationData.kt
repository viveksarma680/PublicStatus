package com.example.publicstatus.data.location

object LocationData {
    val locations = mapOf(
        "Andhra Pradesh" to listOf("Visakhapatnam", "Vijayawada", "Anakapalli", "Tirupati"),
        "Telangana" to listOf("Hyderabad", "Warangal", "Nizamabad"),
//        "Karnataka" to listOf("Bengaluru", "Mysuru", "Hubballi-Dharwad", "Mangaluru"),
//        "Tamil Nadu" to listOf("Chennai", "Coimbatore", "Madurai", "Tiruchirappalli"),
//        "Maharashtra" to listOf("Mumbai", "Pune", "Nagpur", "Nashik")
    )

    val states = locations.keys.toList().sorted()
}
