package com.lockrion.corekit.tools.notes

import kotlin.test.*

class NotepadTest {
    private val text = CoreNote(1, "Title", "Body", updatedAt = 10)
    private val tasks = listOf(ChecklistItem(1, "Milk", true), ChecklistItem(2, "Bread"))
    private val list = CoreNote(2, "Shopping", checklist = tasks, updatedAt = 20)
    private val pinned = CoreNote(3, "Pinned", isPinned = true, updatedAt = 1)
    private val notes = listOf(text, list, pinned)

    @Test fun createNote() = assertEquals(listOf(text), upsertNote(emptyList(), text))
    @Test fun createChecklist() = assertEquals(listOf(list, text), upsertNote(listOf(text), list))
    @Test fun updateNote() = assertEquals(listOf(text.copy(body = "Edited"), list, pinned), upsertNote(notes, text.copy(body = "Edited")))
    @Test fun deleteNote() = assertEquals(listOf(list, pinned), removeNote(notes, 1))
    @Test fun deleteUnknown() = assertEquals(notes, removeNote(notes, 99))
    @Test fun pinnedFirst() = assertEquals(listOf(pinned, list, text), visibleNotes(notes, 0))
    @Test fun newestFirst() = assertEquals(listOf(list, text), visibleNotes(listOf(text, list), 0))
    @Test fun filterText() = assertEquals(listOf(pinned, text), visibleNotes(notes, 1))
    @Test fun filterChecklist() = assertEquals(listOf(list), visibleNotes(notes, 2))
    @Test fun emptyChecklistFilter() = assertEquals(listOf(list.copy(checklist = emptyList())), visibleNotes(listOf(list.copy(checklist = emptyList())), 2))
    @Test fun unpin() = assertEquals(listOf(list, text, pinned.copy(isPinned = false)), visibleNotes(upsertNote(notes, pinned.copy(isPinned = false)), 0))
    @Test fun toggleDone() = assertEquals(listOf(tasks[0], tasks[1].copy(isDone = true)), toggleTask(tasks, 2))
    @Test fun toggleUndone() = assertEquals(listOf(tasks[0].copy(isDone = false), tasks[1]), toggleTask(tasks, 1))
    @Test fun toggleUnknown() = assertEquals(tasks, toggleTask(tasks, 99))
    @Test fun deleteTask() = assertEquals(listOf(tasks[1]), removeTask(tasks, 1))
    @Test fun reorderTask() = assertEquals(tasks.reversed(), moveTaskUp(tasks, 1))
    @Test fun firstTaskCannotMoveUp() = assertEquals(tasks, moveTaskUp(tasks, 0))
    @Test fun invalidTaskIndex() = assertEquals(tasks, moveTaskUp(tasks, 99))
    @Test fun textPreview() = assertEquals("Body", text.previewSnippet())
    @Test fun blankPreview() = assertEquals("...", text.copy(body = "  ").previewSnippet())
    @Test fun checklistPreview() = assertEquals("[1/2] ✓ Milk • ○ Bread", list.previewSnippet())
    @Test fun exportText() = assertEquals("Title\n\nBody", exportNoteText(text.title, text.body, emptyList(), false))
    @Test fun exportChecklist() = assertEquals("Shopping\n\n[x] Milk\n[ ] Bread", exportNoteText(list.title, "ignored", tasks, true))
    @Test fun exportWithoutTitle() = assertEquals("Body", exportNoteText(" ", "Body", emptyList(), false))
    @Test fun exportEmpty() = assertEquals("", exportNoteText("", "", emptyList(), true))
    @Test fun storageRoundTrip() = assertEquals(notes, decodeNotes(encodeNotes(notes)))
    @Test fun storageUnicode() {
        val n = text.copy(title = "Привет 🌍:|", body = "строка\n\t二")
        assertEquals(listOf(n), decodeNotes(encodeNotes(listOf(n))))
    }
    @Test fun storageEmptyChecklist() {
        val n = list.copy(checklist = emptyList())
        assertEquals(listOf(n), decodeNotes(encodeNotes(listOf(n))))
    }
    @Test fun storageEmpty() = assertEquals(emptyList<CoreNote>(), decodeNotes(encodeNotes(emptyList())))
    @Test fun storageMalformed() = assertTrue(decodeNotes("broken").isEmpty())
    @Test fun storageTruncated() = assertTrue(decodeNotes(encodeNotes(notes).dropLast(1)).isEmpty())
    @Test fun storageTrailingData() = assertTrue(decodeNotes(encodeNotes(notes) + "x").isEmpty())
}
