package com.contextos.app.context

import com.contextos.app.model.ContextFeatures

class ContextHistoryStore(private val maxCapacity: Int = 30) {

    private val history = ArrayDeque<ContextFeatures>(maxCapacity)

    @Synchronized
    fun add(features: ContextFeatures) {
        if (history.size >= maxCapacity) {
            history.removeFirst()
        }
        history.addLast(features)
    }

    @Synchronized
    fun recent(n: Int = maxCapacity): List<ContextFeatures> {
        if (n <= 0 || history.isEmpty()) return emptyList()
        return history.takeLast(n.coerceAtMost(history.size))
    }

    @Synchronized
    fun clear() {
        history.clear()
    }
}
