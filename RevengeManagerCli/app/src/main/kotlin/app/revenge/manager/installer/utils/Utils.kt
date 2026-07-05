package app.revenge.manager.installer.utils


inline fun <E> Map<Int, E>.find(predicate: (E) -> Boolean): E? {
    forEach { (_, it) -> if (predicate(it)) return it }
    return null
}

inline fun <E> Map<Int, E>.indexOfLast(predicate: (E) -> Boolean): Int {
    var index = size
    while (index > 0) {
        if (predicate(get(--index) ?: continue)) return index
    }
    return -1
}
