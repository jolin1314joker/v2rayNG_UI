package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.ui.mobile.compose.CookieBackdrop
import com.v2ray.ang.ui.mobile.compose.CookieMorphToggle
import com.v2ray.ang.ui.mobile.compose.LocalPrismSurface
import com.v2ray.ang.ui.mobile.compose.PrismCorner
import com.v2ray.ang.ui.mobile.compose.PrismDockDestination
import com.v2ray.ang.ui.mobile.compose.PrismFloatingDock
import com.v2ray.ang.ui.mobile.compose.PrismTokens
import com.v2ray.ang.ui.mobile.main.MainAction

/**
 * FlClash-inspired Bento Status Hero Card with 12-lobed rotating CookieBackdrop
 * and 9-lobed Circle-to-Cookie morphing Start/Stop toggle.
 * Tapping the card tests the current server delay.
 */
@Composable
fun FlClashStatusHeroCard(
    displayText: String,
    isRunning: Boolean,
    onAction: (MainAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val prism = LocalPrismSurface.current
    val shape = RoundedCornerShape(PrismCorner.cardMobile)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .shadow(
                elevation = if (prism.isDark) 6.dp else 4.dp,
                shape = shape,
                ambientColor = prism.primary.copy(alpha = if (isRunning) 0.18f else 0.06f),
                spotColor = prism.primary.copy(alpha = if (isRunning) 0.22f else 0.08f),
            )
            .clip(shape)
            .background(prism.card)
            .border(
                width = 0.75.dp,
                color = if (isRunning) prism.primary.copy(alpha = 0.28f) else prism.outlineVariant,
                shape = shape,
            )
            .clickable { onAction(MainAction.TestCurrentServer) }
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isRunning) PrismTokens.Success else prism.onSurfaceVariant.copy(alpha = 0.45f))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (isRunning) R.string.notification_content_running else R.string.app_name
                        ),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isRunning) PrismTokens.Success else prism.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = prism.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { contentDescription = displayText },
                )
            }

            Box(
                modifier = Modifier.size(72.dp),
                contentAlignment = Alignment.Center,
            ) {
                CookieBackdrop(
                    running = isRunning,
                    accentColor = prism.primary,
                    modifier = Modifier.size(72.dp),
                )
                CookieMorphToggle(
                    running = isRunning,
                    onClick = { onAction(MainAction.ToggleService) },
                    size = 56.dp,
                )
            }
        }
    }
}

/**
 * FlClash-inspired Liquid Glass Floating Navigation Dock at the bottom of MainScreen.
 */
@Composable
fun MainBottomBar(
    displayText: String,
    isRunning: Boolean,
    isDarkTheme: Boolean,
    onAction: (MainAction) -> Unit,
    onNavigate: (MainDestination) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val destinations = listOf(
        PrismDockDestination("servers", stringResource(R.string.title_server), R.drawable.ic_play_24dp),
        PrismDockDestination("subs", stringResource(R.string.title_sub_setting), R.drawable.ic_subscriptions_24dp),
        PrismDockDestination("routing", stringResource(R.string.routing_settings_title), R.drawable.ic_routing_24dp),
        PrismDockDestination("logs", stringResource(R.string.title_logcat), R.drawable.ic_logcat_24dp),
        PrismDockDestination("settings", stringResource(R.string.title_settings), R.drawable.ic_settings_24dp),
    )

    Box(
        modifier = modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(top = 6.dp, bottom = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        PrismFloatingDock(
            destinations = destinations,
            selectedIndex = 0,
            onSelect = { index ->
                when (index) {
                    1 -> onNavigate(MainDestination.Subscriptions)
                    2 -> onNavigate(MainDestination.Routing)
                    3 -> onNavigate(MainDestination.Logcat)
                    4 -> onNavigate(MainDestination.Settings)
                    else -> onAction(MainAction.LocateSelectedServer)
                }
            },
        )
    }
}
