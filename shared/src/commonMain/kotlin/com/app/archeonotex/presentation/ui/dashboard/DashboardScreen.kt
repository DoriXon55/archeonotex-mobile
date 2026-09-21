package com.app.archeonotex.presentation.ui.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.dashboard_greeting
import archeonotex.shared.generated.resources.dashboard_recent_projects
import archeonotex.shared.generated.resources.dashboard_reminders
import archeonotex.shared.generated.resources.dashboard_subtitle
import archeonotex.shared.generated.resources.ic_fast_data
import com.app.archeonotex.presentation.components.ProjectList
import com.app.archeonotex.presentation.components.ReminderList
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.dashboard.model.DashboardPreviewData
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource










@Composable
fun DashboardScreen(
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
    modifier: Modifier = Modifier
)
{
    val scrollState = rememberScrollState()



    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->




        Column(modifier = Modifier.fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally)
        {
            Row(modifier = Modifier.fillMaxWidth()
                .padding(horizontal = AppTheme.spacing.screenHorizontal,
                    vertical = AppTheme.spacing.medium),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically)
            {

                Column(
                ) {
                    Text(
                        text = stringResource(Res.string.dashboard_greeting, state.username),
                        style = MaterialTheme.typography.headlineMedium

                    )
                    Text(
                        text = stringResource(Res.string.dashboard_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }




                Image(
                    painter = painterResource(resource = Res.drawable.ic_fast_data),
                    contentDescription = "User profile picture",
                    contentScale = ContentScale.Crop,
                    modifier = modifier
                        .size(AppTheme.spacing.giant)
                        .clip(CircleShape)
                )

            }

            Spacer(modifier = Modifier.height(AppTheme.spacing.large))

            Column {
                Text(
                    text = stringResource(Res.string.dashboard_recent_projects),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .padding(horizontal = AppTheme.spacing.screenHorizontal)
                        .padding(bottom = AppTheme.spacing.small)
                )
                ProjectList(
                    projects = state.recentProjects,
                    onAction = onAction
                )
            }

            Spacer(modifier = Modifier.height(AppTheme.spacing.extraLarge))


            Column(
                modifier = Modifier.padding(horizontal = AppTheme.spacing.screenHorizontal)
            ) {
                Text(
                    text = stringResource(Res.string.dashboard_reminders),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = AppTheme.spacing.small)
                )
                ReminderList(
                    reminders = state.activeReminders,
                    onAction = onAction
                )
            }






        }


    }

}


@Preview(showBackground = true, name = "Pełny ekran - Sukces")
@Composable
private fun DashboardScreenPreview() {
    AppTheme {
        DashboardScreen(
            state = DashboardPreviewData.successState,
            onAction = {}
        )
    }
}

@Preview(showBackground = true, name = "Ekran - Ładowanie")
@Composable
private fun DashboardScreenLoadingPreview() {
    AppTheme {
        DashboardScreen(
            state = DashboardPreviewData.loadingState,
            onAction = {}
        )
    }
}