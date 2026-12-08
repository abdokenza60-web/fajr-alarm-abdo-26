package com.example.fajralarm

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

class AlarmActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            // ما كنخليوش الرجوع يسد الشاشة قبل ما يتحل الحساب
            BackHandler(enabled = true) { }
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    MathChallenge(onSolved = {
                        stopService(Intent(this, AlarmService::class.java))
                        finish()
                    })
                }
            }
        }
    }
}

private data class Question(val text: String, val answer: Int)

private fun newQuestion(): Question {
    val a = Random.nextInt(12, 40)
    val b = Random.nextInt(3, 10)
    val c = Random.nextInt(10, 60)
    return Question("$a × $b + $c", a * b + c)
}

private const val NEEDED = 3

@Composable
private fun MathChallenge(onSolved: () -> Unit) {
    var solved by remember { mutableStateOf(0) }
    var question by remember { mutableStateOf(newQuestion()) }
    var input by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("فيق! دخل الفجر", fontSize = 30.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            "حل $NEEDED عمليات حسابية باش توقف المنبه",
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text("$solved / $NEEDED", fontSize = 18.sp)
        Spacer(Modifier.height(32.dp))

        Text(question.text, fontSize = 40.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = input,
            onValueChange = {
                input = it.filter { ch -> ch.isDigit() }
                wrong = false
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            label = { Text("الجواب") },
            modifier = Modifier.fillMaxWidth()
        )

        if (wrong) {
            Spacer(Modifier.height(8.dp))
            Text("غلط، جرب عملية أخرى", color = Color.Red)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                val n = input.trim().toIntOrNull()
                if (n == question.answer) {
                    val s = solved + 1
                    if (s >= NEEDED) {
                        onSolved()
                    } else {
                        solved = s
                        question = newQuestion()
                        input = ""
                        wrong = false
                    }
                } else {
                    wrong = true
                    question = newQuestion()
                    input = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("تأكيد", fontSize = 18.sp)
        }
    }
}
