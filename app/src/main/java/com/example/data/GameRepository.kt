package com.example.data

import com.example.model.CatalogData
import com.example.model.HairColor
import com.example.model.HairStyle
import com.example.model.TaniaAppearance
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val dao: GameDao) {

    val progressFlow: Flow<PlayerProgressEntity> = dao.observeProgress().map { it ?: PlayerProgressEntity() }

    val ownedIdsFlow: Flow<Set<String>> = dao.observeOwnedItems().map { list ->
        list.map { it.itemId }.toSet() + CatalogData.starterItemIds
    }

    val savedOutfitsFlow: Flow<List<SavedOutfitEntity>> = dao.observeSavedOutfits()

    val beachPhotosFlow: Flow<List<BeachPhotoEntity>> = dao.observeBeachPhotos()

    suspend fun ensureInitialized() {
        if (dao.getProgressOnce() == null) {
            dao.saveProgress(PlayerProgressEntity())
            val starters = CatalogData.starterItemIds.map { id ->
                OwnedItemEntity(itemId = id, category = "STARTER")
            }
            dao.insertOwnedItems(starters)
        }
    }

    suspend fun updateAppearance(appearance: TaniaAppearance) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.saveProgress(
            current.copy(
                hairStyle = appearance.hairStyle.name,
                hairColor = appearance.hairColor.name,
                topId = appearance.topId,
                bottomId = appearance.bottomId,
                shoesId = appearance.shoesId,
                eyewearAudioId = appearance.eyewearAudioId,
                techHandId = appearance.techHandId,
                jewelryId = appearance.jewelryId,
                bagId = appearance.bagId,
                eyeshadowId = appearance.eyeshadowId,
                blushId = appearance.blushId,
                eyelashesId = appearance.eyelashesId,
                lipstickId = appearance.lipstickId
            )
        )
    }

    suspend fun purchaseItem(itemId: String, category: String, price: Int, xpReward: Int = 15): Boolean {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        if (current.coins < price) return false
        val updated = addXpToEntity(
            current.copy(coins = current.coins - price),
            xpReward
        )
        dao.saveProgress(updated)
        dao.insertOwnedItem(OwnedItemEntity(itemId = itemId, category = category))
        return true
    }

    suspend fun recordGymSession(strengthGain: Int, xpGain: Int, coinReward: Int) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        val updated = addXpToEntity(
            current.copy(
                strength = current.strength + strengthGain,
                exercisesCompleted = current.exercisesCompleted + 1,
                coins = current.coins + coinReward
            ),
            xpGain
        )
        dao.saveProgress(updated)
    }

    suspend fun recordBeachActivity(xpGain: Int, coinReward: Int) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        val updated = addXpToEntity(
            current.copy(
                beachActivitiesCompleted = current.beachActivitiesCompleted + 1,
                coins = current.coins + coinReward
            ),
            xpGain
        )
        dao.saveProgress(updated)
    }

    suspend fun grantXp(xpGain: Int) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.saveProgress(addXpToEntity(current, xpGain))
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        val current = dao.getProgressOnce() ?: PlayerProgressEntity()
        dao.saveProgress(current.copy(musicEnabled = enabled))
    }

    suspend fun saveOutfit(name: String, appearance: TaniaAppearance) {
        dao.insertSavedOutfit(
            SavedOutfitEntity(
                name = name,
                hairStyle = appearance.hairStyle.name,
                hairColor = appearance.hairColor.name,
                topId = appearance.topId,
                bottomId = appearance.bottomId,
                shoesId = appearance.shoesId,
                eyewearAudioId = appearance.eyewearAudioId,
                techHandId = appearance.techHandId,
                jewelryId = appearance.jewelryId,
                bagId = appearance.bagId,
                eyeshadowId = appearance.eyeshadowId,
                blushId = appearance.blushId,
                eyelashesId = appearance.eyelashesId,
                lipstickId = appearance.lipstickId
            )
        )
        grantXp(10)
    }

    suspend fun deleteOutfit(id: Int) {
        dao.deleteSavedOutfit(id)
    }

    suspend fun saveBeachPhoto(poseName: String, appearance: TaniaAppearance) {
        dao.insertBeachPhoto(
            BeachPhotoEntity(
                poseName = poseName,
                hairStyle = appearance.hairStyle.name,
                hairColor = appearance.hairColor.name,
                topId = appearance.topId,
                bottomId = appearance.bottomId,
                shoesId = appearance.shoesId,
                eyewearAudioId = appearance.eyewearAudioId
            )
        )
    }

    private fun addXpToEntity(entity: PlayerProgressEntity, xpGain: Int): PlayerProgressEntity {
        var xp = entity.xp + xpGain
        var level = entity.level
        var bonusCoins = 0
        while (xp >= level * 100) {
            xp -= level * 100
            level += 1
            bonusCoins += 50
        }
        return entity.copy(
            xp = xp,
            level = level,
            coins = entity.coins + bonusCoins
        )
    }
}

fun PlayerProgressEntity.toAppearance(): TaniaAppearance {
    val safeHairStyle = runCatching { HairStyle.valueOf(hairStyle) }.getOrDefault(HairStyle.LONG_WAVY)
    val safeHairColor = runCatching { HairColor.valueOf(hairColor) }.getOrDefault(HairColor.GOLDEN_BLONDE)
    return TaniaAppearance(
        hairStyle = safeHairStyle,
        hairColor = safeHairColor,
        topId = topId,
        bottomId = bottomId,
        shoesId = shoesId,
        eyewearAudioId = eyewearAudioId,
        techHandId = techHandId,
        jewelryId = jewelryId,
        bagId = bagId,
        eyeshadowId = eyeshadowId,
        blushId = blushId,
        eyelashesId = eyelashesId,
        lipstickId = lipstickId
    )
}
