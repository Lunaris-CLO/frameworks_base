package com.android.systemui.clocks;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import java.util.Calendar;

public class NothingAnalogClockView extends View {

    private Paint mPaint;
    private float centerX, centerY, radius;

    public NothingAnalogClockView(Context context) {
        super(context);
        init();
    }

    public NothingAnalogClockView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public NothingAnalogClockView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        mPaint = new Paint();
        mPaint.setAntiAlias(true); // Smooth edges for drawing
        mPaint.setStrokeCap(Paint.Cap.ROUND); // Rounded ends for clock hands

        // Refresh the clock every second
        postInvalidateOnAnimation();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);

        // Center coordinates and radius calculation
        centerX = width / 2f;
        centerY = height / 2f;

        // Use 80% of the smaller dimension for the clock's radius
        radius = Math.min(width, height) * 0.4f; // Dynamically adjust radius
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Get current time
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR);
        int minute = calendar.get(Calendar.MINUTE);
        int second = calendar.get(Calendar.SECOND);

        // Draw clock ticks
        drawTicks(canvas);

        // Draw hour hand
        drawHourHand(canvas, hour, minute);

        // Draw minute hand
        drawMinuteHand(canvas, minute);

        // Draw second hand
        drawSecondHand(canvas, second);

        // Trigger continuous updates
        postInvalidateDelayed(16); // Smooth 60 FPS animation
    }

    private void drawTicks(Canvas canvas) {
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setColor(0xFFFFFFFF); // White color for ticks
        for (int i = 0; i < 60; i++) {
            float angle = (float) (Math.PI / 30 * i);
            float startX = (float) (centerX + radius * Math.cos(angle));
            float startY = (float) (centerY + radius * Math.sin(angle));
            float endX, endY;

            if (i % 5 == 0) {
                // Hour tick (thicker and longer)
                mPaint.setStrokeWidth(6);
                endX = (float) (centerX + radius * 0.85 * Math.cos(angle));
                endY = (float) (centerY + radius * 0.85 * Math.sin(angle));
            } else {
                // Minute tick (thinner and shorter)
                mPaint.setStrokeWidth(2);
                endX = (float) (centerX + radius * 0.90 * Math.cos(angle));
                endY = (float) (centerY + radius * 0.90 * Math.sin(angle));
            }

            canvas.drawLine(startX, startY, endX, endY, mPaint);
        }
    }

    private void drawHourHand(Canvas canvas, int hour, int minute) {
        float hourAngle = (float) (Math.PI / 6 * (hour + minute / 60.0));
        mPaint.setColor(0xFFFFFFFF); // White color for hour hand
        mPaint.setStrokeWidth(12);
        canvas.save();
        canvas.rotate((float) Math.toDegrees(hourAngle), centerX, centerY);
        canvas.drawLine(centerX, centerY, centerX, centerY - radius * 0.5f, mPaint);
        canvas.restore();
    }

    private void drawMinuteHand(Canvas canvas, int minute) {
        float minuteAngle = (float) (Math.PI / 30 * minute);
        mPaint.setColor(0xFFFFFFFF); // White color for minute hand
        mPaint.setStrokeWidth(8);
        canvas.save();
        canvas.rotate((float) Math.toDegrees(minuteAngle), centerX, centerY);
        canvas.drawLine(centerX, centerY, centerX, centerY - radius * 0.7f, mPaint);
        canvas.restore();
    }

    private void drawSecondHand(Canvas canvas, int second) {
        float secondAngle = (float) (Math.PI / 30 * second);
        mPaint.setColor(0xFFFF0000); // Red color for second hand
        mPaint.setStrokeWidth(4);
        canvas.save();
        canvas.rotate((float) Math.toDegrees(secondAngle), centerX, centerY);
        canvas.drawLine(centerX, centerY, centerX, centerY - radius * 0.9f, mPaint);
        canvas.restore();
    }
}
