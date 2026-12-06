package com.metrolist.shared.automix

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import java.nio.FloatBuffer

/**
 * ONNX Runtime implementation of [OnnxRunner] for Android.
 * The model takes input [1, frames, 128] and returns beat and downbeat logits, each [1, frames].
 * Output order is fixed by the export: index 0 = beat, index 1 = downbeat.
 */
class AndroidBeatThisRunner(private val session: OrtSession) : OnnxRunner, AutoCloseable {

    private val inputName: String = session.inputNames.first()

    override fun run(mel: FloatArray, frames: Int): Pair<FloatArray, FloatArray> {
        val env = OrtEnvironment.getEnvironment()
        val shape = longArrayOf(1, frames.toLong(), BEAT_THIS_MELS.toLong())
        OnnxTensor.createTensor(env, FloatBuffer.wrap(mel), shape).use { tensor ->
            session.run(mapOf(inputName to tensor)).use { outputs ->
                @Suppress("UNCHECKED_CAST")
                val beat = (outputs.get(0).value as Array<FloatArray>)[0]
                @Suppress("UNCHECKED_CAST")
                val downbeat = (outputs.get(1).value as Array<FloatArray>)[0]
                return beat to downbeat
            }
        }
    }

    override fun close() {
        session.close()
    }

    companion object {
        /** Loads the model from a file path (for example, copied out of the app assets). */
        fun load(modelPath: String, threads: Int = 2): AndroidBeatThisRunner {
            val options = OrtSession.SessionOptions().apply {
                setIntraOpNumThreads(threads)
                setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
            }
            val session = OrtEnvironment.getEnvironment().createSession(modelPath, options)
            return AndroidBeatThisRunner(session)
        }
    }
}
