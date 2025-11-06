package com.fikri.post5

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Post(
    val id: Int,
    var username: String,
    var caption: String,
    var imageUri: String?,
    val userAvatar: Int = android.R.drawable.ic_menu_gallery
) : Parcelable