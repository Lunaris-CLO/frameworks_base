/*
 * Copyright (C) 2021 Ancient OS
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

 package com.android.systemui.idc;

 import android.content.BroadcastReceiver;
 import android.content.Context;
 import android.content.Intent;
 import android.content.IntentFilter;
 import android.content.ContentResolver;
 import android.content.res.Resources;
 import android.content.res.TypedArray;
 import android.database.ContentObserver;
 import android.graphics.*;
 import android.graphics.drawable.*;
 import android.os.Handler;
 import android.os.UserHandle;
 import android.os.BatteryManager;
 import android.provider.Settings;
 import android.util.AttributeSet;
 import android.util.*;
 import android.widget.TextView;
 
 import com.android.internal.util.custom.ThemeUtils;
 
 import com.android.systemui.R;
 import java.util.*;
 
 public class BatteryTickerPersen extends TextView {
 
     public BatteryTickerPersen(Context c) {
        this(c, null);
     }
     
    public BatteryTickerPersen(Context c, AttributeSet a) {
        this(c, a, 0);
    }
 
    public BatteryTickerPersen(Context c, AttributeSet a, int dsa) {
        this(c, a, dsa, 0);
    }
 
    public BatteryTickerPersen(Context c, AttributeSet a, int dsa, int dsr) {
         super(c, a, dsa, dsr);
         final Handler h = new Handler(); 
           final Runnable r = new Runnable() {
               public void run() {
             getContext().registerReceiver(idc_battery_statusp, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
             h.postDelayed(this, 1000);
                 }
             };
             h.postDelayed(r, 1000);
     }
 
     public int getBatteryChargingCus() {
         return Settings.System.getIntForUser(getContext().getContentResolver(),
                 "CHARGING_INDI_TEXTBG", 0,
                 UserHandle.USER_CURRENT);
     }
 
     public int getBatteryChargingCusBG() {
         return Settings.System.getIntForUser(getContext().getContentResolver(),
                 "CHARGING_INDI_TEXTBG_CUSTOM", 0,
                 UserHandle.USER_CURRENT);
     }
 
     public int getBatteryChargingCusCOL() {
         return Settings.System.getIntForUser(getContext().getContentResolver(),
                 "CHARGING_INDI_TEXTBG_COLOR", 0,
                 UserHandle.USER_CURRENT);
     }
 
     public int getBatteryChargingCusCOR() {
         return Settings.System.getIntForUser(getContext().getContentResolver(),
                 "CHARGING_INDI_TEXTBG_CORNER", 50,
                 UserHandle.USER_CURRENT);
     }
 
     public int getBatteryChargingCuscusCOL() {
         return Settings.System.getIntForUser(getContext().getContentResolver(),
                 "CHARGING_INDI_TEXTBG_CUSCOLOR", Color.BLACK,
                 UserHandle.USER_CURRENT);
     }
 
     public int getBatteryChargingCuscusCOLT() {
         return Settings.System.getIntForUser(getContext().getContentResolver(),
                 "CHARGING_INDI_TEXTBG_CUSCOLORT", Color.WHITE,
                 UserHandle.USER_CURRENT);
     }
 
     public int ColAccent() {
         TypedValue typedValue = new TypedValue();
         TypedArray a = getContext().obtainStyledAttributes(typedValue.data, new int[] { android.R.attr.colorAccent });
         int color = a.getColor(0, 0);
         return color;
     }
 
     public int ColPrimary() {
         TypedValue typedValue = new TypedValue();
         TypedArray a = getContext().obtainStyledAttributes(typedValue.data, new int[] { android.R.attr.colorPrimary });
         int color = a.getColor(0, 0);
         return color;
     }
 
     public int ColTextPrimary() {
         TypedValue typedValue = new TypedValue();
         TypedArray a = getContext().obtainStyledAttributes(typedValue.data, new int[] { android.R.attr.textColorPrimary });
         int color = a.getColor(0, 0);
         return color;
     }
     
     private BroadcastReceiver idc_battery_statusp = new BroadcastReceiver() {
         @Override
         public void onReceive(Context context, Intent intent) {
             int mgetBatteryChargingCus = getBatteryChargingCus();
             int mgetBatteryChargingCusBG = getBatteryChargingCusBG();
             int mgetBatteryChargingCusCOL = getBatteryChargingCusCOL();
             int mgetBatteryChargingCuscusCOL = getBatteryChargingCuscusCOL();
             int mgetBatteryChargingCuscusCOLT = getBatteryChargingCuscusCOLT();
             int mgetBatteryChargingCusCOR = getBatteryChargingCusCOR();
             int deviceStatus = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1); 
             int level = intent.getIntExtra("level", 0);
         
             if (mgetBatteryChargingCus == 1) {
             
             if (mgetBatteryChargingCusCOL == 1) {
             setTextColor(ColAccent());
             } else if (mgetBatteryChargingCusCOL == 2) {
             setTextColor(ThemeUtils.getRandomColor(context));
             } else if (mgetBatteryChargingCusCOL == 3) {
             setTextColor(mgetBatteryChargingCuscusCOLT);
             } else if (mgetBatteryChargingCusCOL == 4) {
             setTextColor(ColPrimary());
             } else {
             setTextColor(Color.WHITE);
             }
             
                 if (deviceStatus == BatteryManager.BATTERY_STATUS_CHARGING) {
                     setText(Integer.toString(level) + "%");
             if (mgetBatteryChargingCusBG == 1) {
                     GradientDrawable gd = new GradientDrawable();
             gd.setCornerRadii(
                           new float[]
                          {
                           mgetBatteryChargingCusCOR, mgetBatteryChargingCusCOR,
                           0, 0,
                           0, 0,
                           mgetBatteryChargingCusCOR, mgetBatteryChargingCusCOR
                          }
                         );
                     gd.setColor(ColAccent());
                     setBackgroundDrawable(gd);
                         
             } else if (mgetBatteryChargingCusBG == 2) {
             GradientDrawable gd = new GradientDrawable();
             gd.setCornerRadii(
                           new float[]
                          {
                           mgetBatteryChargingCusCOR, mgetBatteryChargingCusCOR,
                           0, 0,
                           0, 0,
                           mgetBatteryChargingCusCOR, mgetBatteryChargingCusCOR
                          }
                         );
                     gd.setColor(mgetBatteryChargingCuscusCOL);
                     setBackgroundDrawable(gd);
                         
             } else if (mgetBatteryChargingCusBG == 3) {
             GradientDrawable gd = new GradientDrawable();
             gd.setCornerRadii(
                           new float[]
                          {
                           mgetBatteryChargingCusCOR, mgetBatteryChargingCusCOR,
                           0, 0,
                           0, 0,
                           mgetBatteryChargingCusCOR, mgetBatteryChargingCusCOR
                          }
                         );
                     gd.setColor(ColTextPrimary());
                     setBackgroundDrawable(gd);
                         
             } else {
                         
                         setBackgroundResource(R.drawable.reticker_background3);
             }
                 } if (deviceStatus == BatteryManager.BATTERY_STATUS_DISCHARGING) {
                     setText("");
                     
                     setBackgroundResource(R.color.anci_trans);
                 } if (deviceStatus == BatteryManager.BATTERY_STATUS_FULL) {
                     setText(Integer.toString(level) + "%");
             if (mgetBatteryChargingCusBG == 1) {
                     GradientDrawable gd = new GradientDrawable();
             gd.setCornerRadii(
                           new float[]
                          {
                           mgetBatteryChargingCusCOR, mgetBatteryChargingCusCOR,
                           0, 0,
                           0, 0,
                           mgetBatteryChargingCusCOR, mgetBatteryChargingCusCOR
                          }
                         );
                     gd.setColor(ColAccent());
                     setBackgroundDrawable(gd);
                         
             } else if (mgetBatteryChargingCusBG == 2) {
             GradientDrawable gd = new GradientDrawable();
             gd.setCornerRadii(
                           new float[]
                          {
                           mgetBatteryChargingCusCOR, mgetBatteryChargingCusCOR,
                           0, 0,
                           0, 0,
                           mgetBatteryChargingCusCOR, mgetBatteryChargingCusCOR
                          }
                         );
                     
                     gd.setColor(mgetBatteryChargingCuscusCOL);
                     setBackgroundDrawable(gd);
                 
             } else if (mgetBatteryChargingCusBG == 3) {
             GradientDrawable gd = new GradientDrawable();
             gd.setCornerRadii(
                           new float[]
                          {
                           mgetBatteryChargingCusCOR, mgetBatteryChargingCusCOR,
                           0, 0,
                           0, 0,
                           mgetBatteryChargingCusCOR, mgetBatteryChargingCusCOR
                          }
                         );
                     gd.setColor(ColTextPrimary());
                     setBackgroundDrawable(gd);
                 
             } else {
                         
                         setBackgroundResource(R.drawable.reticker_background3);
             }
                 } if (deviceStatus == BatteryManager.BATTERY_STATUS_UNKNOWN) {
                     setText("");
                     
                     setBackgroundResource(R.color.anci_trans);
                 } if (deviceStatus == BatteryManager.BATTERY_STATUS_NOT_CHARGING) {
                     setText("");
                     
                     setBackgroundResource(R.color.anci_trans);
                 }
             } else {
                 setText("");
                 setTextColor(Color.TRANSPARENT);
                 setBackgroundResource(R.color.anci_trans);
             }
         }
     };
 
 }