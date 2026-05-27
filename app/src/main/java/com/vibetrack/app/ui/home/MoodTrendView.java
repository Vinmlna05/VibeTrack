package com.vibetrack.app.ui.home;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.vibetrack.app.R;

import java.util.List;
public class MoodTrendView extends View {
    private static final int POINT_COUNT = 7;
    private List<Integer> energyLevels;
    private List<String> dayLabels;
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int primaryColor;
    private int primaryTransparent;
    private int textSecondaryColor;
    private float leftPadding, rightPadding, topPadding, bottomPadding;
    private float chartWidth, chartHeight;
    public MoodTrendView(Context context) {
        super(context);
        init();
    }
    public MoodTrendView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    public MoodTrendView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }
    private void init() {
        primaryColor = ContextCompat.getColor(getContext(), R.color.primary);
        int baseColor = Color.rgb(123, 97, 255);
        primaryTransparent = Color.argb(60, 123, 97, 255);
        textSecondaryColor = ContextCompat.getColor(getContext(), R.color.text_secondary);
        linePaint.setColor(primaryColor);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(dp(3));
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        fillPaint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(Color.WHITE);
        dotPaint.setStyle(Paint.Style.FILL);
        dotBorderPaint.setColor(primaryColor);
        dotBorderPaint.setStyle(Paint.Style.STROKE);
        dotBorderPaint.setStrokeWidth(dp(2.5f));
        labelPaint.setColor(textSecondaryColor);
        labelPaint.setTextSize(dp(11));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setAntiAlias(true);
        gridPaint.setColor(Color.argb(30, 0, 0, 0));
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(dp(0.5f));
    }
    public void setData(List<Integer> energyLevels, List<String> dayLabels) {
        this.energyLevels = energyLevels;
        this.dayLabels = dayLabels;
        invalidate();
    }
    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        leftPadding = dp(32);
        rightPadding = dp(16);
        topPadding = dp(16);
        bottomPadding = dp(32);

        chartWidth = w - leftPadding - rightPadding;
        chartHeight = h - topPadding - bottomPadding;
    }
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (energyLevels == null || energyLevels.size() < 2) {
            drawEmptyState(canvas);
            return;
        }
        float[] xPoints = new float[energyLevels.size()];
        float[] yPoints = new float[energyLevels.size()];

        int count = Math.min(energyLevels.size(), POINT_COUNT);

        for (int i = 0; i < count; i++) {
            xPoints[i] = leftPadding + (chartWidth / (count - 1)) * i;
            int level = Math.max(1, Math.min(10, energyLevels.get(i)));
            yPoints[i] = topPadding + chartHeight - (chartHeight * (level - 1) / 9f);
        }
        drawGridLines(canvas, xPoints, yPoints, count);
        drawFill(canvas, xPoints, yPoints, count);
        drawLine(canvas, xPoints, yPoints, count);
        drawDots(canvas, xPoints, yPoints, count);
        drawLabels(canvas, xPoints, count);
    }
    private void drawGridLines(Canvas canvas, float[] xPoints, float[] yPoints, int count) {
        for (int i = 0; i < count; i++) {
            canvas.drawLine(xPoints[i], topPadding, xPoints[i], topPadding + chartHeight, gridPaint);
        }
    }
    private void drawFill(Canvas canvas, float[] xPoints, float[] yPoints, int count) {
        Path fillPath = new Path();
        fillPath.moveTo(xPoints[0], topPadding + chartHeight);
        for (int i = 0; i < count; i++) {
            if (i == 0) {
                fillPath.lineTo(xPoints[0], yPoints[0]);
            } else if (i == count - 1) {
                float cp1x = xPoints[i - 1] + (xPoints[i] - xPoints[i - 1]) / 2;
                float cp1y = yPoints[i - 1];
                float cp2x = xPoints[i] - (xPoints[i] - xPoints[i - 1]) / 2;
                float cp2y = yPoints[i];
                fillPath.cubicTo(cp1x, cp1y, cp2x, cp2y, xPoints[i], yPoints[i]);
            } else {
                float cp1x = xPoints[i - 1] + (xPoints[i] - xPoints[i - 1]) / 2;
                float cp1y = yPoints[i - 1];
                float cp2x = xPoints[i] - (xPoints[i] - xPoints[i - 1]) / 2;
                float cp2y = yPoints[i];
                fillPath.cubicTo(cp1x, cp1y, cp2x, cp2y, xPoints[i], yPoints[i]);
            }
        }
        fillPath.lineTo(xPoints[count - 1], topPadding + chartHeight);
        fillPath.close();

        LinearGradient gradient = new LinearGradient(
                0, topPadding, 0, topPadding + chartHeight,
                primaryTransparent, Color.TRANSPARENT,
                Shader.TileMode.CLAMP);
        fillPaint.setShader(gradient);
        canvas.drawPath(fillPath, fillPaint);
    }
    private void drawLine(Canvas canvas, float[] xPoints, float[] yPoints, int count) {
        Path linePath = new Path();
        linePath.moveTo(xPoints[0], yPoints[0]);
        for (int i = 1; i < count; i++) {
            float cp1x = xPoints[i - 1] + (xPoints[i] - xPoints[i - 1]) / 2;
            float cp1y = yPoints[i - 1];
            float cp2x = xPoints[i] - (xPoints[i] - xPoints[i - 1]) / 2;
            float cp2y = yPoints[i];
            linePath.cubicTo(cp1x, cp1y, cp2x, cp2y, xPoints[i], yPoints[i]);
        }
        canvas.drawPath(linePath, linePaint);
    }
    private void drawDots(Canvas canvas, float[] xPoints, float[] yPoints, int count) {
        float dotRadius = dp(4);
        float borderRadius = dp(6);

        for (int i = 0; i < count; i++) {
            canvas.drawCircle(xPoints[i], yPoints[i], borderRadius, dotBorderPaint);
            canvas.drawCircle(xPoints[i], yPoints[i], dotRadius, dotPaint);
        }
    }
    private void drawLabels(Canvas canvas, float[] xPoints, int count) {
        if (dayLabels == null) return;
        float labelY = topPadding + chartHeight + dp(20);
        for (int i = 0; i < Math.min(count, dayLabels.size()); i++) {
            canvas.drawText(dayLabels.get(i), xPoints[i], labelY, labelPaint);
        }
    }
    private void drawEmptyState(Canvas canvas) {
        labelPaint.setTextSize(dp(14));
        labelPaint.setColor(textSecondaryColor);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        canvas.drawText("Belum ada data", cx, cy, labelPaint);
    }
    private float dp(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }
}
