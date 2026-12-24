package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LanguagePhrase
import com.example.data.NutqLanguage
import com.example.data.StudyTerm
import com.example.data.StudyTopic
import com.example.speech.LanguageVoiceInfo
import com.example.ui.components.LanguageEmblemIcon
import com.example.ui.components.LanguageSelectorStrip
import com.example.ui.components.SpeakActionPill
import com.example.ui.theme.NutqColors
import com.example.ui.theme.NutqRadii
import com.example.ui.theme.NutqSpacing
import kotlinx.coroutines.launch

@Composable
fun LearnScreen(
    activeTopic: StudyTopic?,
    terms: List<StudyTerm>,
    selectedLanguage: NutqLanguage,
    showAllThreeLanguages: Boolean,
    activeUtteranceId: String?,
    voiceStatus: Map<NutqLanguage, LanguageVoiceInfo>,
    onSelectLanguage: (NutqLanguage) -> Unit,
    onToggleShowAllThree: (Boolean) -> Unit,
    onSpeak: (
        utteranceKey: String,
        text: String,
        phoneticFallbackAr: String,
        language: NutqLanguage,
        slowMode: Boolean,
    ) -> Unit,
    onToggleMastered: (StudyTerm) -> Unit,
    onToggleBookmarked: (StudyTerm) -> Unit,
    onOpenTopicsTab: () -> Unit,
    onOpenTermDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedSectionIndex by rememberSaveable(activeTopic?.id) { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    val sections = remember(terms) {
        terms.map { it.sectionIndex to it.sectionTitleAr }
            .distinctBy { it.first }
            .sortedBy { it.first }
    }

    val filteredTerms = remember(terms, searchQuery, selectedSectionIndex) {
        val q = searchQuery.trim().lowercase()
        terms.filter { item ->
            val matchesSection = selectedSectionIndex == 0 || item.sectionIndex == selectedSectionIndex
            val matchesQuery = q.isEmpty() ||
                item.colloquialMeaningAr.lowercase().contains(q) ||
                item.english.nativeTerm.lowercase().contains(q) ||
                item.english.phoneticAr.lowercase().contains(q) ||
                item.spanish.nativeTerm.lowercase().contains(q) ||
                item.spanish.phoneticAr.lowercase().contains(q) ||
                item.urdu.nativeTerm.lowercase().contains(q) ||
                item.urdu.phoneticAr.lowercase().contains(q)
            matchesSection && matchesQuery
        }
    }

    val masteredCount = remember(terms) { terms.count { it.isMastered } }
    val progress = if (terms.isEmpty()) 0f else masteredCount.toFloat() / terms.size.toFloat()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NutqColors.StudioIvory)
            .testTag("learn_lazy_list"),
        contentPadding = PaddingValues(
            horizontal = NutqSpacing.ScreenHorizontal,
            vertical = NutqSpacing.Md,
        ),
        verticalArrangement = Arrangement.spacedBy(NutqSpacing.Md),
    ) {
        // 1. Compact Active Topic Banner (never blocks the cards below)
        item(key = "hero", contentType = "hero") {
            CompactTopicHeaderCard(
                activeTopic = activeTopic,
                totalCount = terms.size,
                masteredCount = masteredCount,
                progress = progress,
                onSwitchTopic = onOpenTopicsTab,
            )
        }

        // 2. Language Switcher with 3 distinct colorful icons
        item(key = "lang_strip", contentType = "controls") {
            LanguageSelectorStrip(
                selectedLanguage = selectedLanguage,
                voiceStatus = voiceStatus,
                onSelectLanguage = onSelectLanguage,
            )
        }

        // 3. Real Horizontal Swipeable Deck (Left <-> Right) right on first view
        if (filteredTerms.isNotEmpty()) {
            item(key = "swipe_deck", contentType = "pager") {
                val pagerState = rememberPagerState(
                    initialPage = 0,
                    pageCount = { filteredTerms.size },
                )
                LaunchedEffect(filteredTerms.size, selectedSectionIndex, searchQuery) {
                    if (pagerState.currentPage >= filteredTerms.size && filteredTerms.isNotEmpty()) {
                        pagerState.scrollToPage(0)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Swipe,
                                contentDescription = null,
                                tint = NutqColors.AcousticRose,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "بطاقة سريعة (اسحب يمين وشمال)",
                                style = MaterialTheme.typography.titleSmall,
                                color = NutqColors.DeepIndigo,
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                                    scope.launch { pagerState.animateScrollToPage(prev) }
                                },
                                enabled = pagerState.currentPage > 0,
                                modifier = Modifier.testTag("deck_prev_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "البطاقة السابقة",
                                )
                            }
                            Text(
                                text = "${pagerState.currentPage + 1} / ${filteredTerms.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NutqColors.DeepIndigo,
                            )
                            IconButton(
                                onClick = {
                                    val next = (pagerState.currentPage + 1).coerceAtMost(filteredTerms.lastIndex)
                                    scope.launch { pagerState.animateScrollToPage(next) }
                                },
                                enabled = pagerState.currentPage < filteredTerms.lastIndex,
                                modifier = Modifier.testTag("deck_next_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "البطاقة التالية",
                                )
                            }
                        }
                    }

                    HorizontalPager(
                        state = pagerState,
                        pageSpacing = 12.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("learn_horizontal_pager"),
                    ) { page ->
                        val item = filteredTerms[page]
                        QuickSwipeFlashcard(
                            term = item,
                            selectedLanguage = selectedLanguage,
                            activeUtteranceId = activeUtteranceId,
                            onSpeak = onSpeak,
                            onOpenDetail = { onOpenTermDetail(item.id) },
                        )
                    }
                }
            }
        }

        // 4. Search + Horizontal Section Filter + 3-Language Toggle
        item(key = "search_and_filters", contentType = "search") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = NutqColors.InkSecondary,
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = NutqRadii.Input,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = NutqColors.CardWhite,
                        unfocusedContainerColor = NutqColors.CardWhite,
                        focusedBorderColor = NutqColors.DeepIndigo,
                        unfocusedBorderColor = NutqColors.BorderStrong,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("learn_search_input"),
                )

                if (sections.size > 1) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("section_filter_row"),
                    ) {
                        item {
                            FilterChip(
                                selected = selectedSectionIndex == 0,
                                onClick = { selectedSectionIndex = 0 },
                                label = {
                                    Text(
                                        text = "الكل (${terms.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NutqColors.DeepIndigo,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                        items(sections, key = { it.first }) { (secIdx, secTitle) ->
                            FilterChip(
                                selected = selectedSectionIndex == secIdx,
                                onClick = { selectedSectionIndex = secIdx },
                                label = {
                                    Text(
                                        text = secTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                    )
                                },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NutqColors.AcousticRose,
                                    selectedLabelColor = Color.White,
                                ),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "قائمة المصطلحات (${filteredTerms.size}) • مرّر للأعلى والأسفل",
                        style = MaterialTheme.typography.titleSmall,
                        color = NutqColors.DeepIndigo,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "3 لغات",
                            style = MaterialTheme.typography.labelMedium,
                            color = NutqColors.InkSecondary,
                        )
                        Switch(
                            checked = showAllThreeLanguages,
                            onCheckedChange = onToggleShowAllThree,
                            modifier = Modifier.testTag("toggle_all_three_languages"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = NutqColors.AcousticRose,
                            ),
                        )
                    }
                }
            }
        }

        // 5. Full Vertical Scrollable Term List
        if (filteredTerms.isEmpty()) {
            item(key = "empty", contentType = "empty") {
                Surface(
                    shape = NutqRadii.Card,
                    color = NutqColors.CardWhite,
                    border = BorderStroke(1.5.dp, NutqColors.BorderStrong),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = NutqColors.InkSecondary,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = "لا توجد مصطلحات مطابقة حالياً",
                            style = MaterialTheme.typography.titleMedium,
                            color = NutqColors.DeepIndigo,
                        )
                    }
                }
            }
        } else {
            items(
                items = filteredTerms,
                key = { it.id },
                contentType = { "term_card" },
            ) { term ->
                TermPhoneticCard(
                    term = term,
                    selectedLanguage = selectedLanguage,
                    showAllThreeLanguages = showAllThreeLanguages,
                    activeUtteranceId = activeUtteranceId,
                    onSpeak = onSpeak,
                    onToggleMastered = { onToggleMastered(term) },
                    onToggleBookmarked = { onToggleBookmarked(term) },
                    onOpenDetail = { onOpenTermDetail(term.id) },
                )
            }
        }
    }
}

@Composable
private fun CompactTopicHeaderCard(
    activeTopic: StudyTopic?,
    totalCount: Int,
    masteredCount: Int,
    progress: Float,
    onSwitchTopic: () -> Unit,
) {
    Surface(
        shape = NutqRadii.Card,
        color = NutqColors.DeepIndigo,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(NutqColors.DeepIndigo, NutqColors.IndigoPrimary),
                    ),
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeTopic?.titleAr ?: "التسويق العصبي",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$masteredCount / $totalCount مصطلح متقن • نقحرة وكلام متصل",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFDE68A),
                    )
                }
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("switch_topic_chip")
                        .clickable(role = Role.Button, onClick = onSwitchTopic),
                    shape = NutqRadii.Chip,
                    color = NutqColors.AcousticRose,
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "الموضوعات",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                        )
                    }
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(NutqRadii.Chip),
                color = NutqColors.AcousticRose,
                trackColor = Color.White.copy(alpha = 0.22f),
            )
        }
    }
}

@Composable
private fun QuickSwipeFlashcard(
    term: StudyTerm,
    selectedLanguage: NutqLanguage,
    activeUtteranceId: String?,
    onSpeak: (
        utteranceKey: String,
        text: String,
        phoneticFallbackAr: String,
        language: NutqLanguage,
        slowMode: Boolean,
    ) -> Unit,
    onOpenDetail: () -> Unit,
) {
    val phrase = term.phraseFor(selectedLanguage)
    val fastKey = "deck_fast_${term.id}_${selectedLanguage.code}"
    val slowKey = "deck_slow_${term.id}_${selectedLanguage.code}"

    Surface(
        shape = NutqRadii.Card,
        color = NutqColors.CardWhite,
        border = BorderStroke(1.5.dp, selectedLanguage.borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pager_card_${term.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    LanguageEmblemIcon(language = selectedLanguage, size = 34.dp)
                    Column {
                        Text(
                            text = phrase.phoneticAr,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = NutqColors.InkPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = phrase.nativeTerm,
                            style = MaterialTheme.typography.titleSmall,
                            color = selectedLanguage.accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                TextButton(
                    onClick = onOpenDetail,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("deck_open_detail_${term.id}"),
                ) {
                    Text("التفاصيل", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "فتح التفاصيل",
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Text(
                text = term.colloquialMeaningAr,
                style = MaterialTheme.typography.bodyMedium,
                color = NutqColors.InkSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SpeakActionPill(
                    label = "نطق متصل",
                    isSpeaking = activeUtteranceId == fastKey,
                    onClick = {
                        onSpeak(fastKey, phrase.nativeTerm, phrase.phoneticAr, selectedLanguage, false)
                    },
                    testTag = "deck_speak_fast_${term.id}",
                    modifier = Modifier.weight(1.2f),
                    accentColor = selectedLanguage.accentColor,
                )
                SpeakActionPill(
                    label = "تقطيع بطيء",
                    isSpeaking = activeUtteranceId == slowKey,
                    onClick = {
                        onSpeak(slowKey, phrase.nativeTerm, phrase.phoneticAr, selectedLanguage, true)
                    },
                    testTag = "deck_speak_slow_${term.id}",
                    modifier = Modifier.weight(1f),
                    isSlow = true,
                    accentColor = NutqColors.DeepIndigo,
                )
            }
        }
    }
}

@Composable
private fun TermPhoneticCard(
    term: StudyTerm,
    selectedLanguage: NutqLanguage,
    showAllThreeLanguages: Boolean,
    activeUtteranceId: String?,
    onSpeak: (
        utteranceKey: String,
        text: String,
        phoneticFallbackAr: String,
        language: NutqLanguage,
        slowMode: Boolean,
    ) -> Unit,
    onToggleMastered: () -> Unit,
    onToggleBookmarked: () -> Unit,
    onOpenDetail: () -> Unit,
) {
    val activePhrase = term.phraseFor(selectedLanguage)
    val termFastKey = "term_fast_${term.id}_${selectedLanguage.code}"
    val termSlowKey = "term_slow_${term.id}_${selectedLanguage.code}"
    val sentenceKey = "sent_fast_${term.id}_${selectedLanguage.code}"

    Surface(
        shape = NutqRadii.Card,
        color = NutqColors.CardWhite,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (term.isMastered) NutqColors.SuccessContent.copy(alpha = 0.5f) else NutqColors.BorderStrong,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("term_card_${term.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = NutqRadii.Chip,
                    color = term.rule.containerColor,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("open_detail_term_${term.id}")
                        .clickable(role = Role.Button, onClick = onOpenDetail),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "${term.rule.titleAr} • التفاصيل",
                            style = MaterialTheme.typography.labelMedium,
                            color = term.rule.contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "فتح التفاصيل",
                            tint = term.rule.contentColor,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleBookmarked,
                        modifier = Modifier.testTag("bookmark_term_${term.id}"),
                    ) {
                        Icon(
                            imageVector = if (term.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "حفظ في المفضلة",
                            tint = if (term.isBookmarked) NutqColors.WarmGold else NutqColors.InkSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = onToggleMastered,
                        modifier = Modifier.testTag("master_term_${term.id}"),
                    ) {
                        Icon(
                            imageVector = if (term.isMastered) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = "تحديد كمتقن",
                            tint = if (term.isMastered) NutqColors.SuccessContent else NutqColors.InkSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            // Active Language Pronunciation Block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(NutqRadii.InnerCard)
                    .background(selectedLanguage.containerColor)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LanguageEmblemIcon(language = selectedLanguage, size = 34.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activePhrase.phoneticAr,
                            style = MaterialTheme.typography.headlineSmall,
                            color = NutqColors.InkPrimary,
                        )
                        Text(
                            text = activePhrase.nativeTerm,
                            style = MaterialTheme.typography.titleMedium,
                            color = selectedLanguage.accentColor,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SpeakActionPill(
                        label = "نطق متصل",
                        isSpeaking = activeUtteranceId == termFastKey,
                        onClick = {
                            onSpeak(
                                termFastKey,
                                activePhrase.nativeTerm,
                                activePhrase.phoneticAr,
                                selectedLanguage,
                                false,
                            )
                        },
                        testTag = "speak_fast_${term.id}",
                        modifier = Modifier.weight(1.2f),
                        accentColor = selectedLanguage.accentColor,
                    )
                    SpeakActionPill(
                        label = "تقطيع بطيء",
                        isSpeaking = activeUtteranceId == termSlowKey,
                        onClick = {
                            onSpeak(
                                termSlowKey,
                                activePhrase.nativeTerm,
                                activePhrase.phoneticAr,
                                selectedLanguage,
                                true,
                            )
                        },
                        testTag = "speak_slow_${term.id}",
                        modifier = Modifier.weight(1f),
                        isSlow = true,
                        accentColor = NutqColors.DeepIndigo,
                    )
                }
            }

            // Connected Speech Example
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(NutqRadii.InnerCard)
                    .background(NutqColors.PaperSubtle)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "في الكلام المتصل السريع:",
                            style = MaterialTheme.typography.labelMedium,
                            color = NutqColors.InkSecondary,
                        )
                        Text(
                            text = activePhrase.connectedPhoneticAr,
                            style = MaterialTheme.typography.titleMedium,
                            color = NutqColors.AcousticRose,
                        )
                        Text(
                            text = activePhrase.connectedPhrase,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NutqColors.InkPrimary,
                        )
                    }
                    IconButton(
                        onClick = {
                            onSpeak(
                                sentenceKey,
                                activePhrase.connectedPhrase,
                                activePhrase.connectedPhoneticAr,
                                selectedLanguage,
                                false,
                            )
                        },
                        modifier = Modifier.testTag("speak_sentence_${term.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "تشغيل الجملة المتصلة",
                            tint = if (activeUtteranceId == sentenceKey) NutqColors.AcousticRose else NutqColors.DeepIndigo,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = NutqColors.WarmGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = activePhrase.speechTipAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = NutqColors.InkSecondary,
                    )
                }
            }

            // Colloquial Arabic Explanation
            Text(
                text = term.colloquialMeaningAr,
                style = MaterialTheme.typography.bodyLarge,
                color = NutqColors.InkPrimary,
            )

            if (showAllThreeLanguages) {
                HorizontalDivider(color = NutqColors.BorderHairline)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    NutqLanguage.entries.forEach { lang ->
                        val phrase: LanguagePhrase = term.phraseFor(lang)
                        val miniKey = "mini_${term.id}_${lang.code}"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(NutqRadii.InnerCard)
                                .background(lang.containerColor)
                                .clickable(role = Role.Button) {
                                    onSpeak(miniKey, phrase.nativeTerm, phrase.phoneticAr, lang, false)
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LanguageEmblemIcon(language = lang, size = 28.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = phrase.phoneticAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NutqColors.InkPrimary,
                                )
                                Text(
                                    text = phrase.nativeTerm,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = lang.accentColor,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "نطق ${lang.labelAr}",
                                tint = if (activeUtteranceId == miniKey) NutqColors.AcousticRose else lang.accentColor,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
