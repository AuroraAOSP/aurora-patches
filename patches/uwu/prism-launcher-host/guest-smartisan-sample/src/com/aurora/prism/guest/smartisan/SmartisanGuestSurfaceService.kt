// SPDX-License-Identifier: Apache-2.0
package com.aurora.prism.guest.smartisan

import android.app.Service
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.view.MotionEvent
import android.view.SurfaceControlViewHost
import android.view.View
import com.aurora.prism.launcher.host.IPrismGuestSurfaceService
import com.aurora.prism.launcher.host.IPrismHostCallback
import com.aurora.prism.launcher.host.IPrismLauncherHost
import com.aurora.prism.launcher.host.PrismAppInfo
import java.util.concurrent.Executors

class SmartisanGuestSurfaceService : Service() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val bgExecutor = Executors.newSingleThreadExecutor()
    private var surfaceHost: SurfaceControlViewHost? = null
    private var desktopView: SmartisanGuestDesktopView? = null
    private var hostBridge: IPrismLauncherHost? = null

    private val hostCallback = object : IPrismHostCallback.Stub() {
        override fun onAppsChanged() = reloadAppsAsync()

        override fun onBadgeChanged(packageName: String?, userId: Int, count: Int) {
            if (packageName == null) return
            mainHandler.post { desktopView?.updateBadge(packageName, userId, count) }
        }

        override fun onThemeConfigChanged(isNightMode: Boolean, accentColor: Int) {
            mainHandler.post { desktopView?.invalidate() }
        }
    }

    private val binder = object : IPrismGuestSurfaceService.Stub() {
        override fun attachSurface(
            hostToken: IBinder,
            displayId: Int,
            width: Int,
            height: Int,
            bridge: IPrismLauncherHost,
        ): SurfaceControlViewHost.SurfacePackage {
            hostBridge = bridge
            bridge.registerCallback(hostCallback)

            val dm = getSystemService(DisplayManager::class.java)
            val display = dm.getDisplay(displayId) ?: dm.displays.first()
            var pkg: SurfaceControlViewHost.SurfacePackage? = null
            val latch = java.util.concurrent.CountDownLatch(1)

            mainHandler.post {
                val scvh = SurfaceControlViewHost(this@SmartisanGuestSurfaceService, display, hostToken)
                val view = SmartisanGuestDesktopView(this@SmartisanGuestSurfaceService, bridge)
                scvh.setView(view, width, height)
                surfaceHost = scvh
                desktopView = view
                pkg = scvh.surfacePackage
                latch.countDown()
            }
            latch.await()
            reloadAppsAsync()
            return requireNotNull(pkg)
        }

        override fun resizeSurface(width: Int, height: Int) {
            mainHandler.post { surfaceHost?.relayout(width, height) }
        }

        override fun onLifecycleEvent(event: Int) {
            if (event == LIFECYCLE_HOME_KEY) {
                mainHandler.post { desktopView?.resetToFirstPage() }
            }
        }

        override fun detachSurface() {
            try { hostBridge?.unregisterCallback(hostCallback) } catch (_: Throwable) {}
            hostBridge = null
            mainHandler.post {
                surfaceHost?.release()
                surfaceHost = null
                desktopView = null
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onDestroy() {
        bgExecutor.shutdownNow()
        surfaceHost?.release()
        super.onDestroy()
    }

    private fun reloadAppsAsync() {
        val bridge = hostBridge ?: return
        bgExecutor.execute {
            try {
                val apps = bridge.getInstalledApps() ?: emptyList()
                val icons = HashMap<String, Bitmap>()
                for (app in apps.take(24)) {
                    val pfd = bridge.openAppIcon(app.packageName, app.className, app.userId, 128) ?: continue
                    ParcelFileDescriptor.AutoCloseInputStream(pfd).use { input ->
                        BitmapFactory.decodeStream(input)?.let { bmp ->
                            icons["${app.packageName}/${app.className}#${app.userId}"] = bmp
                        }
                    }
                }
                val savedGrid = bridge.readState("grid_preset") ?: "12_grid"
                mainHandler.post { desktopView?.setData(apps, icons, savedGrid == "20_grid") }
            } catch (_: Throwable) {}
        }
    }
}

private class SmartisanGuestDesktopView(
    context: android.content.Context,
    private val hostBridge: IPrismLauncherHost,
) : View(context) {
    private var apps: List<PrismAppInfo> = emptyList()
    private var icons: Map<String, Bitmap> = emptyMap()
    private var cols = 3
    private var rows = 4
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val grooveDark = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x38000000; strokeWidth = 2f }
    private val grooveLight = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x26FFFFFF; strokeWidth = 2f }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textAlign = Paint.Align.CENTER; textSize = 34f
        setShadowLayer(4f, 0f, 2f, 0x59000000)
    }
    private val badgeFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD93829.toInt() }
    private val badgeRing = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 4f }

    fun setData(list: List<PrismAppInfo>, iconMap: Map<String, Bitmap>, twentyGrid: Boolean) {
        apps = list; icons = iconMap; cols = if (twentyGrid) 4 else 3; rows = if (twentyGrid) 5 else 4; invalidate()
    }
    fun updateBadge(pkg: String, userId: Int, count: Int) {
        apps = apps.map { if (it.packageName == pkg && it.userId == userId) it.copy(badgeCount = count) else it }; invalidate()
    }
    fun resetToFirstPage() = invalidate()

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        bgPaint.shader = LinearGradient(0f, 0f, 0f, h, 0xFF4B91D6.toInt(), 0xFF3D82C9.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, bgPaint)
        val dockH = h * 0.14f; val wsH = h - dockH; val cw = w / cols; val ch = wsH / rows
        for (c in 1 until cols) { val x = c * cw; canvas.drawLine(x, 0f, x, wsH, grooveDark); canvas.drawLine(x + 2f, 0f, x + 2f, wsH, grooveLight) }
        for (r in 1 until rows) { val y = r * ch; canvas.drawLine(0f, y, w, y, grooveDark); canvas.drawLine(0f, y + 2f, w, y + 2f, grooveLight) }
        canvas.drawLine(0f, wsH, w, wsH, grooveDark); canvas.drawLine(0f, wsH + 2f, w, wsH + 2f, grooveLight)
        val iconSz = minOf(cw, ch) * 0.42f
        for (i in 0 until minOf(apps.size, cols * rows)) {
            val app = apps[i]; val cx = (i % cols + 0.5f) * cw; val cy = (i / cols + 0.43f) * ch
            icons["${app.packageName}/${app.className}#${app.userId}"]?.let { bmp ->
                canvas.drawBitmap(bmp, null, Rect((cx - iconSz / 2).toInt(), (cy - iconSz / 2).toInt(), (cx + iconSz / 2).toInt(), (cy + iconSz / 2).toInt()), null)
            }
            canvas.drawText(app.label.take(6), cx, cy + iconSz * 0.5f + 42f, textPaint)
            if (app.badgeCount > 0) {
                canvas.drawCircle(cx + iconSz * 0.42f, cy - iconSz * 0.40f, 22f, badgeFill)
                canvas.drawCircle(cx + iconSz * 0.42f, cy - iconSz * 0.40f, 22f, badgeRing)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP && width > 0 && height > 0) {
            val wsH = height * 0.86f
            if (event.y < wsH) {
                val col = (event.x / (width.toFloat() / cols)).toInt().coerceIn(0, cols - 1)
                val row = (event.y / (wsH / rows)).toInt().coerceIn(0, rows - 1)
                val idx = row * cols + col
                if (idx in apps.indices) {
                    val app = apps[idx]
                    val cw = width / cols; val ch = (wsH / rows).toInt()
                    hostBridge.launchApp(app.packageName, app.className, app.userId, Rect(col * cw, row * ch, (col + 1) * cw, (row + 1) * ch))
                }
            }
        }
        return true
    }
}
