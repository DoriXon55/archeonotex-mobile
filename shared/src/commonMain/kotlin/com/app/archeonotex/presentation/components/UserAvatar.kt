import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.dashboard_avatar_description
import com.app.archeonotex.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun UserAvatar(username: String?, modifier: Modifier = Modifier) {
    val initials = username
        ?.trim()
        ?.split(Regex("\\s+"))
        ?.filter { it.isNotEmpty() }
        ?.take(2)
        ?.joinToString("") { it.first().uppercase() }
        .orEmpty()

    Box(
        modifier = modifier
            .size(AppTheme.spacing.giant)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (initials.isNotEmpty()) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        } else {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = stringResource(Res.string.dashboard_avatar_description),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}