package com.app.archeonotex.presentation.components.sites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.project_details_empty_sites_description
import archeonotex.shared.generated.resources.project_details_empty_sites_title
import com.app.archeonotex.presentation.components.EmptyState
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.items.SiteUiItem
import org.jetbrains.compose.resources.stringResource

@Composable
fun SiteTab(
    sites: List<SiteUiItem>,
    onSiteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = AppTheme.spacing.screenHorizontal,
            end = AppTheme.spacing.screenHorizontal,
            top = 12.dp,
            bottom = 88.dp
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (sites.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Default.LocationOn,
                    title = stringResource(Res.string.project_details_empty_sites_title),
                    description = stringResource(Res.string.project_details_empty_sites_description),
                )
            }
        }
        items(sites, key = { it.id.toString() }) { site ->
            SiteCard(site = site, onClick = { onSiteClick(site.id.toString()) })
        }
    }
}