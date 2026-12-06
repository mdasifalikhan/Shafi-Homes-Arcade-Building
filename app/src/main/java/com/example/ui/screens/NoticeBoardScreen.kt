package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Notice
import com.example.data.model.NoticeCategory
import com.example.data.model.SocietyRole
import com.example.ui.SocietyDashboardState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MonoTag
import com.example.ui.components.formatEpochDateTime
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.StatusOverdueRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticeBoardScreen(
    state: SocietyDashboardState,
    onPostNotice: (
        title: String,
        content: String,
        category: NoticeCategory,
        author: String,
        authorUnit: String,
        isPinned: Boolean,
        saveAsProfile: Boolean
    ) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onTogglePinNotice: (noticeId: String, isPinned: Boolean) -> Unit = { _, _ -> },
    onOpenProfile: () -> Unit = {},
    onNavigateToAmenities: () -> Unit = {},
    onNavigateToEmergencySos: () -> Unit = {},
    onNavigateToDirectory: () -> Unit = {},
    onNavigateToPolls: () -> Unit = {},
    onNavigateToHelpers: () -> Unit = {},
    onNavigateToHub: () -> Unit = {},
    onNavigateToSecurityTerminal: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<NoticeCategory?>(null) }
    var showNewNoticeSheet by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<Notice?>(null) }

    val profile = state.profile
    val isCommittee = profile?.roleEnum == SocietyRole.MANAGER
    val activeAuthorName = profile?.residentName?.takeIf { it.isNotBlank() } ?: "Society Member"
    val activeAuthorUnit = profile?.unitLabel?.takeIf { it.isNotBlank() } ?: "Tower A - 101"
    val activeRoleLabel = profile?.roleEnum?.label ?: SocietyRole.RESIDENT.label

    val filteredNotices = remember(state.notices, selectedCategory) {
        if (selectedCategory == null) state.notices
        else state.notices.filter { it.categoryEnum == selectedCategory }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewNoticeSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_post_notice")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Post Notice", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Quick Services Shortcuts Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionChip(
                    label = "🚨 Emergency SOS",
                    containerColor = Color(0xFFFEF2F2),
                    textColor = Color(0xFFDC2626),
                    borderColor = Color(0xFFFCA5A5),
                    onClick = onNavigateToEmergencySos
                )
                QuickActionChip(
                    label = "🏛️ Book Amenity",
                    containerColor = Color(0xFFEEF2FF),
                    textColor = Color(0xFF4338CA),
                    borderColor = Color(0xFFC7D2FE),
                    onClick = onNavigateToAmenities
                )
                QuickActionChip(
                    label = "👥 Directory",
                    containerColor = Color(0xFFF0FDFA),
                    textColor = Color(0xFF0F766E),
                    borderColor = Color(0xFF99F6E4),
                    onClick = onNavigateToDirectory
                )
                QuickActionChip(
                    label = "📊 Polls & Votes",
                    containerColor = Color(0xFFFFFBEB),
                    textColor = Color(0xFFB45309),
                    borderColor = Color(0xFFFDE68A),
                    onClick = onNavigateToPolls
                )
                QuickActionChip(
                    label = "🧹 Staff Tracker",
                    containerColor = Color(0xFFECFDF5),
                    textColor = Color(0xFF047857),
                    borderColor = Color(0xFFA7F3D0),
                    onClick = onNavigateToHelpers
                )
                QuickActionChip(
                    label = "🛡️ Gate Terminal",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    textColor = MaterialTheme.colorScheme.onSurface,
                    borderColor = MaterialTheme.colorScheme.outline,
                    adaptForDark = false,
                    onClick = onNavigateToSecurityTerminal
                )
                QuickActionChip(
                    label = "✨ Services Hub",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    textColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    adaptForDark = false,
                    onClick = onNavigateToHub
                )
            }

            // Open Notice Board Identity Strip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("notice_board_identity_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Posting as $activeAuthorName ($activeAuthorUnit)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$activeRoleLabel • Anybody can post for everybody to see",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    TextButton(
                        onClick = onOpenProfile,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("notice_switch_profile_button")
                    ) {
                        Text("Switch", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All (${state.notices.size})") },
                    modifier = Modifier.testTag("notice_filter_all")
                )
                NoticeCategory.entries.forEach { cat ->
                    val count = state.notices.count { it.categoryEnum == cat }
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text("${cat.label} ($count)") },
                        modifier = Modifier.testTag("notice_filter_${cat.name.lowercase()}")
                    )
                }
            }

            if (filteredNotices.isEmpty()) {
                EmptyStatePanel(
                    title = "No Notices Posted",
                    subtitle = "The digital bulletin board is clear. Residents, staff, and committee members can tap '+ Post Notice' to share updates with everybody.",
                    actionLabel = "Post Notice",
                    onAction = { showNewNoticeSheet = true },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("notice_board_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredNotices, key = { it.id }) { notice ->
                        NoticeCard(
                            notice = notice,
                            canPin = isCommittee,
                            canDelete = notice.canBeDeletedBy(profile),
                            onTogglePin = { onTogglePinNotice(notice.id, !notice.isPinned) },
                            onDelete = { deleteCandidate = notice }
                        )
                    }
                }
            }
        }
    }

    if (showNewNoticeSheet) {
        NewNoticeSheet(
            societyName = profile?.societyName ?: "Shafi Homes Arcade",
            defaultAuthorName = activeAuthorName,
            defaultAuthorUnit = activeAuthorUnit,
            canPin = isCommittee,
            onDismiss = { showNewNoticeSheet = false },
            onSubmit = { title, content, cat, author, authorUnit, pinned, saveAsProfile ->
                onPostNotice(title, content, cat, author, authorUnit, pinned, saveAsProfile)
                showNewNoticeSheet = false
            }
        )
    }

    deleteCandidate?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Delete Notice?") },
            text = {
                Text("Remove \"${target.title}\" from the society notice board?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteNotice(target.id)
                        deleteCandidate = null
                    },
                    modifier = Modifier.testTag("confirm_delete_notice_button")
                ) {
                    Text("Delete", color = StatusOverdueRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun NoticeCard(
    notice: Notice,
    canPin: Boolean,
    canDelete: Boolean,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    val isEmergency = notice.categoryEnum == NoticeCategory.EMERGENCY
    val cardBorder = when {
        isEmergency -> BorderStroke(1.5.dp, StatusOverdueRed.copy(alpha = 0.6f))
        notice.isPinned -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    val cardBg = when {
        isEmergency -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
        notice.isPinned -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        else -> MaterialTheme.colorScheme.surface
    }

    val authorLine = if (notice.authorUnit.isNotBlank()) {
        "By ${notice.author} • ${notice.authorUnit}"
    } else {
        "By ${notice.author}"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notice_card_${notice.id}"),
        shape = RoundedCornerShape(14.dp),
        border = cardBorder,
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (notice.isPinned) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "PINNED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    MonoTag(text = notice.categoryEnum.label)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (canPin) {
                        IconButton(
                            onClick = onTogglePin,
                            modifier = Modifier
                                .size(30.dp)
                                .testTag("pin_notice_${notice.id}")
                        ) {
                            Icon(
                                imageVector = if (notice.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                                contentDescription = if (notice.isPinned) "Unpin Notice" else "Pin Notice",
                                tint = if (notice.isPinned) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (canDelete) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .size(30.dp)
                                .testTag("delete_notice_${notice.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete Notice",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = notice.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = notice.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = authorLine,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = notice.authorRoleEnum.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatEpochDateTime(notice.createdAtMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewNoticeSheet(
    societyName: String,
    defaultAuthorName: String,
    defaultAuthorUnit: String,
    canPin: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        content: String,
        category: NoticeCategory,
        author: String,
        authorUnit: String,
        isPinned: Boolean,
        saveAsProfile: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(NoticeCategory.GENERAL) }
    var authorName by remember(defaultAuthorName) { mutableStateOf(defaultAuthorName) }
    var authorUnit by remember(defaultAuthorUnit) { mutableStateOf(defaultAuthorUnit) }
    var isPinned by remember { mutableStateOf(false) }
    var saveAsProfile by remember { mutableStateOf(true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val identityChanged = authorName.trim() != defaultAuthorName.trim() ||
        authorUnit.trim() != defaultAuthorUnit.trim()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Campaign,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text("Publish Notice", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Visible to everybody in $societyName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    validationError = null
                },
                label = { Text("Notice Headline / Subject *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notice_title_input")
            )

            Text("Category", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NoticeCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) },
                        modifier = Modifier.testTag("notice_category_${cat.name.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = content,
                onValueChange = {
                    content = it
                    validationError = null
                },
                label = { Text("Detailed Notice Content *") },
                minLines = 3,
                maxLines = 8,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notice_content_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = authorName,
                    onValueChange = {
                        authorName = it
                        validationError = null
                    },
                    label = { Text("Your Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("notice_author_name_input")
                )
                OutlinedTextField(
                    value = authorUnit,
                    onValueChange = {
                        authorUnit = it
                        validationError = null
                    },
                    label = { Text("Flat / Unit *") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("notice_author_unit_input")
                )
            }

            if (!canPin && identityChanged) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = saveAsProfile,
                        onCheckedChange = { saveAsProfile = it },
                        modifier = Modifier.testTag("notice_save_profile_checkbox")
                    )
                    Text(
                        text = "Save as my profile so I can delete this notice later",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (canPin) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pin to Top of Notice Board", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Keep this announcement highlighted at the top",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isPinned,
                        onCheckedChange = { isPinned = it },
                        modifier = Modifier.testTag("notice_pin_switch")
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notice_pin_restricted_info")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Only Committee / Admin members can pin notices to the top.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusOverdueRed,
                    modifier = Modifier.testTag("notice_validation_error")
                )
            }

            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanContent = content.trim()
                    val cleanAuthor = authorName.trim()
                    val cleanUnit = authorUnit.trim()
                    when {
                        cleanTitle.length < 3 ->
                            validationError = "Headline must be at least 3 characters."
                        cleanContent.length < 5 ->
                            validationError = "Notice content must be at least 5 characters."
                        cleanAuthor.length < 2 ->
                            validationError = "Your name must be at least 2 characters."
                        cleanUnit.isEmpty() ->
                            validationError = "Flat / Unit number is required."
                        else -> {
                            onSubmit(
                                cleanTitle,
                                cleanContent,
                                category,
                                cleanAuthor,
                                cleanUnit,
                                canPin && isPinned,
                                !canPin && identityChanged && saveAsProfile
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_notice_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Publish for Everybody", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    containerColor: Color,
    textColor: Color,
    borderColor: Color,
    adaptForDark: Boolean = true,
    onClick: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current && adaptForDark
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isDark) textColor.copy(alpha = 0.2f) else containerColor,
        border = BorderStroke(1.dp, if (isDark) textColor.copy(alpha = 0.5f) else borderColor)
    ) {
        Text(
            text = label,
            color = if (isDark) borderColor else textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
