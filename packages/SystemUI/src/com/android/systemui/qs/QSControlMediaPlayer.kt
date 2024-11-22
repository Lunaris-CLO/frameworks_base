/*
 * Copyright (C) 2024 the risingOS Android Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.android.systemui.qs

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.RoundRectShape
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.Shader
import android.media.MediaMetadata
import android.media.session.MediaSessionLegacyHelper
import android.os.SystemClock
import android.os.UserHandle
import android.provider.Settings
import android.util.AttributeSet
import android.view.KeyEvent
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.view.View

import com.android.internal.graphics.ColorUtils
import com.android.internal.jank.InteractionJankMonitor

import com.android.systemui.Dependency
import com.android.systemui.res.R
import com.android.systemui.animation.DialogCuj
import com.android.systemui.animation.DialogTransitionAnimator
import com.android.systemui.animation.Expandable
import com.android.systemui.animation.view.LaunchableLinearLayout
import com.android.systemui.colorextraction.SysuiColorExtractor
import com.android.systemui.media.dialog.MediaOutputDialogManager
import com.android.systemui.statusbar.NotificationMediaManager
import com.android.systemui.util.MediaSessionManagerHelper
import com.android.systemui.lockscreen.ActivityLauncherUtils

class QSControlMediaPlayer(context: Context, attrs: AttributeSet) :
    LaunchableLinearLayout(context, attrs), MediaSessionManagerHelper.MediaMetadataListener {

    private var btnPrev: ImageButton? = null
    private var btnPlay: ImageButton? = null
    private var btnNext: ImageButton? = null
    private var playerIcon: ImageView? = null
    private var titleTV: TextView? = null
    private var artistTV: TextView? = null
    private var container: View? = null

    private val sessionHelper: MediaSessionManagerHelper = MediaSessionManagerHelper.getInstance(context)
    private val activityLauncherUtils: ActivityLauncherUtils = ActivityLauncherUtils(context)

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        btnPrev = findViewById(R.id.btn_prev)
        btnPlay = findViewById(R.id.btn_play)
        btnNext = findViewById(R.id.btn_next)
        playerIcon = findViewById(R.id.player_icon)
        titleTV = findViewById(R.id.title)
        artistTV = findViewById(R.id.artist)
        container = findViewById(R.id.player_container)

        btnPrev?.setOnClickListener {
            dispatchMediaKeyWithWakeLockToMediaSession(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
        btnPlay?.setOnClickListener {
            toggleMediaPlaybackState()
        }
        btnNext?.setOnClickListener {
            dispatchMediaKeyWithWakeLockToMediaSession(KeyEvent.KEYCODE_MEDIA_NEXT)
        }

        setOnClickListener {
            launchMediaApp()
        }

        setOnLongClickListener {
            showMediaDialog(this)
            true
        }

        sessionHelper.addMediaMetadataListener(this)
        updateMediaState()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        btnPrev?.setOnClickListener(null)
        btnPlay?.setOnClickListener(null)
        btnNext?.setOnClickListener(null)
        setOnClickListener(null)
        setOnLongClickListener(null)
        sessionHelper.removeMediaMetadataListener(this)
        container?.setBackgroundResource(0)
        container?.background = null
    }
    
    private fun getLastMediaPackage(): String {
        return Settings.System.getString(context.contentResolver,
                    "media_session_last_package_name")
    }
    
    private fun launchMediaApp() {
        getLastMediaPackage()?.takeIf { it.isNotEmpty() }?.let {
            activityLauncherUtils.launchMediaPlayerApp(it)
        }
    }

    private fun toggleMediaPlaybackState() {
        if (sessionHelper.isMediaPlaying()) {
            dispatchMediaKeyWithWakeLockToMediaSession(KeyEvent.KEYCODE_MEDIA_PAUSE)
        } else {
            dispatchMediaKeyWithWakeLockToMediaSession(KeyEvent.KEYCODE_MEDIA_PLAY)
        }
    }

    private fun dispatchMediaKeyWithWakeLockToMediaSession(keycode: Int) {
        val helper = MediaSessionLegacyHelper.getHelper(context)
        if (helper == null) return

        var event = KeyEvent(SystemClock.uptimeMillis(), SystemClock.uptimeMillis(), KeyEvent.ACTION_DOWN, keycode, 0)
        helper.sendMediaButtonEvent(event, true)

        event = KeyEvent.changeAction(event, KeyEvent.ACTION_UP)
        helper.sendMediaButtonEvent(event, true)
    }

    private fun showMediaDialog(view: View) {
        val packageName = getLastMediaPackage().takeIf { it.isNotEmpty() } ?: return
        Dependency.get(MediaOutputDialogManager::class.java)
            .createAndShowWithController(
                packageName,
                true,
                Expandable.fromView(view).dialogController()
            )
    }
    
    fun updateMedia() {
        // getMediaBackgroundColor is somehow delayed, update twice
        // to fetch the updated color
        updateMediaState()
        postDelayed({
            updateMediaState()
        }, 500)
    }

    override fun onMediaMetadataChanged() {
        updateMedia()
    }

    override fun onPlaybackStateChanged() {
        updateMedia()
    }
    
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateMedia()
    }

    private fun updateMediaState() {
        val isPlaying = sessionHelper.isMediaPlaying()
        btnPlay?.setImageResource(if (isPlaying) R.drawable.ic_media_pause else R.drawable.ic_media_play)

        val mediaIcon = Dependency.get(NotificationMediaManager::class.java).getMediaIcon()
        val mediaColor = Dependency.get(SysuiColorExtractor::class.java).getMediaBackgroundColor()

        val cornerRadius = resources.getDimension(R.dimen.qs_controls_media_corner_radius)
        val albumArt = sessionHelper.getMediaMetadata()?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
        val title = sessionHelper.getMediaMetadata()?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: context.getString(R.string.no_media_playing)
        val artist = sessionHelper.getMediaMetadata()?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: ""

        titleTV?.apply {
            text = if (isPlaying) title else context.getString(R.string.no_media_playing)
        }
        artistTV?.text = if (isPlaying) artist else ""

        if (albumArt != null && isPlaying) {
            val roundedDrawable = ShapeDrawable(RoundRectShape(
                FloatArray(8) { cornerRadius }, null, null
            )).apply {
                val bitmapShader = BitmapShader(getScaledBitmap(albumArt), Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
                paint.shader = bitmapShader
            }
            val scrimColor = if (mediaColor == 0) Color.BLACK else mediaColor
            val mediaFadeLevel = context.resources.getInteger(R.integer.media_player_fade)
            val fadeFilter = ColorUtils.blendARGB(
                Color.TRANSPARENT, 
                scrimColor, 
                mediaFadeLevel / 100f
            )
            roundedDrawable.paint.colorFilter = PorterDuffColorFilter(fadeFilter, PorterDuff.Mode.SRC_ATOP)
            container?.background = roundedDrawable
        } else {
            container?.setBackgroundResource(R.drawable.qs_media_rounded_background)
        }
        if (mediaIcon != null && isPlaying) {
            playerIcon?.setImageIcon(mediaIcon)
        } else {
            playerIcon?.setImageDrawable(null)
        }
    }

    private fun getScaledBitmap(bitmap: Bitmap): Bitmap {
        val containerWidth = container?.width ?: 0
        val containerHeight = container?.height ?: 0
        if (containerWidth == 0 || containerHeight == 0) return bitmap
        val aspectRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
        val newWidth: Int
        val newHeight: Int
        if (containerWidth > containerHeight) {
            newWidth = containerWidth
            newHeight = (newWidth / aspectRatio).toInt()
        } else {
            newHeight = containerHeight
            newWidth = (newHeight * aspectRatio).toInt()
        }
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, false)
    }

    private fun Expandable.dialogController(): DialogTransitionAnimator.Controller? {
        return dialogTransitionController(
            cuj =
                DialogCuj(
                    InteractionJankMonitor.CUJ_SHADE_DIALOG_OPEN,
                    MediaOutputDialogManager.INTERACTION_JANK_TAG
                )
        )
    }
}
