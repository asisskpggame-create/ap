package com.lifeos.app

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** Procedural silk behind a refracting lens. Only the artwork goes through the shader. */
@RequiresApi(33)
private object Lens {
    private const val SOURCE = """
        uniform float2 extent;
        uniform float phase;
        uniform float dark;
        float3 silk(float2 p) {
            float z = 0.17*sin(4.0*p.x+phase) + 0.08*cos(5.0*p.y-phase) + p.y-0.46*p.x;
            float3 teal = float3(0.025,0.49,0.50);
            float3 violet = float3(0.43,0.42,0.76);
            float3 sky = mix(teal,violet,smoothstep(-0.18,0.63,z));
            float wave = exp(-8.0*abs(z-0.17));
            sky = mix(sky,float3(0.52,0.94,0.86),wave*0.87);
            sky += 0.10*exp(-22.0*abs(z-0.42));
            return sky*(1.0-0.22*dark);
        }
        half4 main(float2 xy) {
            float2 v = xy/extent*2.0-1.0;
            float r = length(v);
            float edge = smoothstep(0.63,1.0,r);
            float2 q = 0.5 + v*(0.32 + 0.40*edge*edge);
            float2 split = 0.012*v*edge;
            float3 c = float3(silk(q-split).r,silk(q).g,silk(q+split).b);
            float shine = dot(v/max(r,0.001),float2(-0.6,-0.8));
            c *= 1.0 - 0.22*edge;
            c += smoothstep(0.89,0.99,r)*(0.08+0.60*max(shine,0.0)+0.38*max(-shine,0.0));
            float2 spot = v-float2(-0.31,-0.55);
            c += 0.40*exp(-18.0*dot(spot,spot));
            return half4(clamp(c,0.0,1.0),1.0);
        }
    """
    fun create(): RuntimeShader? = try { RuntimeShader(SOURCE) } catch (_: IllegalArgumentException) { null }
}

@RequiresApi(33)
@Composable
private fun Modifier.refracted(phase: State<Float>, dark: Boolean): Modifier {
    val shader = remember { Lens.create() } ?: return this
    return drawWithCache {
        shader.setFloatUniform("extent", size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f))
        shader.setFloatUniform("dark", if (dark) 1f else 0f)
        val brush = ShaderBrush(shader)
        onDrawBehind {
            if (drawContext.canvas.nativeCanvas.isHardwareAccelerated) {
                shader.setFloatUniform("phase", phase.value)
                drawRect(brush)
            }
        }
    }
}

@Composable
internal fun LiquidOrb(diameter: Int, content: @Composable BoxScope.() -> Unit) {
    val motion = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val dark = LocalLook.current.dark
    LaunchedEffect(Unit) { motion.animateTo(2.4f, tween(1550, easing = FastOutSlowInEasing)) }
    val layer = if (Build.VERSION.SDK_INT >= 33) Modifier.refracted(motion.asState(), dark) else Modifier
    Box(Modifier.size(diameter.dp).clip(CircleShape).pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            scope.launch { motion.animateTo(motion.value + 3.14f, tween(860)) }
        }
    }.drawWithCache {
        val field = Brush.linearGradient(listOf(Color(0xFF135967), Color(0xFF35A59B), Color(0xFF7466B7)))
        val glint = Brush.radialGradient(listOf(Color(0x99FFFFFF), Color(0x00FFFFFF)),
            Offset(size.width * .32f, size.height * .20f), size.width * .32f)
        onDrawBehind {
            drawCircle(field)
            drawCircle(glint)
            drawCircle(Color.White.copy(alpha = .55f), style = Stroke(2.dp.toPx()))
        }
    }.then(layer), contentAlignment = Alignment.Center, content = content)
}

/** Layered, softly lit ribbons with a quiet region behind Persian text. */
@Composable
internal fun Modifier.tide(): Modifier {
    val dark = LocalLook.current.dark
    return drawWithCache {
        val w = size.width
        val h = size.height
        val backdrop = Brush.linearGradient(if (dark) listOf(Color(0xFF152846), Color(0xFF0A3842), Color(0xFF151F39))
            else listOf(Color(0xFF354E79), Color(0xFF075B61), Color(0xFF113B51)))
        val glow = Brush.radialGradient(listOf(Color(0x7534CBBB), Color(0x0034CBBB)), Offset(.14f*w, .22f*h), .63f*w)
        val paths = List(4) { i ->
            val y = h*(.11f + i * .14f)
            Path().apply {
                moveTo(-.05f*w, y)
                cubicTo(.23f*w, y-.25f*h, .22f*w, y+.53f*h, .72f*w, y+.29f*h)
                cubicTo(.85f*w, y+.22f*h, .92f*w, y+.12f*h, w*1.06f, y+.16f*h)
            }
        }
        val shades = listOf(Color(0xFFBCAFFF), Color(0xFF59E3D4), Color(0xFF7FAEF1), Color(0xFFB6F1DB))
        val strokes = paths.indices.map { i ->
            Brush.horizontalGradient(listOf(shades[i].copy(.22f), shades[i].copy(.045f), shades[i].copy(.09f)))
        }
        onDrawBehind {
            drawRect(backdrop)
            drawRect(glow)
            paths.forEachIndexed { i, path ->
                drawPath(path, strokes[i], style = Stroke(h * .135f))
                drawPath(path, shades[i].copy(.15f), style = Stroke(.85.dp.toPx()))
            }
        }
    }
}
