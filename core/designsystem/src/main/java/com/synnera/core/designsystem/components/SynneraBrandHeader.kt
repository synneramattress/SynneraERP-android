package com.synnera.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.synnera.core.designsystem.R
import com.synnera.core.designsystem.theme.SynneraBrandColors
import com.synnera.core.designsystem.theme.SynneraSpacing
import com.synnera.core.designsystem.theme.SynneraThemeTokens

/**
 * Signature brand header shared by all Synnera applications.
 * Combines the royal purple (#330066) flowing wave artwork with luminous gold (#FFD700)
 * typography accents and the Synnera monogram emblem.
 */
@Composable
fun SynneraBrandHeader(
    appTitle: String,
    applicationId: String,
    badgeLabel: String,
    modifier: Modifier = Modifier,
) {
    val brandGold = SynneraThemeTokens.extendedColors.brandGold
    val brandDeepPurple = SynneraThemeTokens.extendedColors.brandDeepPurple
    val brandPurple = SynneraThemeTokens.extendedColors.brandPurple

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("synnera_brand_header"),
        shape = MaterialTheme.shapes.large,
        color = brandPurple,
        shadowElevation = 6.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(228.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_synnera_wave_banner),
                contentDescription = stringResource(id = R.string.synnera_hero_banner_content_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                brandDeepPurple.copy(alpha = 0.92f),
                                brandPurple.copy(alpha = 0.78f),
                                brandDeepPurple.copy(alpha = 0.45f),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(SynneraSpacing.lg),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.img_synnera_emblem),
                            contentDescription = stringResource(id = R.string.synnera_emblem_content_description),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = 1.5.dp,
                                    color = brandGold.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(14.dp),
                                ),
                        )
                        Spacer(modifier = Modifier.width(SynneraSpacing.sm))
                        Column {
                            Text(
                                text = stringResource(id = R.string.synnera_brand_name),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    letterSpacing = 2.6.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = brandGold,
                            )
                            Text(
                                text = stringResource(id = R.string.synnera_company_name),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.80f),
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = brandGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, brandGold.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = brandGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = appTitle,
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        modifier = Modifier.testTag("synnera_app_title"),
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(2.dp)
                                .background(brandGold, CircleShape),
                        )
                        Spacer(modifier = Modifier.width(SynneraSpacing.xs))
                        Text(
                            text = SynneraBrandColors.TAGLINE,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontStyle = FontStyle.Italic,
                                letterSpacing = 0.4.sp,
                            ),
                            color = brandGold.copy(alpha = 0.95f),
                            modifier = Modifier.testTag("synnera_tagline"),
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = applicationId,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.testTag("synnera_application_id"),
                    )
                }
            }
        }
    }
}
