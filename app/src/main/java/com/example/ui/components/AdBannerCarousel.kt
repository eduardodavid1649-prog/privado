package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.AdBanner
import com.example.ui.theme.StarGoldTertiary
import kotlinx.coroutines.delay

private data class CarouselSlide(
    val banner: AdBanner,
    val imageUri: String
)

@Composable
fun AdBannerCarousel(
    banners: List<AdBanner>,
    height: Dp,
    onOpenBannerUrl: (AdBanner) -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    testTag: String = "ad_banner_carousel",
    emptyFallback: (@Composable () -> Unit)? = null
) {
    val slides = remember(banners) {
        banners.flatMap { banner ->
            banner.imageUris
                .filter { it.isNotBlank() }
                .map { uri -> CarouselSlide(banner = banner, imageUri = uri) }
        }
    }

    if (slides.isEmpty()) {
        if (emptyFallback != null) {
            Box(modifier = modifier.height(height)) {
                emptyFallback()
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })

    LaunchedEffect(slides.size, pagerState.currentPage, pagerState.isScrollInProgress) {
        if (slides.size > 1 && !pagerState.isScrollInProgress) {
            delay(4500L)
            val nextPage = (pagerState.currentPage + 1) % slides.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(cornerRadius),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                val slide = slides[pageIndex]
                AsyncImage(
                    model = slide.imageUri,
                    contentDescription = "Publicidad de ${slide.banner.clientName}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(cornerRadius))
                        .clickable { onOpenBannerUrl(slide.banner) }
                )
            }
        }

        if (slides.size > 1) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(slides.size) { idx ->
                    val isCurrent = idx == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .then(
                                if (isCurrent) {
                                    Modifier
                                        .width(14.dp)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(StarGoldTertiary)
                                } else {
                                    Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                                }
                            )
                    )
                }
            }
        }
    }
}
