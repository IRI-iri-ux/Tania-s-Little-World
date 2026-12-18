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
import com.example.model.ShopOrigin
import com.example.model.TaniaAppearance
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CoinDeltaEvent(
    val amount: Int,
    val id: Int
)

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
    val isWalkingTransition: Boolean = false,
    val coinDeltaEvent: CoinDeltaEvent? = null,
    val lastPurchasedName: String? = null,
    val activeExercise: GymExercise? = null,
    val currentRep: Int = 0,
    val workoutPulse: Float = 0f,
    val isFatigued: Boolean = false,
    val beachActivity: BeachActivity = BeachActivity.IDLE,
    val selectedPose: BeachPose = BeachPose.PEACE,
    val selectedCocktail: CocktailType = CocktailType.PINA_COLADA,
    val photoFlashTrigger: Int = 0,
    val sipDrinkTrigger: Int = 0
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(AppDatabase.getInstance(application).gameDao())
    val soundManager = CozySoundManager()

    private val _currentScreen = MutableStateFlow(Screen.HOME)
    private val _speechBubble = MutableStateFlow<String?>("¡Hola! Bienvenida a mi mundo 💕")
    private val _avatarExpression = MutableStateFlow(AvatarExpression.HAPPY)
    private val _celebrationTrigger = MutableStateFlow(0)
    private val _dressUpBounceTrigger = MutableStateFlow(0)
    private val _isWalkingTransition = MutableStateFlow(false)
    private val _coinDeltaEvent = MutableStateFlow<CoinDeltaEvent?>(null)
    private val _lastPurchasedName = MutableStateFlow<String?>(null)

    private val _activeExercise = MutableStateFlow<GymExercise?>(null)
    private val _currentRep = MutableStateFlow(0)
    private val _workoutPulse = MutableStateFlow(0f)
    private val _isFatigued = MutableStateFlow(false)

    private val _beachActivity = MutableStateFlow(BeachActivity.IDLE)
    private val _selectedPose = MutableStateFlow(BeachPose.PEACE)
    private val _selectedCocktail = MutableStateFlow(CocktailType.PINA_COLADA)
    private val _photoFlashTrigger = MutableStateFlow(0)
    private val _sipDrinkTrigger = MutableStateFlow(0)

    private var speechJob: Job? = null
    private var walkJob: Job? = null
    private var deltaCounter = 0

    private data class TransientState(
        val screen: Screen,
        val speech: String?,
        val expression: AvatarExpression,
        val celebration: Int,
        val bounce: Int,
        val walking: Boolean,
        val coinDelta: CoinDeltaEvent?,
        val purchasedName: String?,
        val exercise: GymExercise?,
        val rep: Int,
        val pulse: Float,
        val fatigued: Boolean,
        val beachAct: BeachActivity,
        val pose: BeachPose,
        val cocktail: CocktailType,
        val flash: Int,
        val sip: Int
    )

    private val part1 = combine(
        _currentScreen,
        _speechBubble,
        _avatarExpression,
        _celebrationTrigger,
        _dressUpBounceTrigger
    ) { a, b, c, d, e -> listOf<Any?>(a, b, c, d, e) }

    private val part2 = combine(
        _isWalkingTransition,
        _coinDeltaEvent,
        _lastPurchasedName,
        _activeExercise,
        _currentRep
    ) { a, b, c, d, e -> listOf<Any?>(a, b, c, d, e) }

    private val part3 = combine(
        _workoutPulse,
        _isFatigued,
        _beachActivity,
        _selectedPose,
        _selectedCocktail
    ) { a, b, c, d, e -> listOf<Any?>(a, b, c, d, e) }

    private val part4 = combine(_photoFlashTrigger, _sipDrinkTrigger) { a, b -> Pair(a, b) }

    private val transientFlow = combine(part1, part2, part3, part4) { p1, p2, p3, p4 ->
        TransientState(
            screen = p1[0] as Screen,
            speech = p1[1] as String?,
            expression = p1[2] as AvatarExpression,
            celebration = p1[3] as Int,
            bounce = p1[4] as Int,
            walking = p2[0] as Boolean,
            coinDelta = p2[1] as CoinDeltaEvent?,
            purchasedName = p2[2] as String?,
            exercise = p2[3] as GymExercise?,
            rep = p2[4] as Int,
            pulse = p3[0] as Float,
            fatigued = p3[1] as Boolean,
            beachAct = p3[2] as BeachActivity,
            pose = p3[3] as BeachPose,
            cocktail = p3[4] as CocktailType,
            flash = p4.first,
            sip = p4.second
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
            isWalkingTransition = t.walking,
            coinDeltaEvent = t.coinDelta,
            lastPurchasedName = t.purchasedName,
            activeExercise = t.exercise,
            currentRep = t.rep,
            workoutPulse = t.pulse,
            isFatigued = t.fatigued,
            beachActivity = t.beachAct,
            selectedPose = t.pose,
            selectedCocktail = t.cocktail,
            photoFlashTrigger = t.flash,
            sipDrinkTrigger = t.sip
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
        triggerWalkingTransition()
        _currentScreen.value = screen
        when (screen) {
            Screen.WARDROBE -> showSpeech("¡Hora de elegir un look precioso! 👗", AvatarExpression.EXCITED)
            Screen.MAKEUP_STUDIO -> showSpeech("Vamos a probar maquillaje nuevo 💄", AvatarExpression.HAPPY)
            Screen.MAP -> showSpeech("¿A dónde vamos hoy? 🗺️", AvatarExpression.WALKING)
            Screen.CLOTHING_SHOP, Screen.MAKEUP_SHOP, Screen.APPLE_STORE -> {
                showSpeech("¡Cuántas cosas bonitas para mirar! 🛍️", AvatarExpression.SHOPPING, returnExpression = AvatarExpression.SHOPPING)
            }
            Screen.GYM -> {
                _activeExercise.value = null
                _currentRep.value = 0
                _isFatigued.value = false
                showSpeech("¡A entrenar con mucha energía! 💪", AvatarExpression.EXCITED)
            }
            Screen.BEACH -> {
                _beachActivity.value = BeachActivity.IDLE
                showSpeech("¡Qué brisa tan rica en la playa! 🏖️", AvatarExpression.HAPPY)
            }
            else -> Unit
        }
    }

    fun goBack() {
        soundManager.playTapPop()
        triggerWalkingTransition()
        _activeExercise.value = null
        _currentRep.value = 0
        _isFatigued.value = false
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

    private fun triggerWalkingTransition() {
        walkJob?.cancel()
        walkJob = viewModelScope.launch {
            _isWalkingTransition.value = true
            _avatarExpression.value = AvatarExpression.WALKING
            delay(520)
            _isWalkingTransition.value = false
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

    fun selectHairStyle(style: HairStyle) {
        if (!uiState.value.ownedIds.contains("hair_${style.name}")) {
            showSpeech("Puedes desbloquear este peinado en la Tienda de Ropa 💕", AvatarExpression.SAD)
            return
        }
        updateAppearance { it.copy(hairStyle = style) }
        showSpeech("¡Qué peinado tan bonito! ✨", AvatarExpression.HAPPY)
    }

    fun selectHairColor(color: HairColor) {
        updateAppearance { it.copy(hairColor = color) }
        showSpeech("¡Me encanta este tono ${color.displayName}! 💕", AvatarExpression.HAPPY)
    }

    fun selectTop(id: String) {
        if (!uiState.value.ownedIds.contains(id)) {
            showSpeech("¡Cómpralo primero en la Tienda de Ropa! 👗", AvatarExpression.SAD)
            return
        }
        updateAppearance { it.copy(topId = id) }
        showSpeech("¡Qué bien me queda! 💖", AvatarExpression.HAPPY)
    }

    fun selectBottom(id: String) {
        if (!uiState.value.ownedIds.contains(id)) {
            showSpeech("¡Cómpralo primero en la Tienda de Ropa! 👗", AvatarExpression.SAD)
            return
        }
        updateAppearance { it.copy(bottomId = id) }
        showSpeech("¡Muy cómodo y bonito! ✨", AvatarExpression.HAPPY)
    }

    fun selectShoes(id: String) {
        if (!uiState.value.ownedIds.contains(id)) {
            showSpeech("¡Cómpralo primero en la Tienda de Ropa! 👟", AvatarExpression.SAD)
            return
        }
        updateAppearance { it.copy(shoesId = id) }
        showSpeech("¡Zapatos listos para pasear! 👟", AvatarExpression.HAPPY)
    }

    fun toggleAccessory(item: AccessoryItem) {
        if (!uiState.value.ownedIds.contains(item.id)) {
            val shopName = if (item.shopOrigin == ShopOrigin.APPLE_STORE) "Apple Store" else "Tienda de Ropa"
            showSpeech("¡Disponible en $shopName! ✨", AvatarExpression.SAD)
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
        showSpeech("¡Qué toque tan especial! ✨", AvatarExpression.EXCITED)
    }

    fun selectMakeup(item: MakeupItem) {
        if (!uiState.value.ownedIds.contains(item.id)) {
            showSpeech("¡Consíguelo en la Tienda de Maquillaje! 💄", AvatarExpression.SAD)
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
        showSpeech("¡${item.name} queda precioso! 💄", AvatarExpression.HAPPY)
    }

    fun saveCurrentOutfit(customName: String? = null) {
        val count = uiState.value.savedOutfits.size + 1
        val name = customName?.takeIf { it.isNotBlank() } ?: "Conjunto Pastel #$count"
        viewModelScope.launch {
            repository.saveOutfit(name, uiState.value.appearance)
            soundManager.playSparkleChime()
            _celebrationTrigger.value += 1
            _dressUpBounceTrigger.value += 1
            showSpeech("¡Guardado como '$name'! +10 XP ✨", AvatarExpression.EXCITED)
        }
    }

    fun saveMakeupLook() {
        viewModelScope.launch {
            repository.updateAppearance(uiState.value.appearance)
            repository.grantXp(10)
            soundManager.playSparkleChime()
            _celebrationTrigger.value += 1
            _dressUpBounceTrigger.value += 1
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

    fun buyItem(itemId: String, name: String, category: String, price: Int) {
        if (uiState.value.ownedIds.contains(itemId)) return
        if (uiState.value.progress.coins < price) {
            showSpeech("¡Oh no, faltan moneditas! Entrena o ve a la playa 🪙", AvatarExpression.SAD, returnExpression = AvatarExpression.SHOPPING)
            return
        }
        viewModelScope.launch {
            val success = repository.purchaseItem(itemId, category, price, xpReward = 15)
            if (success) {
                soundManager.playPurchaseCoin()
                emitCoinDelta(-price)
                _lastPurchasedName.value = name
                _celebrationTrigger.value += 1
                _dressUpBounceTrigger.value += 1
                showSpeech("¡Qué ilusión! Compraste $name (+15 XP) 🛍️✨", AvatarExpression.EXCITED, returnExpression = AvatarExpression.SHOPPING)
                delay(2200)
                _lastPurchasedName.value = null
            }
        }
    }

    fun startGymExercise(exercise: GymExercise) {
        soundManager.playTapPop()
        _activeExercise.value = exercise
        _currentRep.value = 0
        _workoutPulse.value = 0f
        _isFatigued.value = false
        showSpeech("¡Vamos con ${exercise.title}! Pulsa para cada repetición 💪", AvatarExpression.WORKOUT, returnExpression = AvatarExpression.WORKOUT)
    }

    fun performGymRep() {
        val exercise = _activeExercise.value ?: return
        soundManager.playTapPop()
        val nextRep = _currentRep.value + 1
        _currentRep.value = nextRep
        _isFatigued.value = nextRep >= (exercise.targetReps * 0.6f).toInt()
        viewModelScope.launch {
            _workoutPulse.value = 1f
            delay(210)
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
                emitCoinDelta(exercise.coinReward)
                _celebrationTrigger.value += 1
                _dressUpBounceTrigger.value += 1
                _activeExercise.value = null
                _currentRep.value = 0
                _isFatigued.value = false
                showSpeech(
                    "¡Sesión completada! +${exercise.strengthGain} Fuerza, +${exercise.xpGain} XP y +${exercise.coinReward} 🪙",
                    AvatarExpression.EXCITED
                )
            }
        } else {
            val encouraging = listOf("¡Tú puedes! 💖", "¡Siento la energía! 🔥", "¡Ya casi! 💦", "¡Qué fuerza! 💪")
            if (nextRep % 3 == 0) {
                showSpeech(encouraging.random(), AvatarExpression.WORKOUT, returnExpression = AvatarExpression.WORKOUT)
            }
        }
    }

    fun selectBeachActivity(activity: BeachActivity) {
        soundManager.playTapPop()
        _beachActivity.value = activity
        when (activity) {
            BeachActivity.SUNBATHING -> {
                viewModelScope.launch {
                    repository.recordBeachActivity(xpGain = 15, coinReward = 20)
                    emitCoinDelta(20)
                }
                showSpeech("Mmm... ¡qué solecito tan agradable! +20 🪙 ☀️", AvatarExpression.RELAXED, returnExpression = AvatarExpression.RELAXED)
            }
            BeachActivity.SWIMMING -> {
                viewModelScope.launch {
                    repository.recordBeachActivity(xpGain = 20, coinReward = 25)
                    emitCoinDelta(25)
                }
                showSpeech("¡El agua está fresquita y cristalina! +25 🪙 🌊", AvatarExpression.EXCITED)
            }
            BeachActivity.PHOTO_MODE -> {
                showSpeech("¡Elige una pose y haz una foto! 📸", AvatarExpression.WINK, returnExpression = AvatarExpression.WINK)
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
        _dressUpBounceTrigger.value += 1
    }

    fun takeBeachPhoto() {
        val pose = _selectedPose.value
        viewModelScope.launch {
            soundManager.playCameraShutter()
            _photoFlashTrigger.value += 1
            _celebrationTrigger.value += 1
            repository.saveBeachPhoto(pose.label, uiState.value.appearance)
            repository.recordBeachActivity(xpGain = 20, coinReward = 20)
            emitCoinDelta(20)
            showSpeech("¡Foto '${pose.label}' guardada en tu álbum! +20 🪙 📸", AvatarExpression.EXCITED)
        }
    }

    fun drinkCocktail(cocktail: CocktailType) {
        _selectedCocktail.value = cocktail
        _sipDrinkTrigger.value += 1
        viewModelScope.launch {
            soundManager.playSparkleChime()
            _celebrationTrigger.value += 1
            repository.recordBeachActivity(xpGain = 15, coinReward = 15)
            emitCoinDelta(15)
            showSpeech("¡Qué delicioso ${cocktail.title}! +15 🪙 🍹", AvatarExpression.SIPPING, returnExpression = AvatarExpression.HAPPY)
        }
    }

    private fun emitCoinDelta(amount: Int) {
        deltaCounter += 1
        _coinDeltaEvent.value = CoinDeltaEvent(amount = amount, id = deltaCounter)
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

    private fun showSpeech(
        message: String,
        expression: AvatarExpression,
        returnExpression: AvatarExpression = AvatarExpression.HAPPY
    ) {
        speechJob?.cancel()
        _speechBubble.value = message
        _avatarExpression.value = expression
        speechJob = viewModelScope.launch {
            delay(2800)
            _speechBubble.value = null
            if (_activeExercise.value == null && _beachActivity.value != BeachActivity.SUNBATHING) {
                _avatarExpression.value = returnExpression
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }
}
