package com.example.data.model

enum class Cinema3DQuality(val storageKey: String) {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high");

    companion object {
        fun fromStorage(value: String?): Cinema3DQuality =
            entries.firstOrNull { it.storageKey == value } ?: MEDIUM
    }
}
