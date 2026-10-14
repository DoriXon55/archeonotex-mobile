package com.app.archeonotex.domain.speech

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FakeSpeechToText : SpeechToText {
    override fun isAvailable(): Boolean = true

    override fun listen(languageTag: String?): Flow<SpeechEvent> = flow {
        emit(SpeechEvent.Listening)
        delay(400)
        emit(SpeechEvent.Partial("warstwa"))
        delay(400)
        emit(SpeechEvent.Partial("warstwa brązowa"))
        delay(400)
        emit(SpeechEvent.Final("warstwa brązowa z fragmentami ceramiki"))
    }
}