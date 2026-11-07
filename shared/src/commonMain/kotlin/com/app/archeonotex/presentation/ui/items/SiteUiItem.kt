package com.app.archeonotex.presentation.ui.items

import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.domain.model.Note
import com.app.archeonotex.domain.model.Site
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.uuid.Uuid

data class SiteUiItem(
    val id: Uuid,
    val title: String,
    val azp: String?,
    val noteCount: Int,
    val artifactCount: Int,
    val lastEntry: String?,
)

data class SiteOption(val id: String, val label: String)

fun Site.toOption(): SiteOption = SiteOption(id = id.toString(), label = label)

fun List<Site>.toUiItems(
    notes: List<Note>,
    artifacts: List<Artifact>,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): List<SiteUiItem> {
    val notesBySite = notes.groupBy { it.siteId }
    val artifactsBySite = artifacts.groupBy { it.siteId }
    return map { site ->
        val siteNotes = notesBySite[site.id].orEmpty()
        val siteArtifacts = artifactsBySite[site.id].orEmpty()
        val last = (siteNotes.map { it.recordedAt } + siteArtifacts.map { it.recordedAt }).maxOrNull()
        SiteUiItem(
            id = site.id,
            title = site.label,
            azp = site.azpLabel,
            noteCount = siteNotes.size,
            artifactCount = siteArtifacts.size,
            lastEntry = last?.toLocalDateTime(timeZone)?.date?.toString()?.split('-')?.let { (y, m, d) -> "$d.$m.$y" },
        )
    }
}