package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BasitColors

/**
 * Official BASIT (باسط) Circular 3D Gold & Purple Medallion Logo
 * loaded directly from the authentic official brand asset (R.drawable.basit_official_logo).
 */
@Composable
fun BasitLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 3.dp,
                shape = CircleShape,
                ambientColor = BasitColors.RoyalGoldDeep.copy(alpha = 0.35f),
                spotColor = BasitColors.BurgundyDeep.copy(alpha = 0.25f),
            )
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.basit_official_logo),
            contentDescription = stringResource(R.string.cd_brand_logo),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/**
 * Official medallion emblem paired with bilingual wordmark (باسط / BASIT) and optional tagline.
 */
@Composable
fun BasitBrandHeader(
    modifier: Modifier = Modifier,
    markSize: Dp = 42.dp,
    lightText: Boolean = false,
    showTagline: Boolean = false,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BasitLogoMark(size = markSize)
        Column(verticalArrangement = Arrangement.spacedBy((-4).dp)) {
            Text(
                text = stringResource(R.string.brand_ar),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp,
                ),
                color = if (lightText) Color.White else BasitColors.BurgundyDeep,
            )
            Text(
                text = stringResource(R.string.brand_en),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp,
                    fontSize = 10.sp,
                ),
                color = if (lightText) BasitColors.RoyalGoldLight else BasitColors.RoyalGoldDeep,
            )
            if (showTagline) {
                Text(
                    text = stringResource(R.string.brand_tagline),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                    color = if (lightText) Color.White.copy(alpha = 0.88f) else BasitColors.TextSecondary,
                )
            }
        }
    }
}
