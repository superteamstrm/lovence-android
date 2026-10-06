package com.aleksekhhin.lovence.domain.clarity

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** PRD: quiz answers live for the session only; the free-text answer is never stored with them. */
class ClaritySession {
    private val _answers = MutableStateFlow<List<Set<Int>>?>(null)
    val answers = _answers.asStateFlow()
    fun set(answers: List<Set<Int>>) { _answers.value = answers.take(8) + listOf(emptySet()) }   // drop Q9 free text
    fun clear() { _answers.value = null }
}
