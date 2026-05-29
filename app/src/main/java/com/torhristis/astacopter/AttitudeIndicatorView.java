package com.torhristis.astacopter;  // Убедитесь, что пакет правильный

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

public class AttitudeIndicatorView extends View {
    private Paint paint = new Paint();
    private float pitch = 0;
    private float roll = 0;
    private static final float MAX_PITCH_DEGREES = 90f;
    private static final float TICK_SPACING_DEGREES = 10f;
    private static final float PLANE_SIZE_RATIO = 0.5f;

    public AttitudeIndicatorView(Context context) {
        super(context);
        init();
    }

    public AttitudeIndicatorView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public AttitudeIndicatorView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint.setAntiAlias(true);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width == 0 || height == 0) return;

        float centerX = width / 2f;
        float centerY = height / 2f;
        float radius = Math.min(width, height) / 2f;  // Радиус круга (вписанный в View)

        // Создаем Path для круга и обрезаем канвас
        Path clipPath = new Path();
        clipPath.addCircle(centerX, centerY, radius, Path.Direction.CW);
        canvas.clipPath(clipPath);

        // Теперь все рисование будет ограничено этим кругом

        // Фон: круглый индикатор (серый обод) — теперь он будет обрезан до круга
        paint.setColor(Color.GRAY);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(centerX, centerY, radius, paint);

        canvas.save();
        canvas.rotate(roll, centerX, centerY);

        // Расчет горизонта
        float horizonY = centerY - (pitch / MAX_PITCH_DEGREES) * radius;

        // Земля: закрашенный прямоугольник от горизонта вниз, цвет коричневый
        paint.setColor(Color.parseColor("#8B4513"));
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(centerX - radius, horizonY, centerX + radius, centerY + radius, paint);

        // Небо: закрашенный прямоугольник от горизонта вверх, цвет синий
        paint.setColor(Color.CYAN);
        canvas.drawRect(centerX - radius, centerY - radius, centerX + radius, horizonY, paint);

        // Горизонт: горизонтальная линия через весь круг
        paint.setColor(Color.BLACK);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3);
        canvas.drawLine(centerX - radius, horizonY, centerX + radius, horizonY, paint);

        // Метки: радиальные линии от -180° до 180°
        paint.setStrokeWidth(5);
        float tickLength = radius * 0.05f;
        for (float deg = -180f; deg <= 180f; deg += TICK_SPACING_DEGREES) {
            float angleRad = (float) Math.toRadians(deg);
            float innerX = centerX + (radius - tickLength) * (float) Math.sin(angleRad);
            float innerY = centerY - (radius - tickLength) * (float) Math.cos(angleRad);
            float outerX = centerX + radius * (float) Math.sin(angleRad);
            float outerY = centerY - radius * (float) Math.cos(angleRad);
            canvas.drawLine(innerX, innerY, outerX, outerY, paint);
        }

        canvas.restore();

        // Самолет: треугольник в центре
        float planeSize = radius * PLANE_SIZE_RATIO;
        paint.setColor(Color.YELLOW);
        paint.setStyle(Paint.Style.FILL);
        Path plane = new Path();
        plane.moveTo(centerX, centerY - planeSize / 2);
        plane.lineTo(centerX - planeSize / 8, centerY);
        plane.lineTo(centerX + planeSize / 8, centerY);
        plane.close();
        canvas.drawPath(plane, paint);
    }

    public void setAttitude(float pitch, float roll) {
        this.pitch = Math.max(-MAX_PITCH_DEGREES, Math.min(MAX_PITCH_DEGREES, pitch));
        this.roll = roll;
        invalidate();
    }
}
