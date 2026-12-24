package com.lockrion.corekit.tools.notes

data class ChecklistItem(
    val id: Long,
    val text: String,
    val isDone: Boolean = false
)

data class CoreNote(
    val id: Long,
    val title: String,
    val body: String = "",
    val checklist: List<ChecklistItem> = emptyList(),
    val isPinned: Boolean = false,
    val createdAt: Long = id,
    val updatedAt: Long = createdAt,
    val isChecklist: Boolean = checklist.isNotEmpty()
) {
    fun previewSnippet(): String {
        return if (isChecklist) {
            val doneCount = checklist.count { it.isDone }
            val itemsPreview = checklist.take(2).joinToString(" • ") {
                (if (it.isDone) "✓ " else "○ ") + it.text
            }
            "[$doneCount/${checklist.size}] $itemsPreview"
        } else {
            body.trim().ifEmpty { "..." }
        }
    }
}

internal fun visibleNotes(notes: List<CoreNote>, filter: Int): List<CoreNote> =
    notes.filter { filter == 0 || (filter == 2) == it.isChecklist }
        .sortedWith(compareByDescending<CoreNote> { it.isPinned }.thenByDescending { it.updatedAt })

internal fun exportNoteText(title: String, body: String, checklist: List<ChecklistItem>, isChecklist: Boolean): String =
    listOf(title, if (isChecklist) checklist.joinToString("\n") { (if (it.isDone) "[x] " else "[ ] ") + it.text } else body)
        .filter { it.isNotBlank() }.joinToString("\n\n")

internal fun upsertNote(notes: List<CoreNote>, saved: CoreNote): List<CoreNote> =
    if (notes.any { it.id == saved.id }) notes.map { if (it.id == saved.id) saved else it } else listOf(saved) + notes

internal fun removeNote(notes: List<CoreNote>, id: Long): List<CoreNote> = notes.filterNot { it.id == id }

internal fun toggleTask(items: List<ChecklistItem>, id: Long): List<ChecklistItem> =
    items.map { if (it.id == id) it.copy(isDone = !it.isDone) else it }

internal fun removeTask(items: List<ChecklistItem>, id: Long): List<ChecklistItem> = items.filterNot { it.id == id }

internal fun moveTaskUp(items: List<ChecklistItem>, index: Int): List<ChecklistItem> =
    if (index in 1 until items.size) items.toMutableList().apply { add(index - 1, removeAt(index)) } else items
