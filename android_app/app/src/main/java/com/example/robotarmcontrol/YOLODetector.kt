package com.example.robotarmcontrol

import android.content.Context
import org.tensorflow.lite.Interpreter
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class YOLODetector(
    private val context: Context
) {

    private var interpreter: Interpreter

    init {

        val model = loadModelFile()

        interpreter = Interpreter(model)
    }

    private fun loadModelFile(): MappedByteBuffer {

        val fileDescriptor =
            context.assets.openFd("objeto.tflite")

        val inputStream =
            fileDescriptor.createInputStream()

        val fileChannel =
            inputStream.channel

        val startOffset =
            fileDescriptor.startOffset

        val declaredLength =
            fileDescriptor.declaredLength

        return fileChannel.map(
            FileChannel.MapMode.READ_ONLY,
            startOffset,
            declaredLength
        )
    }
}