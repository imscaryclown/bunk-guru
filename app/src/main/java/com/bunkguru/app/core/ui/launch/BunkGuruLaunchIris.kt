package com.bunkguru.app.core.ui.launch

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.drawable.Animatable
import android.graphics.drawable.Drawable
import android.os.Build
import android.view.SurfaceControl
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import android.view.animation.PathInterpolator
import androidx.annotation.ColorInt
import androidx.core.content.ContextCompat
import com.bunkguru.app.R
import com.bunkguru.app.core.ui.theme.BunkMotion
import kotlin.math.hypot

/**
 * Splash exit overlay inspired by Melo's iris reveal: holds the exact splash background and
 * centered 288dp brand emblem, swaps out the system splash icon surface cleanly on the next
 * compositor frame, then expands a 140dp-feathered radial mask outward while the emblem
 * scales up slightly and fades away to reveal the live Compose UI underneath.
 */
class BunkGuruLaunchIris(
    context: Context,
    @ColorInt private val splashBackgroundColor: Int = ContextCompat.getColor(
        context,
        R.color.splash_background,
    ),
) : View(context) {

    private val maskPaint = Paint().apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
    }
    private var logo: Drawable? = ContextCompat.getDrawable(context, R.drawable.splash_logo_lit)
    private val logoBox = Rect()
    private var progress = 0f

    private var onFirstDraw: (() -> Unit)? = null

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        if (logoBox.isEmpty) centerLogoOn(width / 2, height / 2)

        val cx = logoBox.exactCenterX()
        val cy = logoBox.exactCenterY()
        val layer = canvas.saveLayer(0f, 0f, w, h, null)
        canvas.drawColor(splashBackgroundColor)

        logo?.let { drawable ->
            val grow = 1f + LOGO_GROW * progress
            drawable.bounds = logoBox
            drawable.alpha = ((1f - progress).coerceIn(0f, 1f) * 255).toInt()
            canvas.save()
            canvas.scale(grow, grow, cx, cy)
            drawable.draw(canvas)
            canvas.restore()
        }

        val feather = FEATHER_DP * resources.displayMetrics.density
        val far = hypot(maxOf(cx, w - cx), maxOf(cy, h - cy))
        val outer = progress * (far + feather)
        if (outer > 0f) {
            val inner = (outer - feather).coerceAtLeast(0f) / outer
            maskPaint.shader = RadialGradient(
                cx,
                cy,
                outer,
                intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, Color.BLACK),
                floatArrayOf(0f, inner, 1f),
                Shader.TileMode.CLAMP,
            )
            canvas.drawRect(0f, 0f, w, h, maskPaint)
        }

        canvas.restoreToCount(layer)
        notifyFirstDrawn()
    }

    private fun centerLogoOn(cx: Int, cy: Int) {
        val half = (LOGO_DP * resources.displayMetrics.density / 2f).toInt()
        logoBox.set(cx - half, cy - half, cx + half, cy + half)
    }

    /**
     * Attaches the iris overlay to [root], aligns with [icon], removes the system splash via
     * [onCovered] once synced, and animates open before detaching itself.
     */
    fun runOver(root: ViewGroup, icon: View?, onCovered: () -> Unit) {
        if (icon != null && icon.width > 0 && icon.height > 0) {
            val iconLoc = IntArray(2)
            val rootLoc = IntArray(2)
            icon.getLocationInWindow(iconLoc)
            root.getLocationInWindow(rootLoc)
            centerLogoOn(
                cx = iconLoc[0] - rootLoc[0] + icon.width / 2,
                cy = iconLoc[1] - rootLoc[1] + icon.height / 2,
            )
        }

        root.addView(
            this,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            ),
        )

        val iconSurface = iconSurfaceOf(icon)
        val drawsSelfAnimation = icon == null && playLogoHere()

        val startReveal = {
            postOnAnimation {
                postOnAnimation {
                    onCovered()
                    if (drawsSelfAnimation) {
                        postDelayed({ open(root) }, BunkMotion.SplashHoldMs)
                    } else {
                        open(root)
                    }
                }
            }
        }

        // Wait until this opaque iris + logo frame is actually drawn on screen before hiding
        // the system splash's SurfaceView, eliminating any 1-frame empty flash at handover.
        onFirstDraw = {
            if (iconSurface == null) {
                startReveal()
            } else {
                postOnAnimation {
                    hideWithNextDraw(iconSurface)
                    startReveal()
                }
            }
        }

        invalidate()
        postDelayed({ notifyFirstDrawn() }, FIRST_DRAW_WAIT_MS)
    }

    private fun playLogoHere(): Boolean {
        val animated = ContextCompat.getDrawable(context, R.drawable.splash_logo) as? Animatable
            ?: return false
        val drawable = animated as Drawable
        drawable.callback = this
        logo = drawable
        animated.start()
        return true
    }

    override fun verifyDrawable(who: Drawable): Boolean = who === logo || super.verifyDrawable(who)

    private fun iconSurfaceOf(icon: View?): SurfaceControl? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        return runCatching { (icon as? SurfaceView)?.surfaceControl?.takeIf { it.isValid } }.getOrNull()
    }

    private fun hideWithNextDraw(surface: SurfaceControl) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        runCatching {
            val hide = SurfaceControl.Transaction().setAlpha(surface, 0f)
            if (rootSurfaceControl?.applyTransactionOnDraw(hide) != true) hide.apply()
        }
    }

    private fun notifyFirstDrawn() {
        val callback = onFirstDraw ?: return
        onFirstDraw = null
        callback()
    }

    private fun open(root: ViewGroup) {
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = BunkMotion.SplashExitIrisMs
            interpolator = PathInterpolator(0.4f, 0f, 0.2f, 1f)
            addUpdateListener { animator ->
                progress = animator.animatedValue as Float
                invalidate()
            }
            addListener(
                object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        root.removeView(this@BunkGuruLaunchIris)
                    }

                    override fun onAnimationCancel(animation: Animator) {
                        root.removeView(this@BunkGuruLaunchIris)
                    }
                },
            )
            start()
        }
    }

    private companion object {
        const val FEATHER_DP = 140f
        const val LOGO_GROW = 0.25f
        const val LOGO_DP = 288f
        const val FIRST_DRAW_WAIT_MS = 400L
    }
}
