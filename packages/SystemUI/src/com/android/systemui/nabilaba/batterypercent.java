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

 package com.android.systemui.nabilaba;

 import android.widget.TextView;
 import android.content.Context;
 import android.util.AttributeSet;
 import android.content.BroadcastReceiver;
 import android.content.Intent;
 import android.content.IntentFilter;
 import android.os.Handler;
 import android.os.UserHandle;
 import android.provider.Settings;
 
 import java.util.*;
 
 public class batterypercent extends textstatusbar{
 
     protected static final int BATTERY_STYLE_PORTRAIT = 0;
     protected static final int BATTERY_STYLE_CIRCLE = 1;
     protected static final int BATTERY_STYLE_DOTTED_CIRCLE = 2;
     protected static final int BATTERY_STYLE_FULL_CIRCLE = 3;
     protected static final int BATTERY_STYLE_TEXT = 4;
     protected static final int BATTERY_STYLE_HIDDEN = 5;
     protected static final int BATTERY_STYLE_LANDSCAPEA = 6;
     protected static final int BATTERY_STYLE_LANDSCAPEB = 7;
     protected static final int BATTERY_STYLE_LANDSCAPEC = 8;
     protected static final int BATTERY_STYLE_LANDSCAPED = 9;
     protected static final int BATTERY_STYLE_LANDSCAPEE = 10;
     protected static final int BATTERY_STYLE_LANDSCAPEF = 11;
     protected static final int BATTERY_STYLE_LANDSCAPEG = 12;
     protected static final int BATTERY_STYLE_LANDSCAPEH = 13;
     protected static final int BATTERY_STYLE_LANDSCAPEI = 14;
     protected static final int BATTERY_STYLE_LANDSCAPEJ = 15;
     protected static final int BATTERY_STYLE_LANDSCAPEK = 16;
     protected static final int BATTERY_STYLE_LANDSCAPEL = 17;
     protected static final int BATTERY_STYLE_LANDSCAPEM = 18;
     protected static final int BATTERY_STYLE_LANDSCAPEN = 19;
     protected static final int BATTERY_STYLE_LANDSCAPEO = 20;
 
     public batterypercent(Context c, AttributeSet a) {
         super(c,a);
         final Handler h = new Handler(); 
     final Runnable r = new Runnable() {
         public void run() {
             getContext().registerReceiver(nabilgtg, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
             h.postDelayed(this, 2500);
             }
         };
         h.postDelayed(r, 2500);
         
     }
 
     public int getBatteryStyle() {
         return Settings.System.getIntForUser(getContext().getContentResolver(),
                 Settings.System.STATUS_BAR_BATTERY_STYLE, BATTERY_STYLE_PORTRAIT,
                 UserHandle.USER_CURRENT);
     }
     
      public int showBatteryPercent() {
         return Settings.System.getIntForUser(getContext().getContentResolver(),
                 Settings.System.STATUS_BAR_SHOW_BATTERY_PERCENT, 0,
                 UserHandle.USER_CURRENT);
     }
     
     public boolean showBatteryTextPercent() {
         return Settings.System.getIntForUser(getContext().getContentResolver(), 
         Settings.System.STATUS_BAR_BATTERY_TEXT_CHARGING, 0,
                 UserHandle.USER_CURRENT) == 1;
     }			     
 
     private BroadcastReceiver nabilgtg = new BroadcastReceiver() {
         @Override
         public void onReceive(Context c, Intent i) {
             int mBatteryStyle = getBatteryStyle();
             boolean mshowBatterytextPercent = showBatteryTextPercent();
             int mshowBatteryPercent = showBatteryPercent();
             int level = i.getIntExtra("level", 0);
             if (mBatteryStyle == BATTERY_STYLE_LANDSCAPEL ||
                 mBatteryStyle == BATTERY_STYLE_LANDSCAPEM ||
                 mBatteryStyle == BATTERY_STYLE_TEXT || mshowBatteryPercent != 0) {
                 setText("");
             } else if (mBatteryStyle != BATTERY_STYLE_TEXT && mshowBatterytextPercent) {
         setText("");
             } else if (mBatteryStyle != BATTERY_STYLE_TEXT && mshowBatteryPercent != 0) {
         setText("");
             } else {
                 setText(Integer.toString(level) + "%");
             } 
         }
 
     };
 }