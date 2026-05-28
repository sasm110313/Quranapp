package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.db.AppDatabase
import com.example.data.db.DailyChallenge
import com.example.data.db.GameRepository
import com.example.data.db.LevelProgress
import com.example.data.db.UserStats
import com.example.data.quran.GameStage
import com.example.data.quran.QuranData
import com.example.data.quran.Verse
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class GameScreen {
    Map, Play, Leaderboard, Shop, Challenges
}

enum class PlayStep {
    Study,      // Interactive flashcards where words can be hidden
    WordPuzzle, // Scrambled words puzzle
    FillBlank,  // Multiple choice fill in the missing word
    VoiceVerify // Audio record recital self-check with mock AI feedback
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    // Database & Repository Initialisation
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "quran_quest_database"
    ).build()
    
    val repository = GameRepository(db.gameDao)

    // Flow states from Repo
    val userStats: StateFlow<UserStats?> = repository.userStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val levelProgressList: StateFlow<List<LevelProgress>> = repository.levelProgressList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaderboard: StateFlow<List<com.example.data.db.LeaderboardUser>> = repository.leaderboard
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unlockedAvatars: StateFlow<List<String>> = repository.unlockedAvatars
        .map { list -> list.map { it.avatarId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("cyber_tajweed"))

    val dailyChallenges: StateFlow<List<DailyChallenge>> = repository.dailyChallenges
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Local UI states
    private val _currentScreen = MutableStateFlow(GameScreen.Map)
    val currentScreen: StateFlow<GameScreen> = _currentScreen.asStateFlow()

    private val _selectedStage = MutableStateFlow<GameStage?>(null)
    val selectedStage: StateFlow<GameStage?> = _selectedStage.asStateFlow()

    private val _playStep = MutableStateFlow(PlayStep.Study)
    val playStep: StateFlow<PlayStep> = _playStep.asStateFlow()

    // Interactive Exercise states
    // A. Word Puzzle
    private val _scrambledWords = MutableStateFlow<List<String>>(emptyList())
    val scrambledWords: StateFlow<List<String>> = _scrambledWords.asStateFlow()

    private val _completedWords = MutableStateFlow<List<String>>(emptyList())
    val completedWords: StateFlow<List<String>> = _completedWords.asStateFlow()

    private val _correctPuzzleSequence = MutableStateFlow<List<String>>(emptyList())
    val isWordPuzzleSuccess = _completedWords.map { completed ->
        completed.size == _correctPuzzleSequence.value.size && completed == _correctPuzzleSequence.value
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // B. Fill Blank
    private val _blankVerse = MutableStateFlow<Verse?>(null)
    val blankVerse: StateFlow<Verse?> = _blankVerse.asStateFlow()

    private val _blankTextWithDashes = MutableStateFlow("")
    val blankTextWithDashes: StateFlow<String> = _blankTextWithDashes.asStateFlow()

    private val _blankMissingWord = MutableStateFlow("")
    val blankMissingWord: StateFlow<String> = _blankMissingWord.asStateFlow()

    private val _blankOptions = MutableStateFlow<List<String>>(emptyList())
    val blankOptions: StateFlow<List<String>> = _blankOptions.asStateFlow()

    private val _selectedBlankChoice = MutableStateFlow<String?>(null)
    val selectedBlankChoice: StateFlow<String?> = _selectedBlankChoice.asStateFlow()

    // C. Voice Recorder / Recitation analyzer mock state
    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _hasRecording = MutableStateFlow(false)
    val hasRecording: StateFlow<Boolean> = _hasRecording.asStateFlow()

    private val _recitedScore = MutableStateFlow<Int?>(null) // 0 to 100
    val recitedScore: StateFlow<Int?> = _recitedScore.asStateFlow()

    private val _recitedFeedback = MutableStateFlow("")
    val recitedFeedback: StateFlow<String> = _recitedFeedback.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    // Gamification level-up trigger celebration state
    private val _showLevelUpDialog = MutableStateFlow<Int?>(null)
    val showLevelUpDialog: StateFlow<Int?> = _showLevelUpDialog.asStateFlow()

    fun dismissLevelUpDialog() {
        _showLevelUpDialog.value = null
    }

    // Weekly challenges claimed status flow (holds IDs of claimed challenges)
    private val _claimedWeeklyIds = MutableStateFlow<Set<Int>>(emptySet())
    val claimedWeeklyIds: StateFlow<Set<Int>> = _claimedWeeklyIds.asStateFlow()

    fun claimWeeklyChallengeReward(challengeId: Int, xpReward: Int, gemReward: Int) {
        viewModelScope.launch {
            repository.updateXPAndGems(xpReward, gemReward)
            _claimedWeeklyIds.value = _claimedWeeklyIds.value + challengeId
        }
    }

    init {
        // Seed initial elements if empty
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }

        // Live monitor for Level-up events to reward Gen-Z users with animated popups
        viewModelScope.launch {
            var previousLevel: Int? = null
            userStats.collect { stats ->
                if (stats != null) {
                    if (previousLevel != null && stats.level > previousLevel!!) {
                        _showLevelUpDialog.value = stats.level
                    }
                    previousLevel = stats.level
                }
            }
        }
    }

    // Navigation callbacks
    fun navigateTo(screen: GameScreen) {
        _currentScreen.value = screen
    }

    fun selectStageToPlay(stage: GameStage) {
        _selectedStage.value = stage
        _playStep.value = PlayStep.Study
        resetExercisesForVerse(stage.verses.firstOrNull())
        _currentScreen.value = GameScreen.Play
    }

    fun setPlayStep(step: PlayStep) {
        _playStep.value = step
        val stage = _selectedStage.value ?: return
        val currentVerse = stage.verses.firstOrNull() ?: return
        
        when (step) {
            PlayStep.WordPuzzle -> generateWordScramble(currentVerse)
            PlayStep.FillBlank -> generateFillBlank(currentVerse)
            PlayStep.VoiceVerify -> resetVoiceCheck()
            else -> {}
        }
    }

    // A. WORD SCRAMBLE GENERATION
    private fun generateWordScramble(verse: Verse) {
        _completedWords.value = emptyList()
        // Clean text from punctuation if any, and split Arabic words
        val cleanText = verse.textArabic.replace(Regex("[ۖۗۚۛۦ۩]"), "")
        val words = cleanText.split(" ").filter { it.isNotBlank() }
        _correctPuzzleSequence.value = words
        _scrambledWords.value = words.shuffled()
    }

    fun addWordToPuzzle(word: String) {
        _completedWords.value = _completedWords.value + word
        _scrambledWords.value = _scrambledWords.value - word
    }

    fun undoWordInPuzzle(word: String) {
        _completedWords.value = _completedWords.value - word
        _scrambledWords.value = _scrambledWords.value + word
    }

    fun resetWordPuzzle() {
        _selectedStage.value?.verses?.firstOrNull()?.let { generateWordScramble(it) }
    }

    // B. FILL IN THE BLANK GENERATION
    private fun generateFillBlank(verse: Verse) {
        _selectedBlankChoice.value = null
        val cleanText = verse.textArabic.replace(Regex("[ۖۗۚۛۦ۩]"), "")
        val words = cleanText.split(" ").filter { it.isNotBlank() }
        if (words.size <= 2) {
            _blankTextWithDashes.value = verse.textArabic
            _blankMissingWord.value = ""
            _blankOptions.value = listOf("الله", "الرحيم", "رب")
            return
        }
        val targetIndex = (1 until words.size - 1).random()
        val missingWord = words[targetIndex]
        _blankMissingWord.value = missingWord

        val maskedWords = words.toMutableList()
        maskedWords[targetIndex] = "« ... »"
        _blankTextWithDashes.value = maskedWords.joinToString(" ")

        // Generate choices
        val distractors = listOf(
            "الله", "عليم", "حکیم", "الْحَمْدُ", "الَّذِينَ", "إِيَّاكَ", "رَبِّ", "الرَّحْمَٰنِ", "مَالِكِ", "الصِّرَاطَ", "الْمُفْلِحُونَ"
        ).filter { it != missingWord }.shuffled().take(2)
        
        _blankOptions.value = (distractors + missingWord).shuffled()
    }

    fun selectBlankChoice(choice: String) {
        _selectedBlankChoice.value = choice
    }

    // C. VOICE RECITATION MOCK
    private fun resetVoiceCheck() {
        _isRecording.value = false
        _hasRecording.value = false
        _recitedScore.value = null
        _recitedFeedback.value = ""
        _isAnalyzing.value = false
    }

    fun startRecording() {
        _isRecording.value = true
        _hasRecording.value = false
    }

    fun stopRecording() {
        _isRecording.value = false
        _hasRecording.value = true
    }

    fun analyzeVoiceRecital() {
        if (!_hasRecording.value) return
        _isAnalyzing.value = true
        viewModelScope.launch {
            // Emulate visual analytical AI progress delay for teenagers' engagement
            kotlinx.coroutines.delay(2000)
            _isAnalyzing.value = false
            
            val randomFactor = (82..100).random() // Always encourage youth with positive score!
            _recitedScore.value = randomFactor
            
            _recitedFeedback.value = when (randomFactor) {
                in 95..100 -> "✨ تلاوت فوق‌العاده! تجوید بی‌نقص، قرائت روان و صدای فوق‌العاده جذاب. تو یک ستاره قرآنی واقعی هستی!"
                in 90..94 -> "⭐ احسنت قهرمان! لحن بسیار عالی و تلفظ واژگان کاملاً صحیح. برای امتیاز کامل‌تر، به مدها بیشتر توجه کن."
                else -> "🔥 عالی بود! انگیزه و روان‌خوانی تو بی‌نظیر است. تلفظ مخرج کلمات عالی است، با کمی تکرار ملکه ذهنت می‌شود."
            }
        }
    }

    private fun resetExercisesForVerse(verse: Verse?) {
        verse?.let {
            generateWordScramble(it)
            generateFillBlank(it)
            resetVoiceCheck()
        }
    }

    // FINISH CURRENT STAGE AND COLLECT REWARDS
    fun finishCurrentStage(starsEarned: Int) {
        val stage = _selectedStage.value ?: return
        viewModelScope.launch {
            // Calculate dynamic bonus
            val xpGained = starsEarned * 80 + 30
            val gemsGained = starsEarned * 10 + 5

            repository.completeLevel(
                levelNumber = stage.levelNumber,
                starsEarned = starsEarned,
                gainedXp = xpGained,
                gainedGems = gemsGained
            )
            // Go back to the Roadmap
            _currentScreen.value = GameScreen.Map
        }
    }

    // SHOP ACTIONS
    fun buyAndEquipAvatar(avatarId: String, cost: Int) {
        viewModelScope.launch {
            val stats = userStats.value ?: return@launch
            val isUnlocked = unlockedAvatars.value.contains(avatarId)
            
            if (isUnlocked) {
                // Just equip
                repository.equipAvatar(avatarId)
            } else if (stats.gems >= cost) {
                // Deduct gems, unlock and equip
                repository.unlockAvatar(avatarId)
                repository.equipAvatar(avatarId)
                // Deduct gems directly
                repository.insertUserStats(stats.copy(gems = stats.gems - cost, equippedAvatar = avatarId))
            }
        }
    }

    // DAILY CHALLENGES ACTIONS
    fun claimDailyChallengeReward(challenge: DailyChallenge) {
        viewModelScope.launch {
            // Give rewards
            repository.updateXPAndGems(challenge.xpReward, challenge.gemReward)
            // Update in DB as claimed and completed
            db.gameDao.updateChallenge(challenge.copy(isClaimed = true, isCompleted = true))
        }
    }
}
