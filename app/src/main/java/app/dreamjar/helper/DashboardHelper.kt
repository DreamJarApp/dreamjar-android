// DashboardHelper.kt (H1v2)
package app.dreamjar.helper

import app.dreamjar.model.Dream
import java.text.SimpleDateFormat
import java.util.*

object DashboardHelper {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun getDreams(): List<Dream> {
        return listOf(
            Dream(
                id = 1,
                name = "New Phone",
                targetAmount = 50000.0,
                savedAmount = 15000.0,
                deadline = parseDate("2025-12-31")
            ),
            Dream(
                id = 2,
                name = "Europe Trip",
                targetAmount = 200000.0,
                savedAmount = 60000.0,
                deadline = parseDate("2026-06-01")
            ),
            Dream(
                id = 3,
                name = "Guitar",
                targetAmount = 15000.0,
                savedAmount = 4000.0,
                deadline = parseDate("2025-11-20")
            )
        )
    }

    private fun parseDate(dateStr: String): Long {
        return dateFormat.parse(dateStr)?.time ?: System.currentTimeMillis()
    }
}
