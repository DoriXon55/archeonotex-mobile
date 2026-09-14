package com.app.archeonotex.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.app.archeonotex.presentation.theme.AppShapes
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.dashboard.model.ProjectUiItem


@Composable
fun ProjectCard(
    projectUiItem: ProjectUiItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.width(260.dp).wrapContentHeight(),
        shape = MaterialTheme.shapes.medium,
    ) {

            Column(modifier = Modifier.padding(16.dp)) {
                Text(projectUiItem.title)
                Text(projectUiItem.location)
                Text(projectUiItem.formattedDate)
            }




    }

}