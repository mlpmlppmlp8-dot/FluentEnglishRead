package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.AiCoachScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.TranslateScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.IceWhite
import com.example.ui.theme.LexiPulseTheme
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.SoftSteel
import com.example.ui.viewmodel.LexiViewModel
import com.example.ui.viewmodel.MainTab

class MainActivity : ComponentActivity() {

    private val viewModel: LexiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)

        setContent {
            LexiPulseTheme {
                LexiPulseApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!sharedText.isNullOrBlank()) {
                viewModel.handleSharedSystemText(sharedText)
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
private fun LexiPulseApp(viewModel: LexiViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val discoverState by viewModel.discoverState.collectAsStateWithLifecycle()
    val readerState by viewModel.readerState.collectAsStateWithLifecycle()
    val translateState by viewModel.translateState.collectAsStateWithLifecycle()
    val coachState by viewModel.coachState.collectAsStateWithLifecycle()
    val blitzState by viewModel.blitzState.collectAsStateWithLifecycle()
    val vocabWords by viewModel.vocabWords.collectAsStateWithLifecycle()
    val allHighlights by viewModel.allHighlights.collectAsStateWithLifecycle()
    val savedArticles by viewModel.savedArticles.collectAsStateWithLifecycle()
    val userProgress by viewModel.userProgress.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.player.isSpeaking.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val savedVocabSet = remember(vocabWords) { vocabWords.map { it.word }.toSet() }

    val navItems = remember {
        listOf(
            NavDestination(MainTab.DISCOVER, "发现阅读", Icons.Filled.Explore, Icons.Outlined.Explore),
            NavDestination(MainTab.TRANSLATE, "有道翻译", Icons.Filled.Translate, Icons.Outlined.Translate),
            NavDestination(MainTab.COACH, "AI 教练", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
            NavDestination(MainTab.VAULT, "词库闯关", Icons.Filled.School, Icons.Outlined.School)
        )
    }

    // Full-screen Immersive Reader overlay when an article is active
    if (readerState.article != null) {
        Scaffold(
            containerColor = MidnightObsidian,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState, modifier = Modifier.navigationBarsPadding()) }
        ) { _ ->
            ReaderScreen(
                state = readerState,
                progress = userProgress,
                isSpeaking = isSpeaking,
                savedVocabWords = savedVocabSet,
                onBack = viewModel::closeReader,
                onSetMode = viewModel::setReaderMode,
                onSelectHighlightColor = viewModel::setActiveHighlightColor,
                onAdjustFontSize = viewModel::adjustReaderFontSize,
                onTogglePaperMode = viewModel::toggleReaderPaperMode,
                onToggleReadAloud = viewModel::toggleReadAloudArticle,
                onSpeakWord = { w, uk -> viewModel.player.speakWordYoudao(w, uk) },
                onWordTapped = viewModel::onWordTappedInReader,
                onDismissWordPopup = viewModel::dismissWordPopup,
                onHighlightWordFromPopup = viewModel::highlightWordFromPopup,
                onSaveVocabWord = viewModel::saveWordFromLookup,
                onDismissHighlightEditor = viewModel::dismissHighlightEditor,
                onUpdateHighlight = viewModel::updateHighlightDetails,
                onDeleteHighlight = viewModel::deleteHighlight,
                onAnalyzeWithDeepSeek = viewModel::analyzeReaderTextWithDeepSeek,
                onGenerateArticleQuiz = viewModel::generateQuizForCurrentArticle,
                onDismissArticleQuiz = viewModel::dismissArticleQuiz,
                onRewardQuiz = viewModel::rewardQuizCompletion
            )
        }
        return
    }

    // Adaptive Layout: NavigationRail on wide screens (>= 600dp), NavigationBar on compact phones
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightObsidian)
    ) {
        val useNavRail = maxWidth >= 600.dp

        if (useNavRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = DeepSlate,
                    contentColor = IceWhite,
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                ) {
                    navItems.forEach { item ->
                        val selected = selectedTab == item.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(item.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ElectricCyan,
                                selectedTextColor = ElectricCyan,
                                indicatorColor = DeepCyanContainer,
                                unselectedIconColor = SoftSteel,
                                unselectedTextColor = SoftSteel
                            ),
                            modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                        )
                    }
                }
                Scaffold(
                    containerColor = MidnightObsidian,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    modifier = Modifier
                        .weight(1f)
                        .statusBarsPadding()
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        MainTabContent(
                            selectedTab = selectedTab,
                            viewModel = viewModel,
                            discoverState = discoverState,
                            translateState = translateState,
                            coachState = coachState,
                            blitzState = blitzState,
                            userProgress = userProgress,
                            vocabWords = vocabWords,
                            allHighlights = allHighlights,
                            savedArticles = savedArticles
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = MidnightObsidian,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = DeepSlate,
                        tonalElevation = 4.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = selectedTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = DeepCyanContainer,
                                    unselectedIconColor = SoftSteel,
                                    unselectedTextColor = SoftSteel
                                ),
                                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    MainTabContent(
                        selectedTab = selectedTab,
                        viewModel = viewModel,
                        discoverState = discoverState,
                        translateState = translateState,
                        coachState = coachState,
                        blitzState = blitzState,
                        userProgress = userProgress,
                        vocabWords = vocabWords,
                        allHighlights = allHighlights,
                        savedArticles = savedArticles
                    )
                }
            }
        }
    }
}

@Composable
private fun MainTabContent(
    selectedTab: MainTab,
    viewModel: LexiViewModel,
    discoverState: com.example.ui.viewmodel.DiscoverUiState,
    translateState: com.example.ui.viewmodel.TranslateUiState,
    coachState: com.example.ui.viewmodel.CoachUiState,
    blitzState: com.example.ui.viewmodel.BlitzUiState,
    userProgress: com.example.data.local.UserProgress,
    vocabWords: List<com.example.data.local.VocabWordEntity>,
    allHighlights: List<com.example.data.local.HighlightEntity>,
    savedArticles: List<com.example.data.local.SavedArticleEntity>
) {
    Crossfade(targetState = selectedTab, label = "main_tab_crossfade") { tab ->
        when (tab) {
            MainTab.DISCOVER -> DiscoverScreen(
                state = discoverState,
                progress = userProgress,
                savedArticles = savedArticles,
                vocabCount = vocabWords.size,
                highlightCount = allHighlights.size,
                onSelectCategory = viewModel::selectCategory,
                onQueryChange = viewModel::updateSearchQuery,
                onSearchSubmit = viewModel::searchWeb,
                onRefresh = { viewModel.loadFeed() },
                onOpenArticle = viewModel::openArticleInReader,
                onOpenSavedArticle = viewModel::openSavedArticleById,
                onToggleBookmark = viewModel::toggleBookmark,
                onImportUrl = viewModel::importCustomUrl,
                onImportPastedText = viewModel::importPastedEnglishText
            )
            MainTab.TRANSLATE -> TranslateScreen(
                state = translateState,
                onInputChange = viewModel::updateTranslateInput,
                onSwapDirection = viewModel::swapTranslateDirection,
                onTranslate = viewModel::performTranslation,
                onSpeakWord = { text, uk -> viewModel.player.speakWordYoudao(text, uk) },
                onSaveWord = { res -> viewModel.saveWordFromLookup(res, "有道翻译") },
                onAnalyzeDeepSeek = viewModel::analyzeTranslateWithDeepSeek
            )
            MainTab.COACH -> AiCoachScreen(
                state = coachState,
                scenarios = viewModel.scenarios,
                onSelectScenario = viewModel::selectCoachScenario,
                onDraftChange = viewModel::updateCoachDraft,
                onSendMessage = viewModel::sendCoachMessage,
                onSpeakText = { text -> viewModel.player.speakTts(text) }
            )
            MainTab.VAULT -> VaultScreen(
                progress = userProgress,
                vocabWords = vocabWords,
                highlights = allHighlights,
                blitzState = blitzState,
                onSpeakWord = { word, uk -> viewModel.player.speakWordYoudao(word, uk) },
                onMarkWordMastery = viewModel::markWordMastery,
                onDeleteVocabWord = viewModel::deleteVocabWord,
                onOpenArticleById = viewModel::openSavedArticleById,
                onDeleteHighlight = viewModel::deleteHighlight,
                onSubmitBlitzAnswer = viewModel::submitBlitzAnswer,
                onNextBlitzRound = viewModel::nextBlitzRound,
                onResetBlitz = viewModel::resetBlitzGame
            )
        }
    }
}
