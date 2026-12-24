package com.lockrion.corekit.tools.notes
import androidx.compose.ui.text.style.TextDecoration

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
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

    var filter by remember { mutableStateOf(0) }
    var grid by remember { mutableStateOf(false) }
    val sortedNotes = remember(notes, filter) {
        visibleNotes(notes, filter)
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
            Box(Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Surface(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart),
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
                    modifier = Modifier.align(Alignment.Center),
                    color = accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
                IconButton(onClick = { grid = !grid }, modifier = Modifier.align(Alignment.CenterEnd)) {
                    val description = stringResource(if (grid) Res.string.core_list_view else Res.string.core_grid_view)
                    if (grid) {
                        Icon(Icons.Default.List, contentDescription = description, tint = accent)
                    } else {
                        Canvas(Modifier.size(22.dp).then(Modifier.semantics { contentDescription = description })) {
                            val cell = size.width * 0.42f
                            for (row in 0..1) for (col in 0..1) {
                                drawRect(accent, Offset(col * size.width * 0.58f, row * size.height * 0.58f), Size(cell, cell))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(false, true).forEach { checklist ->
                    Surface(onClick = { editingNote = CoreNote(id = nextIdCounter++, title = "", createdAt = noteTimestamp(), isChecklist = checklist) }, modifier = Modifier.weight(1f), color = accent.copy(alpha = 0.12f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, accent)) {
                        Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (checklist) Icons.Default.Check else Icons.Default.Add, null, tint = accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(if (checklist) Res.string.core_new_checklist else Res.string.notes_new_btn), color = accent, fontSize = 13.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(Res.string.core_all, Res.string.core_notes, Res.string.core_checklists).forEachIndexed { index, res ->
                    Surface(onClick = { filter = index }, modifier = Modifier.weight(1f), color = if (filter == index) accent else CoreKitColors.CardSurface, shape = RoundedCornerShape(8.dp)) {
                        Text(stringResource(res), modifier = Modifier.padding(8.dp), color = if (filter == index) CoreKitColors.BgCharcoal else accent, fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (sortedNotes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = accent.copy(alpha = 0.45f), modifier = Modifier.size(48.dp))
                        Text(stringResource(if (filter == 2) Res.string.notes_empty_checklists else Res.string.notes_empty), color = CoreKitColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text(stringResource(Res.string.notes_empty_hint), color = CoreKitColors.TextSecondary, fontSize = 13.sp)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(if (grid) 2 else 1),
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
                                TextButton(onClick = { onSaveNote(note.copy(isPinned = !note.isPinned)) }, contentPadding = PaddingValues(2.dp)) { Text(if (note.isPinned) "★" else "☆", color = accent) }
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
                            if (note.isChecklist && note.checklist.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(progress = note.checklist.count { it.isDone }.toFloat() / note.checklist.size, modifier = Modifier.fillMaxWidth(), color = accent, backgroundColor = accent.copy(alpha = 0.15f))
                            }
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
    val exportText = exportNoteText(title, body, checklist, isChecklistMode)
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
                                toggleTask(checklist, item.id)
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
                        onChecklistChange(moveTaskUp(checklist, index))
                    }, contentPadding = PaddingValues(0.dp), modifier = Modifier.width(36.dp)) { Text("↑", color = accent) }
                    IconButton(onClick = { onChecklistChange(removeTask(checklist, item.id)) }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Delete, stringResource(Res.string.notes_delete), tint = accent)
                    }
                }
            }
        }
    }
}
