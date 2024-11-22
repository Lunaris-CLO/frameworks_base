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
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import com.android.systemui.res.R
import com.android.systemui.util.MediaSessionManagerHelper

class QsCustomViewPager @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ViewPager(context, attrs), MediaSessionManagerHelper.MediaMetadataListener {

    private val sessionHelper: MediaSessionManagerHelper = MediaSessionManagerHelper.getInstance(context)

    private val layouts = mutableListOf(
        R.layout.qs_controls_sliders
    )

    init {
        if (isPlayerWidgetEnabled()) {
            layouts.add(R.layout.qs_controls_media)
        }
    }

    fun isPlayerWidgetEnabled(): Boolean {
        return TileUtils.isQsWidgetsPlayerEnabled(context)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        sessionHelper.addMediaMetadataListener(this)
        setupPager()
        updateViewPagerState()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        sessionHelper.removeMediaMetadataListener(this)
    }

    override fun onMediaMetadataChanged() {
        updateViewPagerState()
    }

    override fun onPlaybackStateChanged() {
        updateViewPagerState()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateViewPagerState()
    }

    private fun updateViewPagerState() {
        if (sessionHelper.isMediaPlaying() && isPlayerWidgetEnabled()) {
            val mediaPageIndex = layouts.indexOf(R.layout.qs_controls_media)
            if (currentItem != mediaPageIndex) {
                currentItem = mediaPageIndex
            }
        }
    }

    private fun setupPager() {
        adapter = QsPagerAdapter(layouts)
        offscreenPageLimit = layouts.size
        isSaveEnabled = false
    }

    private class QsPagerAdapter(
        private val layouts: List<Int>
    ) : PagerAdapter() {

        override fun isViewFromObject(view: View, `object`: Any): Boolean = view == `object`

        override fun getCount(): Int = layouts.size

        override fun instantiateItem(container: ViewGroup, position: Int): Any {
            val layoutId = layouts[position]
            val view = LayoutInflater.from(container.context).inflate(layoutId, container, false)
            container.addView(view)
            return view
        }

        override fun destroyItem(container: ViewGroup, position: Int, `object`: Any) {
            container.removeView(`object` as View)
        }
    }
}
