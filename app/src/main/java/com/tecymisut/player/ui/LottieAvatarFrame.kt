package com.tecymisut.player.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

/**
 * Hiển thị khung avatar vector Lottie (.json dùng chung từ web/assets/lottie) sắc nét ở mọi độ phân giải.
 */
@Composable
fun LottieAvatarFrameOverlay(
    assetName: String,
    animate: Boolean,
    modifier: Modifier = Modifier,
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.Asset(assetName))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = animate,
        iterations = LottieConstants.IterateForever,
        restartOnPlay = false,
    )
    LottieAnimation(
        composition = composition,
        progress = { if (animate) progress else 0.25f },
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}
