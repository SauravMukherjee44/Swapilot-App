package com.example.core.engine

import kotlinx.coroutines.flow.Flow

enum class HardwareBackend {
    CPU, GPU
}

sealed class ModelStatus {
    object NotInstalled : ModelStatus()
    data class Downloading(val progressPercent: Int, val bytesDownloaded: Long, val totalBytes: Long) : ModelStatus()
    object Installed : ModelStatus()
    object Loading : ModelStatus()
    data class Ready(val backendUsed: HardwareBackend, val modelName: String, val sizeMb: Float) : ModelStatus()
    data class Error(val message: String) : ModelStatus()
}

data class ModelMetrics(
    val lastInferenceTimeMs: Long = 0,
    val totalTokensGenerated: Int = 0,
    val memoryUsageMb: Float = 0f,
    val isSimulation: Boolean = false
)

interface OnDeviceModelEngine {
    val status: Flow<ModelStatus>
    val metrics: Flow<ModelMetrics>

    suspend fun initialize(backend: HardwareBackend = HardwareBackend.GPU): Boolean
    fun generateStream(prompt: String): Flow<String>
    suspend fun verifyDiskSpace(requiredBytes: Long = 1_500_000_000L): Boolean
    fun getInstalledModelSizeMb(): Float
}
