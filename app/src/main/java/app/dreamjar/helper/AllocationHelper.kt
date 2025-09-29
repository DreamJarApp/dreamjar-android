package app.dreamjar.helper

object AllocationHelper {
    /**
     * Returns a simple mock allocation (equal split across demo dreams).
     * Replace with real ADN/WDC allocation logic later.
     */
    fun getMockAllocation(amount: Int): Map<String, Int> {
        if (amount <= 0) return emptyMap()
        val dreams = listOf("Europe Trip", "New Phone", "Shoes")
        val base = amount / dreams.size
        val remainder = amount % dreams.size
        return dreams.mapIndexed { index, name ->
            val alloc = if (index == 0) base + remainder else base
            name to alloc
        }.toMap()
    }
}
