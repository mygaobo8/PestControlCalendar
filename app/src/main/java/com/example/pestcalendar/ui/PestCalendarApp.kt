package com.example.pestcalendar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pestcalendar.model.ControlNode
import com.example.pestcalendar.model.Crop
import com.example.pestcalendar.model.Pest
import com.example.pestcalendar.model.PestType
import com.example.pestcalendar.ui.theme.DiseaseTint
import com.example.pestcalendar.ui.theme.InsectTint

@Composable
fun PestCalendarApp(viewModel: PestViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 900

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("病虫害防治日历") }
            )
        }
    ) { innerPadding ->
        if (isWideScreen) {
            WideScreenContent(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                uiState = uiState,
                onQueryChange = viewModel::updateQuery,
                onCropSelect = viewModel::updateCropFilter,
                onPestSelect = viewModel::selectPest
            )
        } else {
            CompactContent(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                uiState = uiState,
                onQueryChange = viewModel::updateQuery,
                onCropSelect = viewModel::updateCropFilter,
                onPestSelect = viewModel::selectPest
            )
        }
    }
}

@Composable
private fun WideScreenContent(
    modifier: Modifier,
    uiState: PestUiState,
    onQueryChange: (String) -> Unit,
    onCropSelect: (String?) -> Unit,
    onPestSelect: (String) -> Unit
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(modifier = Modifier.weight(1.05f)) {
            OverviewCard(uiState = uiState)
            Spacer(modifier = Modifier.height(12.dp))
            SearchAndFilterCard(
                uiState = uiState,
                onQueryChange = onQueryChange,
                onCropSelect = onCropSelect
            )
            Spacer(modifier = Modifier.height(12.dp))
            PestListPanel(
                uiState = uiState,
                onPestSelect = onPestSelect
            )
        }
        Column(modifier = Modifier.weight(0.95f)) {
            PestDetailPanel(pest = uiState.selectedPest ?: uiState.pests.firstOrNull())
        }
    }
}

@Composable
private fun CompactContent(
    modifier: Modifier,
    uiState: PestUiState,
    onQueryChange: (String) -> Unit,
    onCropSelect: (String?) -> Unit,
    onPestSelect: (String) -> Unit
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OverviewCard(uiState = uiState)
        SearchAndFilterCard(
            uiState = uiState,
            onQueryChange = onQueryChange,
            onCropSelect = onCropSelect
        )
        PestListPanel(
            uiState = uiState,
            onPestSelect = onPestSelect,
            maxHeight = 360.dp
        )
        PestDetailPanel(pest = uiState.selectedPest ?: uiState.pests.firstOrNull())
    }
}

@Composable
private fun OverviewCard(uiState: PestUiState) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("科研/示范项目病虫害知识库", style = MaterialTheme.typography.titleLarge)
            Text(
                "面向离线巡田、资料查阅和阶段性防治节点参考。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("作物数", uiState.crops.size.toString(), Modifier.weight(1f))
                MetricCard("病虫害", uiState.pests.size.toString(), Modifier.weight(1f))
                MetricCard("版本", uiState.datasetVersion.ifBlank { "seed" }, Modifier.weight(1f))
            }
            Text(
                "来源机构：${uiState.sources.joinToString("、").ifBlank { "待接入" }}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "本地导入时间：${uiState.lastUpdated.ifBlank { "待导入" }}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.widthIn(min = 96.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun SearchAndFilterCard(
    uiState: PestUiState,
    onQueryChange: (String) -> Unit,
    onCropSelect: (String?) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("搜索病虫害") },
                placeholder = { Text("输入名称、别名或症状") }
            )
            CropFilterRow(
                crops = uiState.crops,
                selectedCropId = uiState.selectedCropId,
                onSelect = onCropSelect
            )
            Text(
                "当前结果：${uiState.pests.size} 条",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PestListPanel(
    uiState: PestUiState,
    onPestSelect: (String) -> Unit,
    maxHeight: androidx.compose.ui.unit.Dp? = null
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("病虫害列表", style = MaterialTheme.typography.titleMedium)
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                uiState.pests.isEmpty() -> {
                    EmptyStateCard(
                        title = "暂无可展示的病虫害数据",
                        description = "请调整搜索条件或检查本地种子数据是否已成功导入。"
                    )
                }
                else -> {
                    val listModifier = if (maxHeight != null) Modifier.fillMaxWidth().height(maxHeight) else Modifier.fillMaxWidth().wrapContentHeight()
                    LazyColumn(modifier = listModifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(uiState.pests) { pest ->
                            PestListItem(
                                pest = pest,
                                selected = pest.id == uiState.selectedPest?.id,
                                onSelect = { onPestSelect(pest.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PestListItem(
    pest: Pest,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TypeBadge(pest.type)
                Spacer(modifier = Modifier.width(8.dp))
                Text(pest.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text(
                text = if (pest.alias.isBlank()) pest.scientificName else "${pest.alias} · ${pest.scientificName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(pest.summary, style = MaterialTheme.typography.bodyMedium)
            val monthSummary = pest.controlNodes.sortedBy { it.month }.take(2).joinToString(" · ") { "${it.month}月${it.growthStage}" }
            if (monthSummary.isNotBlank()) {
                Text(monthSummary, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun TypeBadge(type: PestType) {
    val background = if (type == PestType.DISEASE) DiseaseTint else InsectTint
    val label = if (type == PestType.DISEASE) "病害" else "虫害"
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun PestDetailPanel(pest: Pest?) {
    if (pest == null) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("选择一个病虫害条目后，可在这里查看完整资料。")
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DetailSectionCard(title = pest.name, subtitle = if (pest.type == PestType.DISEASE) "病害" else "虫害") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(if (pest.type == PestType.DISEASE) DiseaseTint else InsectTint)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("${pest.alias.ifBlank { "暂无别名" }} · ${pest.scientificName}")
            }
        }
        DetailSectionCard(title = "症状特征") {
            Text(pest.symptoms, style = MaterialTheme.typography.bodyLarge)
        }
        DetailSectionCard(title = "发生规律") {
            Text(pest.pattern, style = MaterialTheme.typography.bodyLarge)
        }
        DetailSectionCard(title = "防治摘要") {
            Text(pest.summary, style = MaterialTheme.typography.bodyLarge)
        }
        DetailSectionCard(title = "防治日历") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                pest.controlNodes.sortedBy { it.month }.forEach { node ->
                    ControlNodeCard(node)
                }
            }
        }
        DetailSectionCard(title = "来源与版本") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("机构：${pest.sourceInfo.organization}")
                Text("发布时间：${pest.sourceInfo.publishedAt}")
                Text("导入时间：${pest.sourceInfo.fetchedAt}")
                Text("版本：${pest.sourceInfo.version}")
                Text("链接：${pest.sourceInfo.url}")
            }
        }
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Divider()
            content()
        }
    }
}

@Composable
private fun EmptyStateCard(title: String, description: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ControlNodeCard(node: ControlNode) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${node.month} 月 · ${node.growthStage}", fontWeight = FontWeight.Bold)
            Text("触发条件：${node.triggerCondition}", style = MaterialTheme.typography.bodyMedium)
            Text("建议措施：${node.recommendation}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
