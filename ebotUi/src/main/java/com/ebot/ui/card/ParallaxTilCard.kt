package com.ebot.ui.card

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.ebot.ui.R


@Composable
fun Modifier.tilt(x: Float, y: Float, depth: Float): Modifier {
    return this.graphicsLayer {
        this.translationX = x.dp.toPx() * depth.dp.toPx()
        this.translationY = y.dp.toPx() * depth.dp.toPx()
    }
}

@Composable
fun ParallaxTiltCard(
    modifier: Modifier = Modifier,
    maxTilt: Float = 12f,
) {
    var x by rememberSaveable { mutableFloatStateOf(0f) }
    var y by rememberSaveable { mutableFloatStateOf(0f) }
    val bottomElementHeight = rememberSaveable { mutableIntStateOf(0) }

    val density = LocalDensity.current.density

    Box(
        modifier = Modifier.pointerInput(Unit) {
            this.detectDragGestures { change, _ ->
                x = (change.position.x / size.width - 1).coerceIn(-1f, 1f)
                y = (change.position.y / size.height - 1).coerceIn(-1f, 1f)
            }
        },
        contentAlignment = Alignment.Center
    ) {
        /**
         *  Shadow
         */
        Box(
            modifier
                .graphicsLayer {
                    translationX = -x * 18.dp.toPx()
                    translationY = -y * 18.dp.toPx()
                    shape = ShapeDefaults.ExtraLarge
                    shadowElevation = 28.dp.toPx()
                    spotShadowColor = Color(0XFF4A2511)
                    ambientShadowColor = Color(0XFF4A2511).copy(alpha = 0.35f)
                }
                .blur(28.dp, BlurredEdgeTreatment.Unbounded)
                .background(
                    color = Color(0XFF4A2511).copy(alpha = 0.35f),
                    shape = ShapeDefaults.ExtraLarge
                )
        )
        Box(
            modifier = Modifier
                .then(modifier)
                .graphicsLayer {
                    this.rotationY = x * maxTilt
                    this.rotationX = -y * maxTilt
                    this.translationX = x.dp.toPx() * -6.dp.toPx()
                    this.translationY = y.dp.toPx() * -6.dp.toPx()
                    this.cameraDistance = 12f * density
                    this.shape = ShapeDefaults.ExtraLarge
                    this.clip = true
                }
                .background(
                    color = Color(0XFF4A2511),
                )
        ) {
            /**
             *  Back layer content
             */
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .tilt(x = x, y = y, depth = -6f),
            ) {
                Image(
                    modifier = Modifier.fillMaxSize(),
                    painter = painterResource(R.drawable.card_rind_back),
                    contentDescription = null
                )
            }
            /**
             *  Middle layer content
             */
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .tilt(x = x, y = y, depth = 18f),
            ) {
                MiddleLayer(
                    modifier = Modifier
                        .fillMaxSize(),
                    bottomElementHeight = bottomElementHeight
                )
            }

            /**
             *  Front layer content
             */
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(20.dp)
                    .tilt(x = x, y = y, depth = 18f),
            ) {
                FrontLayer(
                    modifier = Modifier
                        .fillMaxSize(),
                    onBottomSizeChanged = { size ->
                        bottomElementHeight.intValue = size.height + (20.dp.value.toInt())
                    }
                )
            }

            /**
             * Glare
             */
            Box(
                Modifier
                    .matchParentSize()
                    .drawWithCache {
                        val center = Offset(
                            x = size.width * (0.5f + x * 0.45f),
                            y = size.height * (0.5f + y * 0.45f)
                        )
                        onDrawBehind {
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.75f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = size.maxDimension * 0.6f
                                ),
                                blendMode = BlendMode.Softlight
                            )
                        }
                    }
            )

        }
    }

}

@Composable
fun MiddleLayer(
    modifier: Modifier = Modifier,
    bottomElementHeight: MutableIntState
) {
    Box(
        modifier = Modifier
            .then(modifier),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .align(Alignment.Center)
                .graphicsLayer {
                    this.translationX = 100f
                    this.translationY = -100f
                }
                .background(
                    color = Color(0xFFF5B42F),
                    shape = CircleShape
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawWithCache {
                    val mWidth = this.size.width.times(1.5f)
                    val mHeight = this.size.height.times(2f)

                    val color = Color(0xFFC1203A)
                    val path = Path().apply {
                        this.moveTo(
                            -mWidth,
                            mHeight - bottomElementHeight.intValue.toFloat(),
                        )
                        this.cubicTo(
                            x1 = size.width - 1.3f, //- (size.width / 1.1f),
                            y1 = mHeight - bottomElementHeight.intValue.toFloat().times(2.3f),
                            x2 = size.width / 1.3f,// - (size.width / 1.5f),
                            y2 = mHeight - bottomElementHeight.intValue.toFloat().times(2.3f),
                            x3 = mWidth,
                            y3 = mHeight - bottomElementHeight.intValue.toFloat()
                        )
                        this.lineTo(
                            mWidth,
                            mHeight.times(2f)
                        )
                        this.lineTo(
                            -mWidth,
                            1000f
                        )
                        this.close()
                    }
                    onDrawBehind {
                        drawPath(
                            path = path,
                            color = color
                        )
                    }
                }
        )
    }
}

@Composable
fun FrontLayer(
    modifier: Modifier = Modifier,
    onBottomSizeChanged: (IntSize) -> Unit = {}
) {
    Box(
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopStart),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Roastery club",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            )
            Text(
                modifier = Modifier
                    .background(
                        color = Color(0XFFFFF8EC).copy(alpha = 0.16f),
                        shape = MaterialTheme.shapes.medium
                    )
                    .padding(vertical = 5.dp, horizontal = 10.dp),
                text = "GOLD",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
                .onSizeChanged(onBottomSizeChanged)
        ) {
            Text(
                text = "MEMBER",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onPrimary
                )
            )
            Text(
                text = "ALEX MORENO",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            )
            Text(
                text = "No. 0042 since 2024",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun ParallaxTiltCardPreview() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        ParallaxTiltCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
                .padding(20.dp)
        )
    }
}