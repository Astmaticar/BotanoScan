package com.example.myapplication.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.myapplication.data.Plant
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.toEntity
import com.example.myapplication.data.toPlant
import com.example.myapplication.data.workers.CareWorker
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

class PlantViewModel(application: Application) : AndroidViewModel(application) {
    // DAO objekt za pristup bazi podataka
    private val plantDao = AppDatabase.getDatabase(application).plantDao()
    // ID trenutnog korisnika za filtriranje podataka
    private val _userId = MutableStateFlow("")

    // Izvor podataka: Lista biljaka koja se automatski ažurira čim se promijeni korisnik ili podaci u bazi
    @OptIn(ExperimentalCoroutinesApi::class)
    val myPlants: StateFlow<List<Plant>> = _userId
        .flatMapLatest { id ->
            if (id.isEmpty()) flowOf(emptyList())
            else plantDao.getAllPlants(id).map { entities -> entities.map { it.toPlant() } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Postavljanje korisnika (poziva se iz UI-a kod prijave)
    fun setUserId(id: String) {
        _userId.value = id
    }

    // Dodavanje biljke u lokalnu bazu
    fun addPlant(plant: Plant) {
        viewModelScope.launch {
            // Osiguraj da biljka ima userId prije spremanja
            val plantWithUser = if (plant.userId.isEmpty()) plant.copy(userId = _userId.value) else plant
            plantDao.insertPlant(plantWithUser.toEntity())
            scheduleReminder(plantWithUser)
        }
    }

    // Pozivanje WorkManagera za zakazivanje podsjetnika u pozadini
    private fun scheduleReminder(plant: Plant) {
        val workManager = WorkManager.getInstance(getApplication())
        val data = Data.Builder()
            .putString("plantName", plant.name)
            .build()

        val request = OneTimeWorkRequestBuilder<CareWorker>()
            .setInputData(data)
            .setInitialDelay(1, java.util.concurrent.TimeUnit.HOURS)
            .build()

        workManager.enqueue(request)
    }

    // Brisanje biljke iz baze podataka
    fun removePlant(plant: Plant) {
        viewModelScope.launch {
            val entity = if (plant.id != 0) {
                plantDao.getPlantById(plant.id, _userId.value)
            } else {
                plantDao.getPlantByName(plant.name, _userId.value)
            }
            if (entity != null) {
                plantDao.deletePlant(entity)
            }
        }
    }
}
