package com.fitmate.presentation.designsystem.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString

// 한글은 글자 단위로 줄바꿈되므로, 단어 안 글자 사이에 줄바꿈 금지 문자(U+2060)를 넣어 띄어쓰기에서만 줄이 바뀌게 한다.
// 줄바꿈("\n")은 그대로 둔다. 화면 읽기에는 원래 문장이 가도록 Text에 Modifier.readAs(원래 문장)을 함께 쓴다
fun String.keepWordsTogether(): String =
    lines().joinToString("\n") { line ->
        line.split(" ").joinToString(" ") { word -> word.toList().joinToString("\u2060") }
    }

// 스크린리더와 접근성 도구에는 보이지 않는 문자가 섞이지 않은 원래 문장을 알려준다
fun Modifier.readAs(text: String): Modifier =
    clearAndSetSemantics { this.text = AnnotatedString(text) }
