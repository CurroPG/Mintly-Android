package com.example.mintly_kotlin.features.camera

sealed interface ScanResult {
    data class Read(
        val number: String,
        val total: String,
        val name: String?
    ) : ScanResult

    object Unreadable : ScanResult
}