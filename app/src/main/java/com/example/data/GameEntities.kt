package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_progress")
data class PlayerProgressEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 500,
    val xp: Int = 0,
    val level: Int = 1,
    val strength: Int = 0,
    val exercisesCompleted: Int = 0,
    val beachActivitiesCompleted: Int = 0,
    val hairStyle: String = "LONG_WAVY",
    val hairColor: String = "GOLDEN_BLONDE",
    val topId: String = "top_sweater_charcoal",
    val bottomId: String = "bot_jeans_gray",
    val shoesId: String = "shoe_sneakers_white",
    val eyewearAudioId: String? = null,
    val techHandId: String? = null,
    val jewelryId: String? = null,
    val bagId: String? = null,
    val eyeshadowId: String = "eye_natural",
    val blushId: String = "blush_natural",
    val eyelashesId: String = "lash_natural",
    val lipstickId: String = "lip_nude",
    val musicEnabled: Boolean = true
)

@Entity(tableName = "owned_items")
data class OwnedItemEntity(
    @PrimaryKey val itemId: String,
    val category: String,
    val purchasedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_outfits")
data class SavedOutfitEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val hairStyle: String,
    val hairColor: String,
    val topId: String,
    val bottomId: String,
    val shoesId: String,
    val eyewearAudioId: String?,
    val techHandId: String?,
    val jewelryId: String?,
    val bagId: String?,
    val eyeshadowId: String,
    val blushId: String,
    val eyelashesId: String,
    val lipstickId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "beach_photos")
data class BeachPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val poseName: String,
    val hairStyle: String,
    val hairColor: String,
    val topId: String,
    val bottomId: String,
    val shoesId: String,
    val eyewearAudioId: String?,
    val createdAt: Long = System.currentTimeMillis()
)
