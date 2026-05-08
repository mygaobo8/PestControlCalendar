package com.example.pestcalendar.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pestcalendar.model.Crop

@Composable
fun CropFilterRow(
    crops: List<Crop>,
    selectedCropId: String?,
    onSelect: (String?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AssistChip(
            onClick = { onSelect(null) },
            label = { Text("全部作物") },
            colors = if (selectedCropId == null) {
                AssistChipDefaults.assistChipColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    labelColor = MaterialTheme.colorScheme.primary
                )
            } else {
                AssistChipDefaults.assistChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurface
                )
            }
        )
        crops.forEach { crop ->
            AssistChip(
                onClick = { onSelect(crop.id) },
                label = { Text(crop.name) },
                colors = if (selectedCropId == crop.id) {
                    AssistChipDefaults.assistChipColors(
                        containerColor = crop.displayColor.copy(alpha = 0.18f),
                        labelColor = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            )
        }
    }
}
