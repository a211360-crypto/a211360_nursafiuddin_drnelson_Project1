package com.example.a211360_nursafiuddin_drnelson_Project1

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class ComplaintData(
    val userName: String = "",
    val location: String = "",
    val problem: String = "",
    val status: String = "Masalah Baharu",
    val isLoggedIn: Boolean = false
)

class CitizenViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ComplaintData())
    val uiState: StateFlow<ComplaintData> = _uiState.asStateFlow()

    private val _complaintHistory = MutableStateFlow<List<ComplaintData>>(listOf(
        ComplaintData("Zareef", "Kolej Ibrahim Yaakob", "Paip Bocor", "Selesai"),
        ComplaintData("Afza", "FTSM", "Lampu Kelas Rosak", "Dalam Siasatan"),
        ComplaintData("Darwina", "Pusanika", "Lif Perlahan", "Sedang Disemak")
    ))
    val complaintHistory: StateFlow<List<ComplaintData>> = _complaintHistory.asStateFlow()

    val totalComplaints: StateFlow<Int> = _complaintHistory
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    fun login(name: String) {
        _uiState.update { it.copy(userName = name, isLoggedIn = true) }
    }

    fun logout() {
        _uiState.update { ComplaintData(isLoggedIn = false) }
    }

    fun updateData(name: String, loc: String, prob: String) {
        val newData = ComplaintData(userName = name, location = loc, problem = prob, status = "Masalah Baharu")
        _uiState.update { it.copy(userName = name, location = loc, problem = prob) }
        _complaintHistory.update { it + newData }
    }
}