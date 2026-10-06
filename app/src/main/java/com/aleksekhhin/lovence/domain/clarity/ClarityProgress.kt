package com.aleksekhhin.lovence.domain.clarity

import com.aleksekhhin.lovence.data.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Everything the 14 days store: answers by field, mood per day (1 low … 5 high), the Day 6 commitments, finished days. */
@Serializable
data class ClarityState(
    val answers: Map<String, List<String>> = emptyMap(),
    val moods: Map<Int, Int> = emptyMap(),
    val commitments: List<Pair<String, String>> = emptyList(),
    val doneDays: Set<Int> = emptySet(),
) {
    /** Days run in order: the first unfinished one. */
    val currentDay: Int get() = (1..14).firstOrNull { it !in doneDays } ?: 14
    val isFinished get() = doneDays.size >= 14
}

interface ClarityProgress {
    val state: StateFlow<ClarityState>
    fun answer(field: String, optionIds: List<String>)
    fun mood(day: Int, value: Int)
    fun commitments(rows: List<Pair<String, String>>)
    fun markDone(day: Int)
    fun reset()
}

class ClarityProgressImpl(private val prefs: PreferencesRepository) : ClarityProgress {
    private val json = Json { ignoreUnknownKeys = true; allowStructuredMapKeys = true }
    private val _state = MutableStateFlow(prefs.clarityJson()?.let { runCatching { json.decodeFromString<ClarityState>(it) }.getOrNull() } ?: ClarityState())
    override val state = _state.asStateFlow()

    private fun edit(f: (ClarityState) -> ClarityState) { _state.update(f); prefs.setClarityJson(json.encodeToString(_state.value)) }
    override fun answer(field: String, optionIds: List<String>) = edit { it.copy(answers = it.answers + (field to optionIds)) }
    override fun mood(day: Int, value: Int) = edit { it.copy(moods = it.moods + (day to value)) }
    override fun commitments(rows: List<Pair<String, String>>) = edit { it.copy(commitments = rows) }
    override fun markDone(day: Int) = edit { it.copy(doneDays = it.doneDays + day) }
    override fun reset() = edit { ClarityState() }
}
