package com.app.archeonotex.ui.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.app.archeonotex.ui.theme.AppTextButton
import com.app.archeonotex.ui.theme.AppTheme
import com.app.archeonotex.ui.theme.NeutralBackground
import com.app.archeonotex.ui.theme.TerracottaPrimary
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
@Preview
fun OnboardingScreen(
    onFinish: () -> Unit = {}
) {

    val spacing = AppTheme.spacing
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = {onboardingPages.size})
    val lastPage = pagerState.currentPage == onboardingPages.size - 1

    Scaffold (
        containerColor = NeutralBackground,
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            HorizontalPager(state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth()) {
                    page ->
                val currentPageData = onboardingPages[page]
                Column(
                    modifier = Modifier.fillMaxSize().padding(top = spacing.large),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    Text(
                        text = stringResource(currentPageData.title),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = stringResource(currentPageData.description),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }


            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = spacing.large),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                onboardingPages.forEachIndexed { index, page ->
                    val isSelected = (pagerState.currentPage == index)
                    Box(
                        modifier = Modifier
                            .padding(spacing.extraSmall)
                            .size(if (isSelected) 12.dp else 8.dp)
                            .background(
                                color = if (isSelected) TerracottaPrimary else MaterialTheme.colorScheme.outlineVariant,
                                shape = CircleShape
                            )
                    )
                }
            }
        }









    }
}