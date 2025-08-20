package app.alarmop.com.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskValidator @Inject constructor(
    private val context: Context
) {
    
    fun validateQRCode(scannedCode: String, expectedCode: String): Boolean {
        return scannedCode.trim() == expectedCode.trim()
    }
    
    suspend fun validatePhoto(capturedPhotoPath: String, referencePhotoPath: String): Boolean {
        return withContext(Dispatchers.Default) {
            try {
                // Simple validation - in a real app, you might use image comparison algorithms
                // For now, we'll just check if both images exist and have similar file sizes
                val capturedFile = File(capturedPhotoPath)
                val referenceFile = File(referencePhotoPath)
                
                if (!capturedFile.exists() || !referenceFile.exists()) {
                    return@withContext false
                }
                
                val capturedBitmap = BitmapFactory.decodeFile(capturedPhotoPath)
                val referenceBitmap = BitmapFactory.decodeFile(referencePhotoPath)
                
                if (capturedBitmap == null || referenceBitmap == null) {
                    return@withContext false
                }
                
                // Simple comparison - you could implement more sophisticated image matching here
                val similarity = calculateImageSimilarity(capturedBitmap, referenceBitmap)
                
                capturedBitmap.recycle()
                referenceBitmap.recycle()
                
                return@withContext similarity > 0.7 // 70% similarity threshold
                
            } catch (e: Exception) {
                return@withContext false
            }
        }
    }
    
    private fun calculateImageSimilarity(bitmap1: Bitmap, bitmap2: Bitmap): Double {
        // Scale down images for faster comparison
        val scaledBitmap1 = Bitmap.createScaledBitmap(bitmap1, 100, 100, false)
        val scaledBitmap2 = Bitmap.createScaledBitmap(bitmap2, 100, 100, false)
        
        var matchingPixels = 0
        val totalPixels = scaledBitmap1.width * scaledBitmap1.height
        
        for (x in 0 until scaledBitmap1.width) {
            for (y in 0 until scaledBitmap1.height) {
                val pixel1 = scaledBitmap1.getPixel(x, y)
                val pixel2 = scaledBitmap2.getPixel(x, y)
                
                // Calculate color difference
                val redDiff = Math.abs(android.graphics.Color.red(pixel1) - android.graphics.Color.red(pixel2))
                val greenDiff = Math.abs(android.graphics.Color.green(pixel1) - android.graphics.Color.green(pixel2))
                val blueDiff = Math.abs(android.graphics.Color.blue(pixel1) - android.graphics.Color.blue(pixel2))
                
                val totalDiff = redDiff + greenDiff + blueDiff
                
                // If colors are similar enough, count as matching
                if (totalDiff < 100) { // Threshold for color similarity
                    matchingPixels++
                }
            }
        }
        
        scaledBitmap1.recycle()
        scaledBitmap2.recycle()
        
        return matchingPixels.toDouble() / totalPixels.toDouble()
    }
    
    fun validateMathAnswer(question: String, userAnswer: Int, correctAnswer: Int): Boolean {
        return userAnswer == correctAnswer
    }
    
    fun validateShakeCount(currentShakes: Int, requiredShakes: Int): Boolean {
        return currentShakes >= requiredShakes
    }
}
