package com.example.pestcalendar.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteMetaDto(
    @SerialName("dataset_id") val datasetId: String? = null,
    @SerialName("version") val version: String? = null,
    @SerialName("published_at") val publishedAt: String? = null,
    @SerialName("fetched_at") val fetchedAt: String? = null,
    @SerialName("checksum") val checksum: String? = null,
    @SerialName("source_summary") val sourceSummary: String? = null
)

@Serializable
data class RemoteSourceDto(
    @SerialName("id") val id: String? = null,
    @SerialName("organization") val organization: String? = null,
    @SerialName("url") val url: String? = null,
    @SerialName("published_at") val publishedAt: String? = null,
    @SerialName("fetched_at") val fetchedAt: String? = null,
    @SerialName("version") val version: String? = null
)

@Serializable
data class RemoteCropDto(
    @SerialName("id") val id: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("color_hex") val colorHex: Long? = null
)

@Serializable
data class RemotePestDto(
    @SerialName("id") val id: String? = null,
    @SerialName("crop_id") val cropId: String? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("alias") val alias: String? = null,
    @SerialName("scientific_name") val scientificName: String? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("summary") val summary: String? = null,
    @SerialName("symptoms") val symptoms: String? = null,
    @SerialName("pattern") val pattern: String? = null,
    @SerialName("source_id") val sourceId: String? = null
)

@Serializable
data class RemoteControlNodeDto(
    @SerialName("id") val id: String? = null,
    @SerialName("pest_id") val pestId: String? = null,
    @SerialName("month") val month: Int? = null,
    @SerialName("growth_stage") val growthStage: String? = null,
    @SerialName("trigger_condition") val triggerCondition: String? = null,
    @SerialName("recommendation") val recommendation: String? = null
)
