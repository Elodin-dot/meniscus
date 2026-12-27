package com.elodin.meniscus

import android.accessibilityservice.AccessibilityService
import android.animation.ValueAnimator
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.GestureDetector
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.animation.OvershootInterpolator
import android.widget.TextView

// Draws the Drop on top of every app, including the status bar area.
// It does not read the screen or anything you type.
class DropService : AccessibilityService() {

    private lateinit var windows: WindowManager
    private lateinit var params: WindowManager.LayoutParams
    private var drop: TextView? = null
    private var animator: ValueAnimator? = null
    private var expanded = false

    // dp is a size unit that looks the same on different screens.
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private val saved get() = getSharedPreferences("drop", MODE_PRIVATE)

    // Android calls this when you switch the service on.
    override fun onServiceConnected() {
        windows = getSystemService(WINDOW_SERVICE) as WindowManager

        params = WindowManager.LayoutParams(
            dp(110), dp(32),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        // Allow the window into the camera and status bar area.
        if (Build.VERSION.SDK_INT >= 28) {
            params.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        if (Build.VERSION.SDK_INT >= 30) params.fitInsetsTypes = 0

        // Start where you last left it, or beside the camera.
        params.x = saved.getInt("x", dp(8))
        params.y = saved.getInt("y", defaultY())

        val view = TextView(this)
        view.gravity = Gravity.CENTER
        view.setTextColor(Color.WHITE)
        view.contentDescription = "Meniscus Drop"
        view.background = GradientDrawable().apply {
            setColor(Color.argb(235, 12, 10, 28))             // dark glass
            setStroke(dp(1), Color.argb(150, 180, 156, 255))  // violet edge
            cornerRadius = dp(28).toFloat()
        }
        addGestures(view)
        windows.addView(view, params)
        drop = view
    }

    // Vertically centred on the camera cutout.
    private fun defaultY(): Int {
        if (Build.VERSION.SDK_INT < 30) return 0
        val camera = windows.currentWindowMetrics.windowInsets
            .displayCutout?.boundingRects?.firstOrNull() ?: return 0
        return maxOf(0, camera.centerY() - dp(16))
    }

    // Tap = open or close. Hold, then drag = move.
    private fun addGestures(view: TextView) {
        var dragging = false
        var fingerX = 0f
        var fingerY = 0f
        var startX = 0
        var startY = 0

        val detector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent) = true
            override fun onSingleTapUp(e: MotionEvent): Boolean {
                toggle()
                return true
            }
            override fun onLongPress(e: MotionEvent) {
                dragging = true
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            }
        })

        view.setOnTouchListener { _, event ->
            detector.onTouchEvent(event)
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    dragging = false
                    fingerX = event.rawX
                    fingerY = event.rawY
                    startX = params.x
                    startY = params.y
                }
                MotionEvent.ACTION_MOVE -> if (dragging) {
                    params.x = startX + (event.rawX - fingerX).toInt()
                    params.y = startY + (event.rawY - fingerY).toInt()
                    keepOnScreen()
                    windows.updateViewLayout(view, params)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (dragging) {
                    saved.edit().putInt("x", params.x).putInt("y", params.y).apply()
                    dragging = false
                }
            }
            true
        }
    }

    private fun keepOnScreen() {
        val screen = resources.displayMetrics
        params.x = params.x.coerceIn(0, maxOf(0, screen.widthPixels - params.width))
        params.y = params.y.coerceIn(0, maxOf(0, screen.heightPixels - params.height))
    }

    // Grows or shrinks with a small spring.
    private fun toggle() {
        val view = drop ?: return
        expanded = !expanded
        val fromW = params.width
        val fromH = params.height
        val toW = if (expanded) dp(280) else dp(110)
        val toH = if (expanded) dp(96) else dp(32)
        view.text = if (expanded) "The Drop" else ""

        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 320
            interpolator = OvershootInterpolator(1.1f)
            addUpdateListener {
                if (!view.isAttachedToWindow) return@addUpdateListener
                val t = it.animatedValue as Float
                params.width = (fromW + (toW - fromW) * t).toInt()
                params.height = (fromH + (toH - fromH) * t).toInt()
                keepOnScreen()
                windows.updateViewLayout(view, params)
            }
            start()
        }
    }

    // Screen rotated: pull the Drop back inside the new edges.
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val view = drop ?: return
        keepOnScreen()
        windows.updateViewLayout(view, params)
    }

    override fun onDestroy() {
        animator?.cancel()
        drop?.let { windows.removeView(it) }
        drop = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
