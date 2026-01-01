package com.example.eventhubkampus

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import android.content.Context
import android.widget.Toast

class AcaraViewModel : ViewModel() {
    private val repository = AcaraRepository()
    val semuaAcara = MutableLiveData<List<Acara>>()

    // TAMBAHKAN INI: Indikator apakah proses simpan berhasil
    val isSuccess = MutableLiveData<Boolean>()

    init { muatData() }

    fun muatData() {
        viewModelScope.launch {
            try {
                val data = repository.getSemuaAcara()
                semuaAcara.postValue(data)
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    fun tambahAcara(acara: Acara, context: Context) {
        viewModelScope.launch {
            try {
                repository.tambahAcara(acara)
                muatData()
                isSuccess.postValue(true) // Beri sinyal sukses
                Toast.makeText(context, "Tersimpan ke Cloud!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
                isSuccess.postValue(false)
                Toast.makeText(context, "Gagal: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun perbaruiAcara(acara: Acara, context: Context) {
        viewModelScope.launch {
            try {
                repository.perbaruiAcara(acara)
                muatData()
                isSuccess.postValue(true) // Beri sinyal sukses
                Toast.makeText(context, "Update Berhasil!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                isSuccess.postValue(false)
                Toast.makeText(context, "Gagal: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun hapusAcara(acara: Acara) {
        viewModelScope.launch {
            try {
                repository.hapusAcara(acara)
                muatData()
            } catch (e: Exception) { e.printStackTrace() }
        }
    }
}