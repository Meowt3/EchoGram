package com.tgaudiobooks.app.ui.components

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Material 3 motion specs, container-transform pill expansion, and fluid pill indicators.
 * Zero bounce-jitter, GPU-friendly transforms, and authentic M3 curves.
 */
object BubbleMotion {

    // Official Material 3 Emphasized & Standard easing curves
    val EmphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
    val SmoothStandard = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

    /** Smooth critically-damped spring for Material 3 pills, icons, and shape morphs. */
    fun <T> bouncySpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    /** Material 3 Shared-Axis X transition for hierarchical screens and directional tabs. */
    fun sharedAxisX(forward: Boolean = true): ContentTransform {
        val enterOffset: (Int) -> Int = { fullWidth -> if (forward) fullWidth / 10 else -fullWidth / 10 }
        val exitOffset: (Int) -> Int = { fullWidth -> if (forward) -fullWidth / 12 else fullWidth / 12 }
        return (slideInHorizontally(
            animationSpec = tween(durationMillis = 300, easing = EmphasizedDecelerate),
            initialOffsetX = enterOffset
        ) + fadeIn(
            animationSpec = tween(durationMillis = 210, delayMillis = 45, easing = SmoothStandard)
        )).togetherWith(
            slideOutHorizontally(
                animationSpec = tween(durationMillis = 220, easing = EmphasizedAccelerate),
                targetOffsetX = exitOffset
            ) + fadeOut(
                animationSpec = tween(durationMillis = 150, easing = EmphasizedAccelerate)
            )
        )
    }

    /** Material 3 Fade-Through for peer views (auth steps, mini-player cover swap). */
    fun fadeThrough(): ContentTransform =
        (fadeIn(
            animationSpec = tween(durationMillis = 210, delayMillis = 55, easing = SmoothStandard)
        ) + scaleIn(
            initialScale = 0.97f,
            transformOrigin = TransformOrigin.Center,
            animationSpec = tween(durationMillis = 240, delayMillis = 40, easing = EmphasizedDecelerate)
        )).togetherWith(
            fadeOut(animationSpec = tween(durationMillis = 130, easing = EmphasizedAccelerate))
        )

    /** Clean crossfade without scale zoom (ideal for live search states). */
    fun quickCrossfade(): ContentTransform =
        fadeIn(animationSpec = tween(durationMillis = 180, easing = SmoothStandard))
            .togetherWith(
                fadeOut(animationSpec = tween(durationMillis = 120, easing = EmphasizedAccelerate))
            )

    /** Default content transition (Fade-Through M3). */
    fun bubbleContentTransform(): ContentTransform = fadeThrough()

    /** Smooth enter for MiniPlayerBar gliding up above the nav pill. */
    fun miniBarEnter(): EnterTransition =
        expandVertically(
            animationSpec = tween(durationMillis = 260, easing = EmphasizedDecelerate),
            expandFrom = Alignment.Bottom
        ) + fadeIn(animationSpec = tween(durationMillis = 200, easing = SmoothStandard))

    fun miniBarExit(): ExitTransition =
        shrinkVertically(
            animationSpec = tween(durationMillis = 200, easing = EmphasizedAccelerate),
            shrinkTowards = Alignment.Bottom
        ) + fadeOut(animationSpec = tween(durationMillis = 150, easing = EmphasizedAccelerate))

    /** Horizontal slide-in for Telegram chat overlay. */
    fun chatModalEnter(): EnterTransition =
        slideInHorizontally(
            animationSpec = tween(durationMillis = 300, easing = EmphasizedDecelerate),
            initialOffsetX = { it / 4 }
        ) + fadeIn(animationSpec = tween(durationMillis = 200, easing = SmoothStandard))

    fun chatModalExit(): ExitTransition =
        slideOutHorizontally(
            animationSpec = tween(durationMillis = 220, easing = EmphasizedAccelerate),
            targetOffsetX = { it / 4 }
        ) + fadeOut(animationSpec = tween(durationMillis = 160, easing = EmphasizedAccelerate))

    /** Crisp smooth icon morph without bounce wobble. */
    fun iconPopTransform(): ContentTransform =
        (scaleIn(
            initialScale = 0.85f,
            animationSpec = tween(durationMillis = 180, easing = EmphasizedDecelerate)
        ) + fadeIn(tween(durationMillis = 150)))
            .togetherWith(
                scaleOut(
                    targetScale = 0.85f,
                    animationSpec = tween(durationMillis = 130, easing = EmphasizedAccelerate)
                ) + fadeOut(tween(durationMillis = 120))
            )
}

/**
 * Controller passed down into expanded pill-modal content so swipe-down gestures drive the
 * container transform continuously without ever snapping back to y=0 on release.
 */
class PillExpandController internal constructor(
    private val animatable: Animatable<Float, *>,
    private val scope: kotlinx.coroutines.CoroutineScope,
    private val onRequestClose: () -> Unit
) {
    fun onDragFraction(fraction: Float) {
        val target = (1f - fraction.coerceIn(0f, 0.58f)).coerceIn(0.42f, 1f)
        scope.launch {
            animatable.snapTo(target)
        }
    }

    fun onDragRelease(shouldDismiss: Boolean) {
        if (shouldDismiss) {
            onRequestClose()
        } else {
            scope.launch {
                animatable.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
    }
}

/**
 * Material 3 Container Transform overlay that expands seamlessly out of a pill's exact
 * screen bounds ([sourceBoundsInRoot]) into full-screen and collapses right back into the pill.
 * Child content is measured once at full-screen constraints (zero layout thrashing at 120fps).
 */
@Composable
fun PillContainerTransformOverlay(
    visible: Boolean,
    sourceBoundsInRoot: Rect?,
    sourceCornerRadius: Dp = 28.dp,
    sourceColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    targetColor: Color = MaterialTheme.colorScheme.surface,
    onCollapse: () -> Unit,
    onProgressChanged: (Float) -> Unit = {},
    content: @Composable (PillExpandController) -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val animProgress = remember { Animatable(if (visible) 1f else 0f) }
    var shouldCompose by remember { mutableStateOf(visible) }
    var overlayOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var lockedStartBounds by remember { mutableStateOf<Rect?>(null) }

    val controller = remember(animProgress, scope, onCollapse) {
        PillExpandController(animProgress, scope, onCollapse)
    }

    LaunchedEffect(visible) {
        if (visible) {
            lockedStartBounds = sourceBoundsInRoot
            shouldCompose = true
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 380, easing = BubbleMotion.EmphasizedEasing)
            )
        } else if (shouldCompose) {
            lockedStartBounds = sourceBoundsInRoot ?: lockedStartBounds
            animProgress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 300, easing = BubbleMotion.EmphasizedEasing)
            )
            shouldCompose = false
        }
    }

    val progress = animProgress.value
    LaunchedEffect(progress, shouldCompose) {
        onProgressChanged(if (shouldCompose) progress else 0f)
    }

    if (!shouldCompose) return

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                overlayOriginInRoot = coords.positionInRoot()
            }
    ) {
        val fullWidthDp = maxWidth
        val fullHeightDp = maxHeight
        val fullW = with(density) { fullWidthDp.toPx() }.coerceAtLeast(1f)
        val fullH = with(density) { fullHeightDp.toPx() }.coerceAtLeast(1f)
        val startCornerPx = with(density) { sourceCornerRadius.toPx() }

        val activeSource = if (visible) {
            lockedStartBounds ?: sourceBoundsInRoot
        } else {
            sourceBoundsInRoot ?: lockedStartBounds
        }

        val startRect = remember(activeSource, overlayOriginInRoot, fullW, fullH, density) {
            if (activeSource != null && activeSource.width > 8f && activeSource.height > 8f) {
                activeSource.translate(-overlayOriginInRoot.x, -overlayOriginInRoot.y)
            } else {
                val padX = with(density) { 14.dp.toPx() }
                val pillH = with(density) { 68.dp.toPx() }
                val bottomOffset = with(density) { 96.dp.toPx() }
                val bottom = (fullH - bottomOffset).coerceAtLeast(pillH)
                Rect(padX, bottom - pillH, (fullW - padX).coerceAtLeast(padX + 100f), bottom)
            }
        }

        val t = progress.coerceIn(0f, 1f)
        val curLeft = lerp(startRect.left, 0f, t)
        val curTop = lerp(startRect.top, 0f, t)
        val curW = lerp(startRect.width, fullW, t).coerceAtLeast(1f)
        val curH = lerp(startRect.height, fullH, t).coerceAtLeast(1f)
        val cornerT = ((t - 0.08f) / 0.92f).coerceIn(0f, 1f)
        val curCornerDp = lerpDp(sourceCornerRadius, 0.dp, cornerT)
        val surfaceBg = lerpColor(sourceColor, targetColor, (t * 1.45f).coerceIn(0f, 1f))
        val elevationDp = lerpDp(8.dp, 0.dp, t)
        val scrimAlpha = 0.34f * t

        // Background scrim (blocks touch bleed-through while modal is open/animating)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha))
                .pointerInput(visible) {
                    if (visible) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent()
                            }
                        }
                    }
                }
        )

        val curWidthDp = with(density) { curW.toDp() }
        val curHeightDp = with(density) { curH.toDp() }

        Surface(
            shape = RoundedCornerShape(curCornerDp),
            color = surfaceBg,
            shadowElevation = elevationDp,
            modifier = Modifier
                .offset { IntOffset(curLeft.roundToInt(), curTop.roundToInt()) }
                .size(width = curWidthDp, height = curHeightDp)
                .clip(RoundedCornerShape(curCornerDp))
        ) {
            val contentAlpha = ((t - 0.14f) / 0.56f).coerceIn(0f, 1f)
            val contentScale = lerp(0.92f, 1f, t)
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .requiredSize(width = fullWidthDp, height = fullHeightDp)
                        .graphicsLayer {
                            alpha = contentAlpha
                            scaleX = contentScale
                            scaleY = contentScale
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                        }
                ) {
                    content(controller)
                }
            }
        }
    }
}

fun Modifier.bubblePressEffect(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumHigh
        ),
        label = "m3_press_scale"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

data class BubbleNavItem(
    val label: String,
    val icon: ImageVector
)

/**
 * Floating Material 3 capsule navigation bar with a silky GPU-drawn pill indicator
 * synced directly to HorizontalPager's continuous [pagerPosition] — zero corner distortion,
 * zero oscillating bounce, and crisp Material 3 typography.
 */
@Composable
fun FloatingBubbleNavBar(
    items: List<BubbleNavItem>,
    selectedIndex: Int,
    pagerPosition: Float,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val clampedPos = pagerPosition.coerceIn(0f, (items.size - 1).toFloat())
    val indicatorColor = MaterialTheme.colorScheme.primaryContainer

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.97f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.34f)),
            shadowElevation = 10.dp,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
                    .drawBehind {
                        val count = items.size
                        if (count > 0) {
                            val slotWidth = size.width / count.toFloat()
                            val left = slotWidth * clampedPos
                            val corner = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                            drawRoundRect(
                                color = indicatorColor,
                                topLeft = Offset(left, 0f),
                                size = Size(slotWidth, size.height),
                                cornerRadius = corner
                            )
                        }
                    }
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = selectedIndex == index
                    val interaction = remember { MutableInteractionSource() }
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(200, easing = BubbleMotion.SmoothStandard),
                        label = "nav_item_color"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.05f else 1.0f,
                        animationSpec = BubbleMotion.bouncySpring(),
                        label = "nav_item_icon_scale"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .bubblePressEffect(interaction, 0.97f)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                onClick = { onSelect(index) }
                            )
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = contentColor,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Silky Material 3 sliding pill tab bar with dual-stiffness leading/trailing edge glide
 * drawn directly on Canvas — never stretches rounded corners and never bounces.
 */
@Composable
fun SlidingBubbleTabBar(
    items: List<BubbleNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compactLabels: Boolean = false,
    indicatorColor: Color = MaterialTheme.colorScheme.primary,
    activeContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    inactiveContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer
) {
    if (items.isEmpty()) return

    var prevIndex by remember { mutableIntStateOf(selectedIndex) }
    var movingRight by remember { mutableStateOf(true) }
    if (selectedIndex != prevIndex) {
        movingRight = selectedIndex > prevIndex
        prevIndex = selectedIndex
    }

    val leftPos by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = if (movingRight) 320f else 540f
        ),
        label = "sliding_pill_left"
    )
    val rightPos by animateFloatAsState(
        targetValue = (selectedIndex + 1).toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = if (movingRight) 540f else 320f
        ),
        label = "sliding_pill_right"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
                .drawBehind {
                    val count = items.size
                    if (count > 0) {
                        val slotWidth = size.width / count.toFloat()
                        val safeLeftIdx = min(leftPos, rightPos - 0.6f).coerceIn(0f, (count - 0.6f).coerceAtLeast(0f))
                        val safeRightIdx = max(rightPos, leftPos + 0.6f).coerceIn(0.6f, count.toFloat())
                        val pillLeft = slotWidth * safeLeftIdx
                        val pillWidth = (slotWidth * (safeRightIdx - safeLeftIdx)).coerceAtLeast(slotWidth * 0.6f)
                        val corner = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                        drawRoundRect(
                            color = indicatorColor,
                            topLeft = Offset(pillLeft, 0f),
                            size = Size(pillWidth, size.height),
                            cornerRadius = corner
                        )
                    }
                }
        ) {
            items.forEachIndexed { index, item ->
                val active = index == selectedIndex
                val fg by animateColorAsState(
                    targetValue = if (active) activeContentColor else inactiveContentColor,
                    animationSpec = tween(190, easing = BubbleMotion.SmoothStandard),
                    label = "sliding_tab_fg"
                )
                val interaction = remember { MutableInteractionSource() }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .bubblePressEffect(interaction, 0.97f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = { onSelect(index) }
                        )
                ) {
                    Icon(item.icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        style = if (compactLabels) {
                            MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.1.sp)
                        } else {
                            MaterialTheme.typography.labelSmall
                        },
                        fontWeight = FontWeight.SemiBold,
                        color = fg,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
