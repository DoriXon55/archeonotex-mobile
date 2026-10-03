package com.app.archeonotex.presentation.ui.project.details

import androidx.lifecycle.ViewModel
import com.app.archeonotex.domain.repository.artifact.ArtifactRepository
import com.app.archeonotex.domain.repository.note.NoteRepository
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.reminder.ReminderRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine

class ProjectDetailsViewModel(
    private val artifactRepository: ArtifactRepository,
    private val projectRepository: ProjectRepository,
    private val reminderRepository: ReminderRepository,
    private val noteRepository: NoteRepository
) : ViewModel() {





}