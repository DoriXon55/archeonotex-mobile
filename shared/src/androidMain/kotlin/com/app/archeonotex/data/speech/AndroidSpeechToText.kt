package com.app.archeonotex.data.speech

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.speech.SpeechEvent
import com.app.archeonotex.domain.speech.SpeechToText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import java.util.Locale

class AndroidSpeechToText (
    private val context: Context
) : SpeechToText {
    override fun isAvailable(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                SpeechRecognizer.isOnDeviceRecognitionAvailable(context)

    override fun listen(languageTag: String?): Flow<SpeechEvent> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S){
            return flowOf(SpeechEvent.Failed(DataError.Speech.NOT_AVAILABLE))
        }
        val tag = languageTag ?: Locale.getDefault().toLanguageTag()
        return recognize(tag).flowOn(Dispatchers.Main)
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun recognize(languageTag: String) : Flow<SpeechEvent> = callbackFlow {
        if (!hasMicPermission())
        {
            trySend(SpeechEvent.Failed(DataError.Speech.PERMISSION_DENIED))
            close()
            return@callbackFlow
        }
        if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(context))
        {
            trySend(SpeechEvent.Failed(DataError.Speech.NOT_AVAILABLE))
            close()
            return@callbackFlow
        }

        val intent = recognizerIntent(languageTag)
        val recognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(context)


        recognizer.setRecognitionListener(object : RecognitionListener{
            override fun onReadyForSpeech(params: Bundle?) {
                trySend(SpeechEvent.Listening)
            }
            override fun onPartialResults(partialResults: Bundle?) {
                partialResults.firstResult()?.let { trySend(SpeechEvent.Partial(it)) }
            }
            override fun onResults(results: Bundle?) {
                val text = results.firstResult()
                trySend(
                    if (text != null) SpeechEvent.Final(text)
                    else SpeechEvent.Failed(DataError.Speech.NO_MATCH)
                )
                close()
            }
            override fun onError(error: Int) {
                trySend(SpeechEvent.Failed(error.toSpeechError()))
                close()
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            recognizer.checkRecognitionSupport(
                intent,
                ContextCompat.getMainExecutor(context),
                object : RecognitionSupportCallback {
                    override fun onError(p0: Int) {
                        recognizer.startListening(intent)
                    }

                    override fun onSupportResult(p0: RecognitionSupport) {
                        if (p0.isInstalled(languageTag))
                        {
                            recognizer.startListening(intent)
                        } else {
                            recognizer.triggerModelDownload(intent)
                            trySend(SpeechEvent.Failed(DataError.Speech.LANGUAGE_UNAVAILABLE))
                            close()
                        }
                    }

                }
            )
        } else {
            recognizer.startListening(intent)
        }
        awaitClose {
            recognizer.cancel()
            recognizer.destroy()
        }


    }


    private fun hasMicPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED

    private fun recognizerIntent(languageTag: String): Intent =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        }

    private fun Bundle?.firstResult(): String? =
        this?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull()
            ?.takeIf { it.isNotBlank() }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun RecognitionSupport.isInstalled(languageTag: String): Boolean {
        val wanted = languageTag.substringBefore('-')
        return installedOnDeviceLanguages.any { it.substringBefore('-').equals(wanted, ignoreCase = true) }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun Int.toSpeechError(): DataError.Speech = when (this) {
        SpeechRecognizer.ERROR_NO_MATCH,
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> DataError.Speech.NO_MATCH

        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> DataError.Speech.PERMISSION_DENIED

        SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
        SpeechRecognizer.ERROR_TOO_MANY_REQUESTS -> DataError.Speech.BUSY

        SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
        SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> DataError.Speech.LANGUAGE_UNAVAILABLE

        else -> DataError.Speech.UNKNOWN
    }


}