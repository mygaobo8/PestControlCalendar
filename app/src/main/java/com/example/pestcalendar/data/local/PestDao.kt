package com.example.pestcalendar.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PestDao {
    @Query("SELECT * FROM dataset_meta LIMIT 1")
    suspend fun getDatasetMeta(): DatasetMetaEntity?

    @Query("SELECT * FROM dataset_meta LIMIT 1")
    fun observeDatasetMeta(): Flow<DatasetMetaEntity?>

    @Query("SELECT * FROM crops ORDER BY name")
    fun observeCrops(): Flow<List<CropEntity>>

    @Query("SELECT * FROM pests ORDER BY name")
    fun observePests(): Flow<List<PestEntity>>

    @Query("SELECT * FROM pests WHERE name LIKE '%' || :query || '%' OR alias LIKE '%' || :query || '%' OR summary LIKE '%' || :query || '%' ORDER BY name")
    fun observePestsByQuery(query: String): Flow<List<PestEntity>>

    @Query("SELECT * FROM control_nodes ORDER BY month")
    fun observeControlNodes(): Flow<List<ControlNodeEntity>>

    @Query("SELECT * FROM sources ORDER BY organization")
    fun observeSources(): Flow<List<SourceEntity>>

    @Query("SELECT COUNT(*) FROM pests")
    suspend fun countPests(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDatasetMeta(meta: DatasetMetaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCrops(crops: List<CropEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPests(pests: List<PestEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertControlNodes(nodes: List<ControlNodeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSources(sources: List<SourceEntity>)

    @Query("DELETE FROM dataset_meta")
    suspend fun clearDatasetMeta()

    @Query("DELETE FROM control_nodes")
    suspend fun clearControlNodes()

    @Query("DELETE FROM pests")
    suspend fun clearPests()

    @Query("DELETE FROM crops")
    suspend fun clearCrops()

    @Query("DELETE FROM sources")
    suspend fun clearSources()

    @Transaction
    suspend fun replaceAll(
        meta: DatasetMetaEntity,
        crops: List<CropEntity>,
        pests: List<PestEntity>,
        nodes: List<ControlNodeEntity>,
        sources: List<SourceEntity>
    ) {
        clearControlNodes()
        clearPests()
        clearCrops()
        clearSources()
        clearDatasetMeta()
        upsertDatasetMeta(meta)
        upsertCrops(crops)
        upsertPests(pests)
        upsertControlNodes(nodes)
        upsertSources(sources)
    }
}
