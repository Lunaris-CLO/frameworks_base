/*
 * Copyright (C) 2023-2024 The RisingOS Android Project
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
package com.android.systemui.theme;

import android.provider.Settings;

public class RisingSettingsConstants {
    public static final String STATUSBAR_CLOCK_CHIP = Settings.System.STATUSBAR_CLOCK_CHIP;
    public static final String QS_PANEL_TILE_HAPTIC = "qs_panel_tile_haptic";
    public static final String STATUS_BAR_SHOW_BATTERY_PERCENT = "status_bar_show_battery_percent";
    public static final String STATUS_BAR_BATTERY_TEXT_CHARGING = "status_bar_battery_text_charging";
    public static final String STATUS_BAR_LOGO_POSITION = "status_bar_logo_position";
    public static final String QS_TILE_LABEL_HIDE = "qs_tile_label_hide";
    public static final String QS_TILE_VERTICAL_LAYOUT = "qs_tile_vertical_layout";
    public static final String QS_TILE_LABEL_SIZE = "qs_tile_label_size";
    public static final String QS_TILE_SECONDARY_LABEL_SIZE = "qs_tile_secondary_label_size";
    public static final String QS_BRIGHTNESS_SLIDER_POSITION = Settings.Secure.QS_BRIGHTNESS_SLIDER_POSITION;
    public static final String QS_SHOW_BRIGHTNESS_SLIDER = Settings.Secure.QS_SHOW_BRIGHTNESS_SLIDER;
    public static final String LOCKSCREEN_WIDGETS_ENABLED = "lockscreen_widgets_enabled";
    public static final String LOCKSCREEN_WIDGETS = "lockscreen_widgets";
    public static final String LOCKSCREEN_WIDGETS_EXTRAS = "lockscreen_widgets_extras";
    public static final String QS_WIDGETS_ENABLED = "qs_widgets_enabled";
    public static final String SETTINGS_DASHBOARD_BACKGROUND_ARROW = "settings_dashboard_background_arrow";
    public static final String SETTINGS_DASHBOARD_BACKGROUND_SHOWN = "settings_dashboard_background_shown";
    public static final String SETTINGS_DASHBOARD_ARROW_COLOR = "settings_dashboard_arrow_color";
    public static final String SETTINGS_DASHBOARD_BACKGROUND_STYLE = "settings_dashboard_background_style";
    public static final String SETTINGS_DASHBOARD_IOCON_STYLES = "settings_dashboard_icon_styles";
    public static final String SETTINGS_DASHBOARD_ICON_COLOR = "settings_dashboard_icon_color";
    public static final String SHOW_CONTEXTUAL_DASHBOARD_MESSAGES = "show_contextual_dashboard_messages";

    public static final String[] SYSTEM_SETTINGS_KEYS = {
        STATUSBAR_CLOCK_CHIP,
        QS_PANEL_TILE_HAPTIC,
        STATUS_BAR_SHOW_BATTERY_PERCENT,
        STATUS_BAR_BATTERY_TEXT_CHARGING,
        STATUS_BAR_LOGO_POSITION,
        QS_TILE_LABEL_HIDE,
        QS_TILE_VERTICAL_LAYOUT,
        QS_TILE_LABEL_SIZE,
        QS_TILE_SECONDARY_LABEL_SIZE,
        LOCKSCREEN_WIDGETS_ENABLED,
        LOCKSCREEN_WIDGETS,
        LOCKSCREEN_WIDGETS_EXTRAS,
        QS_WIDGETS_ENABLED,
        SETTINGS_DASHBOARD_BACKGROUND_ARROW,
        SETTINGS_DASHBOARD_BACKGROUND_SHOWN,
        SETTINGS_DASHBOARD_ARROW_COLOR,
        SETTINGS_DASHBOARD_BACKGROUND_STYLE,
        SETTINGS_DASHBOARD_IOCON_STYLES,
        SETTINGS_DASHBOARD_ICON_COLOR,
        SHOW_CONTEXTUAL_DASHBOARD_MESSAGES
    };
    
    public static final String[] SECURE_SETTINGS_KEYS = {
        QS_BRIGHTNESS_SLIDER_POSITION,
        QS_SHOW_BRIGHTNESS_SLIDER
    };
    
    public static final String[] SYSTEM_SETTINGS_NOTIFY_ONLY_KEYS = {
    };
    
    public static final String[] SECURE_SETTINGS_NOTIFY_ONLY_KEYS = {
    };
}
