/* COSMOS additions. GPL-2.0-or-later. */
package space.celestia.mobilecelestia

import android.app.ActivityManager
import android.content.Context
import space.celestia.celestia.AppCore
import space.celestia.celestia.Renderer

object CosmosPreferences {
    fun prefs(context: Context) = context.getSharedPreferences("cosmos_settings_v1", Context.MODE_PRIVATE)

    fun quality(context: Context): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
        val default = if (am.isLowRamDevice || info.totalMem < 3L*1024*1024*1024) 0 else 1
        return prefs(context).getInt("quality", default).coerceIn(0,2)
    }
    fun frameRate(profile: Int) = if (profile == 0) Renderer.FRAME_30FPS else Renderer.FRAME_60FPS
    fun sensitivity(context: Context): Float = when (prefs(context).getInt("sensitivity",1)) {
        0 -> 0.55f
        2 -> 1.55f
        else -> 1f
    }
    fun apply(core: AppCore, profile: Int) {
        core.resolution = profile.coerceIn(0,2)
        core.showCloudMaps = profile > 0
        core.showCloudShadows = profile == 2
        core.showRingShadows = profile == 2
        core.showEclipseShadows = profile == 2
        core.showAtmospheres = true
        core.showNightMaps = profile > 0
        core.showPlanetRings = true
        core.enableInteractionInertia = false
    }
}
