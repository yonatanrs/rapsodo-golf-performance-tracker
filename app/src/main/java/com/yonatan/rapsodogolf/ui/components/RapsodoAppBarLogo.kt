package com.yonatan.rapsodogolf.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yonatan.rapsodogolf.R
import com.yonatan.rapsodogolf.ui.theme.LocalThemeController

@Composable
fun RapsodoAppBarLogo(
    modifier: Modifier = Modifier,
    width: Dp = 132.dp,
    height: Dp = 34.dp
) {
    val themeController = LocalThemeController.current

    if (themeController.isDark) {
        Surface(
            modifier = modifier,
            color = Color.White.copy(alpha = 0.96f),
            shape = RoundedCornerShape(12.dp)
        ) {
            RapsodoLogoImage(
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 5.dp)
                    .width(width)
                    .height(height)
            )
        }
    } else {
        RapsodoLogoImage(
            modifier = modifier
                .width(width)
                .height(height)
        )
    }
}

@Composable
private fun RapsodoLogoImage(
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.rapsodo_logo),
        contentDescription = "Rapsodo logo",
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}
