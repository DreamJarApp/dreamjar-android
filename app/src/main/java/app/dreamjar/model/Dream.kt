// Dream.kt (M1v1)
package app.dreamjar.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dreams")
data class Dream(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,              // dream name (e.g., "New Phone")
    val targetAmount: Double,      // how much needed
    val savedAmount: Double = 0.0, // how much saved so far
    val deadline: Long? = null     // optional: timestamp for target date
)
