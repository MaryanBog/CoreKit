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
