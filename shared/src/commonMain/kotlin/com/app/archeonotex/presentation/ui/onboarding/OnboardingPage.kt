package com.app.archeonotex.presentation.ui.onboarding

import androidx.compose.ui.graphics.vector.ImageVector
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.ic_deadlines
import archeonotex.shared.generated.resources.ic_fast_data
import archeonotex.shared.generated.resources.ic_offline
import archeonotex.shared.generated.resources.img_ready
import archeonotex.shared.generated.resources.onboarding_desc_1
import archeonotex.shared.generated.resources.onboarding_desc_2
import archeonotex.shared.generated.resources.onboarding_desc_3
import archeonotex.shared.generated.resources.onboarding_desc_5
import archeonotex.shared.generated.resources.onboarding_perm_camera
import archeonotex.shared.generated.resources.onboarding_perm_hint
import archeonotex.shared.generated.resources.onboarding_perm_location
import archeonotex.shared.generated.resources.onboarding_perm_mic
import archeonotex.shared.generated.resources.onboarding_title_1
import archeonotex.shared.generated.resources.onboarding_title_2
import archeonotex.shared.generated.resources.onboarding_title_3
import archeonotex.shared.generated.resources.onboarding_title_4
import archeonotex.shared.generated.resources.onboarding_title_5
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource


sealed interface OnboardingPage {
    val title: StringResource

    data class Feature(
        override val title: StringResource,
        val description: StringResource,
        val icon: DrawableResource
    ) : OnboardingPage

    data class Permissions(
        override val title: StringResource,
        val items: List<PermissionItem>,
        val hint: StringResource
    ) : OnboardingPage


}

data class PermissionItem(
    val icon: ImageVector,
    val description: StringResource
)

val onboardingPages: List<OnboardingPage> = listOf(
    OnboardingPage.Feature(
        title = Res.string.onboarding_title_1,
        description = Res.string.onboarding_desc_1,
        icon = Res.drawable.ic_deadlines
    ),
    OnboardingPage.Feature(
        title = Res.string.onboarding_title_2,
        description = Res.string.onboarding_desc_2,
        icon = Res.drawable.ic_offline
    ),
    OnboardingPage.Feature(
        title = Res.string.onboarding_title_3,
        description = Res.string.onboarding_desc_3,
        icon = Res.drawable.ic_fast_data
    ),
    OnboardingPage.Permissions(
        title = Res.string.onboarding_title_4,
        items = listOf(
            PermissionItem(OnboardingIcons.Camera, Res.string.onboarding_perm_camera),
            PermissionItem(OnboardingIcons.Location, Res.string.onboarding_perm_location),
            PermissionItem(OnboardingIcons.Microphone, Res.string.onboarding_perm_mic)
        ),
        hint = Res.string.onboarding_perm_hint
    ),
    OnboardingPage.Feature(
        title = Res.string.onboarding_title_5,
        description = Res.string.onboarding_desc_5,
        icon = Res.drawable.img_ready
    )
)