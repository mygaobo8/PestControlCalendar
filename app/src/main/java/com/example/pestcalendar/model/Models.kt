package com.example.pestcalendar.model

import androidx.compose.ui.graphics.Color

enum class PestType {
    DISEASE,
    INSECT
}

data class SourceInfo(
    val id: String,
    val organization: String,
    val url: String,
    val publishedAt: String,
    val fetchedAt: String,
    val version: String
)

data class ControlNode(
    val id: String,
    val month: Int,
    val growthStage: String,
    val triggerCondition: String,
    val recommendation: String
)

data class Pest(
    val id: String,
    val name: String,
    val alias: String,
    val scientificName: String,
    val type: PestType,
    val summary: String,
    val symptoms: String,
    val pattern: String,
    val sourceInfo: SourceInfo,
    val controlNodes: List<ControlNode>
)

data class Crop(
    val id: String,
    val name: String,
    val colorHex: Long,
    val pests: List<Pest>
) {
    val displayColor: Color
        get() = Color(colorHex)
}
