package com.example.pestcalendar.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "dataset_meta")
data class DatasetMetaEntity(
    @PrimaryKey val datasetId: String,
    val version: String,
    val publishedAt: String,
    val fetchedAt: String,
    val checksum: String,
    val sourceSummary: String
)

@Entity(tableName = "crops")
data class CropEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorHex: Long
)

@Entity(
    tableName = "pests",
    indices = [Index("cropId"), Index("sourceId")]
)
data class PestEntity(
    @PrimaryKey val id: String,
    val cropId: String,
    val name: String,
    val alias: String,
    val scientificName: String,
    val type: String,
    val summary: String,
    val symptoms: String,
    val pattern: String,
    val sourceId: String
)

@Entity(
    tableName = "control_nodes",
    indices = [Index("pestId")]
)
data class ControlNodeEntity(
    @PrimaryKey val id: String,
    val pestId: String,
    val month: Int,
    val growthStage: String,
    val triggerCondition: String,
    val recommendation: String
)

@Entity(tableName = "sources")
data class SourceEntity(
    @PrimaryKey val id: String,
    val organization: String,
    val url: String,
    val publishedAt: String,
    val fetchedAt: String,
    val version: String
)
