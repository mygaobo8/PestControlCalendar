package com.example.pestcalendar.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteCalendarResponse(
    @SerialName("meta") val meta: RemoteMetaDto? = null,
    @SerialName("sources") val sources: List<RemoteSourceDto> = emptyList(),
    @SerialName("crops") val crops: List<RemoteCropDto> = emptyList(),
    @SerialName("pests") val pests: List<RemotePestDto> = emptyList(),
    @SerialName("control_nodes") val controlNodes: List<RemoteControlNodeDto> = emptyList()
)
