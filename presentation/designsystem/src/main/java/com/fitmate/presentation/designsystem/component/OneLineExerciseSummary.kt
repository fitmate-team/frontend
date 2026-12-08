package com.fitmate.presentation.designsystem.component

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow

// 운동 이름 목록을 항상 한 줄로 보여준다 (홈 오늘의 운동 / 루틴 요일 카드). 실제 너비에 들어가는 만큼 운동 이름을 넣고
// 넘치기 시작하면 바로 "외 n종"으로 줄인다. 첫 운동 하나도 안 들어가면 말줄임(…)으로 자른다
@Composable
fun OneLineExerciseSummary(
    names: List<String>,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    separator: String = ", "
) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier = modifier) {
        val maxWidthPx = constraints.maxWidth
        val text = remember(names, maxWidthPx, style, separator) {
            val candidates = exerciseSummaryCandidates(names, separator)
            if (!constraints.hasBoundedWidth) {
                candidates.firstOrNull().orEmpty()
            } else {
                candidates.firstOrNull { candidate ->
                    measurer.measure(candidate, style, maxLines = 1, softWrap = false).size.width <= maxWidthPx
                } ?: candidates.lastOrNull().orEmpty()
            }
        }
        Text(
            text = text,
            style = style,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// 긴 문구부터: 전부 → 앞 (n-1)개 외 1종 → … → 앞 1개 외 (n-1)종
fun exerciseSummaryCandidates(names: List<String>, separator: String = ", "): List<String> {
    if (names.isEmpty()) return emptyList()
    val all = names.joinToString(separator)
    val shortened = (names.size - 1 downTo 1).map { shown ->
        "${names.take(shown).joinToString(separator)} 외 ${names.size - shown}종"
    }
    return listOf(all) + shortened
}
