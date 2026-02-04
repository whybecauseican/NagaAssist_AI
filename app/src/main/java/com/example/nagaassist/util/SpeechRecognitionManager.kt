package com.example.nagaassist.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

/**
 * Simple wrapper around [SpeechRecognizer] to provide a clean API for Compose UI.
 *
 * This class assumes microphone permission has already been granted.
 */
class SpeechRecognitionManager(
    private val context: Context,
    private val onResult: (String) -> Unit,
    private val onError: (String) -> Unit
) {

    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening: Boolean = false

    fun startListening(languageCode: String? = null) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("Voice input is not available on this device.")
            return
        }

        if (speechRecognizer == null) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        // No-op
                    }

                    override fun onBeginningOfSpeech() {
                        // No-op
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        // Could be used for visualizer in the future
                    }

                    override fun onBufferReceived(buffer: ByteArray?) {
                        // No-op
                    }

                    override fun onEndOfSpeech() {
                        // No-op
                    }

                    override fun onError(error: Int) {
                        isListening = false
                        onError(errorToMessage(error))
                    }

                    override fun onResults(results: Bundle?) {
                        isListening = false
                        val matches = results
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val text = matches?.firstOrNull().orEmpty()
                        if (text.isBlank()) {
                            onError("I couldn't hear anything. Please try again.")
                        } else {
                            onResult(text)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        // We only care about final results for this use case
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {
                        // No-op
                    }
                })
            }
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            if (!languageCode.isNullOrBlank()) {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode)
            }
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Please speak your question for NagaAssist."
            )
        }

        isListening = true
        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        if (isListening) {
            speechRecognizer?.stopListening()
            isListening = false
        }
    }

    fun destroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        isListening = false
    }

    private fun errorToMessage(errorCode: Int): String {
        return when (errorCode) {
            SpeechRecognizer.ERROR_AUDIO -> "There was a problem with the microphone."
            SpeechRecognizer.ERROR_NETWORK,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network issue during voice input. Please try again."
            SpeechRecognizer.ERROR_NO_MATCH -> "I couldn't understand that. Please try speaking again."
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Voice service is busy. Please wait a moment and try again."
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is needed for voice input."
            SpeechRecognizer.ERROR_SERVER -> "Voice service error. Please try again."
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "I couldn't hear anything. Please try again."
            else -> "Something went wrong with voice input. Please try again."
        }
    }
}


