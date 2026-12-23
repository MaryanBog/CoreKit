package com.lockrion.corekit.tools.password

internal expect fun secureIndex(bound: Int): Int

internal fun generatePassword(length: Int, enabled: List<Boolean>, excludeSimilar: Boolean, randomIndex: (Int) -> Int = ::secureIndex): String {
    require(length in 8..64 && enabled.size == 4 && enabled.any { it })
    val groups = listOf("ABCDEFGHIJKLMNOPQRSTUVWXYZ", "abcdefghijklmnopqrstuvwxyz", "0123456789", "!@#\$%^&*()-_=+[]{}:;,.?")
        .filterIndexed { index, _ -> enabled[index] }
        .map { group -> if (excludeSimilar) group.filterNot { it in "Il1O0o|" } else group }
    val pool = groups.joinToString("")
    val chars = groups.map { it[randomIndex(it.length)] }.toMutableList()
    repeat(length - chars.size) { chars.add(pool[randomIndex(pool.length)]) }
    for (i in chars.lastIndex downTo 1) {
        val j = randomIndex(i + 1)
        val old = chars[i]; chars[i] = chars[j]; chars[j] = old
    }
    return chars.joinToString("")
}
