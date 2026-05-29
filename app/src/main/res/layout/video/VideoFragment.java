package com.torhristis.astacopter.video;

import static java.util.concurrent.Executors.newSingleThreadExecutor;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.SimpleExoPlayer;
import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.torhristis.astacopter.R;
import com.torhristis.astacopter.SystemCommands;
import com.torhristis.astacopter.SystemCommandsUart;
import com.torhristis.astacopter.GBL.GblFragmentViewModel;
import com.torhristis.astacopter.mission.MissionPointsViewModel;

import org.opencv.android.OpenCVLoader;
import org.opencv.android.Utils;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.imgproc.Imgproc;
import org.opencv.video.Tracker;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public class VideoFragment extends Fragment {
    ImageButton btnClozedGBL, btnNullPitchYaw, btnPitchUp, btnPitchDown, btnYawL, btnYawR, btnZoomUp, btnZoomDown;
    Button btnZoom;
    TextView txtCamPitch, txtCamYaw, txtZoom;
    SystemCommands systemCommands;
    SystemCommandsUart systemCommandsUart;
    private GblFragmentViewModel gblFragmentViewModel;
    SettingsViewModel settingsViewModel;
    EditText txtAngleInput, txtInputZoom;
    int pitchAngle = 0;
    int yawAngle = 0;
    private MissionPointsViewModel missionPointsViewModel;
    private String copterIp;
    private int copterPortOut; // Порт для отправки команд
    private static final String TAG = "VideoFragment";
    private FrameLayout playerContainer;  // ИЗМЕНЕНИЕ: контейнер для видео и оверлея
    private SimpleExoPlayer player;
    private Handler handler = new Handler(Looper.getMainLooper());
    private File tempVideoFile;
    private TextureView textureView;
    private Tracker tracker;
    private boolean isTracking = false;
    private Mat currentFrameMat;
    private OverlayView overlayView;  // НОВЫЙ: View для рисования bounding box
    private GestureDetector gestureDetector;  // Для двойного клика
View view;
    // НОВЫЙ: Custom View для оверлея
    private static class OverlayView extends View {
        private Paint bboxPaint;
        private Rect bboxRect;

        public OverlayView(android.content.Context context) {
            super(context);
            bboxPaint = new Paint();
            bboxPaint.setColor(Color.RED);
            bboxPaint.setStyle(Paint.Style.STROKE);
            bboxPaint.setStrokeWidth(5f);
            setBackgroundColor(Color.TRANSPARENT);  // Прозрачный фон
        }

        public void setBbox(Rect rect) {
            this.bboxRect = rect;
            invalidate();  // Перерисовать
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (bboxRect != null) {
                canvas.drawRect(bboxRect, bboxPaint);
            }
        }
    }

    @SuppressLint({"ClickableViewAccessibility", "MissingInflatedId"})
    @Override
    View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_video, container, false);

        missionPointsViewModel = new ViewModelProvider(requireActivity()).get(MissionPointsViewModel.class);
        UsbSerialPort serialPort = missionPointsViewModel.getSerialPort(); // замените Object на ваш тип serialPort
        if (serialPort == null) {
            Log.e("MissionCreateFragment", "serialPort не установлен в ViewModel");
            // Можно показать ошибку или попытаться получить serialPort другим способом
        } else {
            systemCommandsUart = new SystemCommandsUart(serialPort);
        }
        systemCommands = new SystemCommands();

        settingsViewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);

        settingsViewModel.getCopterIp().observe(getViewLifecycleOwner(), ip -> {
            // Обновите UI
            copterIp = ip;
        });
        settingsViewModel.getPortCopterOn().observe(getViewLifecycleOwner(), port -> {
            // Обновите UI
            copterPortOut = port;
        });

        SharedPreferences prefs = requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE);
        copterIp = prefs.getString("copterIp", "");
        copterPortOut = prefs.getInt("portCopterOn", 0);
        txtCamPitch = view.findViewById(R.id.txtCamPitch);
        txtCamYaw = view.findViewById(R.id.txtCamYaw);
        txtAngleInput = view.findViewById(R.id.txtAngleInput);
        txtZoom = view.findViewById(R.id.txtZoom);
        txtInputZoom= view.findViewById(R.id.txtInputZoom);
        btnZoom = view.findViewById(R.id.btnZoom);
        btnNullPitchYaw = view.findViewById(R.id.btnNullPitchYaw);
        btnPitchUp = view.findViewById(R.id.btnPitchUp);
        btnPitchDown = view.findViewById(R.id.btnPitchDown);
        btnYawL = view.findViewById(R.id.btnYawL);
        btnYawR = view.findViewById(R.id.btnYawR);
        btnClozedGBL = view.findViewById(R.id.btnClozedGBL);
        btnZoomUp = view.findViewById(R.id.btnZoomUp);
        btnZoomDown = view.findViewById(R.id.btnZoomDown);

        btnZoom.setOnClickListener(view ->  {
            newSingleThreadExecutor().execute(() -> {
                if (systemCommandsUart != null) {
                    systemCommandsUart.CMD_PHOTO_SET_ABS_ZOOM(createBytesFromFloat(txtInputZoom), requireContext());
                }
            });
        });
        btnClozedGBL.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getParentFragmentManager().beginTransaction()
                        .remove(VideoFragment.this)
                        .commit();
            }
        });
        btnNullPitchYaw.setOnClickListener(view ->  {
            newSingleThreadExecutor().execute(() -> {
                if (systemCommandsUart != null) {
                    pitchAngle += parseFloatFromEditText(txtAngleInput);
                    systemCommandsUart.CMD_PHOTO_SET_PITCH_ABS_ANGLE(0, 0, requireContext());
                    pitchAngle = 0;
                    yawAngle = 0;
                }
            });
        });
        yawAngle = parseFloatFromEditText(txtAngleInput);
        btnPitchUp.setOnClickListener(view ->  {
            newSingleThreadExecutor().execute(() -> {
                if (systemCommandsUart != null) {
                    pitchAngle += parseFloatFromEditText(txtAngleInput);
                    systemCommandsUart.CMD_PHOTO_SET_PITCH_ABS_ANGLE(yawAngle, pitchAngle, requireContext());
                }
            });
        });
        btnPitchDown.setOnClickListener(view ->  {
            newSingleThreadExecutor().execute(() -> {
                if (systemCommandsUart != null) {
                    pitchAngle -= parseFloatFromEditText(txtAngleInput);
                    systemCommandsUart.CMD_PHOTO_SET_PITCH_ABS_ANGLE(yawAngle, pitchAngle, requireContext());
                }
            });
        });
        btnYawL.setOnClickListener(view ->  {
            newSingleThreadExecutor().execute(() -> {
                if (systemCommandsUart != null) {
                    yawAngle -= parseFloatFromEditText(txtAngleInput);
                    systemCommandsUart.CMD_PHOTO_SET_PITCH_ABS_ANGLE(yawAngle, pitchAngle, requireContext());
                }
            });
        });
        btnYawR.setOnClickListener(view ->  {
            newSingleThreadExecutor().execute(() -> {
                if (systemCommandsUart != null) {
                    yawAngle += parseFloatFromEditText(txtAngleInput);
                    systemCommandsUart.CMD_PHOTO_SET_PITCH_ABS_ANGLE(yawAngle, pitchAngle, requireContext());
                }
            });
        });
        playerContainer = view.findViewById(R.id.playerView);  // ИЗМЕНЕНИЕ: теперь FrameLayout
        // Здесь можно ставить слушатель касаний
        view.setOnTouchListener(new View.OnTouchListener() {
            private float dX, dY;
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        dX = v.getX() - event.getRawX();
                        dY = v.getY() - event.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        v.animate()
                                .x(event.getRawX() + dX)
                                .y(event.getRawY() + dY)
                                .setDuration(0)
                                .start();
                        return true;
                    default:
                        return false;
                }
            }
        });


        if (!OpenCVLoader.initDebug()) {
            Log.e(TAG, "OpenCV не инициализирован!");
        }

        // Создай TextureView для ExoPlayer
        textureView = new TextureView(requireContext());
        textureView.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        playerContainer.addView(textureView);

        // Создай OverlayView для bounding box
        overlayView = new OverlayView(requireContext());
        overlayView.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        playerContainer.addView(overlayView);

        textureView.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(android.graphics.SurfaceTexture surface, int width, int height) {
                Log.d(TAG, "SurfaceTexture доступен: " + width + "x" + height);
                if (player != null) {
                    player.setVideoTextureView(textureView);
                }
            }
            @Override
            public void onSurfaceTextureSizeChanged(android.graphics.SurfaceTexture surface, int width, int height) {}
            @Override
            public boolean onSurfaceTextureDestroyed(android.graphics.SurfaceTexture surface) { return false; }
            @Override
            public void onSurfaceTextureUpdated(android.graphics.SurfaceTexture surface) {}
        });

        player = new SimpleExoPlayer.Builder(requireContext()).build();



        // Создай GestureDetector для двойного клика
        gestureDetector = new GestureDetector(requireContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                Log.d(TAG, "Двойной клик обнаружен!");
                if (currentFrameMat != null && !isTracking) {
                    float x = e.getX();
                    float y = e.getY();
                    Log.d(TAG, "Точка касания: x=" + x + ", y=" + y);
                    Log.d(TAG, "playerContainer размеры: " + playerContainer.getWidth() + "x" + playerContainer.getHeight());
                    Log.d(TAG, "currentFrameMat размеры: " + currentFrameMat.size().width + "x" + currentFrameMat.rows());
                    // ИСПРАВЛЕНИЕ: используй размеры currentFrameMat для точного масштабирования
                    float scaleX = (float)400 / playerContainer.getWidth();
                    float scaleY = (float) 300 / playerContainer.getHeight();
                    int matX = (int) (x * scaleX);
                    int matY = (int) (y * scaleY);
                    Log.d(TAG, "Масштабированные координаты: matX=" + matX + ", matY=" + matY);
                    int roiSize = 100;
                    int roiX = Math.max(0, matX - roiSize / 2);
                    int roiY = Math.max(0, matY - roiSize / 2);
                    int roiW = roiSize;
                    int roiH = roiSize;
                    Log.d(TAG, "ROI: x=" + roiX + ", y=" + roiY + ", w=" + roiW + ", h=" + roiH);
                    if (roiW <= 10 || roiH <= 10) {
                        Log.e(TAG, "ROI слишком маленький! Пропускаю трекинг.");
                        return true;
                    }
                    org.opencv.core.Rect roi = new org.opencv.core.Rect(roiX, roiY, roiW, roiH);
                    try {
                   //     tracker = TrackerMIL.create();
                    //    tracker.init(currentFrameMat, roi);
                        isTracking = true;
                        Log.d(TAG, "Tracking инициализирован!");
                    } catch (Exception ex) {
                        Log.e(TAG, "Ошибка инициализации трекера: " + ex.getMessage());
                    }
                } else {
                    Log.w(TAG, "Трекинг не может быть инициализирован: currentFrameMat=null или уже трекаю.");
                }
                return true;
            }
        });

        playerContainer.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                gestureDetector.onTouchEvent(event);
                return true;
            }
        });

        // Выбери путь (теперь raw, так как asset не работал)
         String videoPath = "rtsp://192.168.4.25:8554/main.264";


        if (videoPath != null) {
            if (videoPath.startsWith("rtsp://")) {
                MediaItem mediaItem = MediaItem.fromUri(Uri.parse(videoPath));
                player.setMediaItem(mediaItem);
            } else if (videoPath.startsWith("raw:")) {
                String resourceName = videoPath.substring(4);
                int resId = getResources().getIdentifier(resourceName, "raw", requireContext().getPackageName());
                if (resId != 0) {
                    try {
                        tempVideoFile = copyRawResourceToTempFile(resId);
                        MediaItem mediaItem = MediaItem.fromUri(Uri.fromFile(tempVideoFile));
                        player.setMediaItem(mediaItem);
                    } catch (IOException e) {
                        Log.e(TAG, "Ошибка копирования raw-ресурса", e);
                    }
                } else {
                    Log.e(TAG, "Raw-ресурс не найден: " + resourceName);
                }
            } else if (videoPath.startsWith("asset:")) {
                String assetPath = videoPath.substring(6);
                try {
                    tempVideoFile = copyAssetToTempFile(assetPath);
                    MediaItem mediaItem = MediaItem.fromUri(Uri.fromFile(tempVideoFile));
                    player.setMediaItem(mediaItem);
                } catch (IOException e) {
                    Log.e(TAG, "Ошибка копирования asset", e);
                }
            }
            player.prepare();
            player.play();
        }
        if (videoPath.startsWith("rtsp://")) {
            // Прямое воспроизведение
            MediaItem mediaItem = MediaItem.fromUri(Uri.parse(videoPath));
            player.setMediaItem(mediaItem);
            player.prepare();
            }
        gblFragmentViewModel = new ViewModelProvider(requireActivity()).get(GblFragmentViewModel.class);

        // Подписываемся на изменения углов
        gblFragmentViewModel.getAngles().observe(getViewLifecycleOwner(), angles -> {
            Log.d(TAG, "Observer triggered: angles=" + Arrays.toString(angles));  // Лог для отладки
            if (txtCamPitch != null) {
                txtCamPitch.setText(String.format("%.1f", angles[1]));
            } else {
                Log.w(TAG, "txtCamPitch is null, skipping update");
            }
            if (txtCamYaw != null) {
                txtCamYaw.setText(String.format("%.1f", angles[2]));
            } else {
                Log.w(TAG, "txtCamYaw is null, skipping update");
            }
            if (txtZoom != null) {
                txtZoom.setText(String.format("%.1f", angles[3]));
            } else {
                Log.w(TAG, "txtZoom is null, skipping update");
            }
        });



        startFrameProcessing();

        return view;
    }

    private void startFrameProcessing() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {

                if (player != null && player.isPlaying() && textureView.isAvailable()) {
                    Bitmap frameBitmap = textureView.getBitmap();
                    if (frameBitmap != null) {
                        currentFrameMat = new Mat(frameBitmap.getHeight(), frameBitmap.getWidth(), CvType.CV_8UC4);
                        Utils.bitmapToMat(frameBitmap, currentFrameMat);
                        Imgproc.cvtColor(currentFrameMat, currentFrameMat, Imgproc.COLOR_RGBA2BGR);
                        org.opencv.core.Rect bbox = null;
                        if (isTracking && tracker != null) {
                            bbox = new org.opencv.core.Rect();
                            if (tracker.update(currentFrameMat, bbox)) {
                                // Не рисуй на grayMat, просто сохрани bbox для оверлея
                            } else {
                                isTracking = false;
                                Log.d(TAG, "Трекинг потерян");
                            }
                        }
                        // УБРАЛ: outputBitmap и outputCanvas, так как видео на textureView, оверлей на overlayView
                        if (bbox != null) {
                            // Масштабируй bbox к размерам контейнера
                            float scaleX = (float) playerContainer.getWidth() / currentFrameMat.cols();
                            float scaleY = (float) playerContainer.getHeight() / currentFrameMat.rows();
                            Rect androidRect = new Rect(
                                    (int) (bbox.x * scaleX),
                                    (int) (bbox.y * scaleY),
                                    (int) ((bbox.x + bbox.width) * scaleX),
                                    (int) ((bbox.y + bbox.height) * scaleY)
                            );
                            overlayView.setBbox(androidRect);
                        } else {
                            overlayView.setBbox(null);  // Очисти оверлей, если нет bbox
                        }
                        frameBitmap.recycle();
                        if (currentFrameMat != null) {
                            currentFrameMat.release();
                        }
                    } else {
                        Log.e(TAG, "Bitmap is null! TextureView размеры: " + textureView.getWidth() + "x" + textureView.getHeight());
                    }
                }
                handler.postDelayed(this, 33);
            }
        }, 33);
    }

    private File copyRawResourceToTempFile(int resId) throws IOException {
        InputStream is = getResources().openRawResource(resId);
        File tempFile = File.createTempFile("video", ".mp4", requireContext().getCacheDir());
        FileOutputStream fos = new FileOutputStream(tempFile);
        byte[] buffer = new byte[1024];
        int length;
        while ((length = is.read(buffer)) > 0) {
            fos.write(buffer, 0, length);
        }
        fos.close();
        is.close();
        return tempFile;
    }

    private File copyAssetToTempFile(String assetPath) throws IOException {
        InputStream is = requireContext().getAssets().open(assetPath);
        File tempFile = File.createTempFile("video", ".mp4", requireContext().getCacheDir());
        FileOutputStream fos = new FileOutputStream(tempFile);
        byte[] buffer = new byte[1024];
        int length;
        while ((length = is.read(buffer)) > 0) {
            fos.write(buffer, 0, length);
        }
        fos.close();
        is.close();
        return tempFile;
    }

    // Вспомогательный метод для парсинга с фильтром
    private int parseFloatFromEditText(EditText editText) {
        String input = editText.getText().toString().trim();
        if (input.isEmpty()) {
            return (int) (10 * 1.0f);
        }
        try {
            float value = Float.parseFloat(input);
            if (value == 0.0f || value < 0.0f) {
                return (int) (10 * 1.0f);
            }
            return (int) (10 * value);
        } catch (NumberFormatException e) {
            // Если ввод не число, возвращаем 1.0
            return (int) (10 * 1.0f);
        }
    }

    public byte[] createBytesFromFloat(EditText editText) {
        try {
            // Извлекаем текст и преобразуем в float
            String text = editText.getText().toString().trim();
            if (text.isEmpty()) {
                return null; // Пустое поле
            }
            float value = Float.parseFloat(text);

            // Проверка диапазона (изменено на 0.0 - 40.0)
            if (value < 0.0f || value > 40.0f) {
                return null; // Некорректное значение
            }

            // Получаем целую часть
            int intPart = (int) Math.floor(value);

            // Получаем дробную часть и округляем до ближайшего (0-9)
            float frac = value - intPart;
            int floatPart = Math.round(frac * 10);

            // Если округление дало 10 (например, 1.95 -> 10), увеличиваем целую часть и сбрасываем дробную
            if (floatPart == 10) {
                intPart++;
                floatPart = 0;
            }

            // Дополнительная проверка (на случай, если intPart вышел за 40)
            if (intPart > 40) {
                return null;
            }

            // Формируем массив байтов
            byte[] data = new byte[2];
            data[0] = (byte) intPart;   // Absolute_movement_int
            data[1] = (byte) floatPart; // Absolute_movement_float
            return data;

        } catch (NumberFormatException e) {
            // Если текст не является числом
            return null;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (player != null) {
            player.release();
            player = null;
        }
        if (tracker != null) {
            tracker = null;
        }
        if (currentFrameMat != null) {
            currentFrameMat.release();
        }
        if (tempVideoFile != null && tempVideoFile.exists()) {
            tempVideoFile.delete();
        }
        handler.removeCallbacksAndMessages(null);
    }
}
