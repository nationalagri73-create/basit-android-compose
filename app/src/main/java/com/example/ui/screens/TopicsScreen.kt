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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Topic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ConnectedSpeechRule
import com.example.data.NutqLanguage
import com.example.data.StudyTerm
import com.example.data.StudyTopic
import com.example.ui.theme.NutqColors
import com.example.ui.theme.NutqRadii
import com.example.ui.theme.NutqSpacing
import kotlinx.coroutines.launch

@Composable
fun TopicsScreen(
    topics: List<StudyTopic>,
    allTerms: List<StudyTerm>,
    activeTopicId: String?,
    selectedLanguage: NutqLanguage,
    activeUtteranceId: String?,
    onActivateAndStudy: (String) -> Unit,
    onCreateTopic: (titleAr: String, subtitleAr: String) -> Unit,
    onAddTermToTopic: (
        topicId: String,
        meaningAr: String,
        rule: ConnectedSpeechRule,
        enTerm: String,
        enPhoneticAr: String,
        esTerm: String,
        esPhoneticAr: String,
        urTerm: String,
        urPhoneticAr: String,
    ) -> Unit,
    onSpeak: (
        utteranceKey: String,
        text: String,
        phoneticFallbackAr: String,
        language: NutqLanguage,
        slowMode: Boolean,
    ) -> Unit,
    onOpenTermDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCreateTopicDialog by rememberSaveable { mutableStateOf(false) }
    var targetTopicIdForNewTerm by rememberSaveable { mutableStateOf<String?>(null) }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val scope = rememberCoroutineScope()
    val bookmarkedTerms = remember(allTerms) { allTerms.filter { it.isBookmarked } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NutqColors.StudioIvory),
    ) {
        PrimaryTabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = NutqColors.CardWhite,
            contentColor = NutqColors.DeepIndigo,
            indicator = {
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(pagerState.currentPage, matchContentSize = false),
                    color = NutqColors.AcousticRose,
                )
            },
        ) {
            Tab(
                selected = pagerState.currentPage == 0,
                onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                modifier = Modifier.testTag("tab_topics_list"),
                text = {
                    Text(
                        text = "الموضوعات (${topics.size})",
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
            )
            Tab(
                selected = pagerState.currentPage == 1,
                onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                modifier = Modifier.testTag("tab_saved_terms"),
                text = {
                    Text(
                        text = "المحفوظة (${bookmarkedTerms.size})",
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
            )
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("topics_horizontal_pager"),
        ) { page ->
            if (page == 0) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("topics_lazy_list"),
                    contentPadding = PaddingValues(
                        horizontal = NutqSpacing.ScreenHorizontal,
                        vertical = NutqSpacing.Md,
                    ),
                    verticalArrangement = Arrangement.spacedBy(NutqSpacing.Md),
                ) {
                    item {
                        Surface(
                            shape = NutqRadii.Card,
                            color = NutqColors.CardWhite,
                            border = BorderStroke(1.dp, NutqColors.BorderHairline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "اختيار وإدارة موضوعات التعلّم",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = NutqColors.DeepIndigo,
                                )
                                Text(
                                    text = "اختر الموضوع الذي تريد إتقان نطقه باللغات الثلاث، أو أنشئ موضوعاً جديداً وأضف مصطلحاتك بالنقحرة العربية.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NutqColors.InkSecondary,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Button(
                                        onClick = { showCreateTopicDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = NutqColors.DeepIndigo),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("new_topic_btn"),
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("موضوع جديد")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            targetTopicIdForNewTerm = activeTopicId ?: topics.firstOrNull()?.id
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("add_term_btn"),
                                    ) {
                                        Icon(Icons.Rounded.PostAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("أضف مصطلحاً")
                                    }
                                }
                            }
                        }
                    }

                    items(topics, key = { it.id }) { topic ->
                        val isActive = topic.id == activeTopicId
                        val progress = if (topic.termCount == 0) 0f else topic.masteredCount.toFloat() / topic.termCount.toFloat()
                        val icon = when (topic.iconKey) {
                            "neuro" -> Icons.Rounded.Psychology
                            "wave" -> Icons.Rounded.GraphicEq
                            "bolt" -> Icons.Rounded.Bolt
                            else -> Icons.Rounded.Topic
                        }

                        Surface(
                            shape = NutqRadii.Card,
                            color = NutqColors.CardWhite,
                            border = BorderStroke(
                                width = if (isActive) 2.dp else 1.5.dp,
                                color = if (isActive) NutqColors.AcousticRose else NutqColors.BorderStrong,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("topic_card_${topic.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Surface(
                                        shape = NutqRadii.Badge,
                                        color = if (isActive) NutqColors.AcousticRoseSoft else NutqColors.IndigoSoft,
                                        modifier = Modifier.size(46.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = if (isActive) NutqColors.AcousticRose else NutqColors.DeepIndigo,
                                                modifier = Modifier.size(24.dp),
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = topic.titleAr,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = NutqColors.DeepIndigo,
                                            )
                                            if (isActive) {
                                                Surface(
                                                    shape = NutqRadii.Chip,
                                                    color = NutqColors.AcousticRoseSoft,
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.CheckCircle,
                                                            contentDescription = null,
                                                            tint = NutqColors.AcousticRose,
                                                            modifier = Modifier.size(13.dp),
                                                        )
                                                        Text(
                                                            text = "نشط الآن",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = NutqColors.AcousticRose,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Text(
                                            text = topic.subtitleAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NutqColors.InkSecondary,
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "${topic.termCount} مصطلحاً (إنجليزي • إسباني • أوردو)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NutqColors.InkMuted,
                                        )
                                        Text(
                                            text = "متقن: ${topic.masteredCount}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = NutqColors.SuccessContent,
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(NutqRadii.Chip),
                                        color = if (isActive) NutqColors.AcousticRose else NutqColors.DeepIndigo,
                                        trackColor = NutqColors.PaperSubtle,
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Button(
                                        onClick = { onActivateAndStudy(topic.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isActive) NutqColors.AcousticRose else NutqColors.DeepIndigo,
                                        ),
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("open_topic_${topic.id}"),
                                    ) {
                                        Text(if (isActive) "متابعة التعلّم" else "تفعيل وبدء التعلّم")
                                    }
                                    OutlinedButton(
                                        onClick = { targetTopicIdForNewTerm = topic.id },
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp),
                                    ) {
                                        Text("+ مصطلح")
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = NutqSpacing.ScreenHorizontal,
                        vertical = NutqSpacing.Md,
                    ),
                    verticalArrangement = Arrangement.spacedBy(NutqSpacing.Md),
                ) {
                    if (bookmarkedTerms.isEmpty()) {
                        item {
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
                                        imageVector = Icons.Rounded.Bookmark,
                                        contentDescription = null,
                                        tint = NutqColors.WarmGold,
                                        modifier = Modifier.size(36.dp),
                                    )
                                    Text(
                                        text = "لا توجد مصطلحات محفوظة بعد",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NutqColors.DeepIndigo,
                                    )
                                    Text(
                                        text = "اضغط على أيقونة الحفظ في أي مصطلح للوصول السريع إليه هنا.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NutqColors.InkSecondary,
                                    )
                                }
                            }
                        }
                    } else {
                        items(bookmarkedTerms, key = { it.id }) { term ->
                            val phrase = term.phraseFor(selectedLanguage)
                            val key = "saved_${term.id}_${selectedLanguage.code}"
                            Surface(
                                shape = NutqRadii.Card,
                                color = NutqColors.CardWhite,
                                border = BorderStroke(1.5.dp, NutqColors.BorderStrong),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(role = Role.Button) { onOpenTermDetail(term.id) },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = phrase.phoneticAr,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = NutqColors.DeepIndigo,
                                        )
                                        Text(
                                            text = phrase.nativeTerm,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = selectedLanguage.accentColor,
                                        )
                                        Text(
                                            text = term.colloquialMeaningAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NutqColors.InkSecondary,
                                            maxLines = 2,
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            onSpeak(key, phrase.nativeTerm, phrase.phoneticAr, selectedLanguage, false)
                                        },
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "نطق المصطلح",
                                            tint = if (activeUtteranceId == key) NutqColors.AcousticRose else NutqColors.DeepIndigo,
                                        )
                                    }
                                    IconButton(onClick = { onOpenTermDetail(term.id) }) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = "فتح التفاصيل",
                                            tint = NutqColors.InkSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateTopicDialog) {
        CreateTopicDialog(
            onDismiss = { showCreateTopicDialog = false },
            onSubmit = { title, sub ->
                onCreateTopic(title, sub)
                showCreateTopicDialog = false
            },
        )
    }

    targetTopicIdForNewTerm?.let { topicId ->
        AddCustomTermDialog(
            onDismiss = { targetTopicIdForNewTerm = null },
            onSubmit = { meaning, rule, en, enAr, es, esAr, ur, urAr ->
                onAddTermToTopic(topicId, meaning, rule, en, enAr, es, esAr, ur, urAr)
                targetTopicIdForNewTerm = null
            },
        )
    }
}

@Composable
private fun CreateTopicDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var subtitle by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NutqColors.CardWhite,
        title = {
            Text(
                text = "إضافة موضوع جديد",
                style = MaterialTheme.typography.titleLarge,
                color = NutqColors.DeepIndigo,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("اسم الموضوع * (مثال: المبيعات أو البرمجة)") },
                    singleLine = true,
                    shape = NutqRadii.Input,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("وصف مختصر") },
                    singleLine = true,
                    shape = NutqRadii.Input,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onSubmit(title, subtitle) },
                colors = ButtonDefaults.buttonColors(containerColor = NutqColors.DeepIndigo),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text("حفظ الموضوع")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text("إلغاء")
            }
        },
    )
}

@Composable
private fun AddCustomTermDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, ConnectedSpeechRule, String, String, String, String, String, String) -> Unit,
) {
    var meaning by rememberSaveable { mutableStateOf("") }
    var enTerm by rememberSaveable { mutableStateOf("") }
    var enPhonetic by rememberSaveable { mutableStateOf("") }
    var esTerm by rememberSaveable { mutableStateOf("") }
    var esPhonetic by rememberSaveable { mutableStateOf("") }
    var urTerm by rememberSaveable { mutableStateOf("") }
    var urPhonetic by rememberSaveable { mutableStateOf("") }
    var selectedRule by rememberSaveable { mutableStateOf(ConnectedSpeechRule.LINKING) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NutqColors.CardWhite,
        title = {
            Text(
                text = "إضافة مصطلح بالنقحرة (3 لغات)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = NutqColors.DeepIndigo,
            )
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(340.dp),
            ) {
                item {
                    OutlinedTextField(
                        value = enTerm,
                        onValueChange = { enTerm = it },
                        label = { Text("الإنجليزي * (مثال: Social Proof)") },
                        singleLine = true,
                        shape = NutqRadii.Input,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    OutlinedTextField(
                        value = enPhonetic,
                        onValueChange = { enPhonetic = it },
                        label = { Text("النقحرة بالعربي * (مثال: سوشل بروف)") },
                        singleLine = true,
                        shape = NutqRadii.Input,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    OutlinedTextField(
                        value = meaning,
                        onValueChange = { meaning = it },
                        label = { Text("المعنى بالعامية *") },
                        shape = NutqRadii.Input,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ConnectedSpeechRule.entries) { rule ->
                            FilterChip(
                                selected = rule == selectedRule,
                                onClick = { selectedRule = rule },
                                label = { Text(rule.titleAr) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = esTerm,
                        onValueChange = { esTerm = it },
                        label = { Text("الإسباني (اختياري)") },
                        singleLine = true,
                        shape = NutqRadii.Input,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    OutlinedTextField(
                        value = esPhonetic,
                        onValueChange = { esPhonetic = it },
                        label = { Text("نقحرة الإسباني بالعربي") },
                        singleLine = true,
                        shape = NutqRadii.Input,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    OutlinedTextField(
                        value = urTerm,
                        onValueChange = { urTerm = it },
                        label = { Text("الأوردو (اختياري)") },
                        singleLine = true,
                        shape = NutqRadii.Input,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    OutlinedTextField(
                        value = urPhonetic,
                        onValueChange = { urPhonetic = it },
                        label = { Text("نقحرة الأوردو بالعربي") },
                        singleLine = true,
                        shape = NutqRadii.Input,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (enTerm.isNotBlank() && enPhonetic.isNotBlank() && meaning.isNotBlank()) {
                        onSubmit(meaning, selectedRule, enTerm, enPhonetic, esTerm, esPhonetic, urTerm, urPhonetic)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NutqColors.AcousticRose),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text("إلغاء")
            }
        },
    )
}
