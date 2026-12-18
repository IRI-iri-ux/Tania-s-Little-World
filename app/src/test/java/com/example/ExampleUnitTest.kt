package com.example

import com.example.data.BeachPhotoEntity
import com.example.data.GameDao
import com.example.data.GameRepository
import com.example.data.OwnedItemEntity
import com.example.data.PlayerProgressEntity
import com.example.data.SavedOutfitEntity
import com.example.model.CatalogData
import com.example.model.TaniaAppearance
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeGameDao : GameDao {
    private val progress = MutableStateFlow<PlayerProgressEntity?>(null)
    private val owned = MutableStateFlow<List<OwnedItemEntity>>(emptyList())
    private val outfits = MutableStateFlow<List<SavedOutfitEntity>>(emptyList())
    private val photos = MutableStateFlow<List<BeachPhotoEntity>>(emptyList())

    override fun observeProgress(): Flow<PlayerProgressEntity?> = progress
    override suspend fun getProgressOnce(): PlayerProgressEntity? = progress.value
    override suspend fun saveProgress(progress: PlayerProgressEntity) {
        this.progress.value = progress
    }

    override fun observeOwnedItems(): Flow<List<OwnedItemEntity>> = owned
    override suspend fun insertOwnedItem(item: OwnedItemEntity) {
        if (owned.value.none { it.itemId == item.itemId }) {
            owned.value = owned.value + item
        }
    }

    override suspend fun insertOwnedItems(items: List<OwnedItemEntity>) {
        items.forEach { insertOwnedItem(it) }
    }

    override fun observeSavedOutfits(): Flow<List<SavedOutfitEntity>> = outfits
    override suspend fun insertSavedOutfit(outfit: SavedOutfitEntity) {
        outfits.value = outfits.value + outfit.copy(id = outfits.value.size + 1)
    }

    override suspend fun deleteSavedOutfit(id: Int) {
        outfits.value = outfits.value.filterNot { it.id == id }
    }

    override fun observeBeachPhotos(): Flow<List<BeachPhotoEntity>> = photos
    override suspend fun insertBeachPhoto(photo: BeachPhotoEntity) {
        photos.value = photos.value + photo.copy(id = photos.value.size + 1)
    }
}

class ExampleUnitTest {
    @Test
    fun `initial progress starts with 500 coins and purchases persist`() = runTest {
        val repo = GameRepository(FakeGameDao())
        repo.ensureInitialized()

        val initial = repo.progressFlow.first()
        assertEquals(500, initial.coins)
        assertEquals(1, initial.level)

        val bought = repo.purchaseItem("apple_iphone", "APPLE", 180, xpReward = 15)
        assertTrue(bought)
        assertEquals(320, repo.progressFlow.first().coins)
        assertTrue(repo.ownedIdsFlow.first().contains("apple_iphone"))

        val rejected = repo.purchaseItem("apple_macbook", "APPLE", 999, xpReward = 15)
        assertFalse(rejected)
    }

    @Test
    fun `gym session updates strength, level, and coins`() = runTest {
        val repo = GameRepository(FakeGameDao())
        repo.ensureInitialized()

        repo.recordGymSession(strengthGain = 15, xpGain = 100, coinReward = 25)
        val updated = repo.progressFlow.first()
        assertEquals(15, updated.strength)
        assertEquals(1, updated.exercisesCompleted)
        assertEquals(2, updated.level)
        assertEquals(575, updated.coins)

        repo.saveOutfit("Look Playa", TaniaAppearance())
        assertEquals(1, repo.savedOutfitsFlow.first().size)
    }

    @Test
    fun `catalog has starter items and Apple Store products`() {
        assertTrue(CatalogData.tops.any { it.isStarter })
        assertTrue(CatalogData.bottoms.any { it.isStarter })
        assertTrue(CatalogData.shoes.any { it.isStarter })
        assertTrue(CatalogData.accessories.any { it.id == "apple_iphone" })
        assertTrue(CatalogData.accessories.any { it.id == "apple_macbook" })
    }
}
