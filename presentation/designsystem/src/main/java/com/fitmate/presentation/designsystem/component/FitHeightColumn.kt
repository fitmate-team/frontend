package com.fitmate.presentation.designsystem.component

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measured
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.VerticalAlignmentLine
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

// 화면 높이에 맞춰 여백이 줄어드는 세로 레이아웃.
// - 내용이 화면에 들어가면: 적힌 여백 그대로 (Figma 기준 화면과 같다)
// - 화면이 짧아 넘치지만 FlexibleSpacer / flexibleHeight를 줄이면 들어가면: 그만큼만 비율대로 줄인다
// - 줄여도 넘치는 긴 화면이면: 여백은 그대로 두고 스크롤한다
// modifier에는 높이가 정해진 영역을 준다 (fillMaxSize / weight 등)
// 주의: 바로 아래 자식의 Modifier.weight는 지원하지 않는다 (align은 지원)
@Composable
fun FitHeightColumn(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        val viewportHeight = constraints.maxHeight
        Layout(
            content = { FitHeightScope.content() },
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) { measurables, constraints ->
            val width = constraints.maxWidth
            val data = measurables.map { it.parentData as? FitHeightParentData }
            val placeables = arrayOfNulls<Placeable>(measurables.size)

            // 고정 요소 먼저 잰다
            var fixedHeight = 0
            measurables.forEachIndexed { index, measurable ->
                if (data[index]?.flexible == null) {
                    val placeable = measurable.measure(Constraints(maxWidth = width))
                    placeables[index] = placeable
                    fixedHeight += placeable.height
                }
            }

            val flexibles = data.mapNotNull { it?.flexible }
            val designHeight = flexibles.sumOf { it.height.roundToPx() }
            val minHeight = flexibles.sumOf { it.min.roundToPx() }
            val fraction = when {
                viewportHeight == Constraints.Infinity -> 1f
                fixedHeight + designHeight <= viewportHeight -> 1f
                designHeight > minHeight && fixedHeight + minHeight <= viewportHeight ->
                    (viewportHeight - fixedHeight - minHeight).toFloat() / (designHeight - minHeight)
                // 줄여도 안 들어가면 Figma 여백 그대로 두고 스크롤한다
                else -> 1f
            }

            measurables.forEachIndexed { index, measurable ->
                val flexible = data[index]?.flexible ?: return@forEachIndexed
                val min = flexible.min.roundToPx()
                val height = min + ((flexible.height.roundToPx() - min) * fraction).roundToInt()
                placeables[index] = measurable.measure(
                    Constraints(maxWidth = width, minHeight = height, maxHeight = height)
                )
            }

            val totalHeight = placeables.sumOf { it!!.height }
            layout(width, totalHeight) {
                var y = 0
                placeables.forEachIndexed { index, placeable ->
                    placeable!!
                    val alignment = data[index]?.alignment ?: horizontalAlignment
                    placeable.placeRelative(alignment.align(placeable.width, width, layoutDirection), y)
                    y += placeable.height
                }
            }
        }
    }
}

// FitHeightColumn 안에서 쓰는 여백. 화면이 짧을 때만 min까지 줄어든다 (밖에서 쓰면 height 고정 여백)
@Suppress("UnusedReceiverParameter")
@Composable
fun ColumnScope.FlexibleSpacer(height: Dp, min: Dp = 0.dp) {
    Spacer(modifier = Modifier.height(height).then(FlexibleHeightModifier(height, min)))
}

// FitHeightColumn 안의 요소(헤더 이미지 등) 높이. 화면이 짧을 때만 min까지 줄어든다
@Suppress("UnusedReceiverParameter")
fun ColumnScope.flexibleHeight(height: Dp, min: Dp = 0.dp): Modifier =
    Modifier
        .height(height)
        .then(FlexibleHeightModifier(height, min))

private class FlexibleHeight(val height: Dp, val min: Dp)

private class FitHeightParentData(
    var flexible: FlexibleHeight? = null,
    var alignment: Alignment.Horizontal? = null
)

private class FlexibleHeightModifier(private val height: Dp, private val min: Dp) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any =
        ((parentData as? FitHeightParentData) ?: FitHeightParentData()).also {
            it.flexible = FlexibleHeight(height, min.coerceAtMost(height))
        }
}

private class HorizontalAlignModifier(private val alignment: Alignment.Horizontal) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any =
        ((parentData as? FitHeightParentData) ?: FitHeightParentData()).also { it.alignment = alignment }
}

// 기존 화면의 ColumnScope 콘텐츠를 그대로 받기 위한 범위. align만 지원한다
private object FitHeightScope : ColumnScope {
    override fun Modifier.weight(weight: Float, fill: Boolean): Modifier = this

    override fun Modifier.align(alignment: Alignment.Horizontal): Modifier =
        this.then(HorizontalAlignModifier(alignment))

    override fun Modifier.alignBy(alignmentLine: VerticalAlignmentLine): Modifier = this

    override fun Modifier.alignBy(alignmentLineBlock: (Measured) -> Int): Modifier = this
}
