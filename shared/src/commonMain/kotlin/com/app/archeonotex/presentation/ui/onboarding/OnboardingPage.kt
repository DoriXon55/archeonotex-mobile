package com.app.archeonotex.presentation.ui.onboarding

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.ui.graphics.vector.ImageVector
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.onboarding_desc_1
import archeonotex.shared.generated.resources.onboarding_desc_2
import archeonotex.shared.generated.resources.onboarding_desc_3
import archeonotex.shared.generated.resources.onboarding_desc_5
import archeonotex.shared.generated.resources.onboarding_perm_camera
import archeonotex.shared.generated.resources.onboarding_perm_camera_name
import archeonotex.shared.generated.resources.onboarding_perm_hint
import archeonotex.shared.generated.resources.onboarding_perm_location
import archeonotex.shared.generated.resources.onboarding_perm_location_name
import archeonotex.shared.generated.resources.onboarding_perm_mic
import archeonotex.shared.generated.resources.onboarding_perm_mic_name
import archeonotex.shared.generated.resources.onboarding_title_1
import archeonotex.shared.generated.resources.onboarding_title_2
import archeonotex.shared.generated.resources.onboarding_title_3
import archeonotex.shared.generated.resources.onboarding_title_4
import archeonotex.shared.generated.resources.onboarding_title_5
import org.jetbrains.compose.resources.StringResource

sealed interface OnboardingPage {
    val title: StringResource

    data class Feature(
        override val title: StringResource,
        val description: StringResource,
        val preview: OnboardingPreview
    ) : OnboardingPage

    data class Permissions(
        override val title: StringResource,
        val items: List<PermissionItem>,
        val hint: StringResource
    ) : OnboardingPage
}

enum class OnboardingPreview { Deadlines, Offline, FieldData, Ready }

data class PermissionItem(
    val icon: ImageVector,
    val name: StringResource,
    val description: StringResource
)

val onboardingPages: List<OnboardingPage> = listOf(
    OnboardingPage.Feature(
        title = Res.string.onboarding_title_1,
        description = Res.string.onboarding_desc_1,
        preview = OnboardingPreview.Deadlines
    ),
    OnboardingPage.Feature(
        title = Res.string.onboarding_title_2,
        description = Res.string.onboarding_desc_2,
        preview = OnboardingPreview.Offline
    ),
    OnboardingPage.Feature(
        title = Res.string.onboarding_title_3,
        description = Res.string.onboarding_desc_3,
        preview = OnboardingPreview.FieldData
    ),
    OnboardingPage.Permissions(
        title = Res.string.onboarding_title_4,
        items = listOf(
            PermissionItem(Icons.Outlined.PhotoCamera, Res.string.onboarding_perm_camera_name, Res.string.onboarding_perm_camera),
            PermissionItem(Icons.Outlined.LocationOn, Res.string.onboarding_perm_location_name, Res.string.onboarding_perm_location),
            PermissionItem(Icons.Outlined.Mic, Res.string.onboarding_perm_mic_name, Res.string.onboarding_perm_mic)
        ),
        hint = Res.string.onboarding_perm_hint
    ),
    OnboardingPage.Feature(
        title = Res.string.onboarding_title_5,
        description = Res.string.onboarding_desc_5,
        preview = OnboardingPreview.Ready
    )
)