package com.yonatan.rapsodogolf.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yonatan.rapsodogolf.R

@Immutable
data class RapsodoSlide(
    val title: String,
    val subtitle: String,
    val tag: String,
    @DrawableRes val imageRes: Int
)

object RapsodoBrandAsset {
    @DrawableRes
    val GolfPromotion: Int = R.drawable.rapsodo_golf_promo

    @DrawableRes
    val GolfRange: Int = R.drawable.rapsodo_golf_range

    @DrawableRes
    val ProductShowcase: Int = R.drawable.rapsodo_pro_device

    @DrawableRes
    val BrandLogo: Int = R.drawable.rapsodo_logo

    @DrawableRes
    val ProLogo: Int = BrandLogo

    val HomeSlides: List<RapsodoSlide> = listOf(
        RapsodoSlide(
            title = "Launch monitor insights",
            subtitle = "Track ball speed, carry distance, launch angle, spin rate, and club performance.",
            tag = "Golf analytics",
            imageRes = GolfPromotion
        ),
        RapsodoSlide(
            title = "Built for range sessions",
            subtitle = "Review every shot and understand performance patterns across different clubs.",
            tag = "Shot history",
            imageRes = GolfRange
        ),
        RapsodoSlide(
            title = "Performance lab view",
            subtitle = "A clean mobile experience inspired by modern launch monitor workflows.",
            tag = "Rapsodo style",
            imageRes = ProductShowcase
        )
    )
}

@Composable
fun RapsodoImageSlider(
    modifier: Modifier = Modifier,
    slides: List<RapsodoSlide> = RapsodoBrandAsset.HomeSlides
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        slides.forEach { slide ->
            RapsodoSliderCard(slide = slide)
        }
    }
}

@Composable
private fun RapsodoSliderCard(
    slide: RapsodoSlide,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(312.dp)
            .aspectRatio(16f / 9f),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(28.dp))
        ) {
            Image(
                painter = painterResource(id = slide.imageRes),
                contentDescription = slide.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.82f),
                                Color.Black.copy(alpha = 0.48f),
                                Color.Black.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = slide.tag,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = slide.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = slide.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun RapsodoLogoBadge(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.96f),
        contentColor = Color.Black,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = RapsodoBrandAsset.BrandLogo),
                contentDescription = "Rapsodo logo",
                modifier = Modifier
                    .width(100.dp)
                    .height(22.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.size(8.dp))

            Text(
                text = "Performance Lab",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}