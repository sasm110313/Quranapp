package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.DailyChallenge
import com.example.data.db.LeaderboardUser
import com.example.data.db.LevelProgress
import com.example.data.db.UserStats
import com.example.data.quran.GameStage
import com.example.data.quran.QuranData
import com.example.data.quran.Verse
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameScreen
import com.example.ui.viewmodel.GameViewModel
import com.example.ui.viewmodel.PlayStep
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Model classes for Avatars
data class AvatarShopItem(
    val id: String,
    val name: String,
    val icon: String,
    val price: Int,
    val description: String,
    val rarityColor: Color
)

val shopAvatars = listOf(
    AvatarShopItem("cyber_tajweed", "عینک نئونی", "🕶️", 0, "عینک هوشمند واقعیت افزوده برای تسهیل تلاوت؛ رایگان و اسپورت.", NeonMint),
    AvatarShopItem("quran_hero", "شوالیه ترتیل", "🎧", 100, "هدفون مخصوص مانیتورینگ صوتی حفاظ حرفه‌ای.", HighEnergyTeal),
    AvatarShopItem("star_memorizer", "هاله کهکشانی", "💫", 250, "هاله تابنده از انرژی کهکشانِ حافظان ممتاز.", SolarGold),
    AvatarShopItem("neon_lantern", "فانوس سایبری", "🏮", 500, "فانوس درخشان برای پیدا کردن راه هدایت در میان رعد و برق.", HotPink),
    AvatarShopItem("pixel_mosque", "مسجد پیکسلی", "🕌", 750, "نشان زرین معبد ایمان حاصل دستاوردهای مستمر.", AccentViolet),
    AvatarShopItem("golden_crown", "تاج پادشاهی", "👑", 1000, "تاج طلایی اشرافی؛ ارزشمندترین و فاخرترین آواتار قاری برتر.", Color(0xFFFFCC00))
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainAppContainer(viewModel: GameViewModel) {
    val stats by viewModel.userStats.collectAsState()
    val levels by viewModel.levelProgressList.collectAsState()
    val boardData by viewModel.leaderboard.collectAsState()
    val screen by viewModel.currentScreen.collectAsState()
    val levelUpDialog by viewModel.showLevelUpDialog.collectAsState()
    
    // Force RTL for Persian Quran context
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val bgGradient = Brush.verticalGradient(
            colors = listOf(DarkBgStart, DarkBgEnd)
        )
        
        Scaffold(
            bottomBar = {
                if (screen != GameScreen.Play) {
                    CyberBottomNavigation(
                        currentScreen = screen,
                        onScreenSelected = { viewModel.navigateTo(it) }
                    )
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .background(bgGradient)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgGradient)
                    .padding(innerPadding)
            ) {
                // Background clean subtle grid line effect
                Spacer(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val gridSpacing = 60.dp.toPx()
                            val paint = Stroke(width = 1.dp.toPx())
                            val gridColor = Color(0x1594A3B8)
                            // Vertical lines
                            var x = 0f
                            while (x < size.width) {
                                drawLine(gridColor, start = androidx.compose.ui.geometry.Offset(x, 0f), end = androidx.compose.ui.geometry.Offset(x, size.height), strokeWidth = paint.width)
                                x += gridSpacing
                            }
                            // Horizontal lines
                            var y = 0f
                            while (y < size.height) {
                                drawLine(gridColor, start = androidx.compose.ui.geometry.Offset(0f, y), end = androidx.compose.ui.geometry.Offset(size.width, y), strokeWidth = paint.width)
                                y += gridSpacing
                            }
                        }
                )

                Column(modifier = Modifier.fillMaxSize()) {
                    // Floating Cyber HUD Header (except inside Play mode to maximize space)
                    if (screen != GameScreen.Play && stats != null) {
                        CyberHudHeader(stats = stats!!)
                    }
                    
                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = screen,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(220))
                            },
                            label = "screenTransition"
                        ) { targetScreen ->
                            when (targetScreen) {
                                GameScreen.Map -> MapScreen(levels = levels, onStageSelected = { viewModel.selectStageToPlay(it) })
                                GameScreen.Play -> PlayScreen(viewModel = viewModel)
                                GameScreen.Leaderboard -> LeaderboardScreen(boardData = boardData)
                                GameScreen.Shop -> ShopScreen(viewModel = viewModel)
                                GameScreen.Challenges -> ChallengesScreen(viewModel = viewModel)
                            }
                        }
                    }
                }

                // Smoothly overlay the magnificent level-up celebration card
                levelUpDialog?.let { newLvl ->
                    LevelUpCelebrationDialog(
                        level = newLvl,
                        onDismiss = { viewModel.dismissLevelUpDialog() }
                    )
                }
            }
        }
    }
}

// ==========================================
// CENTRAL FLOATING HUD HEADER (Top Bar)
// ==========================================
@Composable
fun CyberHudHeader(stats: UserStats) {
    val currentAvatar = shopAvatars.find { it.id == stats.equippedAvatar } ?: shopAvatars.first()
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        colors = CardDefaults.cardColors(containerColor = TechCardBg),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, TechCardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Profile & Level Status
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF34D399), Color(0xFF0D9488))
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .testTag("avatar_container"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentAvatar.icon,
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center
                    )
                }
                
                Spacer(modifier = Modifier.width(10.dp))
                
                Column {
                    Text(
                        text = "جنگجوی نور",
                        color = TextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "سطح ${stats.level}",
                        color = NeonMint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    // Tiny XP Bar
                    val levelMaxXp = 400
                    val relativeXp = stats.xp % levelMaxXp
                    val progress = relativeXp.toFloat() / levelMaxXp.toFloat()
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .height(5.dp)
                            .background(Color(0xFFE2E8F0), CircleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(100.dp * progress)
                                .background(NeonMint, CircleShape)
                        )
                    }
                }
            }
            
            // Stats HUD
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Streak with Light Orange background & border
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color(0xFFFFF7ED), RoundedCornerShape(20.dp))
                        .border(1.dp, Color(0xFFFFEDD5), RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("🔥", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${stats.streak} روز",
                        color = Color(0xFFC2410C),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Gems with Light Blue background & border
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color(0xFFEFF6FF), RoundedCornerShape(20.dp))
                        .border(1.dp, Color(0xFFDBEAFE), RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("💎", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${stats.gems}",
                        color = Color(0xFF1D4ED8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ==========================================
// CYBER BOTTOM NAVIGATION BAR
// ==========================================
@Composable
fun CyberBottomNavigation(currentScreen: GameScreen, onScreenSelected: (GameScreen) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        colors = CardDefaults.cardColors(containerColor = TechCardBg.copy(alpha = 0.9f)),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, TechCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val navItems = listOf(
                Triple(GameScreen.Map, "نقشه", "🗺️"),
                Triple(GameScreen.Leaderboard, "لیدربُرد", "🏆"),
                Triple(GameScreen.Challenges, "مأموریت‌ها", "📅"),
                Triple(GameScreen.Shop, "فروشگاه", "🏪")
            )

            navItems.forEach { (screen, label, emoji) ->
                val isSelected = currentScreen == screen
                val activeScale by animateFloatAsState(if (isSelected) 1.2f else 1.0f, label = "iconScale")
                val activeOpacity = if (isSelected) 1.0f else 0.5f

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .testTag("nav_${screen.name.lowercase()}_button")
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onScreenSelected(screen) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = emoji,
                        fontSize = (22.sp.value * activeScale).sp,
                        modifier = Modifier
                            .padding(bottom = 3.dp)
                            .alpha(activeOpacity)
                    )
                    Text(
                        text = label,
                        color = if (isSelected) NeonMint else TextMuted,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

// ==========================================
// SCREEN 1: THE ROADMAP MAP SCREEN
// ==========================================
@Composable
fun MapScreen(levels: List<LevelProgress>, onStageSelected: (GameStage) -> Unit) {
    val scrollState = rememberScrollState()
    
    // Reverse levels map or standard: Let's build a vertical roadmap showing stages
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Welcome and Header
        Text(
            text = "نقــــشه حفـــــظ نــــور",
            color = TextWhite,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
            textAlign = TextAlign.Center
        )
        Text(
            text = "دروازه ورود به اعماق معارف وحی؛ جزء اول قرآن کریم را تسخیر کن!",
            color = TextMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )

        // Interactive Visual Progress Dashboard Card
        val completedStagesCount = levels.count { it.isCompleted }
        val totalStarsCount = levels.sumOf { it.starsEarned }
        val completionPercentage = (completedStagesCount / 10f) * 100f

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = TechCardBg),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, NeonMint.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left dynamic circular progress representation
                Box(
                    modifier = Modifier.size(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = completionPercentage / 100f,
                        modifier = Modifier.size(76.dp),
                        color = NeonMint,
                        strokeWidth = 7.dp,
                        trackColor = TechCardBorder
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${completionPercentage.toInt()}%",
                            color = TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "پیشرفت کل",
                            color = TextMuted,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Right detailed statistics column info list
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🏆 وضعیت حفظ جزء اول شما",
                        color = TextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("مراحل فتح‌شده:", color = TextMuted, fontSize = 10.sp)
                        Text("$completedStagesCount / ۱۰ مرحله", color = NeonMint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("کل ستاره‌ها:", color = TextMuted, fontSize = 10.sp)
                        Text("⭐ $totalStarsCount", color = SolarGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    // Dynamic contextual teenager/Gen-Z encourage slogan
                    val motivateLabel = when {
                        completedStagesCount == 0 -> "اولین تلاوت سوره حمد منتظر شماست! 🚀"
                        completedStagesCount in 1..4 -> "عالیه! دروازه‌‌های سوره بقره به روت باز شدن؛ 🔥"
                        completedStagesCount in 5..9 -> "بیشتر از نصف جزء اول رو حفظ شدی؛ قهرمان! 👑"
                        else -> "سبحان الله! جزء اول کامل تو قلبت ثبت شد! 🌌"
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = motivateLabel,
                        color = HighEnergyTeal,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Floating level nodes
        QuranData.stages.forEachIndexed { index, stage ->
            val progress = levels.find { it.levelNumber == stage.levelNumber }
            val isUnlocked = progress?.isUnlocked == true || stage.levelNumber == 1
            val isCompleted = progress?.isCompleted == true
            val stars = progress?.starsEarned ?: 0

            // Grid layout simulation with snake-style offsets
            val alignmentOffset = when (index % 3) {
                0 -> (-45).dp
                2 -> 45.dp
                else -> 0.dp
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                // Drawing path lines connecting nodes
                if (index < QuranData.stages.size - 1) {
                    val nextLineOffset = when ((index + 1) % 3) {
                        0 -> (-45).dp
                        2 -> 45.dp
                        else -> 0.dp
                    }
                    // Vertical visual link
                    Spacer(
                        modifier = Modifier
                            .height(90.dp)
                            .width(6.dp)
                            .offset(x = (alignmentOffset + nextLineOffset) / 2, y = 55.dp)
                            .background(
                                color = if (isUnlocked) NeonMint.copy(alpha = 0.5f) else TechCardBorder,
                                shape = RoundedCornerShape(3.dp)
                            )
                    )
                }

                // Stage Info Node
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.offset(x = alignmentOffset)
                ) {
                    // Pulsating circle for current active level
                    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                    val pulseGlowVal by infiniteTransition.animateFloat(
                        initialValue = 1.0f,
                        targetValue = 1.25f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = LinearOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "glowPulse"
                    )

                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("stage_node_${stage.levelNumber}")
                            .drawBehind {
                                if (isUnlocked && !isCompleted) {
                                    drawCircle(
                                        color = NeonMint,
                                        radius = (size.minDimension / 2) * pulseGlowVal,
                                        alpha = 0.25f - (pulseGlowVal - 1.0f)
                                    )
                                }
                            }
                            .clickable(enabled = isUnlocked) { onStageSelected(stage) },
                        contentAlignment = Alignment.Center
                    ) {
                        // Core Sphere Custom Styling
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = if (isUnlocked) {
                                            if (isCompleted) listOf(NeonMint, HighEnergyTeal)
                                            else listOf(Color(0xFF60A5FA), Color(0xFF2563EB))
                                        } else {
                                            listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1))
                                        }
                                    )
                                )
                                .border(
                                    width = 2.dp,
                                    color = if (isUnlocked) NeonMint else TechCardBorder,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (isUnlocked) stage.badgeIcon else "🔒",
                                    fontSize = 22.sp
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = "مرحله ${stage.levelNumber}",
                                    color = if (isUnlocked) Color.White else TextMuted,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Score / Stars Indicator
                    if (isUnlocked) {
                        Row(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .background(TechCardBg, RoundedCornerShape(10.dp))
                                .border(0.5.dp, TechCardBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (s in 1..3) {
                                Text(
                                    text = "★",
                                    color = if (stars >= s) SolarGold else Color(0xFFCBD5E1),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stage.title,
                            color = TextWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.widthIn(max = 120.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "قفل شده",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ==========================================
// SCREEN 2: ACTIVE GAME / EXERCISE CORE SCREEN
// ==========================================
@Composable
fun PlayScreen(viewModel: GameViewModel) {
    val stage by viewModel.selectedStage.collectAsState()
    val activeStep by viewModel.playStep.collectAsState()
    val userScore by viewModel.recitedScore.collectAsState()
    
    // Result popup state
    var showReviewResultPopup by remember { mutableStateOf(false) }
    var starsEarnedValue by remember { mutableIntStateOf(0) }

    if (stage == null) return

    val currentVerse = stage!!.verses.firstOrNull() ?: return

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            // BACK BUTTON & LEVEL HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { viewModel.navigateTo(GameScreen.Map) },
                    modifier = Modifier
                        .testTag("back_to_map_button")
                        .size(42.dp)
                        .background(TechCardBg, CircleShape)
                        .border(1.dp, TechCardBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = NeonMint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "مرحله ${stage!!.levelNumber}: ${stage!!.title}",
                        color = NeonMint,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "سوره ${stage!!.surahName} (آیه ${currentVerse.verseNumber})",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }

                // Help/Trophy Icon
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(TechCardBg, CircleShape)
                        .border(1.dp, TechCardBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("💡", fontSize = 18.sp)
                }
            }

            // LEVEL PROGRESS PIPELINE TABS (STUDY -> PUZZLE -> BLANK -> RECORD)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = TechCardBg.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, TechCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val stepsList = listOf(
                        Pair(PlayStep.Study, "📖 مطالعه"),
                        Pair(PlayStep.WordPuzzle, "🧩 پازل"),
                        Pair(PlayStep.FillBlank, "✏️ جای‌خالی"),
                        Pair(PlayStep.VoiceVerify, "🗣️ خوانش صوتی")
                    )

                    stepsList.forEach { (step, name) ->
                        val isCurrent = activeStep == step
                        val isPassed = activeStep > step
                        val backBgColor = when {
                            isCurrent -> NeonMint
                            isPassed -> AccentViolet.copy(alpha = 0.6f)
                            else -> Color(0xFF1E2638)
                        }
                        val fontColor = if (isCurrent) Color.Black else Color.White

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(backBgColor)
                                .clickable { viewModel.setPlayStep(step) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("step_${step.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = fontColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // MAIN GAME WORKPLACE CONTAINER
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                 when {
                     activeStep == PlayStep.Study -> StudyExerciseView(verse = currentVerse)
                     activeStep == PlayStep.WordPuzzle -> WordPuzzleView(viewModel = viewModel)
                     activeStep == PlayStep.FillBlank -> FillBlankView(viewModel = viewModel)
                     activeStep == PlayStep.VoiceVerify -> VoiceVerifyView(viewModel = viewModel) { finalScore ->
                         // Open final score modal based on vocal evaluation
                         starsEarnedValue = when {
                             finalScore >= 95 -> 3
                             finalScore >= 88 -> 2
                             else -> 1
                         }
                         showReviewResultPopup = true
                     }
                 }
            }
        }

        // GLOWING LEVEL SUCCESS POPUP AFTER WORK COMPLETE
        if (showReviewResultPopup) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .padding(16.dp)
                        .testTag("result_dialog"),
                    colors = CardDefaults.cardColors(containerColor = TechCardBg),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(2.dp, NeonMint)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🎉 مرحله با موفقیت فتح شد!",
                            color = NeonMint,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "شما با تلاوت نورانی خود کلید ورود به دروازه‌های معانی الهی را کشف کردید؛ عالی نواختی قهرمان!",
                            color = TextMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Dynamic Stars Reward
                        Row {
                            for (i in 1..3) {
                                val sizeScale by animateFloatAsState(if (starsEarnedValue >= i) 1.3f else 1.0f)
                                Text(
                                    text = "★",
                                    color = if (starsEarnedValue >= i) SolarGold else TechCardBorder,
                                    fontSize = (32.sp.value * sizeScale).sp,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Treasures collected
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(18.dp))
                                .border(1.dp, TechCardBorder, RoundedCornerShape(18.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "📊 ریز امتیازات و غنایم کسب‌شده:",
                                color = TextWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            
                            val listXpRewards = listOf(
                                Pair("📖 تلاوت و مطالعه روان آیه", if (starsEarnedValue == 3) 100 else if (starsEarnedValue == 2) 80 else 60),
                                Pair("🧩 مرتب‌سازی پازل کلماتی", if (starsEarnedValue == 3) 80 else if (starsEarnedValue == 2) 60 else 40),
                                Pair("✏️ آزمون آزمایشی جای‌خالی", if (starsEarnedValue == 3) 70 else if (starsEarnedValue == 2) 50 else 30),
                                Pair("🗣️ تحلیل صوت سایبری (تجوید نوین)", if (starsEarnedValue == 3) 100 else if (starsEarnedValue == 2) 80 else 60)
                            )
                            
                            listXpRewards.forEach { (title, xp) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = title, color = TextMuted, fontSize = 11.sp)
                                    Text(text = "+$xp XP", color = AccentViolet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            
                            Divider(modifier = Modifier.padding(vertical = 8.dp), color = TechCardBorder)
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("جمع کل تجربه (XP):", color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("یاقوت‌های کسب‌شده:", color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("+${starsEarnedValue * 80 + 30} XP", color = NeonMint, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("💎 +${starsEarnedValue * 10 + 5}", color = SolarGold, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // CLAIM BUTTON
                        Button(
                            onClick = {
                                viewModel.finishCurrentStage(starsEarnedValue)
                                showReviewResultPopup = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonMint),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("claim_rewards_button")
                        ) {
                            Text(
                                text = "دریافت جوایز و اتمام مرحله",
                                color = Color.Black,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SUB-VIEW A: Study & Tap Words to Hide
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyExerciseView(verse: Verse) {
    val cleanText = verse.textArabic.replace(Regex("[ۖۗۚۛۦ۩]"), "")
    val words = remember(cleanText) { cleanText.split(" ").filter { it.isNotBlank() } }
    
    // Store hidden indexes of words
    val hiddenIndexedWordsState = remember { mutableStateListOf<Int>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = TechCardBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, TechCardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "📖 تلاوت و مخفی‌سازی کلمات",
                    color = NeonMint,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "با لمس هر کلمه، آن را غیب یا آشکار کن تا حافظه تصویری‌ات به چالش کشیده شود! آیه را با خود چندبار زمزمه کن.",
                    color = TextMuted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Interactive flow flow verses words
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.Center
                ) {
                    words.forEachIndexed { i, word ->
                        val isHidden = i in hiddenIndexedWordsState
                        
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isHidden) NeonMint.copy(alpha = 0.15f)
                                    else Color(0xFFF1F5F9)
                                )
                                .border(
                                    1.dp,
                                    if (isHidden) NeonMint else TechCardBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    if (isHidden) hiddenIndexedWordsState.remove(i)
                                    else hiddenIndexedWordsState.add(i)
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isHidden) "❔" else word,
                                color = if (isHidden) NeonMint else TextWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Persian Translation Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(14.dp))
                        .border(1.dp, TechCardBorder, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "ترجمه روان فارسی:",
                            color = SolarGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = verse.translationFa,
                            color = TextWhite,
                            fontSize = 13.sp,
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Right
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// SUB-VIEW B: Word Puzzle (Scramble Sorting)
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordPuzzleView(viewModel: GameViewModel) {
    val scrambledWords by viewModel.scrambledWords.collectAsState()
    val completedWords by viewModel.completedWords.collectAsState()
    val isCorrectSequence by viewModel.isWordPuzzleSuccess.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = TechCardBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, TechCardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🧩 چالش مرتب‌سازی کلمات آیه",
                    color = NeonMint,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = "کلمات را یکی پس از دیگری به ترتیب درست آیه لمس کن تا جایگاهشان پر شود.",
                    color = TextMuted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Active sequence area (Where words go)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 80.dp)
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(14.dp))
                        .border(1.dp, if (isCorrectSequence) NeonMint else TechCardBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    if (completedWords.isEmpty()) {
                        Text(
                            text = "کلمات انتخاب شده شما در اینجا قرار خواهند گرفت...",
                            color = TextMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.Center),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            completedWords.forEach { word ->
                                Box(
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .background(AccentViolet, RoundedCornerShape(8.dp))
                                        .clickable { viewModel.undoWordInPuzzle(word) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = word,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Scrambled pool (Where words can be selected)
                Text(
                    text = "مخزن کلمات در دسترس:",
                    color = SolarGold,
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.Start)
                )
                
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    scrambledWords.forEach { word ->
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .background(TechCardBg, RoundedCornerShape(8.dp))
                                .border(1.dp, TechCardBorder, RoundedCornerShape(8.dp))
                                .clickable { viewModel.addWordToPuzzle(word) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = word,
                                color = TextWhite,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Match validation info
                AnimatedVisibility(visible = isCorrectSequence) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x3300F5D4), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("✨ درست است! آفرین بر تمرکز عالی تو قهرمان!", color = NeonMint, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // RESTART EXERCISE BUTTON
                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { viewModel.resetWordPuzzle() },
                        colors = ButtonDefaults.buttonColors(containerColor = TechCardBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("🔄 شروع مجدد تمرین", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// SUB-VIEW C: Fill Blank (Multiple Choice Options)
// ==========================================
@Composable
fun FillBlankView(viewModel: GameViewModel) {
    val blankText by viewModel.blankTextWithDashes.collectAsState()
    val missingWord by viewModel.blankMissingWord.collectAsState()
    val options by viewModel.blankOptions.collectAsState()
    val selectedChoice by viewModel.selectedBlankChoice.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = TechCardBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, TechCardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "✏️ چالش انتخاب گزینه جای خالی",
                    color = NeonMint,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = "در آیه زیر کلمه پنهان شده را حدس زده و گزینه طلایی را تصاحب کن!",
                    color = TextMuted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(26.dp))

                // The Masked Verse Card showing dashes
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(16.dp))
                        .border(1.5.dp, TechCardBorder, RoundedCornerShape(16.dp))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = blankText,
                        color = TextWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 32.sp
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Multiple choices button list
                options.forEach { option ->
                    val isOptionSelected = selectedChoice == option
                    val isCorrectChoice = option == missingWord
                    
                    val cardBorderColor = when {
                        isOptionSelected && isCorrectChoice -> NeonMint
                        isOptionSelected && !isCorrectChoice -> TextError
                        else -> TechCardBorder
                    }
                    val cardBgColor = when {
                        isOptionSelected && isCorrectChoice -> Color(0xFFD1FAE5)
                        isOptionSelected && !isCorrectChoice -> Color(0xFFFEE2E2)
                        else -> TechCardBg
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .testTag("option_$option")
                            .clickable { viewModel.selectBlankChoice(option) },
                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, cardBorderColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option,
                                color = TextWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            
                            // Checkmark/Cross
                            if (isOptionSelected) {
                                Text(
                                    text = if (isCorrectChoice) "✅ درست" else "❌ نادرست",
                                    color = if (isCorrectChoice) NeonMint else TextError,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SUB-VIEW D: Voice record and simulated AI appraisal
// ==========================================
@Composable
fun VoiceVerifyView(viewModel: GameViewModel, onExerciseComplete: (Int) -> Unit) {
    val isRecording by viewModel.isRecording.collectAsState()
    val hasRecording by viewModel.hasRecording.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val recitedScore by viewModel.recitedScore.collectAsState()
    val feedback by viewModel.recitedFeedback.collectAsState()
    
    val currentStage by viewModel.selectedStage.collectAsState()
    val currentVerse = currentStage?.verses?.firstOrNull() ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = TechCardBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, TechCardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🎙️ چالش خودسنجی تلاوت صوتی",
                    color = NeonMint,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = "دکمه ضبط را لمس کرده و آیه زیر را با لحنی محزون با تجوید کامل بگو. سیستم تحلیل‌گر سایبری طنین صوتی‌ات را می‌سنجد!",
                    color = TextMuted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // The Verse to Recite Block
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(16.dp))
                        .border(1.dp, TechCardBorder, RoundedCornerShape(16.dp))
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentVerse.textArabic,
                        color = NeonMint,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 32.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Sound Wave Canvas / Pulse Indicator
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(14.dp))
                        .border(1.dp, TechCardBorder, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isRecording) {
                        // Dynamic bouncing sound waves
                        val infiniteTransition = rememberInfiniteTransition(label = "audioWave")
                        val waveScale1 by infiniteTransition.animateFloat(initialValue = 10f, targetValue = 45f, animationSpec = infiniteRepeatable(tween(350, easing = FastOutLinearInEasing), RepeatMode.Reverse), label = "w1")
                        val waveScale2 by infiniteTransition.animateFloat(initialValue = 35f, targetValue = 15f, animationSpec = infiniteRepeatable(tween(250, easing = LinearOutSlowInEasing), RepeatMode.Reverse), label = "w2")
                        val waveScale3 by infiniteTransition.animateFloat(initialValue = 15f, targetValue = 55f, animationSpec = infiniteRepeatable(tween(300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "w3")

                        Row(
                            modifier = Modifier.fillMaxWidth(0.5f),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.width(4.dp).height(waveScale1.dp).background(NeonMint, CircleShape))
                            Box(modifier = Modifier.width(4.dp).height(waveScale2.dp).background(HighEnergyTeal, CircleShape))
                            Box(modifier = Modifier.width(4.dp).height(waveScale3.dp).background(HotPink, CircleShape))
                            Box(modifier = Modifier.width(4.dp).height(waveScale2.dp).background(HighEnergyTeal, CircleShape))
                            Box(modifier = Modifier.width(4.dp).height(waveScale1.dp).background(NeonMint, CircleShape))
                        }
                    } else if (hasRecording) {
                        Text(
                            text = "🎙️ فایل صوتی در مأموریت هوشمند آماده سنجش است.",
                            color = SolarGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        Text(
                            text = "صدا خاموش است. آماده لمس کلید ضبط...",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // RECORD LOGISTICS BUTTONS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (isRecording) viewModel.stopRecording()
                            else viewModel.startRecording()
                        },
                        modifier = Modifier
                            .testTag("record_button")
                            .size(76.dp)
                            .background(if (isRecording) HotPink else NeonMint, CircleShape)
                            .border(2.dp, Color.White, CircleShape)
                    ) {
                        Text(
                            text = if (isRecording) "🛑" else "🎤",
                            fontSize = 32.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ANALYZE BUTTON
                if (hasRecording) {
                    Button(
                        onClick = { viewModel.analyzeVoiceRecital() },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentViolet),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("analyze_button")
                    ) {
                        Text(
                            text = "🤖 تحلیل هوشمند و بررسی تجوید صوتی",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // AI ANALYSIS PROGRESS ANIMATION
                if (isAnalyzing) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = NeonMint, strokeWidth = 3.dp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "در حال پردازش صوتی آیه و برسی فرکانس‌های تجویدی...", color = TextMuted, fontSize = 11.sp)
                    }
                }

                // AI ANALYSIS RESULTS AND NEXT STEPS
                if (recitedScore != null) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, TechCardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "گزارش سنجش داوری الکترونیک:",
                                color = SolarGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.Start)
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))

                            // Score Circle
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .background(Color.White, CircleShape)
                                    .border(2.dp, NeonMint, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$recitedScore%",
                                    color = TextWhite,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = feedback,
                                color = TextWhite,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // FINISH LEVEL TRIGGER BUTTON
                            Button(
                                onClick = { onExerciseComplete(recitedScore!!) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonMint),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("finish_level_button")
                            ) {
                                Text(
                                    text = "ارتقای سطح و پیشروی در نقشه با این امتیاز 🌟",
                                    color = Color.Black,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 3: HIGH-OVERVIEW LEADERBOARD SCREEN
// ==========================================
@Composable
fun LeaderboardScreen(boardData: List<LeaderboardUser>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "🏆 تالار افتخارات و رقابت سایبری حفاظ",
            color = TextWhite,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp),
            textAlign = TextAlign.Center
        )
        Text(
            text = "همزمان با بقیه هم‌سالان نسل زد که الان در حال تلاشند رقابت کن تا قهرمان این هفته شوی!",
            color = TextMuted,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val sortedBoard = boardData.sortedByDescending { it.xp }
            items(sortedBoard.size) { index ->
                val user = sortedBoard[index]
                val currentAvatar = shopAvatars.find { it.id == user.avatar } ?: shopAvatars.first()
                val isSelf = user.isRealUser
                
                val userRank = index + 1
                val medalColor = when (userRank) {
                    1 -> SolarGold
                    2 -> Color(0xFF94A3B8) // Stylish Silver Slate
                    3 -> Color(0xFFD97706) // Bronze Amber
                    else -> TechCardBorder
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("leaderboard_item_${userRank}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelf) Color(0xFFD1FAE5) else TechCardBg
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isSelf) 1.5.dp else 1.dp,
                        color = if (isSelf) NeonMint else TechCardBorder
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Rank Indicator Circle
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(medalColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$userRank",
                                color = if (userRank <= 3) Color.White else TextWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Avatar Icon in Circle
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFFF1F5F9), CircleShape)
                                .border(1.dp, TechCardBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(currentAvatar.icon, fontSize = 20.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // User names & badges
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.name,
                                color = if (isSelf) NeonMint else TextWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = user.badge,
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }

                        // Experience Points (XP)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${user.xp}",
                                color = NeonMint,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "XP",
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 4: AVATAR SHOP / GEMS CUSTOMIZATION
// ==========================================
@Composable
fun ShopScreen(viewModel: GameViewModel) {
    val stats by viewModel.userStats.collectAsState()
    val unlockedAvatars by viewModel.unlockedAvatars.collectAsState()

    if (stats == null) return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Shop header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "🏪 فروشگاه ملزومات مجلل",
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "با یاقوت‌هایی که از حفظ کردن به دست می‌آوری، استایل سایبری جدید بخر!",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
            // Gems Counter
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color(0xFFFCE7F3), RoundedCornerShape(20.dp))
                    .border(0.5.dp, Color(0xFFF472B6), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("💎", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text("${stats!!.gems}", color = NeonMint, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(shopAvatars.size) { index ->
                val avatar = shopAvatars[index]
                val isUnlocked = unlockedAvatars.contains(avatar.id)
                val isEquipped = stats!!.equippedAvatar == avatar.id
                val canBuy = stats!!.gems >= avatar.price

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shop_avatar_${avatar.id}"),
                    colors = CardDefaults.cardColors(containerColor = TechCardBg),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        width = if (isEquipped) 2.dp else 1.dp,
                        color = if (isEquipped) NeonMint else TechCardBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Emoji icon displaying Avatar
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(avatar.rarityColor.copy(alpha = 0.15f), CircleShape)
                                .border(1.5.dp, avatar.rarityColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(avatar.icon, fontSize = 28.sp)
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        // Details
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = avatar.name,
                                color = TextWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = avatar.description,
                                color = TextMuted,
                                fontSize = 10.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Buy/Equip logistic button
                        Box {
                            when {
                                isEquipped -> {
                                    Button(
                                        onClick = {},
                                        enabled = false,
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonMint.copy(alpha = 0.2f)),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text("مجهز شده", color = NeonMint, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                isUnlocked -> {
                                    Button(
                                        onClick = { viewModel.buyAndEquipAvatar(avatar.id, 0) },
                                        colors = ButtonDefaults.buttonColors(containerColor = HighEnergyTeal),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text("تجهیز کلاه", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                else -> {
                                    Button(
                                        onClick = { viewModel.buyAndEquipAvatar(avatar.id, avatar.price) },
                                        enabled = canBuy,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (canBuy) SolarGold else Color(0xFFE2E8F0)
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = "💎 ${avatar.price}", color = if (canBuy) Color.Black else TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 5: MISSION ACCUMULATOR AND ACC0LADES HALL (DAILY & WEEKLY CHALLENGES, LEVEL RANKS, BADGES)
// ==========================================
@Composable
fun ChallengesScreen(viewModel: GameViewModel) {
    val challenges by viewModel.dailyChallenges.collectAsState()
    val levels by viewModel.levelProgressList.collectAsState()
    val stats by viewModel.userStats.collectAsState()
    val claimedWeekly by viewModel.claimedWeeklyIds.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0 = Daily, 1 = Weekly, 2 = Badges
    var showLevelsDialog by remember { mutableStateOf(false) }

    // Static structures representing weekly milestones
    val weeklyChallenges = listOf(
        WeeklyChallengeItem(
            id = 101,
            title = "🎮 فاتح اراضی بقره",
            description = "مراحل کلی حافظ قرآن: حداقل ۳ مرحله را با موفقیت پشت سر بگذار.",
            current = levels.count { it.isCompleted },
            target = 3,
            xpReward = 150,
            gemReward = 60
        ),
        WeeklyChallengeItem(
            id = 102,
            title = "⭐ تلاوت‌کننده مکرر بقره",
            description = "آیه‌های متبرک شده: حداقل ۲ مرحله را با ۳ ستاره کامل کن.",
            current = levels.count { it.starsEarned == 3 },
            target = 2,
            xpReward = 200,
            gemReward = 85
        ),
        WeeklyChallengeItem(
            id = 103,
            title = "💎 جوینده گنج نور",
            description = "امتیاز تجربه کسب‌شده: حداقل ۳۵۰ امتیاز کل (XP) به دست آور.",
            current = stats?.xp ?: 0,
            target = 350,
            xpReward = 250,
            gemReward = 100
        )
    )

    // ACC0LADES: Milestones and special badges calculated dynamically
    val medalBadges = listOf(
        MedalBadgeItem(
            title = "دروازه‌بان بهشت حمد",
            description = "تکمیل موفقیت‌آمیز مرحله اول (سوره حمد)",
            iconEmoji = "🗝️",
            isUnlocked = levels.find { it.levelNumber == 1 }?.isCompleted == true,
            colorAccent = NeonMint
        ),
        MedalBadgeItem(
            title = "سفیر متقین و تقوا",
            description = "تکمیل موفقیت‌آمیز مرحله دوم (سرآغاز هدایت)",
            iconEmoji = "🛡️",
            isUnlocked = levels.find { it.levelNumber == 2 }?.isCompleted == true,
            colorAccent = HighEnergyTeal
        ),
        MedalBadgeItem(
            title = "مردآهنی رگه تلاوت",
            description = "حفظ روزهای فعال مطالعه به اندازه حداقل ۲ روز متوالی",
            iconEmoji = "🔥",
            isUnlocked = (stats?.streak ?: 0) >= 2,
            colorAccent = SolarGold
        ),
        MedalBadgeItem(
            title = "سرور یاقوت‌های کبود",
            description = "جمع‌آوری حد نصاب حداقل ۱۵۰ جواهر زرین",
            iconEmoji = "💎",
            isUnlocked = (stats?.gems ?: 0) >= 150,
            colorAccent = AccentViolet
        ),
        MedalBadgeItem(
            title = "آراسته به نور قرآنی",
            description = "مجهز کردن یک آواتار سفارشی متفاوت از فروشگاه",
            iconEmoji = "🌌",
            isUnlocked = stats?.equippedAvatar != "cyber_tajweed",
            colorAccent = HotPink
        ),
        MedalBadgeItem(
            title = "کاشف طوفان و آتش",
            description = "انجام موفق چهارمین مرحله مهیج سوره بقره",
            iconEmoji = "⛈️",
            isUnlocked = levels.find { it.levelNumber == 4 }?.isCompleted == true,
            colorAccent = Color(0xFF8B5CF6)
        ),
        MedalBadgeItem(
            title = "قهرمان رازهای غیب",
            description = "گذراندن آستانه سطح ۳ کاربری (۸۰۰ امتیاز تجربه)",
            iconEmoji = "🧠",
            isUnlocked = (stats?.level ?: 1) >= 3,
            colorAccent = Color(0xFFF43F5E)
        ),
        MedalBadgeItem(
            title = "تاجدار ترتیل برتر",
            description = "تکمیل تمام ۱۰ مرحله بزرگ ماجراجویی حفظ",
            iconEmoji = "👑",
            isUnlocked = levels.count { it.isCompleted } >= 10,
            colorAccent = Color(0xFFFFCC00)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // TOP HEADER ROWS (Mission Hub + Level Ranks trigger button)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🏪 تالار مأموریت‌ها و مفاخر",
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "پیشرفت کن، جوایز نفیس و مدال‌های ارزشمند به دست‌آور!",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }

            // LEVEL CLASSIFICATION TRIGGER BUTTON (touch target > 48dp)
            Button(
                onClick = { showLevelsDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEFF6FF)),
                border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                modifier = Modifier
                    .height(42.dp)
                    .testTag("view_levels_button"),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text(
                    text = "🎓 سطوح من",
                    color = Color(0xFF1D4ED8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // TAB SEGMENT SELECTORS ROW (Daily / Weekly / Badges)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val tabsList = listOf(
                Pair(0, "📅 روزانه"),
                Pair(1, "⚡ هفتگی"),
                Pair(2, "🏅 نشان‌ها")
            )
            tabsList.forEach { (tabIndex, title) ->
                val isSelected = activeTab == tabIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) Color.White else Color.Transparent)
                        .clickable { activeTab = tabIndex }
                        .padding(vertical = 10.dp)
                        .testTag("challenges_tab_$tabIndex"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = if (isSelected) Color.Black else TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // RENDERING TABS CONTENTS
        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                0 -> { // TAB 0: DAILY MISSIONS
                    if (challenges.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("شما کلیه چالش‌های روزانه را تسخیر کردید! فردا باز هم سر بزن.", color = TextMuted, fontSize = 12.sp)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(challenges.size) { index ->
                                val challenge = challenges[index]
                                val isComplete = challenge.current >= challenge.target
                                val isClaimed = challenge.isClaimed

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("challenge_item_${challenge.id}"),
                                    colors = CardDefaults.cardColors(containerColor = TechCardBg),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isComplete && !isClaimed) NeonMint else TechCardBorder
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = challenge.title,
                                                    color = if (isComplete && !isClaimed) NeonMint else TextWhite,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = challenge.description,
                                                    color = TextMuted,
                                                    fontSize = 10.sp
                                                )
                                            }

                                            Text(
                                                text = if (isClaimed) "🎁 دریافت شد" else if (isComplete) "🎯 آماده دریافت" else "⏳ در حال انجام",
                                                color = if (isClaimed) TextMuted else if (isComplete) NeonMint else SolarGold,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "پیشرفت: ${challenge.current} / ${challenge.target}",
                                                color = TextWhite,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "پاداش: +${challenge.xpReward} XP / 💎 ${challenge.gemReward}",
                                                color = SolarGold,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        val progress = (challenge.current.toFloat() / challenge.target.toFloat()).coerceIn(0f, 1f)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .background(Color(0xFFE2E8F0), CircleShape)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth(progress)
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            colors = listOf(HighEnergyTeal, NeonMint)
                                                        ),
                                                        CircleShape
                                                    )
                                            )
                                        }

                                        if (isComplete && !isClaimed) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Button(
                                                onClick = { viewModel.claimDailyChallengeReward(challenge) },
                                                colors = ButtonDefaults.buttonColors(containerColor = NeonMint),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(42.dp)
                                                    .testTag("claim_challenge_button_${challenge.id}")
                                            ) {
                                                Text(
                                                    text = "دریافت پاداش مأموریت روزانه 🎁",
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> { // TAB 1: WEEKLY MISSIONS
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(weeklyChallenges.size) { index ->
                            val chal = weeklyChallenges[index]
                            val isComplete = chal.current >= chal.target
                            val isClaimed = claimedWeekly.contains(chal.id)

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("weekly_item_${chal.id}"),
                                colors = CardDefaults.cardColors(containerColor = TechCardBg),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isComplete && !isClaimed) AccentViolet else TechCardBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = chal.title,
                                                color = if (isComplete && !isClaimed) AccentViolet else TextWhite,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = chal.description,
                                                color = TextMuted,
                                                fontSize = 10.sp
                                            )
                                        }

                                        Text(
                                            text = if (isClaimed) "🎁 دریافت شد" else if (isComplete) "⚡ آماده دریافت" else "⏳ در جریان",
                                            color = if (isClaimed) TextMuted else if (isComplete) AccentViolet else SolarGold,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "پیشرفت هفتگی: ${chal.current} / ${chal.target}",
                                            color = TextWhite,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "جایزه بزرگ: +${chal.xpReward} XP / 💎 ${chal.gemReward}",
                                            color = SolarGold,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    val progress = (chal.current.toFloat() / chal.target.toFloat()).coerceIn(0f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .background(Color(0xFFE2E8F0), CircleShape)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(progress)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        colors = listOf(AccentViolet, HighEnergyTeal)
                                                    ),
                                                    CircleShape
                                                )
                                        )
                                    }

                                    if (isComplete && !isClaimed) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = { viewModel.claimWeeklyChallengeReward(chal.id, chal.xpReward, chal.gemReward) },
                                            colors = ButtonDefaults.buttonColors(containerColor = AccentViolet),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(42.dp)
                                                .testTag("claim_weekly_button_${chal.id}")
                                        ) {
                                            Text(
                                                text = "دریافت مگاپاداش هفتگی بقره 🎁",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> { // TAB 2: HALL OF ACCOLADES / MEADAL BADGES (2-column representation using standard Rows and Columns on LazyColumn)
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val chunks = medalBadges.chunked(2)
                        items(chunks.size) { rowIndex ->
                            val rowBadgePair = chunks[rowIndex]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowBadgePair.forEachIndexed { itemIndex, badge ->
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("badge_card_${rowIndex * 2 + itemIndex}"),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (badge.isUnlocked) TechCardBg else TechCardBg.copy(alpha = 0.5f)
                                        ),
                                        shape = RoundedCornerShape(18.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (badge.isUnlocked) badge.colorAccent else TechCardBorder.copy(alpha = 0.5f)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            // Circular Emoji container with dynamic glowing background
                                            Box(
                                                modifier = Modifier
                                                    .size(54.dp)
                                                    .background(
                                                        color = if (badge.isUnlocked) badge.colorAccent.copy(alpha = 0.15f) else Color(0x0D000000),
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = badge.iconEmoji,
                                                    fontSize = 26.sp,
                                                    modifier = Modifier.alpha(if (badge.isUnlocked) 1.0f else 0.4f)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Text(
                                                text = badge.title,
                                                color = if (badge.isUnlocked) TextWhite else TextMuted,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Text(
                                                text = badge.description,
                                                color = TextMuted,
                                                fontSize = 9.sp,
                                                textAlign = TextAlign.Center,
                                                lineHeight = 13.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.height(26.dp)
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))

                                            // Status tag
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        color = if (badge.isUnlocked) badge.colorAccent.copy(alpha = 0.1f) else Color(0x1F000000),
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = if (badge.isUnlocked) "🔓 آزاد شده" else "🔒 قفل است",
                                                    color = if (badge.isUnlocked) badge.colorAccent else TextMuted,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                                if (rowBadgePair.size < 2) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // MULTIPLE USER LEVELS STATUS DIALOG
    if (showLevelsDialog && stats != null) {
        val levelRanks = listOf(
            Pair(1, "🌟 سطح ۱: حافظ نوپا - آغازگر نور"),
            Pair(2, "🛡️ سطح ۲: یاور کلمات - نگهبان بخش یک"),
            Pair(3, "💫 سطح ۳: ستاره ترتیل - قاری مهیج"),
            Pair(4, "🏆 سطح ۴: قهرمان تلاوت - تسلط بقره"),
            Pair(5, "👑 سطح ۵: امیر حفاظ - رتبه برتر جوانان"),
            Pair(6, "🌌 سطح ۶+: شهریار آیات - پیروز جاوید")
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.82f))
                .clickable { showLevelsDialog = false },
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .clickable(enabled = false) {}
                    .padding(16.dp)
                    .testTag("user_levels_ranks_dialog"),
                colors = CardDefaults.cardColors(containerColor = TechCardBg),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, HighEnergyTeal)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "🎓 سطوح و درجات کاربری حفاظ",
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    )
                    Text(
                        text = "با کسب هر ۴۰۰ امتیاز تجربه (XP) در آزمون‌ها و تمرین‌ها، یک رده صعود کن و مزایای ویژه درجات بالا را فتح نماتی!",
                        color = TextMuted,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Display all user levels
                    levelRanks.forEach { (lvl, title) ->
                        val isUserCurrent = stats!!.level == lvl || (lvl == 6 && stats!!.level >= 6)
                        val isUnlocked = stats!!.level >= lvl
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUserCurrent) HighEnergyTeal.copy(alpha = 0.1f) else Color(0x05000000)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isUserCurrent) HighEnergyTeal else if (isUnlocked) TechCardBorder else Color.Transparent
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = title,
                                    color = if (isUnlocked) TextWhite else TextMuted,
                                    fontSize = 12.sp,
                                    fontWeight = if (isUserCurrent) FontWeight.ExtraBold else FontWeight.Medium
                                )
                                
                                Text(
                                    text = if (isUserCurrent) "🎯 سطح فعلی شما" else if (isUnlocked) "🔓 باز شده" else "🔒 قفل در سطح $lvl",
                                    color = if (isUserCurrent) HighEnergyTeal else if (isUnlocked) NeonMint else TextMuted,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { showLevelsDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = HighEnergyTeal),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("متوجه شدم 🫡", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Data models used locally in screen 5
data class WeeklyChallengeItem(
    val id: Int,
    val title: String,
    val description: String,
    val current: Int,
    val target: Int,
    val xpReward: Int,
    val gemReward: Int
)

data class MedalBadgeItem(
    val title: String,
    val description: String,
    val iconEmoji: String,
    val isUnlocked: Boolean,
    val colorAccent: Color
)

// ==========================================
// LEVEL UP CELEBRATION OVERLAY DIALOG (Gen-Z themed)
// ==========================================
@Composable
fun LevelUpCelebrationDialog(level: Int, onDismiss: () -> Unit) {
    val levelTitle = when {
        level >= 6 -> "🌌 شهریار آیات - استاد نور و معرفت"
        level == 5 -> "👑 امیر حفاظ - قهرمان ترند روز"
        level == 4 -> "🏆 قهرمان تلاوت - تسلط بر بقره"
        level == 3 -> "💫 ستاره ترتیل - قاری درخشان جوان"
        level == 2 -> "🛡️ یاور کلمات - نگهبان بخش یک"
        else -> "🌟 حافظ نوپا - آغازگر مسیر نور"
    }

    val unlocks = when {
        level >= 6 -> listOf("🔓 افکت صوتی تبلور کهکشانی صدا", "🔓 آواتار فوقِ ویژه 'تاج پادشاهی'", "🔓 قرارگیری در بالاترین رده حفاظ")
        level == 5 -> listOf("🔓 آنلاک شدن کیسه‌های هدیه الماس در چالش‌ها", "🔓 افکت نوری بنفش در نقشه حفظ", "🔓 اسکین قاری اشرافی")
        level == 4 -> listOf("🔓 قابلیت شرکت در چالش بلندمدت هفتگی بقره", "🔓 نشان افتخار 'ستاره ترتیل'", "🔓 آواتار فانوس سایبری")
        level == 3 -> listOf("🔓 باز شدن قابلیت ضبط صدای هوشمند", "🔓 آنلاک شدن هدفون شوالیه ترتیل در فروشگاه", "🔓 تایتل اختصاصی تالار مشاهیر")
        level == 2 -> listOf("🔓 باز شدن بخش دوم سوره بقره (سرآغاز هدایت)", "🔓 عینک نئونی اسپورت آواتار", "🔓 پلاک افتخار نوباوگان نور")
        else -> listOf("🔓 دسترسی به نقشه‌های راهنمای اول بقره")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.88f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = TechCardBg),
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(2.dp, NeonMint)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Celebration Emoji Header
                Text(
                    text = "🔥 LEVEL UP ⭐",
                    color = SolarGold,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Text(
                    text = "ارتقاء فوق‌العاده سطح کاربری!",
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Huge Glowing Circular Level Badge
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(NeonMint.copy(alpha = 0.4f), Color.Transparent)
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(NeonMint, HighEnergyTeal)
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "LEVEL",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$level",
                                color = Color.White,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Beautiful Persian Degree Title Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, TechCardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "رده جدید کسب‌شده شما:",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = levelTitle,
                            color = NeonMint,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Unlocks display list
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "🎁 مزایای جدید باز شده در این سطح:",
                        color = TextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    unlocks.forEach { unlockText ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⚡",
                                fontSize = 11.sp,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            Text(
                                text = unlockText,
                                color = TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Let's Rock Button
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonMint),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "بزن بریم ادامه تلاش! 🚀",
                        color = Color.Black,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
