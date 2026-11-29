package com.app.archeonotex.presentation.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.onboarding_btn_login_existing
import archeonotex.shared.generated.resources.onboarding_btn_next
import archeonotex.shared.generated.resources.onboarding_btn_skip
import archeonotex.shared.generated.resources.onboarding_finish_button
import archeonotex.shared.generated.resources.onboarding_page_indicator
import com.app.archeonotex.presentation.components.AppPrimaryButton
import com.app.archeonotex.presentation.components.AppTextButton
import com.app.archeonotex.presentation.theme.AppTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.absoluteValue
import kotlin.math.sin

/** Część ekranu (od góry) zajęta przez ilustrację warstw. */
private const val HeroFraction = 0.46f
private val SkipRowHeight = 56.dp
private val CardIconSize = 52.dp
private val PermissionIconSize = 30.dp
private val ContentMaxWidth = 480.dp

/** Udział koloru głównego w kolejnych warstwach (od najpłytszej do najgłębszej). */
private val LayerShades = listOf(0.12f, 0.22f, 0.34f, 0.48f)

/**
 * @param onFinish    koniec onboardingu (przejście do aplikacji bez konta).
 * @param onSignIn    logowanie na istniejące konto.
 */
@Composable
fun OnboardingScreen(
    onFinish: () -> Unit = {},
    onSignIn: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val lastIndex = onboardingPages.lastIndex
    val isLastPage = pagerState.currentPage == lastIndex

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val heroHeight = maxHeight * HeroFraction
            val cardAreaHeight = (heroHeight - innerPadding.calculateTopPadding() - SkipRowHeight)
                .coerceAtLeast(140.dp)

            StrataBackground(
                pagerState = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroHeight)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                SkipRow(
                    visible = !isLastPage,
                    onSkip = { scope.launch { pagerState.animateScrollToPage(lastIndex) } }
                )

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { index ->
                    OnboardingPageContent(
                        page = onboardingPages[index],
                        index = index,
                        pageCount = onboardingPages.size,
                        pagerState = pagerState,
                        cardAreaHeight = cardAreaHeight
                    )
                }

                OnboardingFooter(
                    pageCount = onboardingPages.size,
                    currentPage = pagerState.currentPage,
                    isLastPage = isLastPage,
                    onPrimaryClick = {
                        if (isLastPage) {
                            onFinish()
                        } else {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        }
                    },
                    onSignIn = onSignIn
                )
            }
        }
    }
}


@Composable
private fun StrataBackground(
    pagerState: PagerState,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val base = colors.background
    val earth = colors.primary
    val ink = colors.onSurface
    val layerColors = remember(base, earth) { LayerShades.map { lerp(base, earth, it) } }
    val pebbleColor = remember(earth, ink) { lerp(earth, ink, 0.4f).copy(alpha = 0.22f) }
    val gridColor = ink.copy(alpha = 0.05f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val progress = pagerState.currentPage + pagerState.currentPageOffsetFraction
        val twoPi = 2f * PI.toFloat()

        val gridStep = 28.dp.toPx()
        var gx = 0f
        while (gx <= w) {
            drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
            gx += gridStep
        }
        var gy = 0f
        while (gy <= h) {
            drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
            gy += gridStep
        }

        layerColors.forEachIndexed { i, color ->
            val top = h * (0.36f + i * 0.15f)
            val amplitude = h * (0.022f + 0.006f * i)
            val shift = progress * w * (0.20f - 0.04f * i)
            fun boundary(x: Float): Float =
                top + amplitude * sin((x + shift) / w * twoPi * 1.3f + i * 1.7f)

            val path = Path().apply {
                moveTo(0f, h)
                var x = 0f
                while (x < w) {
                    lineTo(x, boundary(x))
                    x += 8f
                }
                lineTo(w, boundary(w))
                lineTo(w, h)
                close()
            }
            drawPath(path = path, color = color)

            repeat(6) { j ->
                val xFraction = (j * 0.173f + i * 0.29f) % 1f
                val px = ((xFraction * w + shift * 0.5f) % w + w) % w
                val py = top + amplitude + h * 0.03f * ((j % 3) + 1)
                val radius = (1.5f + (i + j) % 3).dp.toPx()
                drawCircle(color = pebbleColor, radius = radius, center = Offset(px, py))
            }
        }

        val fadeTop = h * 0.88f
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, base),
                startY = fadeTop,
                endY = h
            ),
            topLeft = Offset(0f, fadeTop),
            size = Size(w, h - fadeTop)
        )
    }
}

@Composable
private fun SkipRow(
    visible: Boolean,
    onSkip: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = SkipRowHeight)
            .padding(horizontal = AppTheme.spacing.small),
        contentAlignment = Alignment.CenterEnd
    ) {
        AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
            AppTextButton(
                text = stringResource(Res.string.onboarding_btn_skip),
                onClick = onSkip
            )
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    index: Int,
    pageCount: Int,
    pagerState: PagerState,
    cardAreaHeight: Dp
) {
    val spacing = AppTheme.spacing
    val primary = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardAreaHeight),
            contentAlignment = Alignment.Center
        ) {
            FindCard(modifier = Modifier.heroScale(pagerState, index)) {
                when (page) {
                    is OnboardingPage.Feature -> Image(
                        painter = painterResource(page.icon),
                        contentDescription = null,
                        modifier = Modifier.size(CardIconSize),
                        colorFilter = ColorFilter.tint(primary)
                    )

                    is OnboardingPage.Permissions -> Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.large),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        page.items.forEach { item ->
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(PermissionIconSize)
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
                .padding(horizontal = spacing.screenHorizontal)
                .padding(top = spacing.large, bottom = spacing.large)
                .graphicsLayer { alpha = 1f - pagerState.offsetFor(index).coerceIn(0f, 1f) }
        ) {
            StepLabel(number = index + 1, total = pageCount)
            Spacer(modifier = Modifier.height(spacing.small))
            PageTitle(page.title)
            Spacer(modifier = Modifier.height(spacing.medium))

            when (page) {
                is OnboardingPage.Feature -> PageDescription(page.description)

                is OnboardingPage.Permissions -> {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                        page.items.forEach { item ->
                            PermissionRow(icon = item.icon, description = item.description)
                        }
                    }
                    Spacer(modifier = Modifier.height(spacing.large))
                    PageDescription(page.hint, small = true)
                }
            }
        }
    }
}

@Composable
private fun FindCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "findCard")
    val lift = transition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "findCardLift"
    )

    Surface(
        modifier = modifier.graphicsLayer { translationY = lift.value.dp.toPx() },
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 8.dp
    ) {
        Box(
            modifier = Modifier.padding(28.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Composable
private fun StepLabel(number: Int, total: Int) {
    Text(
        text = "${number.toString().padStart(2, '0')} / ${total.toString().padStart(2, '0')}",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun PageTitle(title: StringResource) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Start
    )
}

@Composable
private fun PageDescription(
    description: StringResource,
    small: Boolean = false
) {
    Text(
        text = stringResource(description),
        style = if (small) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Start
    )
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    description: StringResource
) {
    val spacing = AppTheme.spacing

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(spacing.large),
            horizontalArrangement = Arrangement.spacedBy(spacing.large),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(spacing.iconMedium)
                )
            }
            Text(
                text = stringResource(description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun OnboardingFooter(
    pageCount: Int,
    currentPage: Int,
    isLastPage: Boolean,
    onPrimaryClick: () -> Unit,
    onSignIn: (() -> Unit)?
) {
    val spacing = AppTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenHorizontal)
            .padding(bottom = spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PageIndicator(pageCount = pageCount, currentPage = currentPage)

        Spacer(modifier = Modifier.height(spacing.xxl))

        AppPrimaryButton(
            text = stringResource(
                if (isLastPage) Res.string.onboarding_finish_button else Res.string.onboarding_btn_next
            ),
            onClick = onPrimaryClick,
            modifier = Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
        )

        if (onSignIn != null) {
            Spacer(modifier = Modifier.height(spacing.small))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                this@Column.AnimatedVisibility(visible = isLastPage, enter = fadeIn(), exit = fadeOut()) {
                    AppTextButton(
                        text = stringResource(Res.string.onboarding_btn_login_existing),
                        onClick = onSignIn
                    )
                }
            }
        }
    }
}

@Composable
private fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    val description = stringResource(Res.string.onboarding_page_indicator, currentPage + 1, pageCount)

    Row(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            val width by animateDpAsState(
                targetValue = if (selected) 28.dp else 8.dp,
                label = "indicatorWidth"
            )
            val color by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                label = "indicatorColor"
            )
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

private fun PagerState.offsetFor(page: Int): Float =
    ((currentPage - page) + currentPageOffsetFraction).absoluteValue

private fun Modifier.heroScale(pagerState: PagerState, page: Int): Modifier = graphicsLayer {
    val scale = 0.85f + 0.15f * (1f - pagerState.offsetFor(page).coerceIn(0f, 1f))
    scaleX = scale
    scaleY = scale
}

@Preview
@Composable
private fun OnboardingScreenPreview() {
    AppTheme { OnboardingScreen(onSignIn = {}) }
}