package com.example.pestcalendar.data.repository

import android.content.Context
import com.example.pestcalendar.BuildConfig
import com.example.pestcalendar.data.local.AppDatabase
import com.example.pestcalendar.data.local.ControlNodeEntity
import com.example.pestcalendar.data.local.CropEntity
import com.example.pestcalendar.data.local.DatasetMetaEntity
import com.example.pestcalendar.data.local.PestDao
import com.example.pestcalendar.data.local.PestEntity
import com.example.pestcalendar.data.local.SourceEntity
import com.example.pestcalendar.data.remote.RemoteCalendarResponse
import com.example.pestcalendar.model.ControlNode
import com.example.pestcalendar.model.Crop
import com.example.pestcalendar.model.Pest
import com.example.pestcalendar.model.PestType
import com.example.pestcalendar.model.SourceInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class PestRepository private constructor(
    private val context: Context,
    private val dao: PestDao,
    private val json: Json
) {
    fun observeCrops(): Flow<List<Crop>> {
        return combine(
            dao.observeCrops(),
            dao.observePests(),
            dao.observeControlNodes(),
            dao.observeSources()
        ) { crops, pests, nodes, sources ->
            val sourceMap = sources.associateBy { it.id }
            val nodeMap = nodes.groupBy { it.pestId }
            val pestMap = pests.groupBy { it.cropId }
            crops.map { crop ->
                Crop(
                    id = crop.id,
                    name = crop.name,
                    colorHex = crop.colorHex,
                    pests = pestMap[crop.id].orEmpty().map { pest ->
                        pest.toDomain(sourceMap[pest.sourceId], nodeMap[pest.id].orEmpty())
                    }
                )
            }
        }.flowOn(Dispatchers.IO)
    }

    fun observePests(query: String = "", cropId: String? = null): Flow<List<Pest>> {
        val pestFlow = if (query.isBlank()) dao.observePests() else dao.observePestsByQuery(query.trim())
        return combine(pestFlow, dao.observeControlNodes(), dao.observeSources()) { pests, nodes, sources ->
            val sourceMap = sources.associateBy { it.id }
            val nodeMap = nodes.groupBy { it.pestId }
            pests
                .filter { pest -> cropId.isNullOrBlank() || pest.cropId == cropId }
                .map { pest -> pest.toDomain(sourceMap[pest.sourceId], nodeMap[pest.id].orEmpty()) }
        }.flowOn(Dispatchers.IO)
    }

    suspend fun getDatasetMeta(): DatasetMetaEntity? = withContext(Dispatchers.IO) {
        dao.getDatasetMeta()
    }

    suspend fun ensureSeedData() {
        withContext(Dispatchers.IO) {
            if (dao.countPests() == 0) {
                val seed = context.assets.open(BuildConfig.DATASET_ASSET_NAME).bufferedReader().use { it.readText() }
                val response = json.decodeFromString(RemoteCalendarResponse.serializer(), seed)
                replaceDataset(response)
            }
        }
    }

    private suspend fun replaceDataset(response: RemoteCalendarResponse) {
        val meta = DatasetMetaEntity(
            datasetId = response.meta?.datasetId.orEmpty().ifBlank { "cn-agri-pest-calendar" },
            version = response.meta?.version.orEmpty().ifBlank { "seed" },
            publishedAt = response.meta?.publishedAt.orEmpty(),
            fetchedAt = response.meta?.fetchedAt.orEmpty(),
            checksum = response.meta?.checksum.orEmpty(),
            sourceSummary = response.meta?.sourceSummary.orEmpty()
        )

        val sources = response.sources.mapNotNull { source ->
            val id = source.id ?: return@mapNotNull null
            SourceEntity(
                id = id,
                organization = source.organization.orEmpty(),
                url = source.url.orEmpty(),
                publishedAt = source.publishedAt.orEmpty(),
                fetchedAt = source.fetchedAt.orEmpty(),
                version = source.version.orEmpty()
            )
        }

        val crops = response.crops.mapNotNull { crop ->
            val id = crop.id ?: return@mapNotNull null
            val name = crop.name ?: return@mapNotNull null
            CropEntity(id = id, name = name, colorHex = crop.colorHex ?: 0xFF4CAF50)
        }

        val pests = response.pests.mapNotNull { pest ->
            val id = pest.id ?: return@mapNotNull null
            val cropId = pest.cropId ?: return@mapNotNull null
            val sourceId = pest.sourceId ?: return@mapNotNull null
            PestEntity(
                id = id,
                cropId = cropId,
                name = pest.name.orEmpty(),
                alias = pest.alias.orEmpty(),
                scientificName = pest.scientificName.orEmpty(),
                type = pest.type.orEmpty().ifBlank { PestType.DISEASE.name },
                summary = pest.summary.orEmpty(),
                symptoms = pest.symptoms.orEmpty(),
                pattern = pest.pattern.orEmpty(),
                sourceId = sourceId
            )
        }

        val nodes = response.controlNodes.mapNotNull { node ->
            val id = node.id ?: return@mapNotNull null
            val pestId = node.pestId ?: return@mapNotNull null
            ControlNodeEntity(
                id = id,
                pestId = pestId,
                month = node.month ?: 1,
                growthStage = node.growthStage.orEmpty(),
                triggerCondition = node.triggerCondition.orEmpty(),
                recommendation = node.recommendation.orEmpty()
            )
        }

        dao.replaceAll(meta, crops, pests, nodes, sources)
    }

    private fun PestEntity.toDomain(source: SourceEntity?, nodes: List<ControlNodeEntity>): Pest {
        return Pest(
            id = id,
            name = name,
            alias = alias,
            scientificName = scientificName,
            type = runCatching { PestType.valueOf(type) }.getOrDefault(PestType.DISEASE),
            summary = summary,
            symptoms = symptoms,
            pattern = pattern,
            sourceInfo = SourceInfo(
                id = source?.id.orEmpty(),
                organization = source?.organization.orEmpty(),
                url = source?.url.orEmpty(),
                publishedAt = source?.publishedAt.orEmpty(),
                fetchedAt = source?.fetchedAt.orEmpty(),
                version = source?.version.orEmpty()
            ),
            controlNodes = nodes.map {
                ControlNode(
                    id = it.id,
                    month = it.month,
                    growthStage = it.growthStage,
                    triggerCondition = it.triggerCondition,
                    recommendation = it.recommendation
                )
            }
        )
    }

    companion object {
        @Volatile
        private var instance: PestRepository? = null

        fun getInstance(context: Context): PestRepository {
            return instance ?: synchronized(this) {
                instance ?: buildRepository(context.applicationContext).also { instance = it }
            }
        }

        private fun buildRepository(context: Context): PestRepository {
            val json = Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            }
            return PestRepository(
                context = context,
                dao = AppDatabase.getInstance(context).pestDao(),
                json = json
            )
        }
    }
}
