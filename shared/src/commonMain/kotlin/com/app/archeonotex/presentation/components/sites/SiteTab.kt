package com.app.archeonotex.presentation.components.sites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.project_details_empty_sites_description
import archeonotex.shared.generated.resources.project_details_empty_sites_title
import archeonotex.shared.generated.resources.site_card_counts
import archeonotex.shared.generated.resources.site_card_last_entry
import archeonotex.shared.generated.resources.site_no_azp
import com.app.archeonotex.presentation.components.EmptyState
import com.app.archeonotex.presentation.components.ListCard
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.theme.NeutralOnSurfaceSubtle
import com.app.archeonotex.presentation.theme.tabularNumbers
import com.app.archeonotex.presentation.ui.items.SiteUiItem
import org.jetbrains.compose.resources.stringResource

@Composable
fun SiteTab(
    sites: List<SiteUiItem>,
    onSiteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing

    if (sites.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth()) {
            EmptyState(
                icon = Icons.Outlined.LocationOn,
                title = stringResource(Res.string.project_details_empty_sites_title),
                description = stringResource(Res.string.project_details_empty_sites_description),
                modifier = Modifier.padding(horizontal = spacing.screenHorizontal, vertical = spacing.large)
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = spacing.screenHorizontal,
            end = spacing.screenHorizontal,
            top = spacing.large,
            bottom = spacing.large
        )
    ) {
        item(key = "sites") {
            ListCard(
                items = sites,
                itemKey = { it.id.toString() }
            ) { site ->
                SiteRow(site = site, onClick = { onSiteClick(site.id.toString()) })
            }
        }
    }
}

@Composable
private fun SiteRow(
    site: SiteUiItem,
    onClick: () -> Unit,
) {
    val spacing = AppTheme.spacing
    val detailStyle = MaterialTheme.typography.bodyMedium.tabularNumbers
    val detailColor = MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = spacing.large, top = spacing.large, bottom = spacing.large, end = spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)
        ) {
            Text(
                text = site.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = site.azp ?: stringResource(Res.string.site_no_azp),
                style = detailStyle,
                color = detailColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(
                    Res.string.site_card_counts,
                    site.noteCount.toString(),
                    site.artifactCount.toString()
                ),
                style = detailStyle,
                color = detailColor
            )
            site.lastEntry?.let { lastEntry ->
                Text(
                    text = stringResource(Res.string.site_card_last_entry, lastEntry),
                    style = detailStyle,
                    color = detailColor
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = NeutralOnSurfaceSubtle,
            modifier = Modifier.size(spacing.iconMedium)
        )
    }
}