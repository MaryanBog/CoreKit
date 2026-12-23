package com.lockrion.corekit.tools.notes

import com.lockrion.corekit.hub.readDeskSetting
import com.lockrion.corekit.hub.writeDeskSetting

// Length-prefixed fields preserve arbitrary Unicode, tabs and newlines.
internal fun encodeNotes(notes: List<CoreNote>): String = buildString {
    fun field(value: String) { append(value.length); append(':'); append(value) }
    field(notes.size.toString())
    notes.forEach { n ->
        listOf(n.id.toString(), n.title, n.body, n.isPinned.toString(), n.createdAt.toString(), n.updatedAt.toString(), n.isChecklist.toString(), n.checklist.size.toString()).forEach { field(it) }
        n.checklist.forEach { field(it.id.toString()); field(it.text); field(it.isDone.toString()) }
    }
}
internal fun decodeNotes(raw: String): List<CoreNote> = runCatching {
    var pos = 0
    fun field(): String {
        val colon = raw.indexOf(':', pos)
        require(colon >= pos)
        val size = raw.substring(pos, colon).toInt()
        pos = colon + 1
        require(size >= 0 && size <= raw.length - pos)
        return raw.substring(pos, pos + size).also { pos += size }
    }
    fun count(): Int = field().toInt().also { require(it in 0..raw.length) }
    List(count()) {
        val id = field().toLong(); val title = field(); val body = field(); val pinned = field().toBoolean()
        val created = field().toLong(); val updated = field().toLong(); val mode = field().toBoolean()
        val items = List(count()) { ChecklistItem(field().toLong(), field(), field().toBoolean()) }
        CoreNote(id, title, body, items, pinned, created, updated, mode)
    }.also { require(pos == raw.length) }
}.getOrDefault(emptyList())

fun loadNotes(): List<CoreNote> = readDeskSetting("notesV1")?.let(::decodeNotes).orEmpty()
fun saveNotes(notes: List<CoreNote>) = writeDeskSetting("notesV1", encodeNotes(notes))
expect fun noteTimestamp(): Long
expect fun shareNoteText(text: String)
