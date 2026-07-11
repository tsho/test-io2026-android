package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme

// Playful child-friendly color palette
val KidPastelBlueGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFE1F5FE), Color(0xFFFCE4EC))
)

val ColorOptionPink = Color(0xFFFF8A9A)
val ColorOptionBlue = Color(0xFF64B5F6)
val ColorOptionYellow = Color(0xFFFFD54F)
val ColorOptionGreen = Color(0xFF81C784)

val ColorOptionPinkText = Color(0xFF880E4F)
val ColorOptionBlueText = Color(0xFF0D47A1)
val ColorOptionYellowText = Color(0xFFF57F17)
val ColorOptionGreenText = Color(0xFF1B5E20)

enum class ScreenState {
    TITLE, QUIZ, RESULT
}

data class MathQuestion(
    val num1: Int,
    val num2: Int,
    val correctAnswer: Int,
    val options: List<Int>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        TashizanApp()
                    }
                }
            }
        }
    }
}

fun generateQuestion(): MathQuestion {
    val isTwoDigit = kotlin.random.Random.nextBoolean()
    val num1: Int
    val num2: Int
    if (isTwoDigit) {
        // Tens digit in 1..9, Units digit in 0..8
        val T = (1..9).random()
        val U = (0..8).random()
        val maxD = 9 - U
        val D = (1..maxD).random()
        num1 = T * 10 + U
        num2 = D
    } else {
        num1 = (1..9).random()
        num2 = (1..9).random()
    }
    val correct = num1 + num2

    val optionsSet = mutableSetOf<Int>()
    optionsSet.add(correct)

    // Generate close wrong options
    val candidateOffsets = listOf(-1, 1, -2, 2, -10, 10, -3, 3).shuffled()
    for (offset in candidateOffsets) {
        val candidate = correct + offset
        if (candidate > 0 && candidate != correct) {
            optionsSet.add(candidate)
        }
        if (optionsSet.size == 4) break
    }

    // Fallback if we couldn't get 4 unique options
    while (optionsSet.size < 4) {
        val candidate = (1..110).random()
        if (candidate != correct) {
            optionsSet.add(candidate)
        }
    }

    return MathQuestion(
        num1 = num1,
        num2 = num2,
        correctAnswer = correct,
        options = optionsSet.toList().shuffled()
    )
}

@Composable
fun TashizanApp() {
    var screenState by remember { mutableStateOf(ScreenState.TITLE) }
    var questionsList by remember { mutableStateOf(emptyList<MathQuestion>()) }
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var hasAnswered by remember { mutableStateOf(false) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var isCorrect by remember { mutableStateOf(false) }
    var questionResults by remember { mutableStateOf(emptyList<Boolean>()) }

    fun startNewGame() {
        questionsList = List(5) { generateQuestion() }
        currentQuestionIndex = 0
        score = 0
        hasAnswered = false
        selectedAnswer = null
        isCorrect = false
        questionResults = emptyList()
        screenState = ScreenState.QUIZ
    }

    KidFriendlyBackground {
        Crossfade(targetState = screenState, label = "ScreenTransition") { state ->
            when (state) {
                ScreenState.TITLE -> {
                    TitleScreen(onStartClick = { startNewGame() })
                }
                ScreenState.QUIZ -> {
                    val question = questionsList.getOrNull(currentQuestionIndex)
                    if (question != null) {
                        QuizScreen(
                            currentQuestionIndex = currentQuestionIndex,
                            question = question,
                            questionResults = questionResults,
                            hasAnswered = hasAnswered,
                            selectedAnswer = selectedAnswer,
                            isCorrect = isCorrect,
                            onOptionSelected = { option ->
                                selectedAnswer = option
                                val correctVal = question.correctAnswer
                                val isAnswerCorrect = (option == correctVal)
                                isCorrect = isAnswerCorrect
                                if (isAnswerCorrect) {
                                    score++
                                }
                                questionResults = questionResults + isAnswerCorrect
                                hasAnswered = true
                            },
                            onNextClicked = {
                                if (currentQuestionIndex < 4) {
                                    currentQuestionIndex++
                                    hasAnswered = false
                                    selectedAnswer = null
                                    isCorrect = false
                                } else {
                                    screenState = ScreenState.RESULT
                                }
                            }
                        )
                    }
                }
                ScreenState.RESULT -> {
                    ResultScreen(
                        score = score,
                        onReplayClicked = { startNewGame() }
                    )
                }
            }
        }
    }
}

@Composable
fun KidFriendlyBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KidPastelBlueGradient)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Draw floating warm pastel bubbles for kids app atmosphere
            drawCircle(
                color = Color(0x22FFCDD2), // soft pink bubble
                radius = 180.dp.toPx(),
                center = Offset(size.width * 0.15f, size.height * 0.25f)
            )
            drawCircle(
                color = Color(0x22FFF9C4), // soft yellow bubble
                radius = 220.dp.toPx(),
                center = Offset(size.width * 0.85f, size.height * 0.15f)
            )
            drawCircle(
                color = Color(0x22B2DFDB), // soft green bubble
                radius = 160.dp.toPx(),
                center = Offset(size.width * 0.2f, size.height * 0.75f)
            )
            drawCircle(
                color = Color(0x22BBDEFB), // soft blue bubble
                radius = 240.dp.toPx(),
                center = Offset(size.width * 0.8f, size.height * 0.8f)
            )
        }
        content()
    }
}

@Composable
fun CloudCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(32.dp),
                clip = false
            )
            .background(
                color = Color.White,
                shape = RoundedCornerShape(32.dp)
            )
            .border(
                width = 4.dp,
                color = Color(0xFFFFE082), // playful yellow frame
                shape = RoundedCornerShape(32.dp)
            )
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            content()
        }
    }
}

@Composable
fun TitleScreen(onStartClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("title_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // Cute smiling sun
        Box(
            modifier = Modifier
                .size(100.dp)
                .shadow(4.dp, CircleShape)
                .background(Color(0xFFFFEB3B), CircleShape)
                .border(4.dp, Color(0xFFF57C00), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "☺",
                fontSize = 48.sp,
                color = Color(0xFFF57C00),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        // Title cloud
        CloudCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "たしざん\nれんしゅう",
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1565C0),
                textAlign = TextAlign.Center,
                lineHeight = 52.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "さんすう の おべんきょう を はじめよう！",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5D4037),
                textAlign = TextAlign.Center
            )
        }

        // Animated start button
        Button(
            onClick = onStartClick,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(64.dp)
                .shadow(8.dp, RoundedCornerShape(32.dp))
                .testTag("start_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF7043)
            ),
            shape = RoundedCornerShape(32.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFD54F),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "スタート！",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun QuizScreen(
    currentQuestionIndex: Int,
    question: MathQuestion,
    questionResults: List<Boolean>,
    hasAnswered: Boolean,
    selectedAnswer: Int?,
    isCorrect: Boolean,
    onOptionSelected: (Int) -> Unit,
    onNextClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quiz_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                // Progress Stars
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    for (i in 0 until 5) {
                        val starColor = when {
                            i < currentQuestionIndex -> {
                                if (questionResults.getOrNull(i) == true) Color(0xFFFFD54F) else Color(0xFFEF9A9A)
                            }
                            i == currentQuestionIndex -> Color(0xFF42A5F5)
                            else -> Color(0xFFE0E0E0)
                        }

                        val starIcon = when {
                            i < currentQuestionIndex -> {
                                if (questionResults.getOrNull(i) == true) Icons.Filled.Star else Icons.Filled.Cancel
                            }
                            else -> Icons.Filled.Star
                        }

                        Icon(
                            imageVector = starIcon,
                            contentDescription = "Question $i progress",
                            tint = starColor,
                            modifier = Modifier
                                .size(32.dp)
                                .padding(horizontal = 2.dp)
                        )
                    }
                }

                // Question count badge
                Surface(
                    color = Color(0xFFE1F5FE),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = " だい ${currentQuestionIndex + 1} / 5 もん ",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0288D1),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            // Math Equation Card
            CloudCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "${question.num1}",
                        fontSize = 54.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0D47A1)
                    )
                    Text(
                        text = " + ",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFF7043)
                    )
                    Text(
                        text = "${question.num2}",
                        fontSize = 54.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF880E4F)
                    )
                    Text(
                        text = " = ",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF2E7D32)
                    )
                    Text(
                        text = "?",
                        fontSize = 54.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFF57F17)
                    )
                }
            }

            // Options grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OptionButton(
                        option = question.options.getOrNull(0) ?: 0,
                        backgroundColor = ColorOptionPink,
                        textColor = ColorOptionPinkText,
                        testTagIndex = 0,
                        enabled = !hasAnswered,
                        onOptionSelected = onOptionSelected
                    )
                    OptionButton(
                        option = question.options.getOrNull(1) ?: 0,
                        backgroundColor = ColorOptionBlue,
                        textColor = ColorOptionBlueText,
                        testTagIndex = 1,
                        enabled = !hasAnswered,
                        onOptionSelected = onOptionSelected
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OptionButton(
                        option = question.options.getOrNull(2) ?: 0,
                        backgroundColor = ColorOptionYellow,
                        textColor = ColorOptionYellowText,
                        testTagIndex = 2,
                        enabled = !hasAnswered,
                        onOptionSelected = onOptionSelected
                    )
                    OptionButton(
                        option = question.options.getOrNull(3) ?: 0,
                        backgroundColor = ColorOptionGreen,
                        textColor = ColorOptionGreenText,
                        testTagIndex = 3,
                        enabled = !hasAnswered,
                        onOptionSelected = onOptionSelected
                    )
                }
            }
        }

        // Sliding correct/incorrect overlay
        AnimatedVisibility(
            visible = hasAnswered,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            FeedbackBanner(
                isCorrect = isCorrect,
                correctAnswer = question.correctAnswer,
                onNextClicked = onNextClicked
            )
        }
    }
}

@Composable
fun RowScope.OptionButton(
    option: Int,
    backgroundColor: Color,
    textColor: Color,
    testTagIndex: Int,
    enabled: Boolean,
    onOptionSelected: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(84.dp)
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .background(backgroundColor, RoundedCornerShape(24.dp))
            .border(4.dp, Color.White, RoundedCornerShape(24.dp))
            .clickable(enabled = enabled) { onOptionSelected(option) }
            .testTag("option_button_$testTagIndex"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$option",
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor
        )
    }
}

@Composable
fun FeedbackBanner(
    isCorrect: Boolean,
    correctAnswer: Int,
    onNextClicked: () -> Unit
) {
    val bannerBg = if (isCorrect) Color(0xFFEAF8EB) else Color(0xFFFFF0F2)
    val bannerBorder = if (isCorrect) Color(0xFF81C784) else Color(0xFFEF9A9A)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(bannerBg, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .border(
                width = 4.dp,
                color = bannerBorder,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            )
            .padding(24.dp)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                if (isCorrect) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Correct",
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "ピンポーン！",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Text(
                            text = "せいかい！",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1B5E20)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = "Incorrect",
                        tint = Color(0xFFF44336),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "ブブー！",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828)
                        )
                        Text(
                            text = "おしい！もういちど！",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFB71C1C)
                        )
                    }
                }
            }

            if (!isCorrect) {
                Text(
                    text = "せいかい は $correctAnswer だよ！",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF7F0000),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            } else {
                Text(
                    text = "よく できたね！",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B5E20),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Button(
                onClick = onNextClicked,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(56.dp)
                    .shadow(4.dp, RoundedCornerShape(28.dp))
                    .testTag("next_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFF44336)
                ),
                shape = RoundedCornerShape(28.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "つぎへ",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.ArrowForward,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ResultScreen(
    score: Int,
    onReplayClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("result_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "けっか はっぴょう！",
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF1565C0),
            textAlign = TextAlign.Center
        )

        // Trophy/Badge visual
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(160.dp)
        ) {
            if (score == 5) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .shadow(4.dp, CircleShape)
                        .background(Color(0xFFFFF9C4), CircleShape)
                        .border(4.dp, Color(0xFFFFD54F), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Perfect Score Trophy",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(96.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .shadow(4.dp, CircleShape)
                        .background(Color(0xFFE1F5FE), CircleShape)
                        .border(4.dp, Color(0xFF42A5F5), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Completed Badge",
                        tint = Color(0xFFFFD54F),
                        modifier = Modifier.size(90.dp)
                    )
                }
            }
        }

        CloudCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "5もんちゅう",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5D4037)
            )

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(
                    text = "$score",
                    fontSize = 64.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (score == 5) Color(0xFFE65100) else Color(0xFF1565C0)
                )
                Text(
                    text = " もん",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5D4037),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            Text(
                text = "せいかい！",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (score == 5) Color(0xFF2E7D32) else Color(0xFF1565C0)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (score == 5) "パーフェクト！すごい！" else "がんばったね！つぎは満点をめざそう！",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (score == 5) Color(0xFFD84315) else Color(0xFF37474F),
                textAlign = TextAlign.Center
            )
        }

        Button(
            onClick = onReplayClicked,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(60.dp)
                .shadow(8.dp, RoundedCornerShape(30.dp))
                .testTag("replay_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4CAF50)
            ),
            shape = RoundedCornerShape(30.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "もう一回あそぶ",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}
