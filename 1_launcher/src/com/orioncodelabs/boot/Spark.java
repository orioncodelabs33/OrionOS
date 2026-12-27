package com.orioncodelabs.boot;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;

/** Grafico de linea con relleno degradado; hasta dos series. */
public class Spark extends View {
    private final int n;
    private final float[][] data;
    private final int[] cols;
    private int count;
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG), fill = new Paint(Paint.ANTI_ALIAS_FLAG), grid = new Paint();
    private final Path path = new Path();

    public Spark(Context c, int points, int... colors) {
        super(c);
        n = points;
        cols = colors;
        data = new float[colors.length][points];
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(Ui.dp(1.6f));
        line.setStrokeJoin(Paint.Join.ROUND);
        line.setStrokeCap(Paint.Cap.ROUND);
        grid.setColor(0x0FFFFFFF);
    }

    public void push(float... v) {
        for (int s = 0; s < data.length; s++) {
            System.arraycopy(data[s], 1, data[s], 0, n - 1);
            data[s][n - 1] = s < v.length ? Math.max(0, v[s]) : 0;
        }
        count = Math.min(n, count + 1);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas cv) {
        float w = getWidth(), h = getHeight();
        for (int i = 1; i < 4; i++) cv.drawLine(0, h * i / 4, w, h * i / 4, grid);
        if (count < 2) return;
        float max = 0;
        for (float[] d : data) for (int i = n - count; i < n; i++) max = Math.max(max, d[i]);
        if (max <= 0) max = 1;
        max *= 1.15f;
        for (int s = data.length - 1; s >= 0; s--) {
            path.reset();
            for (int i = n - count; i < n; i++) {
                float x = w * (i - (n - count)) / (float) (count - 1), y = h - h * data[s][i] / max;
                if (i == n - count) path.moveTo(x, y); else path.lineTo(x, y);
            }
            line.setColor(cols[s]);
            cv.drawPath(path, line);
            path.lineTo(w, h);
            path.lineTo(0, h);
            path.close();
            fill.setShader(new LinearGradient(0, 0, 0, h, Ui.alpha(cols[s], 0.28f), Ui.alpha(cols[s], 0f), Shader.TileMode.CLAMP));
            cv.drawPath(path, fill);
        }
    }
}
