package app.dreamjar.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.dreamjar.model.AppDatabase
import app.dreamjar.model.CategoryEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class QuickSaveViewModel(app: Application) : AndroidViewModel(app) {
    private val categoryDao = AppDatabase.getInstance(app).categoryDao()

    private val _categories = MutableStateFlow<List<CategoryEntity>>(emptyList())
    val categories: StateFlow<List<CategoryEntity>> = _categories

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _categories.value = categoryDao.getAllCategories()
        }
    }

    fun handleCategorySave(input: String, onCapReached: () -> Unit): Boolean {
        if (input.isBlank()) return false

        viewModelScope.launch {
            val count = categoryDao.getCategoryCount()
            val exists = categoryDao.searchCategories(input).isNotEmpty()

            if (!exists && count >= 30) {
                onCapReached()
            } else if (!exists) {
                categoryDao.insertCategory(CategoryEntity(name = input, isPredefined = false))
                loadCategories() // Refresh list
            }
        }
        return true
    }
}
