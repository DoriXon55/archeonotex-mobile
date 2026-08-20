package com.app.archeonotex.ui.onboarding

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.tooling.preview.Preview
import com.app.archeonotex.ui.theme.AppTextButton
import com.app.archeonotex.ui.theme.AppTheme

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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(){
                AppTextButton(
                    text = "Pomiń",
                    onClick = {},
                )
            }
        },
    ) {

    }
}