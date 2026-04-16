package com.example.laba3_b

object FakeData {
    fun getFakeUser(): User {
        return User(
            id = 999,
            name = "MITM attack",
            username = "Hacker",
            email = "attacker@april.biz",
            address = Address(
                street = "Street",
                suite = "MITM Suite",
                city = "Attack City",
                zipcode = "0000-0000",
                geo = Geo(
                    lat = "0.0000",
                    lng = "0.0000"
                )
            ),
            phone = "+0-000-0000-00000",
            website = "https://mitm-attack.com",
            company = Company(
                name = "Fake Company",
                catchPhrase = "Your data has been compromised",
                bs = "MITM Attack Simulation"
            )
        )
    }
}