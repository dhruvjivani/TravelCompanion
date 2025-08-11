package com.conestoga.travelcompanion.viewmodels

import android.app.Application
import androidx.lifecycle.*
import com.conestoga.travelcompanion.database.Destination
import com.conestoga.travelcompanion.database.DestinationDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DestinationViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = DestinationDatabase.getInstance(application).destinationDao()
    val destinations: LiveData<List<Destination>> = dao.getAll()

    fun insert(destination: Destination) = viewModelScope.launch(Dispatchers.IO) {
        dao.insert(destination)
    }
    fun update(destination: Destination) = viewModelScope.launch(Dispatchers.IO) {
        dao.update(destination)
    }
    fun delete(destination: Destination) = viewModelScope.launch(Dispatchers.IO) {
        dao.delete(destination)
    }
    suspend fun getById(id: Long): Destination? = dao.getById(id)
}

class DestinationViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DestinationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DestinationViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
