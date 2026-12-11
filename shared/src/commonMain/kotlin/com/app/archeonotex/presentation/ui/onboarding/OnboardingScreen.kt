package com.app.archeonotex.presentation.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.onboarding_btn_login_existing
import archeonotex.shared.generated.resources.onboarding_btn_next
import archeonotex.shared.generated.resources.onboarding_btn_skip
import archeonotex.shared.generated.resources.onboarding_finish_button
import archeonotex.shared.generated.resources.onboarding_page_indicator
import com.app.archeonotex.presentation.components.AppIconTile
import com.app.archeonotex.presentation.components.AppPrimaryButton
import com.app.archeonotex.presentation.components.AppTextButton
import com.app.archeonotex.presentation.theme.AppTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.absoluteValue

private const val AppName = "ArcheoNoteX"

private val TopBarHeight = 64.dp
private val PreviewMinHeight = 200.dp
private val PreviewMaxHeight = 280.dp
private const val PreviewHeightFraction = 0.5f

private val ContentMaxWidth = 480.dp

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OnboardingTopBar(
                showSkip = !isLastPage,
                onSkip = { scope.launch { pagerState.animateScrollToPage(lastIndex) } }
            )

            HorizontalPager(
                state = pagerState,
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { index ->
                OnboardingPageContent(
                    page = onboardingPages[index],
                    index = index,
                    pagerState = pagerState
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

@Composable
private fun OnboardingTopBar(
    showSkip: Boolean,
    onSkip: () -> Unit
) {
    val spacing = AppTheme.spacing

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(TopBarHeight)
            .padding(start = spacing.screenHorizontal, end = spacing.small),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = AppName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        AnimatedVisibility(visible = showSkip, enter = fadeIn(), exit = fadeOut()) {
            AppTextButton(
                text = stringResource(Res.string.onboarding_btn_skip),
                onClick = onSkip,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    index: Int,
    pagerState: PagerState
) {
    val spacing = AppTheme.spacing

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val previewHeight = (maxHeight * PreviewHeightFraction).coerceIn(PreviewMinHeight, PreviewMaxHeight)

        Column(
            modifier = Modifier
                .widthIn(max = ContentMaxWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.screenHorizontal)
                .padding(top = spacing.extraSmall, bottom = spacing.large)
                .graphicsLayer { alpha = 1f - pagerState.offsetFor(index).coerceIn(0f, 1f) }
        ) {
            when (page) {
                is OnboardingPage.Feature -> {
                    PreviewPanel(height = previewHeight) {
                        OnboardingPreviewContent(page.preview)
                    }
                    Spacer(modifier = Modifier.height(spacing.huge))
                    PageTitle(page.title)
                    Spacer(modifier = Modifier.height(spacing.medium))
                    Text(
                        text = stringResource(page.description),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is OnboardingPage.Permissions -> {
                    PageTitle(page.title)
                    Spacer(modifier = Modifier.height(spacing.xxl))
                    PermissionList(page.items)
                    Spacer(modifier = Modifier.height(spacing.large))
                    PermissionHint(page.hint)
                }
            }
        }
    }
}

@Composable
private fun PreviewPanel(
    height: Dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val spacing = AppTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clearAndSetSemantics { }
            .padding(horizontal = spacing.extraLarge, vertical = spacing.xxl),
        verticalArrangement = Arrangement.spacedBy(spacing.medium, Alignment.CenterVertically),
        content = content
    )
}

@Composable
private fun PageTitle(title: StringResource) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.semantics { heading() }
    )
}

@Composable
private fun PermissionList(items: List<PermissionItem>) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            items.forEachIndexed { i, item ->
                if (i > 0) {
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
                PermissionRow(item)
            }
        }
    }
}

@Composable
private fun PermissionRow(item: PermissionItem) {
    val spacing = AppTheme.spacing

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { }
            .padding(spacing.large),
        horizontalArrangement = Arrangement.spacedBy(spacing.large),
        verticalAlignment = Alignment.Top
    ) {
        AppIconTile(icon = item.icon)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(item.name),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(item.description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PermissionHint(hint: StringResource) {
    val spacing = AppTheme.spacing

    Row(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(spacing.iconSmall)
        )
        Text(
            text = stringResource(hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
            .padding(top = spacing.large, bottom = spacing.large),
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
                    .heightIn(min = spacing.touchTarget),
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
                targetValue = if (selected) 24.dp else 8.dp,
                label = "indicatorWidth"
            )
            val color by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.outline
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

@Preview
@Composable
private fun OnboardingScreenPreview() {
    AppTheme { OnboardingScreen(onSignIn = {}) }
}