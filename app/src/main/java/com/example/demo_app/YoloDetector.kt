package com.example.demo_app

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class YoloPrediction(
    val className: String,
    val confidence: Float
)

class YoloDetector(context: Context) {

    private val interpreter: Interpreter

    private val labels = listOf(
        "Baksur_daman",
        "Balakrishna",
        "Draupadi_vastraharan",
        "Gopal",
        "Govardhan_Dhari",
        "Kaliya_daman",
        "Keshi_daman",
        "Makhanchor",
        "Murlidhar",
        "Parthasarathi",
        "Putana_daman",
        "Radha_Krishna",
        "Rasalila"
    )

    init {
        val modelBytes = context.assets
            .open("best.tflite")
            .readBytes()

        val modelBuffer = ByteBuffer
            .allocateDirect(modelBytes.size)
            .order(ByteOrder.nativeOrder())

        modelBuffer.put(modelBytes)
        modelBuffer.rewind()

        val options = Interpreter.Options()
        options.setNumThreads(4)

        interpreter = Interpreter(modelBuffer, options)
    }

    fun detect(bitmap: Bitmap): YoloPrediction? {

        val softwareBitmap = bitmap.copy(
            Bitmap.Config.ARGB_8888,
            false
        )

        val resizedBitmap = Bitmap.createScaledBitmap(
            softwareBitmap,
            640,
            640,
            true
        )

        // rest of your code...

        // Model input shape: [1, 3, 640, 640]
        val input = Array(1) {
            Array(3) {
                Array(640) {
                    FloatArray(640)
                }
            }
        }

        // Fill RGB channels
        for (y in 0 until 640) {
            for (x in 0 until 640) {

                val pixel = resizedBitmap.getPixel(x, y)

                val red = (pixel shr 16) and 0xFF
                val green = (pixel shr 8) and 0xFF
                val blue = pixel and 0xFF

                input[0][0][y][x] = red / 255.0f
                input[0][1][y][x] = green / 255.0f
                input[0][2][y][x] = blue / 255.0f
            }
        }

        // Model output shape: [1, 17, 8400]
        val output = Array(1) {
            Array(17) {
                FloatArray(8400)
            }
        }

        interpreter.run(input, output)

        var bestClass = -1
        var bestConfidence = 0.0f

        // Channels 4-16 contain the 13 class scores
        for (detection in 0 until 8400) {

            for (classIndex in labels.indices) {

                val confidence =
                    output[0][4 + classIndex][detection]

                if (confidence > bestConfidence) {
                    bestConfidence = confidence
                    bestClass = classIndex
                }
            }
        }

        if (bestClass == -1 || bestConfidence < 0.20f) {
            return null
        }

        return YoloPrediction(
            className = labels[bestClass],
            confidence = bestConfidence
        )
    }

    fun close() {
        interpreter.close()
    }
}