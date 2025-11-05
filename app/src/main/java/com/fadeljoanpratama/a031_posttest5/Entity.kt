package com.fadeljoanpratama.a031_posttest5

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feed_table")
data class Entity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    var username: String,
    var caption: String,
    var imageUri: String? = null,
    var imageRes: Int? = null
)