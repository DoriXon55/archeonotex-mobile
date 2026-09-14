package com.app.archeonotex.presentation.ui.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.circle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.ic_fast_data
import archeonotex.shared.generated.resources.onboarding_btn_next
import com.app.archeonotex.presentation.components.AppSecondaryButton
import com.app.archeonotex.presentation.components.NavBar
import com.app.archeonotex.presentation.components.ProjectList
import com.app.archeonotex.presentation.components.ReminderList
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.dashboard.model.DashboardPreviewData
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid










@Composable
fun DashboardScreen(
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
    modifier: Modifier = Modifier
)
{



    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->




        Column(modifier = Modifier.fillMaxSize()
            .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally)
        {
            Row(modifier = Modifier.fillMaxWidth()
                .padding(horizontal = AppTheme.spacing.screenHorizontal),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically)
            {

                Column(
                ) {
                    Text(
                        "Dzień dobry, ${state.username}",
                        style = MaterialTheme.typography.headlineMedium

                    )
                    Text("Gotowy na kolejne wyzwania?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }




                Image(
                    painter = painterResource(resource = Res.drawable.ic_fast_data),
                    contentDescription = "User profile picture",
                    contentScale = ContentScale.Crop,
                    modifier = modifier
                        .size(48.dp)
                        .clip(CircleShape)
                )

            }

            Column () {

                Text("Ostatnie projekty",
                    modifier = modifier.padding(top = 10.dp, start = 10.dp))

                ProjectList(
                    projects = state.recentProjects,
                    onAction = {}
                )
            }


            Column {
                Text("Przypomnienia na dzisiaj",
                    modifier = modifier.padding(top = 10.dp, start = 10.dp))

                ReminderList(
                    reminders = state.reminders,
                    onAction = {}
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