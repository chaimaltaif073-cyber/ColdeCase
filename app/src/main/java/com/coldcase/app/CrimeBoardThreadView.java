package com.coldcase.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class CrimeBoardThreadView extends View {

    private final Paint redThreadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cyanThreadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint purpleThreadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final List<ThreadConnection> connections = new ArrayList<>();

    public static class ThreadConnection {
        float startX;
        float startY;
        float endX;
        float endY;
        int type;

        public ThreadConnection(float startX, float startY, float endX, float endY, int type) {
            this.startX = startX;
            this.startY = startY;
            this.endX = endX;
            this.endY = endY;
            this.type = type;
        }
    }

    public CrimeBoardThreadView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CrimeBoardThreadView(Context context) {
        super(context);
        init();
    }

    private void init() {
        redThreadPaint.setColor(0xFFFF2222); // Vibrant red
        redThreadPaint.setStrokeWidth(6f);
        redThreadPaint.setStyle(Paint.Style.STROKE);
        redThreadPaint.setStrokeCap(Paint.Cap.ROUND);
        redThreadPaint.setStrokeJoin(Paint.Join.ROUND);

        cyanThreadPaint.setColor(0xFF00E5FF); // Cyan
        cyanThreadPaint.setStrokeWidth(5f);
        cyanThreadPaint.setStyle(Paint.Style.STROKE);
        cyanThreadPaint.setStrokeCap(Paint.Cap.ROUND);
        cyanThreadPaint.setPathEffect(new DashPathEffect(new float[]{15f, 10f}, 0));

        purpleThreadPaint.setColor(0xFFE040FB); // Purple/Magenta
        purpleThreadPaint.setStrokeWidth(5f);
        purpleThreadPaint.setStyle(Paint.Style.STROKE);
        purpleThreadPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setConnections(List<ThreadConnection> newConnections) {
        connections.clear();
        if (newConnections != null) {
            connections.addAll(newConnections);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (connections == null || connections.isEmpty()) {
            return;
        }

        for (ThreadConnection connection : connections) {
            Paint paint;
            if (connection.type == 1) {
                paint = cyanThreadPaint;
            } else if (connection.type == 2) {
                paint = purpleThreadPaint;
            } else {
                paint = redThreadPaint;
            }

            Path path = new Path();
            path.moveTo(connection.startX, connection.startY);

            float controlX = (connection.startX + connection.endX) / 2f;
            float controlY = (connection.startY + connection.endY) / 2f - 40f;

            path.quadTo(controlX, controlY, connection.endX, connection.endY);
            canvas.drawPath(path, paint);
        }
    }
}
