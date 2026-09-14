package com.app.archeonotex.presentation.ui.onboarding

import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.ic_deadlines
import archeonotex.shared.generated.resources.ic_fast_data
import archeonotex.shared.generated.resources.ic_offline
import archeonotex.shared.generated.resources.img_ready
import archeonotex.shared.generated.resources.onboarding_desc_1
import archeonotex.shared.generated.resources.onboarding_desc_2
import archeonotex.shared.generated.resources.onboarding_desc_3
import archeonotex.shared.generated.resources.onboarding_perm_camera
import archeonotex.shared.generated.resources.onboarding_title_1
import archeonotex.shared.generated.resources.onboarding_title_2
import archeonotex.shared.generated.resources.onboarding_title_3
import archeonotex.shared.generated.resources.onboarding_title_4
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

data class OnboardingPage(
    val title: StringResource,
    val description: StringResource,
    val image: DrawableResource
)

val onboardingPages = listOf(
    OnboardingPage(
        title = Res.string.onboarding_title_1,
        description = Res.string.onboarding_desc_1,
        image = Res.drawable.ic_deadlines
    ),
    OnboardingPage(
        title = Res.string.onboarding_title_2,
        description = Res.string.onboarding_desc_2,
        image = Res.drawable.ic_offline
    ),
    OnboardingPage(
        title = Res.string.onboarding_title_3,
        description = Res.string.onboarding_desc_3,
        image = Res.drawable.ic_fast_data
    ),
    OnboardingPage(
        title = Res.string.onboarding_title_4,
        description = Res.string.onboarding_perm_camera,
        image = Res.drawable.img_ready
    )
)