// Bilal · بلال. Source-available for non-commercial use only. See LICENSE and NOTICE.md. Keep this notice.
// Copyright (c) Oman Creative Studio. Commercial use, ads, resale and republishing need written permission.
package com.pilotothegreat.deencompanion.core.quran

/** What the player does when an ayah finishes. */
sealed interface PlaybackStep {
    /** Let the player carry on to the next ayah. */
    data object Advance : PlaybackStep

    /** Go back to this position in the current surah (0-based). */
    data class SeekTo(val index: Int) : PlaybackStep

    /** Load the next surah and keep reciting. */
    data object NextSurah : PlaybackStep

    /** Nothing left to play. */
    data object Stop : PlaybackStep
}

/**
 * The repeat rules, kept free of the player so they can be reasoned about and tested. A count of
 * zero or less repeats without limit, which is what memorisation usually wants.
 */
object RepeatPlan {

    /**
     * @param finished 0-based index of the ayah that just ended.
     * @param lastIndex 0-based index of the last ayah of the surah.
     * @param repeatsDone how many times the current unit has already repeated.
     * @param range the ayahs RANGE repeats over, 0-based and inclusive.
     */
    fun onAyahFinished(
        finished: Int,
        lastIndex: Int,
        mode: RepeatMode,
        repeatCount: Int,
        repeatsDone: Int,
        range: IntRange,
        continueToNextSurah: Boolean,
    ): PlaybackStep {
        val more = repeatCount <= 0 || repeatsDone + 1 < repeatCount
        return when (mode) {
            RepeatMode.AYAH -> if (more) PlaybackStep.SeekTo(finished) else afterSurah(finished, lastIndex, continueToNextSurah)
            RepeatMode.RANGE -> when {
                finished != range.last -> afterSurah(finished, lastIndex, continueToNextSurah)
                more -> PlaybackStep.SeekTo(range.first)
                else -> afterSurah(finished, lastIndex, continueToNextSurah)
            }
            RepeatMode.SURAH -> when {
                finished < lastIndex -> PlaybackStep.Advance
                more -> PlaybackStep.SeekTo(0)
                else -> afterSurah(finished, lastIndex, continueToNextSurah)
            }
            RepeatMode.OFF -> afterSurah(finished, lastIndex, continueToNextSurah)
        }
    }

    /**
     * The repeat counter after [step]. Each lap of the unit being repeated adds one, and a plain advance
     * inside that unit (the next ayah of a surah or range on its way round) leaves it alone: resetting
     * there is what made a surah or range repeat run for ever. Leaving the unit starts the count again.
     */
    fun repeatsAfter(
        step: PlaybackStep,
        finished: Int,
        lastIndex: Int,
        mode: RepeatMode,
        range: IntRange,
        repeatsDone: Int,
    ): Int {
        if (step is PlaybackStep.SeekTo) return repeatsDone + 1
        val unitEnd = when (mode) {
            RepeatMode.SURAH -> lastIndex
            RepeatMode.RANGE -> range.last
            RepeatMode.AYAH, RepeatMode.OFF -> return 0
        }
        return if (step == PlaybackStep.Advance && finished < unitEnd) repeatsDone else 0
    }

    private fun afterSurah(finished: Int, lastIndex: Int, continueToNextSurah: Boolean): PlaybackStep = when {
        finished < lastIndex -> PlaybackStep.Advance
        continueToNextSurah -> PlaybackStep.NextSurah
        else -> PlaybackStep.Stop
    }
}
