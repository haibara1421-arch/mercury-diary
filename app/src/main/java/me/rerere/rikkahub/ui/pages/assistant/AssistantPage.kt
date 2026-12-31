package me.rerere.rikkahub.ui.pages.assistant

import me.rerere.hugeicons.HugeIcons
import me.rerere.hugeicons.stroke.Add01
import me.rerere.hugeicons.stroke.Search01
import me.rerere.hugeicons.stroke.Cancel01
import me.rerere.hugeicons.stroke.Tick01
import me.rerere.hugeicons.stroke.Settings03
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEach
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.rerere.rikkahub.R
import me.rerere.rikkahub.Screen
import me.rerere.rikkahub.data.datastore.DEFAULT_ASSISTANTS_IDS
import me.rerere.rikkahub.data.datastore.Settings
import me.rerere.rikkahub.data.model.Assistant
import me.rerere.rikkahub.data.model.MemoryFile
import me.rerere.rikkahub.ui.components.ui.Tag
import me.rerere.rikkahub.ui.components.ui.TagType
import me.rerere.rikkahub.ui.components.ui.UIAvatar
import me.rerere.rikkahub.ui.components.ui.longPressReorder
import me.rerere.rikkahub.ui.context.LocalNavController
import me.rerere.rikkahub.ui.hooks.EditState
import me.rerere.rikkahub.ui.hooks.EditStateContent
import me.rerere.rikkahub.ui.hooks.heroAnimation
import me.rerere.rikkahub.ui.hooks.useEditState
import me.rerere.rikkahub.ui.hooks.readBooleanPreference
import me.rerere.rikkahub.ui.theme.CustomColors
import me.rerere.rikkahub.ui.theme.mercury.LocalMercuryColors
import me.rerere.rikkahub.utils.navigateToChatPage
import me.rerere.rikkahub.ui.pages.assistant.detail.AssistantImporter
import me.rerere.ui.components.RikkaConfirmDialog
import org.koin.androidx.compose.koinViewModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import kotlin.uuid.Uuid

@Composable
fun AssistantPage(vm: AssistantVM = koinViewModel()) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val createState = useEditState<Assistant> {
        vm.addAssistant(it)
    }
    val navController = LocalNavController.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val mercuryColors = LocalMercuryColors.current
    val roleColors = mercuryColors?.roles

    var searchQuery by remember { mutableStateOf("") }
    var selectedTagIds by remember { mutableStateOf(emptySet<Uuid>()) }
    var deleteTarget by remember { mutableStateOf<Assistant?>(null) }
    var cloneTarget by remember { mutableStateOf<Assistant?>(null) }
    var cloneWithMemories by remember { mutableStateOf(false) }

    val filteredAssistants = remember(settings.assistants, selectedTagIds, searchQuery) {
        settings.assistants.filter { assistant ->
            val matchesSearch = searchQuery.isBlank() ||
                assistant.name.contains(searchQuery, ignoreCase = true)
            val matchesTags = selectedTagIds.isEmpty() ||
                assistant.tags.any { tagId -> tagId in selectedTagIds }
            matchesSearch && matchesTags
        }
    }

    val pageBackground = roleColors?.listBackground
        ?: MaterialTheme.colorScheme.background
    val titleColor = roleColors?.nameContent
        ?: MaterialTheme.colorScheme.onSurface
    val backIconColor = roleColors?.normalIcon
        ?: MaterialTheme.colorScheme.onSurfaceVariant
    val addIconColor = roleColors?.addIcon
        ?: MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBackground)
            .statusBarsPadding(),
    ) {
        // ── Custom top bar ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    painter = painterResource(R.drawable.mercury_roles_back),
                    contentDescription = "返回",
                    modifier = Modifier.size(22.dp),
                    tint = backIconColor,
                )
            }

            Text(
                text = stringResource(R.string.mercury_role_list_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
                modifier = Modifier.weight(1f),
            )

            IconButton(onClick = { createState.open(Assistant()) }) {
                Icon(
                    painter = painterResource(R.drawable.mercury_roles_add),
                    contentDescription = stringResource(R.string.assistant_page_add),
                    modifier = Modifier.size(22.dp),
                    tint = addIconColor,
                )
            }
        }

        // ── Search bar ──
        val searchBg = roleColors?.searchBackground
            ?: MaterialTheme.colorScheme.surfaceBright
        val searchHint = roleColors?.searchHint
            ?: MaterialTheme.colorScheme.onSurfaceVariant

        BasicTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = titleColor, fontSize = 15.sp, lineHeight = 20.sp,
            ),
            cursorBrush = SolidColor(titleColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(CircleShape)
                .background(searchBg),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .padding(start = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.mercury_roles_search),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = searchHint,
                    )
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier.weight(1f).padding(vertical = 6.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.mercury_role_list_search),
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 15.sp,
                                lineHeight = 20.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = searchHint,
                            )
                        }
                        innerTextField()
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(44.dp),
                        ) {
                            Icon(
                                HugeIcons.Cancel01,
                                contentDescription = stringResource(R.string.mercury_role_list_clear),
                                tint = searchHint,
                            )
                        }
                    } else {
                        Spacer(Modifier.width(16.dp))
                    }
                }
            },
        )

        // ── Tags filter ──
        AssistantTagsFilterRow(
            settings = settings,
            vm = vm,
            selectedTagIds = selectedTagIds,
            onUpdateSelectedTagIds = { ids ->
                selectedTagIds = ids
            }
        )

        Spacer(Modifier.height(20.dp))

        // ── Assistant list ──
        val lazyListState = rememberLazyListState()
        val isFiltering = selectedTagIds.isNotEmpty() || searchQuery.isNotBlank()
        val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
            if (!isFiltering) {
                val newAssistants = settings.assistants.toMutableList().apply {
                    add(to.index, removeAt(from.index))
                }
                vm.updateSettings { it.copy(assistants = newAssistants) }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            state = lazyListState,
        ) {
            items(filteredAssistants, key = { assistant -> assistant.id }) { assistant ->
                ReorderableItem(
                    state = reorderableState,
                    key = assistant.id,
                ) { isDragging ->
                    val memories by vm.getMemories(assistant).collectAsStateWithLifecycle(
                        initialValue = emptyList(),
                    )
                    AssistantItem(
                        assistant = assistant,
                        settings = settings,
                        memories = memories,
                        isCurrentAssistant = settings.assistantId == assistant.id,
                        roleColors = roleColors,
                        onSelect = {
                            scope.launch {
                                val chatId = vm.selectAssistant(
                                    assistant,
                                    context.readBooleanPreference("create_new_conversation_on_start", true)
                                )
                                navigateToChatPage(navigator = navController, chatId = chatId)
                            }
                        },
                        onEdit = {
                            navController.navigate(Screen.AssistantDetail(id = assistant.id.toString()))
                        },
                        onCopy = {
                            if (!assistant.useGlobalMemory && memories.isNotEmpty()) {
                                cloneWithMemories = false
                                cloneTarget = assistant
                            } else {
                                vm.copyAssistant(assistant)
                            }
                        },
                        onDelete = {
                            deleteTarget = assistant
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .then(longPressReorder(isDragging, enabled = !isFiltering))
                    )
                }
            }
        }
    }

    AssistantCreationSheet(createState)

    RikkaConfirmDialog(
        show = deleteTarget != null,
        title = stringResource(R.string.assistant_page_delete),
        confirmText = stringResource(R.string.delete),
        dismissText = stringResource(R.string.cancel),
        onConfirm = {
            deleteTarget?.let { vm.removeAssistant(it) }
            deleteTarget = null
        },
        onDismiss = { deleteTarget = null },
    ) {
        Text(stringResource(R.string.assistant_page_delete_dialog_text))
    }

    RikkaConfirmDialog(
        show = cloneTarget != null,
        title = stringResource(R.string.assistant_page_clone),
        confirmText = stringResource(R.string.confirm),
        dismissText = stringResource(R.string.cancel),
        onConfirm = {
            cloneTarget?.let { vm.copyAssistant(it, copyMemories = cloneWithMemories) }
            cloneTarget = null
        },
        onDismiss = { cloneTarget = null },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = cloneWithMemories,
                    role = Role.Checkbox,
                    onValueChange = { cloneWithMemories = it },
                ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = cloneWithMemories, onCheckedChange = null)
            Text(stringResource(R.string.assistant_page_clone_with_memories))
        }
    }
}

// ──────────────────────────────────────────────
// Tags filter row (unchanged logic)
// ──────────────────────────────────────────────

@Composable
private fun AssistantTagsFilterRow(
    settings: Settings,
    vm: AssistantVM,
    selectedTagIds: Set<Uuid>,
    onUpdateSelectedTagIds: (Set<Uuid>) -> Unit
) {
    if (settings.assistantTags.isNotEmpty()) {
        val tagsListState = rememberLazyListState()
        val tagsReorderableState = rememberReorderableLazyListState(tagsListState) { from, to ->
            val newTags = settings.assistantTags.toMutableList().apply {
                add(to.index, removeAt(from.index))
            }
            vm.updateSettings { it.copy(assistantTags = newTags) }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            state = tagsListState
        ) {
            items(items = settings.assistantTags, key = { tag -> tag.id }) { tag ->
                ReorderableItem(
                    state = tagsReorderableState, key = tag.id
                ) { isDragging ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            onClick = {
                                onUpdateSelectedTagIds(
                                    if (tag.id in selectedTagIds) {
                                        selectedTagIds - tag.id
                                    } else {
                                        selectedTagIds + tag.id
                                    }
                                )
                            },
                            label = {
                                Text(tag.name)
                            },
                            selected = tag.id in selectedTagIds,
                            leadingIcon = if (tag.id in selectedTagIds) {
                                {
                                    Icon(
                                        imageVector = HugeIcons.Tick01,
                                        contentDescription = null,
                                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                                    )
                                }
                            } else null,
                            shape = CircleShape,
                            modifier = longPressReorder(isDragging)
                        )
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Creation sheet (unchanged)
// ──────────────────────────────────────────────

@Composable
private fun AssistantCreationSheet(
    state: EditState<Assistant>,
) {
    val roleColors = LocalMercuryColors.current?.roles
    val sheetBg = Color(0xFFFFFDFB)
    val titleColor = roleColors?.nameContent ?: Color(0xFF584A4F)
    val hintColor = roleColors?.searchHint ?: Color(0xFF91898B)
    val inputBg = roleColors?.searchBackground ?: Color(0xFFF0EBE9)
    val accentColor = roleColors?.addIcon ?: Color(0xFFAC7181)
    val importIconColor = Color(0xFFA36E7D)
    val importTextColor = titleColor
    val importFormatColor = Color(0xFF827377)
    val borderColor = Color(0xFFDFD6D3)
    val cancelColor = Color(0xFF925E6C)
    val saveColor = Color(0xFF9D6877)

    state.EditStateContent { assistant, update ->
        ModalBottomSheet(
            onDismissRequest = {
                state.dismiss()
            },
            sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
            dragHandle = {
                // Custom drag handle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 22.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFFDED6D3)),
                    )
                }
            },
            sheetGesturesEnabled = true,
            containerColor = sheetBg,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            scrimColor = Color(0xFF30262B).copy(alpha = 0.32f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 22.dp)
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
                // Title
                Text(
                    text = stringResource(R.string.assistant_page_add),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                )

                Spacer(Modifier.height(18.dp))

                // Name input - warm gray capsule
                var isFocused by remember { mutableStateOf(false) }
                BasicTextField(
                    value = assistant.name,
                    onValueChange = {
                        update(assistant.copy(name = it))
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 16.sp,
                        color = titleColor,
                    ),
                    cursorBrush = SolidColor(accentColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(inputBg)
                        .then(
                            if (isFocused) Modifier.border(1.dp, accentColor, RoundedCornerShape(16.dp))
                            else Modifier
                        )
                        .padding(horizontal = 16.dp)
                        .onFocusChanged { isFocused = it.isFocused },
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (assistant.name.isBlank()) {
                                Text(
                                    text = stringResource(R.string.assistant_page_name),
                                    fontSize = 16.sp,
                                    color = hintColor,
                                )
                            }
                            innerTextField()
                        }
                    },
                )

                Spacer(Modifier.height(16.dp))

                // Import buttons
                AssistantImporter(
                    onUpdate = {
                        update(it)
                        state.confirm()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(24.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                ) {
                    TextButton(
                        onClick = { state.dismiss() },
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    ) {
                        Text(
                            stringResource(R.string.assistant_page_cancel),
                            fontSize = 14.sp,
                            color = cancelColor,
                        )
                    }
                    Button(
                        onClick = { state.confirm() },
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = saveColor,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(22.dp),
                    ) {
                        Text(
                            stringResource(R.string.assistant_page_save),
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Assistant list item
// ──────────────────────────────────────────────

@Composable
private fun AssistantItem(
    assistant: Assistant,
    settings: Settings,
    modifier: Modifier = Modifier,
    memories: List<MemoryFile>,
    isCurrentAssistant: Boolean = false,
    roleColors: me.rerere.rikkahub.ui.theme.mercury.MercuryRoleColors?,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
) {
    val bgColor = if (isCurrentAssistant) {
        roleColors?.selectedBackground
            ?: MaterialTheme.colorScheme.secondaryContainer
    } else {
        Color.Transparent
    }
    val nameColor = roleColors?.nameContent
        ?: MaterialTheme.colorScheme.onSurface
    val iconColor = roleColors?.normalIcon
        ?: MaterialTheme.colorScheme.onSurfaceVariant
    val nameWeight = if (isCurrentAssistant) FontWeight.Medium else FontWeight.Normal

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .padding(start = 12.dp, top = 8.dp, end = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Avatar — tap to open profile (for now: edit)
        UIAvatar(
            name = assistant.name.ifBlank { stringResource(R.string.assistant_page_default_assistant) },
            value = assistant.avatar,
            modifier = Modifier
                .size(40.dp)
                .heroAnimation("assistant_${assistant.id}")
                .clickable { onEdit() }
        )

        // Name area — tap to switch conversation
        Text(
            text = assistant.name.ifBlank { stringResource(R.string.assistant_page_default_assistant) },
            fontSize = 16.sp,
            fontWeight = nameWeight,
            color = nameColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onSelect() },
        )

        // A single visible control. Keep the existing confirmation callbacks.
        var showActions by remember(assistant.id) { mutableStateOf(false) }
        Box {
            IconButton(
                onClick = { showActions = true },
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.mercury_roles_more),
                    contentDescription = stringResource(R.string.mercury_role_list_actions),
                    modifier = Modifier.size(22.dp),
                    tint = iconColor,
                )
            }
            DropdownMenu(
                expanded = showActions,
                onDismissRequest = { showActions = false },
                shape = RoundedCornerShape(14.dp),
                containerColor = Color(0xFFFFFDFB),
                shadowElevation = 4.dp,
                tonalElevation = 0.dp,
            ) {
                val menuTextColor = roleColors?.nameContent ?: Color(0xFF584A4F)
                val disabledColor = Color(0xFFB5ABAD)
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.mercury_role_menu_config), fontSize = 14.sp, color = menuTextColor) },
                    onClick = { showActions = false; onEdit() },
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    modifier = Modifier.width(140.dp),
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.mercury_role_menu_copy), fontSize = 14.sp, color = menuTextColor) },
                    onClick = { showActions = false; onCopy() },
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    modifier = Modifier.width(140.dp),
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            stringResource(R.string.mercury_role_menu_delete),
                            fontSize = 14.sp,
                            color = if (assistant.id in DEFAULT_ASSISTANTS_IDS) {
                                disabledColor
                            } else MaterialTheme.colorScheme.error,
                        )
                    },
                    enabled = assistant.id !in DEFAULT_ASSISTANTS_IDS,
                    onClick = { showActions = false; onDelete() },
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    modifier = Modifier.width(140.dp),
                )
            }
        }
    }
}
