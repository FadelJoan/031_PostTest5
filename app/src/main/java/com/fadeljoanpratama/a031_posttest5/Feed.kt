package com.fadeljoanpratama.a031_posttest5

import android.net.Uri

data class Feed(
    val id: Int,
    val username: String,
    val imageRes: Int? = null,
    val imageUri: Uri? = null,
    val caption: String
)