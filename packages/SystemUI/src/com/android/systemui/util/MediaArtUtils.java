/*
 * Copyright (C) 2023-2024 The risingOS Android Project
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
package com.android.systemui.util;

import static com.android.systemui.statusbar.StatusBarState.KEYGUARD;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.Rect;
import android.media.MediaMetadata;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;

import com.android.internal.graphics.ColorUtils;
import com.android.systemui.Dependency;
import com.android.systemui.statusbar.phone.ScrimController;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MediaArtUtils implements MediaSessionManagerHelper.MediaMetadataListener {

    private static final String LS_MEDIA_ART_ENABLED = "ls_media_art_enabled";
    private static final String LS_MEDIA_ART_FILTER = "ls_media_art_filter";
    private static final String LS_MEDIA_ART_FADE_LEVEL = "ls_media_art_fade_level";
    private static final String LS_MEDIA_ART_BLUR_LEVEL = "ls_media_art_blur_level";

    /*
     * Filter option mapping now:
     * 0: none, 1: blur, 2: grayscale, 3: sepia, 4: custom tint,
     * 5: invert, 6: grayscale blur
     */
    private static MediaArtUtils instance;
    private FrameLayout mLsMediaScrim;
    private Drawable mDimmingOverlay;

    private final Context mContext;

    private boolean mLsMediaEnabled;
    private boolean mDozing;
    private boolean mPulsing;
    private boolean mAlbumArtShowing = false;

    private LayerDrawable currLayeredDrawable = null;
    private int mLsMediaFilter = 0;
    private int mLsMediaFadeLevel = 40;
    private int mPreviousLsMediaFadeLevel = 40;
    private int mLsMediaBlurLevel = 200;
    private MediaMetadata mPreviousMediaMetadata = null;
    
    private final MediaSessionManagerHelper mMediaSessionManagerHelper;
    private final ScrimController mScrimController;
    private MediaArtObserver mMediaArtObserver;

    private final ExecutorService mExecutor = Executors.newSingleThreadExecutor();

    private MediaArtUtils(Context context) {
        mContext = context.getApplicationContext();
        mScrimController = Dependency.get(ScrimController.class);
        setUpLockscreenScrim();
        mMediaSessionManagerHelper = MediaSessionManagerHelper.Companion.getInstance(mContext);
        mMediaSessionManagerHelper.addMediaMetadataListener(this);
        mMediaArtObserver = new MediaArtObserver();
        mMediaArtObserver.observe();
    }
    
    private void setUpLockscreenScrim() {
        mLsMediaScrim = new FrameLayout(mContext) {
            @Override
            protected void onDetachedFromWindow() {
                super.onDetachedFromWindow();
                MediaArtUtils.this.onDetachedFromWindow();
            }
        };
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        mLsMediaScrim.setLayoutParams(lp);
        setUpMediaFilter();
    }
    
    /**
     * Applies the RenderEffect based on the current filter selection.
     * For filters that require bitmap-level processing (custom tint) the effect is null.
     */
    private void setUpMediaFilter() {
        RenderEffect effect = null;
        switch (mLsMediaFilter) {
            case 1:
                effect = RenderEffect.createBlurEffect(
                        mLsMediaBlurLevel, mLsMediaBlurLevel, Shader.TileMode.MIRROR);
                break;
            case 2:
                // Grayscale filter.
                ColorMatrix grayMatrix = new ColorMatrix();
                grayMatrix.setSaturation(0);
                effect = RenderEffect.createColorFilterEffect(
                        new ColorMatrixColorFilter(grayMatrix));
                break;
            case 3:
                ColorMatrix sepiaMatrix = new ColorMatrix();
                sepiaMatrix.setSaturation(0);
                float[] sepia = {
                    1, 0, 0, 0, 30,
                    0, 1, 0, 0, 20,
                    0, 0, 1, 0, -10,
                    0, 0, 0, 1, 0
                };
                sepiaMatrix.postConcat(new ColorMatrix(sepia));
                effect = RenderEffect.createColorFilterEffect(
                        new ColorMatrixColorFilter(sepiaMatrix));
                break;
            case 4:
                effect = null;
                break;
            case 5:
                float[] invertMatrix = {
                    -1, 0, 0, 0, 255,
                    0, -1, 0, 0, 255,
                    0, 0, -1, 0, 255,
                    0, 0, 0, 1, 0
                };
                effect = RenderEffect.createColorFilterEffect(
                        new ColorMatrixColorFilter(new ColorMatrix(invertMatrix)));
                break;
            case 6:
                ColorMatrix grayMatrixChain = new ColorMatrix();
                grayMatrixChain.setSaturation(0);
                RenderEffect grayscaleEffect = RenderEffect.createColorFilterEffect(
                        new ColorMatrixColorFilter(grayMatrixChain));
                RenderEffect blurEffect = RenderEffect.createBlurEffect(
                        mLsMediaBlurLevel, mLsMediaBlurLevel, Shader.TileMode.MIRROR);
                effect = RenderEffect.createChainEffect(blurEffect, grayscaleEffect);
                break;
            default:
                effect = null;
                break;
        }
        if (mLsMediaScrim != null) {
            final RenderEffect finalEffect = effect;
            mLsMediaScrim.post(() -> mLsMediaScrim.setRenderEffect(finalEffect));
        }
    }

    public static MediaArtUtils getInstance(Context context) {
        if (instance == null) {
            instance = new MediaArtUtils(context);
        }
        return instance;
    }

    public void onDozingChanged(boolean dozing) {
        if (mDozing == dozing) {
            return;
        }
        mDozing = dozing;
        if (mDozing) {
            hideMediaArt();
        } else {
            updateMediaArtVisibility();
        }
    }
    
    public void updateMedia() {
        if (mMediaSessionManagerHelper.isMediaPlaying()) {
            updateMediaArt();
        } else {
            hideMediaArt();
        }
    }

    public FrameLayout getMediaArtScrim() {
        return mLsMediaScrim;
    }

    private boolean canShowLsMediaArt() {
        return (mLsMediaScrim != null && mLsMediaEnabled
                && mContext.getResources().getConfiguration().orientation 
                    != Configuration.ORIENTATION_LANDSCAPE 
                && mScrimController.getState().toString().equals("KEYGUARD")
                && mMediaSessionManagerHelper.isMediaPlaying());
    }

    public boolean albumArtVisible() {
        return mAlbumArtShowing;
    }

    public void updateMediaArtVisibility() {
        if (canShowLsMediaArt()) {
            showMediaArt();
        } else {
            hideMediaArt();
        }
    }

    private void showMediaArt() {
        WallpaperDepthUtils.getInstance(mContext).hideDepthWallpaper();
        if (mLsMediaScrim == null || mLsMediaScrim.getVisibility() == View.VISIBLE) return;
        mLsMediaScrim.post(() -> {
            mLsMediaScrim.setBackground(currLayeredDrawable);
            mLsMediaScrim.setAlpha(0f);
            mLsMediaScrim.setVisibility(View.VISIBLE);
            mLsMediaScrim.animate()
                .alpha(1f)
                .setDuration(300)
                .setListener(null);
        });
        mAlbumArtShowing = true;
    }

    public void hideMediaArt() {
        if (mLsMediaScrim == null || mLsMediaScrim.getVisibility() == View.GONE) return;
        mLsMediaScrim.animate()
            .alpha(0f)
            .setDuration(300)
            .setListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    mLsMediaScrim.post(() -> {
                        mLsMediaScrim.setVisibility(View.GONE);
                        mLsMediaScrim.setBackground(null);
                        mAlbumArtShowing = false;
                        WallpaperDepthUtils.getInstance(mContext).updateDepthWallpaperVisibility();
                    });
                }
            });
    }

    public Bitmap getResizedBitmap(Bitmap wallpaperBitmap) {
        Rect displayBounds = mContext.getSystemService(WindowManager.class)
                .getCurrentWindowMetrics().getBounds();
        float ratioW = displayBounds.width() / (float) wallpaperBitmap.getWidth();
        float ratioH = displayBounds.height() / (float) wallpaperBitmap.getHeight();
        int desiredHeight = Math.round(Math.max(ratioH, ratioW) * wallpaperBitmap.getHeight());
        int desiredWidth = Math.round(Math.max(ratioH, ratioW) * wallpaperBitmap.getWidth());
        desiredHeight = Math.max(desiredHeight, 0);
        desiredWidth = Math.max(desiredWidth, 0);
        Bitmap scaledWallpaperBitmap = Bitmap.createScaledBitmap(wallpaperBitmap, desiredWidth, desiredHeight, true);
        int xPixelShift = Math.max((desiredWidth - displayBounds.width()) / 2, 0);
        int yPixelShift = Math.max((desiredHeight - displayBounds.height()) / 2, 0);
        int cropWidth = Math.min(displayBounds.width(), scaledWallpaperBitmap.getWidth() - xPixelShift);
        int cropHeight = Math.min(displayBounds.height(), scaledWallpaperBitmap.getHeight() - yPixelShift);
        return Bitmap.createBitmap(scaledWallpaperBitmap, Math.max(xPixelShift, 0), Math.max(yPixelShift, 0), cropWidth, cropHeight);
    }

    public void updateMediaArt() {
        if (mLsMediaScrim == null) return;
        MediaMetadata metadata = mMediaSessionManagerHelper.getMediaMetadata();
        if (metadata == null || !mLsMediaEnabled) {
            hideMediaArt();
            return;
        }
        if (metadata.equals(mPreviousMediaMetadata)) {
            mLsMediaScrim.post(() -> updateMediaArtVisibility());
            return;
        }
        Bitmap bitmap = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (bitmap == null) {
            bitmap = metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);
        }
        if (bitmap == null) {
            bitmap = metadata.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
        }
        if (bitmap != null) {
            final Bitmap albumArt = bitmap;
            mExecutor.execute(() -> {
                Bitmap resizedAlbumArt = getResizedBitmap(albumArt);
                Bitmap processedAlbumArt = resizedAlbumArt;
                if (mLsMediaFilter == 4) {
                    processedAlbumArt = applyCustomTint(resizedAlbumArt);
                }
                Drawable bitmapDrawable = new BitmapDrawable(mContext.getResources(), processedAlbumArt);
                bitmapDrawable.setAlpha(255);
                final int fadeFilter = ColorUtils.blendARGB(Color.TRANSPARENT, Color.BLACK, mLsMediaFadeLevel / 100f);
                Bitmap overlayBitmap = Bitmap.createBitmap(albumArt.getWidth(), albumArt.getHeight(), Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(overlayBitmap);
                canvas.drawColor(fadeFilter);
                Drawable overlay = new BitmapDrawable(mContext.getResources(), overlayBitmap);
                Drawable[] layers = new Drawable[2];
                layers[0] = bitmapDrawable;
                layers[1] = overlay;
                LayerDrawable layeredDrawable = new LayerDrawable(layers);
                currLayeredDrawable = layeredDrawable;
                mPreviousLsMediaFadeLevel = mLsMediaFadeLevel;
                mLsMediaScrim.post(() -> mLsMediaScrim.setBackground(currLayeredDrawable));
            });
            mPreviousMediaMetadata = metadata;
        }
        mLsMediaScrim.post(() -> updateMediaArtVisibility());
    }

    public void onDetachedFromWindow() {
        mContext.getContentResolver().unregisterContentObserver(mMediaArtObserver);
        currLayeredDrawable = null;
        mPreviousMediaMetadata = null;
        mExecutor.shutdown();
        mMediaArtObserver.unobserve();
        mMediaSessionManagerHelper.removeMediaMetadataListener(this);
    }
    
    @Override
    public void onMediaMetadataChanged() {
        updateMedia();
    }

    @Override
    public void onPlaybackStateChanged() {
        updateMedia();
    }
    
    @Override
    public void onMediaColorsChanged() {
        updateMedia();
    }
    
    private class MediaArtObserver extends ContentObserver {
        public MediaArtObserver() {
            super(null);
        }
        @Override
        public void onChange(boolean selfChange) {
            super.onChange(selfChange);
            updateSettings();
        }
        void observe() {
            mContext.getContentResolver().registerContentObserver(
                    Settings.System.getUriFor(LS_MEDIA_ART_ENABLED), false, this);
            mContext.getContentResolver().registerContentObserver(
                    Settings.System.getUriFor(LS_MEDIA_ART_FILTER), false, this);
            mContext.getContentResolver().registerContentObserver(
                    Settings.System.getUriFor(LS_MEDIA_ART_FADE_LEVEL), false, this);
            mContext.getContentResolver().registerContentObserver(
                    Settings.System.getUriFor(LS_MEDIA_ART_BLUR_LEVEL), false, this);
            updateSettings();
        }
        void unobserve() {
            mContext.getContentResolver().unregisterContentObserver(this);
        }
        void updateSettings() {
            mLsMediaEnabled = Settings.System.getInt(mContext.getContentResolver(), LS_MEDIA_ART_ENABLED, 0) == 1;
            mLsMediaFilter = Settings.System.getInt(mContext.getContentResolver(), LS_MEDIA_ART_FILTER, 0);
            mLsMediaFadeLevel = Settings.System.getInt(mContext.getContentResolver(), LS_MEDIA_ART_FADE_LEVEL, 40);
            mLsMediaBlurLevel = Settings.System.getInt(mContext.getContentResolver(), LS_MEDIA_ART_BLUR_LEVEL, 200);
            mLsMediaBlurLevel = Math.max(0, Math.min(600, mLsMediaBlurLevel));
            setUpMediaFilter();
            updateMediaArtVisibility();
        }
    };
    
    public void setSubjectAlpha(float subjectAlpha) {
        if (mLsMediaScrim == null) return;
        mLsMediaScrim.post(() -> mLsMediaScrim.setAlpha(subjectAlpha));
    }

    private Bitmap applyCustomTint(Bitmap bitmap) {
        Bitmap tintedBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(tintedBitmap);
        Paint tintPaint = new Paint();
        
        TypedValue typedValue = new TypedValue();
        mContext.getTheme().resolveAttribute(android.R.attr.colorAccent, typedValue, true);
        int accentColor = typedValue.data;
        
        int tintColor = Color.argb(150, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor));
        tintPaint.setColor(tintColor);
        
        canvas.drawRect(0, 0, tintedBitmap.getWidth(), tintedBitmap.getHeight(), tintPaint);
        return tintedBitmap;
    }
}
