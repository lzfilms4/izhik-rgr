package com.example.izhik_rgr;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

public class RequestProgressView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barBounds = new RectF();
    private int newCount;
    private int inProgressCount;
    private int resolvedCount;

    public RequestProgressView(Context context) {
        super(context);
    }

    public RequestProgressView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public void setCounts(int newCount, int inProgressCount, int resolvedCount) {
        this.newCount = newCount;
        this.inProgressCount = inProgressCount;
        this.resolvedCount = resolvedCount;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int total = newCount + inProgressCount + resolvedCount;
        float width = getWidth();
        float height = getHeight();
        float barHeight = Math.min(42f, height / 3f);
        float top = (height - barHeight) / 2f;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(235, 238, 242));
        barBounds.set(0, top, width, top + barHeight);
        canvas.drawRoundRect(barBounds, barHeight / 2f, barHeight / 2f, paint);

        if (total == 0) {
            drawLabel(canvas, "0%", width / 2f, top + barHeight / 2f + 10f);
            return;
        }

        float start = 0f;
        start = drawSegment(canvas, start, width * newCount / total, top, barHeight, R.color.status_new);
        start = drawSegment(canvas, start, width * inProgressCount / total, top, barHeight, R.color.status_work);
        drawSegment(canvas, start, width * resolvedCount / total, top, barHeight, R.color.status_done);

        int percent = Math.round((resolvedCount * 100f) / total);
        drawLabel(canvas, percent + "% решено", width / 2f, top + barHeight / 2f + 10f);
    }

    private float drawSegment(Canvas canvas, float start, float segmentWidth, float top, float height, int colorRes) {
        if (segmentWidth <= 0f) {
            return start;
        }
        paint.setColor(ContextCompat.getColor(getContext(), colorRes));
        barBounds.set(start, top, start + segmentWidth, top + height);
        canvas.drawRoundRect(barBounds, height / 2f, height / 2f, paint);
        return start + segmentWidth;
    }

    private void drawLabel(Canvas canvas, String text, float x, float y) {
        paint.setColor(ContextCompat.getColor(getContext(), R.color.text_primary));
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(32f);
        paint.setFakeBoldText(true);
        canvas.drawText(text, x, y, paint);
        paint.setFakeBoldText(false);
    }
}
