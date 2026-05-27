package com.vibetrack.app.ui.insights;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.vibetrack.app.R;
public class CircularProgressView extends View {
    private static final float STROKE_WIDTH_DP = 12;
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcRect = new RectF();
    private float progress = 0f;
    private float maxValue = 10f;
    private String displayValue = "0";
    private String label = "";
    public CircularProgressView(Context context) {
        super(context);
        init();
    }
    public CircularProgressView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    public CircularProgressView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }
    private void init() {
        float strokeWidth = dp(STROKE_WIDTH_DP);
        bgPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_hint));
        bgPaint.setStyle(Paint.Style.STROKE);
        bgPaint.setStrokeWidth(strokeWidth);
        bgPaint.setStrokeCap(Paint.Cap.ROUND);
        progressPaint.setColor(ContextCompat.getColor(getContext(), R.color.primary));
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(strokeWidth);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
        valuePaint.setColor(ContextCompat.getColor(getContext(), R.color.text_primary));
        valuePaint.setTextSize(dp(36));
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setFakeBoldText(true);
        labelPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
        labelPaint.setTextSize(dp(12));
        labelPaint.setTextAlign(Paint.Align.CENTER);
    }
    public void setProgress(float value, float max, String displayText, String labelText) {
        this.progress = value;
        this.maxValue = max;
        this.displayValue = displayText;
        this.label = labelText;
        invalidate();
    }
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float stroke = dp(STROKE_WIDTH_DP);
        float half = stroke / 2f;
        arcRect.set(half, half, w - half, h - half);
    }
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float sweep = maxValue > 0 ? (progress / maxValue) * 360f : 0f;
        canvas.drawArc(arcRect, 135, 270, false, bgPaint);
        canvas.drawArc(arcRect, 135, sweep * 0.75f, false, progressPaint);
        float valueY = cy - dp(6);
        canvas.drawText(displayValue, cx, valueY, valuePaint);
        float labelY = cy + dp(18);
        canvas.drawText(label, cx, labelY, labelPaint);
    }
    private float dp(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }
}
