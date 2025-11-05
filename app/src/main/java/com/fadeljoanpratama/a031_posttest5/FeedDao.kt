package com.fadeljoanpratama.a031_posttest5

import androidx.room.*

@Dao
interface FeedDao {

    @Query("SELECT * FROM feed_table ORDER BY id DESC")
    suspend fun getAllFeeds(): List<Entity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(feed: Entity)

    @Update
    suspend fun update(feed: Entity)

    @Delete
    suspend fun delete(feed: Entity)

    @Query("DELETE FROM feed_table")
    suspend fun clearAll()
}