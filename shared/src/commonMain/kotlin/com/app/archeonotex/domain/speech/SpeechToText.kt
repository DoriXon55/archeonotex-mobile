package com.app.archeonotex.domain.speech

import com.app.archeonotex.domain.error.DataError
import kotlinx.coroutines.flow.Flow

interface SpeechToText{
    fun isAvailable(): Boolean
    fun listen(languageTag: String? = null) : Flow<SpeechEvent>
}

sealed interface SpeechEvent{
    data object Listening: SpeechEvent
    data class Partial(val text: String) : SpeechEvent
    data class Final(val text: String) : SpeechEvent
    data class Failed(val error: DataError.Speech) : SpeechEvent

}