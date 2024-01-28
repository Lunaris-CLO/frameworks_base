/*
* Copyright (C) 2014 The Android Open Source Project
*
* This program is free software: you can redistribute it and/or modify
* it under the terms of the GNU General Public License as published by
* the Free Software Foundation, either version 3 of the License, or
* (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License
* along with this program.  If not, see <http://www.gnu.org/licenses/>.
*
*/

package com.android.systemui.idc;

import android.annotation.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.util.*;
import android.widget.*;
import android.view.*;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.animation.AnimatorListenerAdapter;
import android.view.ViewAnimationUtils;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;

import android.content.Intent;
import android.content.res.Configuration;

import android.content.ContentResolver;
import android.content.Context;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.TransitionDrawable;
import android.graphics.Color;
import android.graphics.PorterDuff.Mode;
import android.net.Uri;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.os.Looper;
import android.os.Handler;
import android.os.UserHandle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.FrameLayout.LayoutParams;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;
import com.android.internal.util.custom.ThemeUtils;
import com.android.settingslib.Utils;
import com.android.systemui.Dependency;
import com.android.systemui.R;
import com.android.systemui.tuner.TunerService;

import androidx.annotation.NonNull;

import com.android.systemui.idc.BatteryTicker;
import com.android.systemui.idc.BatteryTickerPersen;

public class AncientSBCharging extends FrameLayout {

   public static final String TAG = "AncientSBCharging";
   private static final boolean DEBUG = true;    
   private static final String ANCI_SBCAS_GRAVITY = "ANCI_SBCAS_GRAVITY";  
   private static final String ANCI_SBCAS_MARGIN = "ANCI_SBCAS_MARGIN"; 

   private BatteryTicker mCarText; 
   private BatteryTickerPersen mCarTextp; 
   private View mCar;
   private View mCarg;  
   private int carGravity;
   private int carBGMarg;
   private int mcarBGMarg;
	
   private final CustomSettingsObserver mCustomSettingsObserver;
   private class CustomSettingsObserver extends ContentObserver {
        CustomSettingsObserver() {
            super(new Handler(Looper.getMainLooper()));
        }

        void observe() {
            mContext.getContentResolver().registerContentObserver(
                    Settings.System.getUriFor(ANCI_SBCAS_GRAVITY),
                    false, this, UserHandle.USER_ALL);
            mContext.getContentResolver().registerContentObserver(
                    Settings.System.getUriFor(ANCI_SBCAS_MARGIN),
                    false, this, UserHandle.USER_ALL);
        }

        @Override
        public void onChange(boolean selfChange, Uri uri) {
            update();
        }

        void update() {
	    carGravity = Settings.System.getInt(mContext.getContentResolver(),
                                              "ANCI_SBCAS_GRAVITY", 0);
	    carBGMarg = Settings.System.getInt(mContext.getContentResolver(),
                                              "ANCI_SBCAS_MARGIN", 0);
		
	    mcarBGMarg = Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, carBGMarg,
                getResources().getDisplayMetrics()));   
		
            updatei();
            
        }
    }

   public AncientSBCharging(Context context) {
       this(context, null); 
       mCar = (View) findViewById(R.id.ancient_sb_car);
       mCarg = (View) findViewById(R.id.ancient_sb_car_gravity);
       mCarText = (BatteryTicker) findViewById(R.id.ancient_sb_cartext);
       mCarTextp = (BatteryTickerPersen) findViewById(R.id.ancient_sb_cartext_persen);
   }

   public AncientSBCharging(Context context, AttributeSet attrs) {
       this(context, attrs, 0);
   }

   public AncientSBCharging(Context context, AttributeSet attrs, int defStyleAttr) {
       this(context, attrs, defStyleAttr, 0);
   }

   public AncientSBCharging(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
       super(context, attrs, defStyleAttr, defStyleRes);
       if (DEBUG) Log.d(TAG, "new");
        mCustomSettingsObserver = new CustomSettingsObserver();
        mCustomSettingsObserver.observe();
        mCustomSettingsObserver.update();
        final Handler h = new Handler(); 
	final Runnable r = new Runnable() {
	    public void run() {
                updatei();
                h.postDelayed(this, 2500);
	    }
	};
	h.postDelayed(r, 2500);

   }

   public void updatei() {
       mCar = (View) findViewById(R.id.ancient_sb_car);
       mCarg = (View) findViewById(R.id.ancient_sb_car_gravity);
       mCarText = (BatteryTicker) findViewById(R.id.ancient_sb_cartext);
       mCarTextp = (BatteryTickerPersen) findViewById(R.id.ancient_sb_cartext_persen);
        if (mCar == null || mCarText == null || mCarTextp == null || mCarg == null) {
          return;
        }
        if (mCar != null || mCarText == null || mCarTextp != null || mCarg != null) {
        startGravity();
	startMargin();
        startAnimation(mCar, new Runnable() {
        @Override
        public void run() {
           if ((mCarText.getText().toString().contains(" is now CHARGING !!! ")) || (mCarText.getText().toString().contains(" is now FULL !!!"))) {
             int cx = mCar.getMeasuredWidth() / 2;
             int cy = mCar.getMeasuredHeight() / 2;
             float finalRadius = (float) Math.hypot(cx, cy);
             //int finalRadius = Math.max(mCar.getWidth(), mCar.getHeight()) / 2;
             Animator anim =
                ViewAnimationUtils.createCircularReveal(mCar, cx, cy, 0f, finalRadius);
             anim.setInterpolator(new AccelerateDecelerateInterpolator());
             anim.setDuration(1000);
             mCar.setVisibility(View.VISIBLE);
             anim.start();
           } else {
             int cx = mCar.getMeasuredWidth() / 2;
             int cy = mCar.getMeasuredHeight() / 2;
             float initialRadius = (float) Math.hypot(cx, cy);
             //int initialRadius = mCar.getWidth() / 2;
             Animator anim =
                ViewAnimationUtils.createCircularReveal(mCar, cx, cy, initialRadius, 0f);
             anim.setInterpolator(new AccelerateDecelerateInterpolator());
             anim.setDuration(500);
             anim.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                  super.onAnimationEnd(animation);
                  mCar.setVisibility(View.INVISIBLE);
                }
             });
             anim.start();
           }
        }
        });
        }
		
   }
	
   private void startMargin() {
      mCar = (View) findViewById(R.id.ancient_sb_car);
	    
      carBGMarg = Settings.System.getInt(mContext.getContentResolver(),
                                              "ANCI_SBCAS_MARGIN", 0);
		
      mcarBGMarg = Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, carBGMarg,
                getResources().getDisplayMetrics()));
	   
      if (mCar != null) {
      LinearLayout.LayoutParams lpi = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT);
           lpi.setMargins(0, mcarBGMarg, 0, mcarBGMarg); 
           mCar.setLayoutParams(lpi);
        }
		
   }
		
   private void startGravity() {
        LinearLayout carG = (LinearLayout) findViewById(R.id.ancient_sb_car_gravity); 
	if (carG != null) {
           if (carGravity == 1){  
               carG.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);  
           } else if (carGravity == 2){  
               carG.setGravity(Gravity.END|Gravity.CENTER_VERTICAL); 
           } else {
               carG.setGravity(Gravity.CENTER|Gravity.CENTER_VERTICAL);
           } 
	}
	   
   }
	
   private void startAnimation(@NonNull final View view, @NonNull final Runnable onAttachedToWindow) {
    if (view.isAttachedToWindow()) {
        onAttachedToWindow.run();
    } else {
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                onAttachedToWindow.run();
                view.removeOnAttachStateChangeListener(this);
            }

            @Override
            public void onViewDetachedFromWindow(View view) {

            }
        });
    }
   }

   @Override
   public void invalidate() {
        View mCar = (View) findViewById(R.id.ancient_sb_car);
        View mCarg = (View) findViewById(R.id.ancient_sb_car_gravity);
        BatteryTicker mCarText = (BatteryTicker) findViewById(R.id.ancient_sb_cartext);
        BatteryTickerPersen mCarTextp = (BatteryTickerPersen) findViewById(R.id.ancient_sb_cartext_persen);

       if (mCar != null || mCarText != null || mCarTextp != null || mCarg != null) {
     super.invalidate();
     }
   }
  
   @Override
   public void requestLayout() {
        View mCar = (View) findViewById(R.id.ancient_sb_car);
        View mCarg = (View) findViewById(R.id.ancient_sb_car_gravity);
        BatteryTicker mCarText = (BatteryTicker) findViewById(R.id.ancient_sb_cartext);
        BatteryTickerPersen mCarTextp = (BatteryTickerPersen) findViewById(R.id.ancient_sb_cartext_persen);

       if (mCar != null || mCar != null || mCarTextp != null || mCarg != null) {
     super.requestLayout();
     }
   }
}