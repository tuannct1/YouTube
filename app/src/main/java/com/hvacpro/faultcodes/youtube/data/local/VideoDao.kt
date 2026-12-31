package com.hvacpro.faultcodes.youtube.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    @Query("SELECT * FROM video")
    fun getAllVideo(): Flow<List<VideoRoomEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun createVideos( videos: List<VideoRoomEntity>)
    @Query("DELETE FROM video")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(videos: List<VideoRoomEntity>) {
        deleteAll()
        createVideos(videos)
    }
}