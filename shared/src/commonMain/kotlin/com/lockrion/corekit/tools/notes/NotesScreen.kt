package com.lockrion.corekit.tools.notes
import androidx.compose.ui.text.style.TextDecoration

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lockrion.corekit.ui.theme.CoreKitColors
import corekit.shared.generated.resources.*
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterialApi::class, ExperimentalResourceApi::class)
@Composable
fun NotesScreen(
    notes: List<CoreNote>,
    onSaveNote: (CoreNote) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onBack: () -> Unit
) {
    val accent = CoreKitColors.LimeAccent
    var editingNote by remember { mutableStateOf<CoreNote?>(null) }
    var nextIdCounter by remember { mutableStateOf((notes.maxOfOrNull { it.id } ?: 0L) + 1L) }

    var query by remember { mutableStateOf("") }
    var sortCreated by remember { mutableStateOf(false) }
    val sortedNotes = remember(notes, query, sortCreated) {
        notes.filter { n -> n.title.contains(query, true) || n.body.contains(query, true) || n.checklist.any { it.text.contains(query, true) } }
            .sortedWith(compareByDescending<CoreNote> { it.isPinned }.thenByDescending { if (sortCreated) it.createdAt else it.updatedAt })
    }

    if (editingNote != null) {
        NoteEditorView(
            initialNote = editingNote!!,
            accent = accent,
            onAutoSave = onSaveNote,
            onSave = { saved ->
                onSaveNote(saved)
                editingNote = null
            },
            onDelete = { id ->
                onDeleteNote(id)
                editingNote = null
            },
            onCancel = { editingNote = null }
        )
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CoreKitColors.BgCharcoal)
    ) {
        val isLandscape = maxWidth > maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = if (isLandscape) 8.dp else 10.dp)
        ) {
            // Верхняя панель: в горизонтальном режиме кнопка "+ ЗАМЕТКА" встроена прямо в шапку
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    color = CoreKitColors.CardSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = if (isLandscape) 6.dp else 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(Res.string.btn_back_desk),
                            color = CoreKitColors.TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Text(
                    text = stringResource(Res.string.tool_notes_title),
                    color = accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )

                if (isLandscape) {
                    Surface(
                        onClick = {
                            val id = nextIdCounter++
                            editingNote = CoreNote(id = id, title = "", createdAt = noteTimestamp())
                        },
                        color = accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, accent)
                    ) {
                        Text(
                            text = stringResource(Res.string.notes_new_btn),
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            if (!isLandscape) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.16f))
                        .border(1.5.dp, accent, RoundedCornerShape(12.dp))
                        .clickable {
                            val id = nextIdCounter++
                            editingNote = CoreNote(id = id, title = "", createdAt = noteTimestamp())
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(Res.string.notes_new_btn),
                        color = accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(query, { query = it }, singleLine = true,
                placeholder = { Text(stringResource(Res.string.notes_search)) }, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = { sortCreated = !sortCreated }) {
                Text(stringResource(if (sortCreated) Res.string.notes_sort_created else Res.string.notes_sort_updated), color = accent)
            }
            if (sortedNotes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(if (query.isBlank()) Res.string.notes_empty else Res.string.notes_no_results),
                        color = CoreKitColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(if (isLandscape) 2 else 1),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    gridItems(sortedNotes, key = { it.id }) { note ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CoreKitColors.CardSurface)
                                .border(
                                    width = if (note.isPinned) 1.5.dp else 1.dp,
                                    color = if (note.isPinned) accent.copy(alpha = 0.8f) else CoreKitColors.BorderMuted,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { editingNote = note }
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = note.title.ifBlank { stringResource(Res.string.preview_note_title) },
                                    color = CoreKitColors.TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (note.isPinned) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(Res.string.notes_pinned),
                                        color = accent,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = note.previewSnippet(),
                                color = CoreKitColors.TextSecondary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class, ExperimentalResourceApi::class)
@Composable
private fun NoteEditorView(
    initialNote: CoreNote,
    accent: Color,
    onAutoSave: (CoreNote) -> Unit,
    onSave: (CoreNote) -> Unit,
    onDelete: (Long) -> Unit,
    onCancel: () -> Unit
) {
    var title by remember { mutableStateOf(initialNote.title) }
    var body by remember { mutableStateOf(initialNote.body) }
    var isPinned by remember { mutableStateOf(initialNote.isPinned) }
    var isChecklistMode by remember { mutableStateOf(initialNote.isChecklist) }
    var checklist by remember { mutableStateOf(initialNote.checklist) }
    var newTaskText by remember { mutableStateOf("") }
    var taskIdCounter by remember { mutableStateOf((checklist.maxOfOrNull { it.id } ?: 0L) + 1L) }

    val clipboard = LocalClipboardManager.current
    var confirmDelete by remember { mutableStateOf(false) }
    var lastSaved by remember { mutableStateOf(initialNote) }
    fun draft(): CoreNote = initialNote.copy(title = title.trim(), body = body, checklist = checklist, isPinned = isPinned, isChecklist = isChecklistMode, updatedAt = lastSaved.updatedAt)
    fun saveDraft(): CoreNote {
        val current = draft()
        if (current != lastSaved) {
            lastSaved = current.copy(updatedAt = noteTimestamp())
            onAutoSave(lastSaved)
        }
        return lastSaved
    }
    LaunchedEffect(title, body, checklist, isPinned, isChecklistMode) { saveDraft() }
    val exportText = listOf(title, if (isChecklistMode) checklist.joinToString("\n") { (if (it.isDone) "[x] " else "[ ] ") + it.text } else body).filter { it.isNotBlank() }.joinToString("\n\n")
    if (confirmDelete) AlertDialog(onDismissRequest = { confirmDelete = false },
        title = { Text(stringResource(Res.string.notes_delete_confirm)) },
        confirmButton = { TextButton(onClick = { confirmDelete = false; onDelete(initialNote.id) }) { Text(stringResource(Res.string.notes_delete)) } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(Res.string.notes_cancel)) } })

    val fieldColors = TextFieldDefaults.outlinedTextFieldColors(
        textColor = CoreKitColors.TextPrimary,
        cursorColor = accent,
        focusedBorderColor = accent,
        unfocusedBorderColor = CoreKitColors.BorderMuted,
        backgroundColor = CoreKitColors.CardSurface
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CoreKitColors.BgCharcoal)
    ) {
        val isLandscape = maxWidth > maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = if (isLandscape) 8.dp else 10.dp)
        ) {
            // Панель редактора
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { saveDraft(); onCancel() },
                    color = CoreKitColors.CardSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CoreKitColors.BorderMuted)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Cancel",
                            tint = CoreKitColors.TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { isPinned = !isPinned },
                        color = if (isPinned) accent.copy(alpha = 0.18f) else CoreKitColors.CardSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (isPinned) accent else CoreKitColors.BorderMuted)
                    ) {
                        Text(
                            text = if (isPinned) stringResource(Res.string.notes_pinned) else stringResource(Res.string.notes_pin),
                            color = if (isPinned) accent else CoreKitColors.TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }

                    Surface(
                        onClick = { confirmDelete = true },
                        color = Color(0xFF1E1316),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFFF5252).copy(alpha = 0.5f))
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = Color(0xFFFF6E6E),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            onSave(saveDraft())
                        },
                        color = accent,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.notes_save),
                            color = CoreKitColors.BgCharcoal,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Row {
                TextButton(onClick = { clipboard.setText(AnnotatedString(exportText)) }) { Text(stringResource(Res.string.notes_copy), color = accent) }
                TextButton(onClick = { shareNoteText(exportText) }) { Text(stringResource(Res.string.notes_share), color = accent) }
            }
            Spacer(modifier = Modifier.height(10.dp))

            if (isLandscape) {
                // Горизонтальный редактор: слева заголовок + тип заметки, справа сам текст/список
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(0.4f).fillMaxHeight()) {
                        ModeSelectorRow(isChecklistMode, accent) { isChecklistMode = it }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            placeholder = { Text(stringResource(Res.string.notes_title_hint), color = CoreKitColors.TextSecondary) },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            textStyle = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Column(modifier = Modifier.weight(0.6f).fillMaxHeight()) {
                        NoteBodyOrChecklist(
                            isChecklistMode = isChecklistMode,
                            body = body,
                            onBodyChange = { body = it },
                            checklist = checklist,
                            onChecklistChange = { checklist = it },
                            newTaskText = newTaskText,
                            onNewTaskTextChange = { newTaskText = it },
                            onAddTask = {
                                if (newTaskText.isNotBlank()) {
                                    checklist = checklist + ChecklistItem(id = taskIdCounter++, text = newTaskText.trim())
                                    newTaskText = ""
                                }
                            },
                            accent = accent,
                            fieldColors = fieldColors
                        )
                    }
                }
            } else {
                ModeSelectorRow(isChecklistMode, accent) { isChecklistMode = it }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text(stringResource(Res.string.notes_title_hint), color = CoreKitColors.TextSecondary) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    textStyle = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                NoteBodyOrChecklist(
                    isChecklistMode = isChecklistMode,
                    body = body,
                    onBodyChange = { body = it },
                    checklist = checklist,
                    onChecklistChange = { checklist = it },
                    newTaskText = newTaskText,
                    onNewTaskTextChange = { newTaskText = it },
                    onAddTask = {
                        if (newTaskText.isNotBlank()) {
                            checklist = checklist + ChecklistItem(id = taskIdCounter++, text = newTaskText.trim())
                            newTaskText = ""
                        }
                    },
                    accent = accent,
                    fieldColors = fieldColors
                )
            }
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun ModeSelectorRow(
    isChecklistMode: Boolean,
    accent: Color,
    onSelect: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CoreKitColors.CardSurface)
            .border(1.dp, CoreKitColors.BorderMuted, RoundedCornerShape(10.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        listOf(
            false to stringResource(Res.string.notes_mode_text),
            true to stringResource(Res.string.notes_mode_list)
        ).forEach { (mode, label) ->
            val active = isChecklistMode == mode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (active) accent.copy(alpha = 0.18f) else Color.Transparent)
                    .clickable { onSelect(mode) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (active) accent else CoreKitColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun ColumnScope.NoteBodyOrChecklist(
    isChecklistMode: Boolean,
    body: String,
    onBodyChange: (String) -> Unit,
    checklist: List<ChecklistItem>,
    onChecklistChange: (List<ChecklistItem>) -> Unit,
    newTaskText: String,
    onNewTaskTextChange: (String) -> Unit,
    onAddTask: () -> Unit,
    accent: Color,
    fieldColors: TextFieldColors
) {
    if (!isChecklistMode) {
        OutlinedTextField(
            value = body,
            onValueChange = onBodyChange,
            placeholder = { Text(stringResource(Res.string.notes_body_hint), color = CoreKitColors.TextSecondary) },
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp),
            textStyle = TextStyle(fontSize = 14.sp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newTaskText,
                onValueChange = onNewTaskTextChange,
                placeholder = { Text(stringResource(Res.string.notes_add_task_hint), color = CoreKitColors.TextSecondary) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent)
                    .clickable(onClick = onAddTask),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = CoreKitColors.BgCharcoal)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(checklist, key = { it.id }) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CoreKitColors.CardSurface)
                        .border(1.dp, CoreKitColors.BorderMuted, RoundedCornerShape(10.dp))
                        .clickable {
                            onChecklistChange(
                                checklist.map { if (it.id == item.id) it.copy(isDone = !it.isDone) else it }
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (item.isDone) accent else Color.Transparent)
                            .border(1.5.dp, accent, RoundedCornerShape(5.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.isDone) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = CoreKitColors.BgCharcoal, modifier = Modifier.size(14.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = item.text,
                        color = if (item.isDone) CoreKitColors.TextSecondary else CoreKitColors.TextPrimary,
                        fontSize = 14.sp,
                        textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None,
                        modifier = Modifier.weight(1f)
                    )
                    val index = checklist.indexOf(item)
                    TextButton(enabled = index > 0, onClick = {
                        onChecklistChange(checklist.toMutableList().apply { add(index - 1, removeAt(index)) })
                    }, contentPadding = PaddingValues(0.dp), modifier = Modifier.width(36.dp)) { Text("↑", color = accent) }
                    IconButton(onClick = { onChecklistChange(checklist.filterNot { it.id == item.id }) }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Delete, stringResource(Res.string.notes_delete), tint = accent)
                    }
                }
            }
        }
    }
}
