package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.LaundryRepository

class LaundryViewModelFactory(
  private val repository: LaundryRepository,
) : ViewModelProvider.Factory {
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (!modelClass.isAssignableFrom(LaundryViewModel::class.java)) {
      throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
    @Suppress("UNCHECKED_CAST")
    return LaundryViewModel(repository) as T
  }
}