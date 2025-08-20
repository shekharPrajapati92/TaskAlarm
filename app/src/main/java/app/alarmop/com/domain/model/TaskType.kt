package app.alarmop.com.domain.model

enum class TaskType(val displayName: String, val description: String) {
    MATH("Math Quiz", "Solve math problems to dismiss alarm"),
    SHAKE("Shake Phone", "Shake the phone vigorously to dismiss"),
    QR_SCAN("QR Code", "Scan a specific QR code to dismiss"),
    PHOTO("Photo Match", "Take a photo matching the reference image");
    
    companion object {
        fun getAll(): List<TaskType> = values().toList()
    }
}

data class MathTask(
    val question: String,
    val answer: Int,
    val options: List<Int> = emptyList()
) {
    companion object {
        fun generateRandom(): MathTask {
            val num1 = (10..99).random()
            val num2 = (10..99).random()
            val operation = listOf("+", "-", "*").random()
            
            val (question, correctAnswer) = when (operation) {
                "+" -> "$num1 + $num2" to (num1 + num2)
                "-" -> "$num1 - $num2" to (num1 - num2)
                "*" -> {
                    val smallNum1 = (2..12).random()
                    val smallNum2 = (2..12).random()
                    "$smallNum1 × $smallNum2" to (smallNum1 * smallNum2)
                }
                else -> "$num1 + $num2" to (num1 + num2)
            }
            
            // Generate wrong options
            val wrongOptions = mutableSetOf<Int>()
            while (wrongOptions.size < 3) {
                val wrongAnswer = correctAnswer + (-10..10).random()
                if (wrongAnswer != correctAnswer && wrongAnswer > 0) {
                    wrongOptions.add(wrongAnswer)
                }
            }
            
            val allOptions = (wrongOptions + correctAnswer).shuffled()
            
            return MathTask(question, correctAnswer, allOptions)
        }
    }
}

data class ShakeTask(
    val requiredShakes: Int = 50,
    val currentShakes: Int = 0
) {
    val progress: Float get() = (currentShakes.toFloat() / requiredShakes).coerceAtMost(1f)
    val isCompleted: Boolean get() = currentShakes >= requiredShakes
}
