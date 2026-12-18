package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.CozySoundManager
import com.example.data.AppDatabase
import com.example.data.BeachPhotoEntity
import com.example.data.GameRepository
import com.example.data.PlayerProgressEntity
import com.example.data.SavedOutfitEntity
import com.example.data.toAppearance
import com.example.model.AccessoryItem
import com.example.model.AccessorySlot
import com.example.model.AvatarExpression
import com.example.model.BeachActivity
import com.example.model.BeachPose
import com.example.model.CatalogData
import com.example.model.CocktailType
import com.example.model.GymExercise
import com.example.model.HairColor
import com.example.model.HairStyle
import com.example.model.MakeupCategory
import com.example.model.MakeupItem
import com.example.model.Screen
import com.example.model.TaniaAppearance
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GameUiState(
    val currentScreen: Screen = Screen.HOME,
    val progress: PlayerProgressEntity = PlayerProgressEntity(),
    val appearance: TaniaAppearance = TaniaAppearance(),
    val ownedIds: Set<String> = CatalogData.starterItemIds,
    val savedOutfits: List<SavedOutfitEntity> = emptyList(),
    val beachPhotos: List<BeachPhotoEntity> = emptyList(),
    val speechBubble: String? = null,
    val avatarExpression: AvatarExpression = AvatarExpression.HAPPY,
    val celebrationTrigger: Int = 0,
    val dressUpBounceTrigger: Int = 0,
    val activeExercise: GymExercise? = null,
    val currentRep: Int = 0,
    val workoutPulse: Float = 0f,
    val beachActivity: BeachActivity = BeachActivity.IDLE,
    val selectedPose: BeachPose = BeachPose.PEACE,
    val selectedCocktail: CocktailType = CocktailType.PINA_COLADA,
    val photoFlashTrigger: Int = 0
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(AppDatabase.getInstance(application).gameDao())
    val soundManager = CozySoundManager()

    private val _currentScreen = MutableStateFlow(Screen.HOME)
    private val _speechBubble = MutableStateFlow<String?>("¡Hola! Bienvenida a mi mundo 💕")
    private val _avatarExpression = MutableStateFlow(AvatarExpression.HAPPY)
    private val _celebrationTrigger = MutableStateFlow(0)
    private val _dressUpBounceTrigger = MutableStateFlow(0)

    private val _activeExercise = MutableStateFlow<GymExercise?>(null)
    private val _currentRep = MutableStateFlow(0)
    private val _workoutPulse = MutableStateFlow(0f)

    private val _beachActivity = MutableStateFlow(BeachActivity.IDLE)
    private val _selectedPose = MutableStateFlow(BeachPose.PEACE)
    private val _selectedCocktail = MutableStateFlow(CocktailType.PINA_COLADA)
    private val _photoFlashTrigger = MutableStateFlow(0)

    private var speechJob: Job? = null

    private data class TransientState(
        val screen: Screen,
        val speech: String?,
        val expression: AvatarExpression,
        val celebration: Int,
        val bounce: Int,
        val exercise: GymExercise?,
        val rep: Int,
        val pulse: Float,
        val beachAct: BeachActivity,
        val pose: BeachPose,
        val cocktail: CocktailType,
        val flash: Int
    )

    private val transientFlow = combine(
        combine(_currentScreen, _speechBubble, _avatarExpression, _celebrationTrigger, _dressUpBounceTrigger) { a, b, c, d, e ->
            listOf<Any?>(a, b, c, d, e)
        },
        combine(_activeExercise, _currentRep, _workoutPulse, _beachActivity, _selectedPose) { a, b, c, d, e ->
            listOf<Any?>(a, b, c, d, e)
        },
        combine(_selectedCocktail, _photoFlashTrigger) { a, b -> Pair(a, b) }
    ) { p1, p2, p3 ->
        TransientState(
            screen = p1[0] as Screen,
            speech = p1[1] as String?,
            expression = p1[2] as AvatarExpression,
            celebration = p1[3] as Int,
            bounce = p1[4] as Int,
            exercise = p2[0] as GymExercise?,
            rep = p2[1] as Int,
            pulse = p2[2] as Float,
            beachAct = p2[3] as BeachActivity,
            pose = p2[4] as BeachPose,
            cocktail = p3.first,
            flash = p3.second
        )
    }

    val uiState: StateFlow<GameUiState> = combine(
        repository.progressFlow,
        repository.ownedIdsFlow,
        repository.savedOutfitsFlow,
        repository.beachPhotosFlow,
        transientFlow
    ) { progress, owned, outfits, photos, t ->
        soundManager.setMusicEnabled(progress.musicEnabled)
        GameUiState(
            currentScreen = t.screen,
            progress = progress,
            appearance = progress.toAppearance(),
            ownedIds = owned,
            savedOutfits = outfits,
            beachPhotos = photos,
            speechBubble = t.speech,
            avatarExpression = t.expression,
            celebrationTrigger = t.celebration,
            dressUpBounceTrigger = t.bounce,
            activeExercise = t.exercise,
            currentRep = t.rep,
            workoutPulse = t.pulse,
            beachActivity = t.beachAct,
            selectedPose = t.pose,
            selectedCocktail = t.cocktail,
            photoFlashTrigger = t.flash
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GameUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
        showSpeech("¡Hola! Soy Tania ✨ ¿Qué hacemos hoy?", AvatarExpression.EXCITED)
    }

    fun navigateTo(screen: Screen) {
        soundManager.playTapPop()
        _currentScreen.value = screen
        when (screen) {
            Screen.WARDROBE -> showSpeech("¡Hora de elegir un look precioso! 👗", AvatarExpression.EXCITED)
            Screen.MAKEUP_STUDIO -> showSpeech("Vamos a probar maquillaje nuevo 💄", AvatarExpression.HAPPY)
            Screen.MAP -> showSpeech("¿A dónde vamos hoy? 🗺️", AvatarExpression.HAPPY)
            Screen.GYM -> {
                _activeExercise.value = null
                _currentRep.value = 0
                showSpeech("¡A entrenar con mucha energía! 💪", AvatarExpression.EXCITED)
            }
            Screen.BEACH -> {
                _beachActivity.value = BeachActivity.IDLE
                showSpeech("¡Qué brisa tan rica en la playa! 🏖️", AvatarExpression.HAPPY)
            }
            Screen.APPLE_STORE -> showSpeech("¡Cuántos gadgets bonitos! 🍎", AvatarExpression.EXCITED)
            else -> Unit
        }
    }

    fun goBack() {
        soundManager.playTapPop()
        _activeExercise.value = null
        _currentRep.value = 0
        _beachActivity.value = BeachActivity.IDLE
        _currentScreen.value = when (_currentScreen.value) {
            Screen.CLOTHING_SHOP,
            Screen.MAKEUP_SHOP,
            Screen.APPLE_STORE,
            Screen.GYM,
            Screen.BEACH -> Screen.MAP
            else -> Screen.HOME
        }
    }

    fun tapTaniaOnHome() {
        soundManager.playSparkleChime()
        _celebrationTrigger.value += 1
        _dressUpBounceTrigger.value += 1
        val messages = listOf(
            "¡Me encanta pasar tiempo contigo! 💖",
            "¿Visitamos las tiendas del mapa? 🛍️",
            "¡Hoy es un día perfecto para brillar! ✨",
            "¡Mi estilo es único gracias a ti! 🌸",
            "¿Vamos a la playa o al gimnasio? 🏖️💪"
        )
        showSpeech(messages.random(), AvatarExpression.EXCITED)
    }

    fun toggleMusic() {
        val next = !uiState.value.progress.musicEnabled
        viewModelScope.launch {
            repository.setMusicEnabled(next)
        }
    }

    // Wardrobe equip actions
    fun selectHairStyle(style: HairStyle) {
        if (!uiState.value.ownedIds.contains("hair_${style.name}")) {
            showSpeech("Puedes desbloquear este peinado en la Tienda de Ropa 💕", AvatarExpression.HAPPY)
            return
        }
        updateAppearance { it.copy(hairStyle = style) }
    }

    fun selectHairColor(color: HairColor) {
        updateAppearance { it.copy(hairColor = color) }
    }

    fun selectTop(id: String) {
        if (!uiState.value.ownedIds.contains(id)) {
            showSpeech("¡Cómpralo primero en la Tienda de Ropa! 👗", AvatarExpression.HAPPY)
            return
        }
        updateAppearance { it.copy(topId = id) }
    }

    fun selectBottom(id: String) {
        if (!uiState.value.ownedIds.contains(id)) {
            showSpeech("¡Cómpralo primero en la Tienda de Ropa! 👗", AvatarExpression.HAPPY)
            return
        }
        updateAppearance { it.copy(bottomId = id) }
    }

    fun selectShoes(id: String) {
        if (!uiState.value.ownedIds.contains(id)) {
            showSpeech("¡Cómpralo primero en la Tienda de Ropa! 👟", AvatarExpression.HAPPY)
            return
        }
        updateAppearance { it.copy(shoesId = id) }
    }

    fun toggleAccessory(item: AccessoryItem) {
        if (!uiState.value.ownedIds.contains(item.id)) {
            val shopName = if (item.shopOrigin == com.example.model.ShopOrigin.APPLE_STORE) "Apple Store" else "Tienda de Ropa"
            showSpeech("¡Disponible en $shopName! ✨", AvatarExpression.HAPPY)
            return
        }
        updateAppearance { current ->
            when (item.slot) {
                AccessorySlot.EYEWEAR_AUDIO -> current.copy(
                    eyewearAudioId = if (current.eyewearAudioId == item.id) null else item.id
                )
                AccessorySlot.TECH_HAND -> current.copy(
                    techHandId = if (current.techHandId == item.id) null else item.id
                )
                AccessorySlot.JEWELRY_WATCH -> current.copy(
                    jewelryId = if (current.jewelryId == item.id) null else item.id
                )
                AccessorySlot.BAG -> current.copy(
                    bagId = if (current.bagId == item.id) null else item.id
                )
            }
        }
    }

    fun selectMakeup(item: MakeupItem) {
        if (!uiState.value.ownedIds.contains(item.id)) {
            showSpeech("¡Consíguelo en la Tienda de Maquillaje! 💄", AvatarExpression.HAPPY)
            return
        }
        updateAppearance { current ->
            when (item.category) {
                MakeupCategory.EYESHADOW -> current.copy(eyeshadowId = item.id)
                MakeupCategory.BLUSH -> current.copy(blushId = item.id)
                MakeupCategory.EYELASHES -> current.copy(eyelashesId = item.id)
                MakeupCategory.LIPSTICK -> current.copy(lipstickId = item.id)
            }
        }
    }

    fun saveCurrentOutfit(customName: String? = null) {
        val count = uiState.value.savedOutfits.size + 1
        val name = customName?.takeIf { it.isNotBlank() } ?: "Conjunto Pastel #$count"
        viewModelScope.launch {
            repository.saveOutfit(name, uiState.value.appearance)
            soundManager.playSparkleChime()
            _celebrationTrigger.value += 1
            showSpeech("¡Guardado como '$name'! +10 XP ✨", AvatarExpression.EXCITED)
        }
    }

    fun saveMakeupLook() {
        viewModelScope.launch {
            repository.updateAppearance(uiState.value.appearance)
            repository.grantXp(10)
            soundManager.playSparkleChime()
            _celebrationTrigger.value += 1
            showSpeech("¡Maquillaje guardado! Estás radiante 💄✨", AvatarExpression.EXCITED)
        }
    }

    fun applySavedOutfit(outfit: SavedOutfitEntity) {
        val appearance = TaniaAppearance(
            hairStyle = runCatching { HairStyle.valueOf(outfit.hairStyle) }.getOrDefault(HairStyle.LONG_WAVY),
            hairColor = runCatching { HairColor.valueOf(outfit.hairColor) }.getOrDefault(HairColor.GOLDEN_BLONDE),
            topId = outfit.topId,
            bottomId = outfit.bottomId,
            shoesId = outfit.shoesId,
            eyewearAudioId = outfit.eyewearAudioId,
            techHandId = outfit.techHandId,
            jewelryId = outfit.jewelryId,
            bagId = outfit.bagId,
            eyeshadowId = outfit.eyeshadowId,
            blushId = outfit.blushId,
            eyelashesId = outfit.eyelashesId,
            lipstickId = outfit.lipstickId
        )
        viewModelScope.launch {
            repository.updateAppearance(appearance)
            soundManager.playSparkleChime()
            _celebrationTrigger.value += 1
            _dressUpBounceTrigger.value += 1
            showSpeech("¡Me puse '${outfit.name}'! 💕", AvatarExpression.EXCITED)
        }
    }

    fun deleteSavedOutfit(id: Int) {
        viewModelScope.launch {
            repository.deleteOutfit(id)
        }
    }

    // Purchases
    fun buyItem(itemId: String, name: String, category: String, price: Int) {
        if (uiState.value.ownedIds.contains(itemId)) return
        if (uiState.value.progress.coins < price) {
            showSpeech("¡Faltan moneditas! Entrena o ve a la playa para ganar más 🪙", AvatarExpression.HAPPY)
            return
        }
        viewModelScope.launch {
            val success = repository.purchaseItem(itemId, category, price, xpReward = 15)
            if (success) {
                soundManager.playPurchaseCoin()
                _celebrationTrigger.value += 1
                showSpeech("¡Compraste $name! +15 XP 🛍️✨", AvatarExpression.EXCITED)
            }
        }
    }

    // Gym interactions
    fun startGymExercise(exercise: GymExercise) {
        soundManager.playTapPop()
        _activeExercise.value = exercise
        _currentRep.value = 0
        _workoutPulse.value = 0f
        showSpeech("¡Vamos con ${exercise.title}! Pulsa para cada repetición 💪", AvatarExpression.WORKOUT)
    }

    fun performGymRep() {
        val exercise = _activeExercise.value ?: return
        soundManager.playTapPop()
        val nextRep = _currentRep.value + 1
        _currentRep.value = nextRep
        viewModelScope.launch {
            _workoutPulse.value = 1f
            delay(170)
            _workoutPulse.value = 0f
        }
        if (nextRep >= exercise.targetReps) {
            viewModelScope.launch {
                repository.recordGymSession(
                    strengthGain = exercise.strengthGain,
                    xpGain = exercise.xpGain,
                    coinReward = exercise.coinReward
                )
                soundManager.playSparkleChime()
                _celebrationTrigger.value += 1
                _activeExercise.value = null
                _currentRep.value = 0
                showSpeech(
                    "¡Genial! +${exercise.strengthGain} Fuerza, +${exercise.xpGain} XP y +${exercise.coinReward} 🪙",
                    AvatarExpression.EXCITED
                )
            }
        } else {
            val encouraging = listOf("¡Tú puedes! 💖", "¡Sigue así! 🔥", "¡Una más! ⭐", "¡Qué fuerza! 💪")
            if (nextRep % 3 == 0) {
                showSpeech(encouraging.random(), AvatarExpression.WORKOUT)
            }
        }
    }

    // Beach interactions
    fun selectBeachActivity(activity: BeachActivity) {
        soundManager.playTapPop()
        _beachActivity.value = activity
        when (activity) {
            BeachActivity.SUNBATHING -> {
                viewModelScope.launch {
                    repository.recordBeachActivity(xpGain = 15, coinReward = 20)
                }
                showSpeech("Mmm... ¡qué solecito más agradable! +20 🪙 ☀️", AvatarExpression.RELAXED)
            }
            BeachActivity.SWIMMING -> {
                viewModelScope.launch {
                    repository.recordBeachActivity(xpGain = 20, coinReward = 25)
                }
                showSpeech("¡El agua está fresquita y cristalina! +25 🪙 🌊", AvatarExpression.EXCITED)
            }
            BeachActivity.PHOTO_MODE -> {
                showSpeech("¡Elige una pose y haz una foto! 📸", AvatarExpression.WINK)
            }
            BeachActivity.COCKTAIL -> {
                showSpeech("¡Elige tu cóctel tropical favorito! 🍹", AvatarExpression.HAPPY)
            }
            BeachActivity.IDLE -> Unit
        }
    }

    fun selectBeachPose(pose: BeachPose) {
        soundManager.playTapPop()
        _selectedPose.value = pose
    }

    fun takeBeachPhoto() {
        val pose = _selectedPose.value
        viewModelScope.launch {
            soundManager.playCameraShutter()
            _photoFlashTrigger.value += 1
            _celebrationTrigger.value += 1
            repository.saveBeachPhoto(pose.label, uiState.value.appearance)
            repository.recordBeachActivity(xpGain = 20, coinReward = 20)
            showSpeech("¡Foto '${pose.label}' guardada en tu colección! +20 🪙 📸", AvatarExpression.EXCITED)
        }
    }

    fun drinkCocktail(cocktail: CocktailType) {
        _selectedCocktail.value = cocktail
        viewModelScope.launch {
            soundManager.playSparkleChime()
            _celebrationTrigger.value += 1
            repository.recordBeachActivity(xpGain = 15, coinReward = 15)
            showSpeech("¡Qué rico ${cocktail.title}! +15 🪙 🍹", AvatarExpression.SIPPING)
        }
    }

    private fun updateAppearance(transform: (TaniaAppearance) -> TaniaAppearance) {
        val updated = transform(uiState.value.appearance)
        viewModelScope.launch {
            repository.updateAppearance(updated)
            soundManager.playSparkleChime()
            _dressUpBounceTrigger.value += 1
            _celebrationTrigger.value += 1
        }
    }

    private fun showSpeech(message: String, expression: AvatarExpression) {
        speechJob?.cancel()
        _speechBubble.value = message
        _avatarExpression.value = expression
        speechJob = viewModelScope.launch {
            delay(2800)
            _speechBubble.value = null
            _avatarExpression.value = AvatarExpression.HAPPY
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }
}
