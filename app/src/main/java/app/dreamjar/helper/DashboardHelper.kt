package app.dreamjar.helper

import app.dreamjar.model.Dream

object DashboardHelper {
    fun getDreams(): List<Dream> {
        return listOf(
            Dream(1, "New Phone", 50000, 15000, "2025-12-31"),
            Dream(2, "Europe Trip", 200000, 60000, "2026-06-01"),
            Dream(3, "Guitar", 15000, 4000, "2025-11-20")
        )
    }
}
