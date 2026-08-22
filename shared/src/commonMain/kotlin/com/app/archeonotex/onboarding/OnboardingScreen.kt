package com.app.archeonotex.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.onboarding_btn_next
import archeonotex.shared.generated.resources.onboarding_btn_start_project
import archeonotex.shared.generated.resources.onboarding_finish_button
import com.app.archeonotex.presentation.components.AppPrimaryButton
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.NeutralBackground
import com.app.archeonotex.presentation.theme.TerracottaPrimary
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Preview
@Composable
fun OnboardingScreenPreview(){
    AppTheme { OnboardingScreen() }

}



@Composable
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
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = spacing.medium, top = 100.dp)
                    )
                    Image(
                        painter = painterResource(currentPageData.image),
                        contentDescription = null,
                        modifier = Modifier.size(150.dp).padding(bottom = spacing.huge, top = spacing.medium)
                    )
                    Text(
                        text = stringResource(currentPageData.description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(30.dp)
                    )

                }
            }



            AppPrimaryButton(
                text = if (lastPage) stringResource(Res.string.onboarding_finish_button) else stringResource(Res.string.onboarding_btn_next),
                onClick = { scope.launch {
                    if (lastPage) {
                        onFinish()
                    } else {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1) }}
                    }
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = spacing.large, top = spacing.extraLarge),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                onboardingPages.forEachIndexed { index, page ->
                    val isSelected = (pagerState.currentPage == index)
                    Box(
                        modifier = Modifier
                            .padding(spacing.extraSmall)
                            .height(8.dp)
                            .size(if (isSelected) 24.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                color = if (isSelected) TerracottaPrimary
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                }
            }
        }
    }


}

