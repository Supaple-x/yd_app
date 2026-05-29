package com.torhristis.astacopter;

import com.mapbox.geojson.BoundingBox;
import com.mapbox.maps.LayerPosition;
import com.mapbox.maps.OfflineManager;
import com.mapbox.maps.OfflineRegion;
import com.mapbox.maps.OfflineRegionError;
import com.mapbox.maps.OfflineRegionStatus;
import com.mapbox.maps.Style;
import com.mapbox.geojson.Point;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileReader;
import java.util.Arrays;


import static android.content.ContentValues.TAG;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.mapbox.maps.plugin.annotation.AnnotationsUtils.getAnnotations;
import static com.mapbox.maps.plugin.annotation.generated.PointAnnotationManagerKt.createPointAnnotationManager;
import static java.lang.String.format;
import static java.lang.Thread.sleep;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.mapbox.maps.extension.observable.eventdata.CameraChangedEventData;
import com.mapbox.maps.extension.style.layers.generated.RasterLayer;
import com.mapbox.maps.extension.style.sources.TileSet;
import com.mapbox.maps.extension.style.sources.generated.RasterSource;
import com.mapbox.maps.plugin.annotation.Annotation;
import com.mapbox.maps.plugin.annotation.generated.OnPointAnnotationDragListener;
import com.mapbox.maps.plugin.annotation.generated.OnPointAnnotationLongClickListener;
import com.torhristis.astacopter.control.ControlFragmentViewModel;
import com.torhristis.astacopter.kbk.ByteDataViewModel;
import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;

import android.graphics.drawable.GradientDrawable;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.DocumentsContract;
import android.provider.OpenableColumns;
import android.text.InputType;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.mapbox.maps.plugin.gestures.GesturesUtils;
import com.google.android.material.navigation.NavigationView;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hoho.android.usbserial.driver.UsbSerialDriver;
import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.hoho.android.usbserial.driver.UsbSerialProber;
import com.mapbox.maps.MapView;


import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.documentfile.provider.DocumentFile;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.mapbox.maps.CameraOptions;
import com.mapbox.maps.CameraState;
import com.mapbox.maps.MapboxMap;
import com.mapbox.maps.plugin.LocationPuck2D;
import com.mapbox.maps.plugin.annotation.AnnotationConfig;
import com.mapbox.maps.plugin.annotation.AnnotationPlugin;
import com.mapbox.maps.plugin.annotation.generated.OnPointAnnotationClickListener;
import com.mapbox.maps.plugin.annotation.generated.OnPolygonAnnotationClickListener;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotation;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManager;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions;
import com.mapbox.maps.plugin.annotation.generated.PolygonAnnotation;
import com.mapbox.maps.plugin.annotation.generated.PolygonAnnotationManager;
import com.mapbox.maps.plugin.annotation.generated.PolygonAnnotationManagerKt;
import com.mapbox.maps.plugin.annotation.generated.PolygonAnnotationOptions;
import com.mapbox.maps.plugin.annotation.generated.PolylineAnnotation;
import com.mapbox.maps.plugin.annotation.generated.PolylineAnnotationManager;
import com.mapbox.maps.plugin.annotation.generated.PolylineAnnotationManagerKt;
import com.mapbox.maps.plugin.annotation.generated.PolylineAnnotationOptions;
import com.mapbox.maps.plugin.delegates.listeners.OnCameraChangeListener;
import com.mapbox.maps.plugin.locationcomponent.DefaultLocationProvider;
import com.mapbox.maps.plugin.locationcomponent.LocationComponentPlugin;
import android.location.Location;
import android.location.LocationListener;

import java.io.ByteArrayOutputStream;
import java.io.File;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import com.torhristis.astacopter.GBL.GblFragment;
import com.torhristis.astacopter.control.ControlMissionFragment;
import com.torhristis.astacopter.control.ControlPanelFragment;
import com.torhristis.astacopter.control.ManualControlFragment;
import com.torhristis.astacopter.kbk.KBK_Fragment;
import com.torhristis.astacopter.map.MapFragment;
import com.torhristis.astacopter.map.MapFragmentModel;
import com.torhristis.astacopter.mapDouwnlad.MapDouwnladFragment;
import com.torhristis.astacopter.mission.MissionCreateFragment;
import com.torhristis.astacopter.mission.MissionPointsViewModel;
import com.mapbox.maps.plugin.annotation.generated.OnPolylineAnnotationClickListener;
import com.torhristis.astacopter.mission.MissionSearchFragment;

import com.torhristis.astacopter.settingsFC.SettingsFCFragment;
import com.torhristis.astacopter.video.VideoFragment;
import com.torhristis.astacopter.wifi.WifiFragment;

import org.locationtech.proj4j.CRSFactory;
import org.locationtech.proj4j.CoordinateReferenceSystem;
import org.locationtech.proj4j.CoordinateTransform;
import org.locationtech.proj4j.CoordinateTransformFactory;
import org.locationtech.proj4j.ProjCoordinate;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

import com.mapbox.geojson.Point;
import com.mapbox.maps.CameraOptions;
import com.mapbox.maps.LayerPosition;
import com.mapbox.bindgen.Value; // КРИТИЧЕСКИЙ ИМПОРТ ДЛЯ РАБОТЫ С С++ ЯДРОМ В JAVA
import android.util.Log;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import fi.iki.elonen.NanoHTTPD;

public class MainActivity extends AppCompatActivity {
    private LocalTileProvider offlineTileProvider;
    int PORTin = 5600;
    int PORTout = 6600;
    boolean gpsStat = false;
    String copterIP = "";
    private boolean isAddToBeginningMode = false;
    private boolean isAddToEndMode = false;
    final int CP2102_VID = 0x10C4;  // 4292
    final int CP2102_PID = 0xEA60;  // 60000
    private UsbManager usbManager;
    private LocalTileServer tileServer = null;
    private ActivityResultLauncher<Intent> createDocumentLauncher;
    private ByteArrayOutputStream usbBuffer = new ByteArrayOutputStream();
    private Thread readThread;
    private UsbSerialPort serialPort;
    private static final String ACTION_USB_PERMISSION = "com.torhristis.astacopter.USB_PERMISSION";
    private final Handler usbHandler = new Handler(Looper.getMainLooper());
    private UsbBroadcastReceiver usbBroadcastReceiver;
    private static final int REQUEST_CODE_PERMISSIONS = 100;
    SystemCommands systemCommands;
    SystemCommandsUart systemCommandsUart;
    private ByteDataViewModel byteDataViewModel;
    private Map<String, String> copterToIP = new HashMap<>();
    private MapView mapView;
    private MapboxMap mapboxMap;
    private LocationManager locationManager;
    private LocationListener locationListener;
    private ActivityResultLauncher<Intent> openDocumentLauncher;
    double latitude = 0;
    double longitude = 0;
    private PolylineAnnotationManager polylineAnnotationManager;
    private PolygonAnnotationManager polygonAnnotationManager;
    private PointAnnotationManager pointAnnotationManager;
    private PointAnnotationManager triangleMarkerManager;
    private PointAnnotation triangleMarker;
    private PointAnnotation mutableMarker;
    Map<Integer, List<PointData>> pointsData = new HashMap<Integer, List<PointData>>();
    private Map<String, TelemetryStorage> telemetryStorages = new HashMap<>();
    List<String> newStrings = new ArrayList<>(Arrays.asList(new String[640]));
    private Map<String, ArrayList<String>> newStringsStorages = new HashMap<>();
    private SettingsViewModel settingsViewModel;
    public TextView u, h, azimut, nSputnic, distanse, txtDistance, countPZ;
    Spinner spinner;
    ImageButton btn1, btn2, btn3, btnSD;
    ImageButton mapBtn1, mapBtn2, mapBtn3, mapBtn4, mapBtn5, mapBtn6, mapBtn7, btnCenter, mapRedact1, mapRedact2, mapRedact3, mapRedact4, mapRedactDel;
    ConstraintLayout mapRedact;
    boolean btn2Flag = false;
    private boolean isFirstLoad = false;
    private AdapterView.OnItemSelectedListener spinnerListener;
    private boolean isUpdating = false;
    private Handler handler = new Handler(Looper.getMainLooper());
    private ByteModel byteModel;
    Integer current = 0;

    private static final String[] COLOR_NAMES = {
            "Красный", "Зеленый", "Синий", "Желтый",
            "Голубой", "Пурпурный", "Белый", "Оранжевый",
            "Розовый", "Серый"
    };

    private static final int[] COLOR_VALUES = {
            Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW,
            Color.CYAN, Color.MAGENTA, Color.WHITE,
            Color.parseColor("#FF8C00"), // Orange
            Color.parseColor("#FF69B4"), // Pink
            Color.parseColor("#808080")  // Gray
    };
    private Runnable updateMarkerRunnable;
    private boolean isAddingPointNow = false; // Флаг блокировки создания маркеров при добавлении точки

    // Добавьте рядом с другими полями
    private boolean isAddingToEnd = false;      // true - добавление в конец, false - добавление в начало
    private boolean isAddingToBeginning = false; // true - добавление в начало
    private int addingMode = 0; // 0 - обычный режим, 1 - добавление в конец, 2 - добавление в начало


    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;
    AttitudeIndicatorView attitudeView;
    MapFragmentModel mapFragmentModel;
    private OnPolylineAnnotationClickListener polylineClickListener;
    MissionPointsViewModel missionPointsViewModel;
    ControlFragmentViewModel controlFragmentViewModel;
    // Добавьте в поля класса:
    private int mapRedactMode = 0; // 1 - редактировать точки, 2 - редактировать кривую, 3 - копировать, 4 - удалить
    boolean pointRedact = false;
    private AtomicInteger mapRedactStat = new AtomicInteger(1);
    AtomicInteger measuringLineCounter = new AtomicInteger(1); // Счетчик для измерительных линий

    EditText deltaAngl;
    Button deltaAnglOk;
    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {
        super.onPointerCaptureChanged(hasCapture);
    }

    // Добавьте рядом с другими полями класса
    private PointAnnotationManager tempPointManager; // Для временных точек-заготовок
    private Map<String, List<TempPointInfo>> tempPointsMap = new HashMap<>(); // Хранилище временных точек

    // Внутренний класс для хранения информации о временной точке
    private static class TempPointInfo {
        Point point;
        int segmentIndex; // Индекс сегмента (между какими точками)
        String objectName;
        int objectType;
        int objectIndex;

        TempPointInfo(Point point, int segmentIndex, String objectName, int objectType, int objectIndex) {
            this.point = point;
            this.segmentIndex = segmentIndex;
            this.objectName = objectName;
            this.objectType = objectType;
            this.objectIndex = objectIndex;
        }
    }
    public static class PointData {
        private String name;
        private int pointType;
        private byte[] data;
        private boolean isClosed;
        private int color;
        private boolean isCompleted;
        private int lineColor = Color.RED;
        private int pointColor = Color.RED;
        private int selectedPointIndex = -1;
        private boolean isLineSelected = false;

        public PointData(String name, int pointType, byte[] data) {
            this.name = name;
            this.pointType = pointType;
            this.data = data;
            this.isClosed = false;
            this.color = generateRandomColor();
            this.isCompleted = false;
        }

        public PointData(String name, int pointType, byte[] data, boolean isClosed, int color) {
            this.name = name;
            this.pointType = pointType;
            this.data = data;
            this.isClosed = isClosed;
            this.color = color;
            this.isCompleted = false;
        }
        public int getKmlType() {
            switch (pointType) {
                case 1: return 1; // Точка
                case 2: return 2; // Линия
                case 3: return 3; // Полигон
                case 4: return 2; // Миссии как линии
                case 5: return 3; // Специальный полигон
                default: return pointType;
            }
        }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getPointType() { return pointType; }
        public void setPointType(int pointType) { this.pointType = pointType; }
        public byte[] getData() { return data; }
        public void setData(byte[] data) { this.data = data; }
        public boolean isClosed() { return isClosed; }
        public void setClosed(boolean closed) { isClosed = closed; }
        public int getColor() { return color; }
        public void setColor(int color) { this.color = color; }
        public boolean isCompleted() { return isCompleted; }
        public void setCompleted(boolean completed) { isCompleted = completed; }
        public int getLineColor() { return lineColor; }
        public void setLineColor(int lineColor) { this.lineColor = lineColor; }
        public int getPointColor() { return pointColor; }
        public void setPointColor(int pointColor) { this.pointColor = pointColor; }
        public int getSelectedPointIndex() { return selectedPointIndex; }
        public void setSelectedPointIndex(int selectedPointIndex) { this.selectedPointIndex = selectedPointIndex; }
        public boolean isLineSelected() { return isLineSelected; }
        public void setLineSelected(boolean lineSelected) { isLineSelected = lineSelected; }




        private int generateRandomColor() {
            Random random = new Random();
            return Color.rgb(
                    random.nextInt(156) + 100,
                    random.nextInt(156) + 100,
                    random.nextInt(156) + 100
            );
        }


        public List<Point> getPointsList() {
            List<Point> points = new ArrayList<>();
            if (data == null || data.length < 16) {
                Log.w("PointData", "Invalid data for getPointsList: " +
                        (data == null ? "null" : data.length + " bytes") +
                        ", type: " + pointType +
                        ", name: " + name);
                return points;
            }

            ByteBuffer bb = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);

            // Определяем размер точки
            int pointSize;
            if (pointType == 4) {
                pointSize = 79; // Миссии
            } else {
                pointSize = 16; // Точки, линии, полигоны (все типы 1, 2, 3)
            }

            // Проверяем, что данные имеют правильную длину
            int expectedBytes = (data.length / pointSize) * pointSize;
            if (expectedBytes != data.length) {
                Log.e("PointData", "Data length mismatch! Expected multiple of " + pointSize +
                        ", got " + data.length + " bytes for " + name);
                return points;
            }

            int pointCount = data.length / pointSize;
            Log.d("PointData", "Reading " + pointCount + " points from " + data.length +
                    " bytes (type: " + pointType + ", pointSize: " + pointSize + ")");

            for (int i = 0; i < data.length; i += pointSize) {
                try {
                    double lat = bb.getDouble(i);
                    double lon = bb.getDouble(i + 8);
                    points.add(Point.fromLngLat(lon, lat));

                    Log.d("PointData", "  Point " + (i/pointSize) + ": lat=" + lat + ", lon=" + lon);
                } catch (Exception e) {
                    Log.e("PointData", "Error reading point at offset " + i + ": " + e.getMessage());
                    break;
                }
            }

            return points;
        }

        public int getPointsCount() {
            if (data == null) return 0;
            return (pointType == 4) ? data.length / 79 : data.length / 16;
        }

        public Point getPointAtIndex(int index) {
            if (data == null || index < 0 || index >= getPointsCount()) return null;

            ByteBuffer bb = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
            int offset = index * ((pointType == 4) ? 79 : 16);
            double lat = bb.getDouble(offset);
            double lon = bb.getDouble(offset + 8);
            return Point.fromLngLat(lon, lat);
        }

        public byte getPointTypeAtIndex(int index) {
            if (pointType != 4 || data == null || index < 0 || index >= getPointsCount()) return 0;

            ByteBuffer bb = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
            int offset = index * 79;
            return bb.get(offset + 78);
        }

        public void addPoint(double lat, double lon) {
            ByteBuffer newBuffer = ByteBuffer.allocate(data.length + 16);
            newBuffer.order(ByteOrder.LITTLE_ENDIAN);

            if (data != null && data.length > 0) {
                newBuffer.put(data);
            }

            newBuffer.putDouble(lat);
            newBuffer.putDouble(lon);

            data = newBuffer.array();
        }

        public void addMissionPoint(double lat, double lon, float alt, float radius,
                                    int loiterTime, float horizSpeed, float vertSpeed,
                                    byte type) {
            ByteBuffer newBuffer = ByteBuffer.allocate(data.length + 79);
            newBuffer.order(ByteOrder.LITTLE_ENDIAN);

            if (data != null && data.length > 0) {
                newBuffer.put(data);
            }

            newBuffer.putDouble(lat);
            newBuffer.putDouble(lon);
            newBuffer.putFloat(alt);
            newBuffer.putFloat(radius);
            newBuffer.putInt(loiterTime);
            newBuffer.putFloat(horizSpeed);
            newBuffer.putFloat(vertSpeed);

            newBuffer.putDouble(0.0);
            newBuffer.putDouble(0.0);
            newBuffer.putFloat(0.0f);
            newBuffer.putFloat(0.0f);
            newBuffer.putInt(0);
            newBuffer.put((byte)0);
            newBuffer.put((byte)0);
            newBuffer.putFloat(0.0f);
            newBuffer.putFloat(0.0f);
            newBuffer.putFloat(0.0f);
            newBuffer.put(type);

            data = newBuffer.array();
        }

        public void resetVisualState() {
            this.lineColor = Color.RED;
            this.pointColor = Color.RED;
            this.selectedPointIndex = -1;
            this.isLineSelected = false;
        }
    }
    /**
     * Адаптер для выпадающего списка цветов с цветными кружками
     */
    private static class ColorSpinnerAdapter extends ArrayAdapter<String> {
        private final int[] colors;
        private final Context context;

        public ColorSpinnerAdapter(Context context, String[] names, int[] colors) {
            super(context, android.R.layout.simple_spinner_item, names);
            this.context = context;
            this.colors = colors;
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = super.getView(position, convertView, parent);
            TextView textView = (TextView) view;

            // Создаем цветной кружок
            Bitmap bitmap = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(colors[position]);
            canvas.drawCircle(20, 20, 18, paint);
            paint.setColor(Color.BLACK);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            canvas.drawCircle(20, 20, 18, paint);

            BitmapDrawable drawable = new BitmapDrawable(context.getResources(), bitmap);
            textView.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null);
            textView.setCompoundDrawablePadding(20);
            textView.setPadding(10, 10, 10, 10);

            return view;
        }

        @Override
        public View getDropDownView(int position, View convertView, ViewGroup parent) {
            View view = super.getDropDownView(position, convertView, parent);
            TextView textView = (TextView) view;

            // Создаем цветной кружок для выпадающего списка
            Bitmap bitmap = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(colors[position]);
            canvas.drawCircle(20, 20, 18, paint);
            paint.setColor(Color.BLACK);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            canvas.drawCircle(20, 20, 18, paint);

            BitmapDrawable drawable = new BitmapDrawable(context.getResources(), bitmap);
            textView.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null);
            textView.setCompoundDrawablePadding(20);
            textView.setPadding(10, 15, 10, 15);
            textView.setTextColor(Color.BLACK);

            return view;
        }
    }
    private final BroadcastReceiver usbRecidKbkPortInIPeiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            Log.d("USB", "onReceive: action=" + action);

            if (ACTION_USB_PERMISSION.equals(action)) {
                synchronized (this) {
                    UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                    boolean granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false);
                    Log.d("USB", "Permission granted: " + granted + " for device: " + device);
                    if (granted) {
                        if (device != null) {
                            usbHandler.postDelayed(() -> openSerialPort(device), 500);
                        }
                    } else {
                        appendUartText("Разрешение на устройство отклонено: " + device + "\n");
                    }
                }
            } else if (UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(action)) {
                UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                if (device != null) {
                    appendUartText("USB устройство подключено: " + device.getDeviceName() + "\n");
                    requestUsbPermission(device);
                }
            } else if (UsbManager.ACTION_USB_DEVICE_DETACHED.equals(action)) {
                UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                if (device != null) {
                    appendUartText("USB устройство отключено: " + device.getDeviceName() + "\n");
                    closeSerialPort();
                }
            }
        }
    };

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        settingsViewModel = new ViewModelProvider(this).get(SettingsViewModel.class);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_main);
/*
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsetsCompat.Type.statusBars() | WindowInsetsCompat.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            );
        }

        ViewCompat.setOnApplyWindowInsetsListener(getWindow().getDecorView(), (v, insets) -> {
            v.setPadding(0, 0, 0, 0);
            return insets.consumeSystemWindowInsets();
        });
*/
        setContentView(R.layout.activity_main);
        missionPointsViewModel = new ViewModelProvider(this).get(MissionPointsViewModel.class);
        controlFragmentViewModel = new ViewModelProvider(this).get(ControlFragmentViewModel.class);
        byteDataViewModel = new ViewModelProvider(this).get(ByteDataViewModel.class);
        attitudeView = findViewById(R.id.attitudeView);
        attitudeView.setVisibility(GONE);

        systemCommands = new SystemCommands();
        mapView = findViewById(R.id.mapView);
        mapRedact = findViewById(R.id.mapRedact);
       // mapRedact.setY(150);
        mapRedact.setVisibility(GONE);

        u = findViewById(R.id.volt);
        azimut = findViewById(R.id.azimutCopter);
        h = findViewById(R.id.hCopter);
        distanse = findViewById(R.id.distanse);
        txtDistance =  findViewById(R.id.txtDistance);
        nSputnic = findViewById(R.id.nSputnic);
        spinner = findViewById(R.id.spinNumberCopter);
        countPZ = findViewById(R.id.countPZ);
        btn1 = findViewById(R.id.controlBtn1);
        btn2 = findViewById(R.id.controlBtn2);
        btn3 = findViewById(R.id.controlBtn3);
        btnSD = findViewById(R.id.btnSD);
        btnSD.setVisibility(GONE);
        btn1.setVisibility(GONE);
        btn2.setVisibility(GONE);
        btn3.setVisibility(GONE);
        u.setTextColor(Color.YELLOW);
        azimut.setTextColor(Color.YELLOW);
        h.setTextColor(Color.YELLOW);
        distanse.setTextColor(Color.YELLOW);
        nSputnic.setTextColor(Color.YELLOW);
        nSputnic.setVisibility(GONE);

        mapBtn1 = findViewById(R.id.mapBtn1);
        mapBtn2 = findViewById(R.id.mapBtn2);
        mapBtn3 = findViewById(R.id.mapBtn3);
        mapBtn4 = findViewById(R.id.mapBtn4);
        mapBtn5 = findViewById(R.id.mapBtn5);
        mapBtn6 = findViewById(R.id.mapBtn6);
        mapBtn7 = findViewById(R.id.mapBtn7);
        btnCenter = findViewById(R.id.btnCenter);

        mapRedact1 = findViewById(R.id.mapRedact1);
        mapRedact2 = findViewById(R.id.mapRedact2);
        mapRedact3 = findViewById(R.id.mapRedact3);
        mapRedact4 = findViewById(R.id.mapRedact4);
        mapRedactDel = findViewById(R.id.mapRedactDel);
        deltaAngl = findViewById(R.id.deltaAngl);
        deltaAnglOk = findViewById(R.id.deltaAnglOk);
        deltaAnglOk.setVisibility(GONE);
        deltaAngl.setVisibility(GONE);






        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navView = findViewById(R.id.nav_view);
        mapFragmentModel = new ViewModelProvider(this).get(MapFragmentModel.class);
        toggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.open_drawer, R.string.close_drawer);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        navView.setNavigationItemSelectedListener(item -> {
            handleNavigationItemSelected(item);
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        mapboxMap = mapView.getMapboxMap();

        mapboxMap.loadStyle(Style.STANDARD_SATELLITE, new Style.OnStyleLoaded() {
            @Override
            public void onStyleLoaded(@NonNull Style style) {
                setupCameraChangeListener();
                restoreCameraStateFromSharedPreferences();

                // Небольшая задержка для гарантии загрузки карты
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    // Перерисовываем объекты
                    redrawAllMapObjects();
                }, 500);
            }
        });

        byteModel = new ViewModelProvider(this).get(ByteModel.class);
        deltaAnglOk.setOnClickListener(v -> {
            Executors.newSingleThreadExecutor().execute(() -> {
                // float dAngl = parseStringToFloat(String.valueOf(deltaAngl.getText()));
                float dAngl = parseStringToFloat(deltaAngl.getText().toString());

                if (copterIP.equals("000.000.000.000")){

                    systemCommandsUart.CMD_SET_OPTIC_FLOW_MAG_CORRECTOR(dAngl);
                } else {
                    systemCommands.CMD_SET_OPTIC_FLOW_MAG_CORRECTOR(copterIP, 6600, dAngl);
                }
                try {
                    Thread.sleep(20);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });

        });
        byteModel.getByteArrayLiveData().observe(this, comands -> {
            if (comands != null && comands.length > 19 && comands[17] == 0x00 && comands[18] == 0x00) {
              //  vibrate();
            }
            if ((comands[17] & 0xFF) == 0x8A) {
                countPZ.setTextColor(Color.YELLOW);
                countPZ.setText(format("%d", bytesToUShort(comands, 19)).toString());
            }



        });

        btnSD.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage("Вы действительно хотите отформатировать карту памяти?")
                    .setPositiveButton("OK", (dialog, which) -> {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            if (copterIP.equals("000.000.000.000")){
                                systemCommandsUart.CMD_SD_FORMAT();
                            } else {
                                systemCommands.CMD_SD_FORMAT(copterIP, 6600);
                            }
                        });
                    })
                    .setNegativeButton("Отмена", (dialog, which) -> dialog.dismiss());
            AlertDialog dialog = builder.create();
            dialog.show();
        });

        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);

        usbBroadcastReceiver = new UsbBroadcastReceiver(new UsbEventListener() {
            @Override
            public void onUsbPermissionGranted(UsbDevice device) {
                usbHandler.postDelayed(() -> openSerialPort(device), 500);
            }

            @Override
            public void onUsbPermissionDenied(UsbDevice device) {
                appendUartText("Разрешение на устройство отклонено: " + device + "\n");
            }

            @Override
            public void onUsbDeviceAttached(UsbDevice device) {
                appendUartText("USB устройство подключено: " + device.getDeviceName() + "\n");
                requestUsbPermission(device);
            }

            @Override
            public void onUsbDeviceDetached(UsbDevice device) {
                appendUartText("USB устройство отключено: " + device.getDeviceName() + "\n");
                closeSerialPort();
            }
        });

        GesturesUtils.getGestures(mapView).addOnMapClickListener(point -> {
            showFragmentWithHide(ControlPanelFragment.class, ControlMissionFragment.class, ManualControlFragment.class, MapDouwnladFragment.class, MapFragment.class);

            if (mapBtn2ClickState.get() == 1 && stateMapObject == 0) {
                // режим редактирования
            } else {
                mapFragmentModel.setBtnNumber(btnNamberStat.get());
                stateMapObject = 0;
                mapRedact.setVisibility(GONE);
                mapRedactMode = 0;
                mapRedactStat.set(0);
                mapBtn2ClickState.set(0);
                pointRedact = false;

                if (isActivePointSelected) {
                    clearActivePoint();
                }

                // ========== ДОБАВЬТЕ ЭТИ СТРОКИ ==========
                // Снимаем выделение со ВСЕХ типов объектов
                deselectAllMissions();  // снимает с миссий (тип 4)

                // Снимаем выделение с линий (тип 2)
                List<PointData> lineList = pointsData.get(2);
                if (lineList != null) {
                    for (PointData line : lineList) {
                        if (line.isLineSelected()) {
                            line.setLineSelected(false);
                            line.setLineColor(line.getColor()); // возвращаем исходный цвет
                            line.setPointColor(line.getColor());
                            line.setSelectedPointIndex(-1);
                            removeMissionMarkers(line);
                        }
                    }
                }

                // Снимаем выделение с полигонов (тип 3)
                List<PointData> polygonList = pointsData.get(3);
                if (polygonList != null) {
                    for (PointData polygon : polygonList) {
                        if (polygon.isLineSelected()) {
                            polygon.setLineSelected(false);
                            polygon.setLineColor(polygon.getColor());
                            polygon.setPointColor(polygon.getColor());
                            polygon.setSelectedPointIndex(-1);
                            removeMissionMarkers(polygon);
                        }
                    }
                }
                // ========================================

                redrawAllMapObjects();  // <-- ВАЖНО: перерисовываем ВСЕ объекты

                mapBtn2.setBackgroundResource(R.drawable.button_border);
                mapRedact1.setBackgroundResource(R.drawable.button_border);
                mapRedact2.setBackgroundResource(R.drawable.button_border);
                mapRedact3.setBackgroundResource(R.drawable.button_border);
                mapRedact4.setBackgroundResource(R.drawable.button_border);

                missionPointsViewModel.clearSelectedMission();
                addingMode = 0;
                isAddingToBeginning = false;
               // btnCenter.setVisibility(GONE);
                disableCenterConnection();
                pointRedact = false;
                mapRedact2.setBackgroundResource(R.drawable.button_border);
                mapRedact3.setBackgroundResource(R.drawable.button_border);
                mapRedactMode = 0;
                mapRedactStat.set(0);
            }
            return false;
        });






        IntentFilter filter = new IntentFilter();
        filter.addAction(UsbBroadcastReceiver.ACTION_USB_PERMISSION);
        filter.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);
        filter.addAction(UsbManager.ACTION_USB_DEVICE_DETACHED);

        spinnerListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isFirstLoad) {
                    isFirstLoad = false;
                    return;
                }

                if (isUpdating) {
                    Log.d("SpinnerDebug", "Ignoring onItemSelected because isUpdating is true");
                    return;
                }

                Log.d("SpinnerDebug", "onItemSelected called for position: " + position);

                List<String> allKeys = new ArrayList<>(copterToIP.keySet());
                List<String> filteredKeys = new ArrayList<>();
                for (String key : allKeys) {
                    if (key != null && !key.trim().isEmpty()) {
                        filteredKeys.add(key);
                    }
                }
                if (filteredKeys.isEmpty()) {
                    return;
                }

                if (position >= 0 && position < filteredKeys.size()) {
                    String selectedKey = filteredKeys.get(position);
                    String selectedValue = copterToIP.get(selectedKey);
                    settingsViewModel.setCopterIp(selectedValue);
                    copterIP = selectedValue;
                    settingsViewModel.setPortCopterOn(6600);

                    if ("000.000.000.000".equals(selectedValue)) {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            if (serialPort != null) {
                                missionPointsViewModel.setSerialPort(serialPort);
                                systemCommandsUart.CMD_TELEM_DISABLE();
                                try { sleep(350); } catch (InterruptedException e) { throw new RuntimeException(e); }
                                systemCommandsUart.CMD_GET_DEVICE_INFO();
                                try { sleep(350); } catch (InterruptedException e) { throw new RuntimeException(e); }
                                systemCommandsUart.CMD_FC_TELEM_READ_CONFIG(0);
                                try { sleep(350); } catch (InterruptedException e) { throw new RuntimeException(e); }
                                systemCommandsUart.CMD_FC_TELEM_READ_CONFIG(1);
                                try { sleep(350); } catch (InterruptedException e) { throw new RuntimeException(e); }
                                systemCommandsUart.CMD_FC_TELEM_READ_CONFIG(2);
                                try { sleep(350); } catch (InterruptedException e) { throw new RuntimeException(e); }
                                systemCommandsUart.CMD_FC_TELEM_READ_CONFIG(3);
                                try { sleep(350); } catch (InterruptedException e) { throw new RuntimeException(e); }
                                systemCommandsUart.CMD_FC_TELEM_READ_CONFIG(4);
                                try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                                systemCommandsUart.CMD_NAV_GET_WP_COUNT();
                                try { sleep(550); } catch (InterruptedException e) { throw new RuntimeException(e); }
                                systemCommandsUart.CMD_TELEM_ENABLE(31);
                            }
                        });
                    }
                    else {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            systemCommands.CMD_TELEM_DISABLE(selectedValue, 6600);
                            try { sleep(350); } catch (InterruptedException e) { throw new RuntimeException(e); }
                            systemCommands.CMD_GET_DEVICE_INFO(selectedValue, 6600);
                            try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                            systemCommands.CMD_FC_TELEM_READ_CONFIG(selectedValue, 6600, 0);
                            try { sleep(250); } catch (InterruptedException e) { throw new RuntimeException(e); }
                            systemCommands.CMD_FC_TELEM_READ_CONFIG(selectedValue, 6600, 1);
                            try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                            systemCommands.CMD_FC_TELEM_READ_CONFIG(selectedValue, 6600, 2);
                            try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                            systemCommands.CMD_FC_TELEM_READ_CONFIG(selectedValue, 6600, 3);
                            try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                            systemCommands.CMD_FC_TELEM_READ_CONFIG(selectedValue, 6600, 4);
                            try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                            systemCommands.CMD_NAV_GET_WP_COUNT(selectedValue, 6600);
                            try { sleep(550); } catch (InterruptedException e) { throw new RuntimeException(e); }
                            systemCommands.CMD_TELEM_ENABLE(selectedValue, 6600, 31);
                        });
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinner.setOnItemSelectedListener(spinnerListener);

        openDocumentLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    Uri uri = data.getData();
                    if (uri != null) {
                        // ПРОСТАЯ ПРОВЕРКА: tree URI всегда содержит "tree/" в пути
                        String uriString = uri.toString();
                        if (uriString.contains("/tree/")) {
                            // Это папка
                            handleSelectedFolder(uri);
                        } else {
                            // Это файл
                            handleSelectedFile(uri);
                        }
                    }
                }
            }
        });

        missionPointsViewModel.getSelectedCoordinatesLiveData().observe(this, coordinates -> {
            if (coordinates != null) {
                double lat = coordinates.getLatitude();
                double lon = coordinates.getLongitude();

                mapboxMap.setCamera(new CameraOptions.Builder()
                        .center(Point.fromLngLat(lon, lat))
                        .build());
            }
        });

        mapBtn1.setOnClickListener(v -> {
            missionPointsViewModel.setAllPointsData(pointsData);
            Fragment MissionSearchFragment = new MissionSearchFragment();
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.fragment_container, MissionSearchFragment)
                    .addToBackStack(null)
                    .commit();
        });

        mapBtn2.setOnLongClickListener(v -> {
            Fragment MissionFragment = new MapFragment();
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.fragment_container, MissionFragment)
                    .addToBackStack(null)
                    .commit();
            return true;
        });
        mapBtn3.setOnClickListener(v -> {
            vibrate();
            showDeleteOptionsDialog();

        });
        mapBtn5.setOnClickListener(v -> {
            vibrate();
            openFilePicker();
        });

        mapBtn7.setOnClickListener(v -> {
            mapBtn7Stat.getAndIncrement();
            if(mapBtn7Stat.get() == 0){
                mapBtn7.setBackgroundResource(R.drawable.button_border);
            }else if(mapBtn7Stat.get() == 1) {
                mapBtn7.setBackgroundResource(R.drawable.button_border_yellow);
                getLocation();
            }else if(mapBtn7Stat.get() == 2) {
                mapBtn7Stat.set(0);
                mapBtn7.setBackgroundResource(R.drawable.button_border);
            }

        });


        final boolean[] isMeasuring = {false};
        mapBtn6.setOnClickListener(v -> {
            vibrate();

            if (!isMeasuring[0]) {
                // Начало измерения
                btnCenter.setVisibility(VISIBLE);
                mapBtn6.setBackgroundResource(R.drawable.button_border_yellow);
                btnNamberStat.set(0);
                isMeasuringMode.set(true);
                txtDistance.setText("");
                txtDistance.setVisibility(VISIBLE);

                // Создаем новую измерительную линию
                String lineName = "Измерение №" + measuringLineCounter.getAndIncrement();
                List<PointData> measuringLineList = pointsData.computeIfAbsent(0, k -> new ArrayList<>());
                measuringLineList.clear();

                PointData newLine = new PointData(lineName, 0, new byte[0]);
                newLine.setColor(Color.GREEN);
                measuringLineList.add(newLine);
                currentLineName = lineName;

                Log.d("MeasuringMode", "Начат новый режим измерения: " + lineName);
            } else {
                // Завершение измерения
                Log.d("MeasuringMode", "Завершение режима измерения");
                cleanupMeasuringMode();
                mapBtn6.setBackgroundResource(R.drawable.button_border);
                txtDistance.setVisibility(GONE);
                btnNamberStat.set(1);
                deselectAllMissions();
                Log.d("MeasuringMode", "Режим измерения завершен");
            }

            // Меняем состояние и внешний вид
            isMeasuring[0] = !isMeasuring[0];


        });

        mapBtn4.setOnClickListener(v -> {
            vibrate();
            if (pointsData.get(5) != null){
                pointsData.get(5).clear();
            }


            // Проверяем, есть ли активная (выделенная) миссия типа 4
            boolean hasSelectedMission = false;
            String selectedMissionName = "";

            List<PointData> missionList = pointsData.get(4);
            if (missionList != null && !missionList.isEmpty()) {
                for (PointData mission : missionList) {
                    if (mission.isLineSelected()) {
                        hasSelectedMission = true;
                        selectedMissionName = mission.getName();
                        break;
                    }
                }
            }

            // Если есть активная миссия типа 4 - предлагаем варианты сохранения
            if (hasSelectedMission && !selectedMissionName.isEmpty()) {
                showSaveOptionsDialog(selectedMissionName, true); // true - это миссия
            } else {
                // Если нет активной миссии - предлагаем варианты сохранения всех данных
                showSaveOptionsDialog("", false); // false - все данные
            }


        });
        mapRedact1.setOnClickListener(v -> {
            mapRedactMode = 1;
            mapRedactStat.set(1);
            pointRedact = true;
            redrawAllMapObjects();

            addMissionMarkers(pointsData.get(lastSelectedType).get(lastSelectedIndex), lastSelectedIndex, lastSelectedName, lastSelectedType);

            mapRedact1.setBackgroundResource(R.drawable.button_border_yellow);
            mapRedact2.setBackgroundResource(R.drawable.button_border);
            mapRedact3.setBackgroundResource(R.drawable.button_border);
            mapRedact4.setBackgroundResource(R.drawable.button_border);

        });

        mapRedact2.setOnClickListener(v -> {
            mapRedactMode = 2;
            mapRedactStat.set(2);
            mapRedact1.setBackgroundResource(R.drawable.button_border);
            mapRedact2.setBackgroundResource(R.drawable.button_border_yellow);
            mapRedact3.setBackgroundResource(R.drawable.button_border);
            mapRedact4.setBackgroundResource(R.drawable.button_border);

            // Включаем режим добавления в КОНЕЦ для полилиний и миссий
            if (lastSelectedType == 2 || lastSelectedType == 4) {
                addingMode = 1; // 1 - добавление в конец
                isAddingToEnd = true;
                isAddingToBeginning = false;
                isAddToEndMode = true;
                isAddToBeginningMode = false;

                // Устанавливаем lastPoint на ПОСЛЕДНЮЮ точку объекта
                setLastPointToObjectEnd();

                // Включаем режим редактирования и показываем временную линию
                pointRedact = true;
                btnCenter.setVisibility(VISIBLE);
                setupCenterConnection();
            }
        });

        mapRedact3.setOnClickListener(v -> {
            mapRedactMode = 3;
            mapRedactStat.set(3);
            mapRedact1.setBackgroundResource(R.drawable.button_border);
            mapRedact2.setBackgroundResource(R.drawable.button_border);
            mapRedact3.setBackgroundResource(R.drawable.button_border_yellow);
            mapRedact4.setBackgroundResource(R.drawable.button_border);

            // Включаем режим добавления в НАЧАЛО для полилиний и миссий
            if (lastSelectedType == 2 || lastSelectedType == 4) {
                addingMode = 2; // 2 - добавление в начало
                isAddingToEnd = false;
                isAddingToBeginning = true;
                isAddToEndMode = false;
                isAddToBeginningMode = true;

                // Устанавливаем lastPoint на ПЕРВУЮ точку объекта
                setLastPointToObjectStart();

                // Включаем режим редактирования и показываем временную линию
                pointRedact = true;
                btnCenter.setVisibility(VISIBLE);
                setupCenterConnection();
            }

        });

        mapRedact4.setOnClickListener(v -> {
            mapRedactMode = 4;
            mapRedactStat.set(4);
            pointRedact = true;
            redrawAllMapObjects();

            addMissionMarkers(pointsData.get(lastSelectedType).get(lastSelectedIndex), lastSelectedIndex, lastSelectedName, lastSelectedType);

            mapRedact1.setBackgroundResource(R.drawable.button_border);
            mapRedact2.setBackgroundResource(R.drawable.button_border);
            mapRedact3.setBackgroundResource(R.drawable.button_border);
            mapRedact4.setBackgroundResource(R.drawable.button_border_yellow);
        });


        createDocumentLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    Uri uri = data.getData();
                    if (uri != null) {
                        // Получаем имя файла из URI или создаем по умолчанию
                        String fileName = getFileNameFromUri(uri);
                        if (fileName == null || fileName.isEmpty()) {
                            fileName = "export_" + System.currentTimeMillis() + ".kml";
                        }

                        Log.d("ExportDebug", "Сохранение файла: " + fileName);
                        Log.d("ExportDebug", "URI: " + uri.toString());
                        Log.d("ExportDebug", "Данных для экспорта: " +
                                (exportData != null ? exportData.size() : 0));

                        // Проверяем расширение файла
                        boolean isKml = false;
                        if (fileName.toLowerCase().endsWith(".kml")) {
                            isKml = true;
                        } else if (uri.toString().toLowerCase().contains(".kml")) {
                            isKml = true;
                        }

                        if (isKml) {
                            // Используем сохраненные данные
                            if (exportData != null && !exportData.isEmpty()) {
                                saveAsKml(uri, exportData, fileName);
                            } else {
                                // Если данные не сохранились, собираем заново
                                List<PointData> allData = new ArrayList<>();
                                for (int type = 1; type <= 5; type++) {
                                    List<PointData> list = pointsData.get(type);
                                    if (list != null) allData.addAll(list);
                                }
                                saveAsKml(uri, allData, fileName);
                            }
                        } else {
                            saveFileToUri(uri); // Существующий метод для BIN
                        }

                        // Очищаем временные данные
                        exportData.clear();
                    } else {
                        Log.e("ExportDebug", "URI is null!");
                    }
                } else {
                    Log.e("ExportDebug", "Intent data is null!");
                }
            } else {
                Log.d("ExportDebug", "Экспорт отменен, результат: " + result.getResultCode());
                exportData.clear();
            }
        });

        missionPointsViewModel.setAllPointsData(pointsData);
// Добавьте этот наблюдатель
        missionPointsViewModel.getSelectedMarkerNumberLiveData().observe(this, markerNumber -> {
            if (markerNumber != null && markerNumber >= 0 && lastSelectedType == 4) {
                List<PointData> missionList = pointsData.get(4);
                if (missionList != null && lastSelectedIndex >= 0 && lastSelectedIndex < missionList.size()) {
                    PointData mission = missionList.get(lastSelectedIndex);

                    // Устанавливаем активную точку
                    setActivePoint(lastSelectedName, 4, markerNumber);

                    // Обновляем выбранный индекс точки в объекте миссии
                    mission.setSelectedPointIndex(markerNumber);

                    // Перерисовываем маркеры миссии с новым выделением
                    removeMissionMarkers(mission);
                    addMissionMarkers(mission, lastSelectedIndex, lastSelectedName, 4);
                }
            }
        });


        btn1.setOnClickListener(v -> {
            Fragment newFragment = new ControlMissionFragment();
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.fragment_container, newFragment)
                    .addToBackStack(null)
                    .commit();
        });

     /*   btn2.setOnClickListener(v -> {
            if (btn2Flag == false){
                showFlightOptionsDialog();
            } else if (btn2Flag == true){
                Executors.newSingleThreadExecutor().execute(() -> {
                    if (copterIP.equals("000.000.000.000")){
                        systemCommandsUart.CMD_NAV_TO_LAND(10, 0.5f, 1,1);
                    } else {
                        systemCommands.CMD_NAV_TO_LAND(copterIP, 6600, 10, 0.5f, 1,1);
                    }
                });
            }
        });*/
        btn2.setOnClickListener(v -> {
            if (btn2Flag == true) {
                // Режим посадки - выполняем сразу
                Executors.newSingleThreadExecutor().execute(() -> {
                    if (copterIP.equals("000.000.000.000")) {
                        systemCommandsUart.CMD_NAV_TO_LAND(10, 0.5f, 1, 1);
                    } else {
                        systemCommands.CMD_NAV_TO_LAND(copterIP, 6600, 10, 0.5f, 1, 1);
                    }
                });
            } else {
                // btn2Flag == false - режим взлета или полета по заданию
                String countPZText = countPZ.getText().toString();
                boolean hasMissions = false;

                try {
                    int missionCount = Integer.parseInt(countPZText);
                    hasMissions = (missionCount > 0);
                } catch (NumberFormatException e) {
                    hasMissions = false;
                }

                if (!hasMissions) {
                    // Нет заданий - сразу ввод высоты для взлета
                    showHeightInputDialog();
                } else {
                    // Есть задания - показываем диалог выбора
                    showFlightOptionsDialog();
                }
            }
        });
        btn3.setOnClickListener(v -> {
            Fragment newFragment = new ControlPanelFragment();
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.fragment_container, newFragment)
                    .addToBackStack(null)
                    .commit();
        });

        AnnotationPlugin annotationPlugin = getAnnotations(mapView);
        missionPointManager = createPointAnnotationManager(annotationPlugin, new AnnotationConfig());

        mapBtn2.setOnClickListener(v -> {
            lastPoint = null;
            mapBtn2ClickState.getAndIncrement();

            if(stateMapObject == 1 || stateMapObject == 2 || stateMapObject == 3 || stateMapObject == 4) {
                mapRedact.setVisibility(VISIBLE);
                mapBtn2.setImageResource(R.mipmap.a4);
                mapBtn2.setBackgroundResource(R.drawable.button_border_yellow);
            }

            if (mapBtn2ClickState.get() == 0) {
                // Выход из режима редактирования - удаляем временные маркеры
                clearTempMarkers();

                // Сбрасываем режимы добавления
                addingMode = 0;
                isAddingToEnd = false;
                isAddingToBeginning = false;
                mapBtn2.setBackgroundResource(R.drawable.button_border);
                btnCenter.setVisibility(GONE);
                mapRedact.setVisibility(GONE);
                disableCenterConnection();
                if (pointsData.get(5) != null && !pointsData.get(5).isEmpty()) {
                    removePolygonsByName(pointsData.get(5).get(pointsData.get(5).size() - 1).getName(), 5);
                }
                if(stateMapObject == 1 || stateMapObject == 2 || stateMapObject == 3 || stateMapObject == 4) {
                    mapRedact.setVisibility(VISIBLE);
                    mapBtn2.setImageResource(R.mipmap.a4);
                    mapBtn2.setBackgroundResource(R.drawable.button_border);
                }
                pointRedact = false;
                redrawAllMapObjects();

            } else
                if (mapBtn2ClickState.get() == 1) {
                mapBtn2.setBackgroundResource(R.drawable.button_border_yellow);

                if(stateMapObject == 1 || stateMapObject == 2 || stateMapObject == 3 || stateMapObject == 4) {
                    mapRedact.setVisibility(VISIBLE);
                    mapBtn2.setImageResource(R.mipmap.a4);
                    mapBtn2.setBackgroundResource(R.drawable.button_border_yellow);
                    pointRedact = true;

                    // Включаем режим редактирования - создаем временные маркеры на середине сегментов
                    createTempMarkersForSelectedObject();
                } else {
                    btnCenter.setVisibility(VISIBLE);
                    pointRedact = false;

                    if (btnNamberStat.get() == 4) {
                        currentLineName = "п/задание №" + pointTypeIncrement4.getAndIncrement();
                        missionPointsViewModel.setFileDataCreate(currentLineName, new byte[0]);
                    }
                    if (btnNamberStat.get() == 2) {
                        currentLineName = "Кривая №" + pointTypeIncrement2.getAndIncrement();
                    }
                    if (btnNamberStat.get() == 3) {
                        int polygonNumber = pointTypeIncrement3.getAndIncrement();
                        currentPolygonName = "Полигон №" + polygonNumber;
                    }
                }
            } else if (mapBtn2ClickState.get() == 2) {
                mapBtn2ClickState.set(0);
                mapRedact.setVisibility(GONE);
                mapBtn2.setBackgroundResource(R.drawable.button_border);
                btnCenter.setVisibility(GONE);
                disableCenterConnection();

                // Выход - очищаем временные маркеры
                clearTempMarkers();

                if (pointsData.get(5) != null && !pointsData.get(5).isEmpty()) {
                    removePolygonsByName(pointsData.get(5).get(pointsData.get(5).size() - 1).getName(), 5);
                }
                if(stateMapObject == 1 || stateMapObject == 2 || stateMapObject == 3 || stateMapObject == 4) {
                    mapRedact.setVisibility(GONE);
                    mapBtn2.setImageResource(R.mipmap.a4);
                    mapBtn2.setBackgroundResource(R.drawable.button_border_yellow);
                }
                pointRedact = false;
                redrawAllMapObjects();
            }
        });

        nSputnic.setOnClickListener(v -> {
            Fragment newFragment = new SettingsFCFragment();
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.fragment_container, newFragment)
                    .addToBackStack(null)
                    .commit();
        });


        btnCenter.setOnClickListener(v -> {
            lastPoint = null;
            byte[] coords = getCenterCoordinate();
            Point locationPoint = Point.fromLngLat(
                    ByteBuffer.wrap(coords).order(ByteOrder.BIG_ENDIAN).getDouble(8),
                    ByteBuffer.wrap(coords).order(ByteOrder.BIG_ENDIAN).getDouble(0) );
            lastPoint = locationPoint;
            if (addingMode == 1 && (lastSelectedType == 2 || lastSelectedType == 4)) {
                // Добавление в КОНЕЦ
                isAddingPointNow = true;  // <-- ДОБАВИТЬ
                addPointToEndOfSelectedObject();
                isAddingPointNow = false; // <-- ДОБАВИТЬ

                // Сбрасываем режим

                return;
            } else
            if (addingMode == 2 && (lastSelectedType == 2 || lastSelectedType == 4)) {
                // Добавление в НАЧАЛО
                isAddingPointNow = true;  // <-- ДОБАВИТЬ
                addPointToBeginningOfSelectedObject();
                isAddingPointNow = false; // <-- ДОБАВИТЬ


                return;
            } else
            if (btnNamberStat.get() == 0) {
                // Режим измерения
                if (!isMeasuringMode.get()) {
                    Toast.makeText(this, "Сначала включите режим измерения", Toast.LENGTH_SHORT).show();
                    return;
                }

                byte[] centerCoords = getCenterCoordinate();
                if (centerCoords.length < 16) {
                    Log.e("btnCenter", "Недостаточно координат");
                    return;
                }

                try {
                    List<PointData> measuringLineList = pointsData.computeIfAbsent(0, k -> new ArrayList<>());

                    // Ищем активную линию (последнюю незавершенную)
                    PointData activeLine = null;
                    for (PointData line : measuringLineList) {
                        if (line != null && !line.isCompleted()) {
                            activeLine = line;
                            break;
                        }
                    }

                    if (activeLine == null && !measuringLineList.isEmpty()) {
                        activeLine = measuringLineList.get(measuringLineList.size() - 1);
                    }

                    if (activeLine == null) {
                        // Создаем новую линию
                        String lineName = "Измерение №" + measuringLineCounter.getAndIncrement();
                        activeLine = new PointData(lineName, 0, new byte[0]);
                        activeLine.setColor(Color.GREEN);
                        measuringLineList.add(activeLine);
                        currentLineName = lineName;
                    }

                    // Добавляем точку к линии
                    byte[] dataByte = new byte[16];
                    for (int i = 0; i < 8; i++) {
                        dataByte[i] = centerCoords[7 - i];
                        dataByte[i + 8] = centerCoords[15 - i];
                    }

                    byte[] existingData = activeLine.getData();
                    byte[] newData = new byte[existingData.length + 16];
                    System.arraycopy(existingData, 0, newData, 0, existingData.length);
                    System.arraycopy(dataByte, 0, newData, existingData.length, 16);
                    activeLine.setData(newData);

                    // Отрисовываем
                    drawMeasuringLines(pointsData);
                    setupCenterConnection();

                    Toast.makeText(this, "Точка добавлена к " + activeLine.getName(), Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Log.e("btnCenter", "Ошибка добавления точки измерения: " + e.getMessage(), e);
                    Toast.makeText(this, "Ошибка добавления точки", Toast.LENGTH_SHORT).show();
                }
            } else
            if (btnNamberStat.get() == 1) {
                List<PointData> pointList = pointsData.computeIfAbsent(1, k -> new ArrayList<>());
                int i = pointTypeIncrement1.getAndIncrement();
                byte[] centerCoords = getCenterCoordinate();

                // Правильно преобразуем координаты в LITTLE_ENDIAN формат
                ByteBuffer buffer = ByteBuffer.allocate(16);
                buffer.order(ByteOrder.LITTLE_ENDIAN);

                // Получаем координаты из центра камеры
                CameraState cameraState = mapView.getMapboxMap().getCameraState();
                if (cameraState != null) {
                    Point center = cameraState.getCenter();
                    double lat = center.latitude();
                    double lng = center.longitude();

                    // Записываем в LITTLE_ENDIAN формате
                    buffer.putDouble(lat);
                    buffer.putDouble(lng);
                    byte[] dataByte = buffer.array();

                    // Создаем точку
                    PointData newPoint = new PointData(String.valueOf(i), 1, dataByte);
                    pointList.add(newPoint);

                    missionPointsViewModel.setPointsData(pointList);
                    // Отрисовываем
                    drawPoints(pointList);

                    Log.d("AddPoint", "Добавлена точка: lat=" + lat + ", lon=" + lng);
                    Toast.makeText(MainActivity.this, "Добавлена точка №" + i, Toast.LENGTH_SHORT).show();
                }
            } else
            if (btnNamberStat.get() == 2) {
                List<PointData> lineList = pointsData.computeIfAbsent(2, k -> new ArrayList<>());

             /*   for (int i = 0; i < lineList.size(); i++) {
                    PointData pd = lineList.get(i);
                    System.out.println("  [" + i + "] " + pd.getName() +
                            " (точек: " + (pd.getData().length / 16) + ")");
                }*/

                if (coords.length < 16) return;

                byte[] dataByte = new byte[16];
                for (int i = 0; i < 8; i++) {
                    dataByte[i] = coords[7 - i];
                    dataByte[i + 8] = coords[15 - i];
                }

                // Находим линию по имени
                PointData currentLine = null;
                int currentLineIndex = -1;
                for (int i = 0; i < lineList.size(); i++) {
                    PointData pd = lineList.get(i);
                    if (pd.getName().equals(currentLineName)) {
                        currentLine = pd;
                        currentLineIndex = i;
                        break;
                    }
                }

                if (currentLine == null) {
                    if (currentLineName.isEmpty()) {
                        int lineNumber = pointTypeIncrement2.getAndIncrement();
                        currentLineName = "Кривая №" + lineNumber;
                    }

                    // Создаем НОВЫЙ объект
                    PointData newLine = new PointData(currentLineName, 2, dataByte);
                    lineList.add(newLine);

                } else {
                    byte[] existingData = currentLine.getData();
                    byte[] newData = new byte[existingData.length + 16];
                    System.arraycopy(existingData, 0, newData, 0, existingData.length);
                    System.arraycopy(dataByte, 0, newData, existingData.length, 16);
                    currentLine.setData(newData);


                }


                drawLine(pointsData);
                setupCenterConnection();
            } else
            if (btnNamberStat.get() == 3) {
                List<PointData> polygonList = pointsData.computeIfAbsent(3, k -> new ArrayList<>());

                if (coords.length < 16) return;

                byte[] newPoint = new byte[16];
                for (int i = 0; i < 8; i++) {
                    newPoint[i] = coords[7 - i];
                    newPoint[i + 8] = coords[15 - i];
                }

                if (currentPolygonName == null || currentPolygonName.isEmpty()) {

                    Random random = new Random();
                    int polygonColor = Color.rgb(
                            random.nextInt(156) + 100,
                            random.nextInt(156) + 100,
                            random.nextInt(156) + 100
                    );
                    PointData newPolygon = new PointData(currentPolygonName, 3, newPoint);
                    newPolygon.setColor(polygonColor);
                    polygonList.add(newPolygon);
                    Toast.makeText(this, "Начат новый полигон: " + currentPolygonName, Toast.LENGTH_SHORT).show();
                } else {
                    PointData currentPolygon = null;
                    int polygonIndex = -1;
                    for (int i = polygonList.size() - 1; i >= 0; i--) {
                        PointData pd = polygonList.get(i);
                        if (pd.getName().equals(currentPolygonName) && !pd.isClosed()) {
                            currentPolygon = pd;
                            polygonIndex = i;
                            break;
                        }
                    }

                    if (currentPolygon == null) {
                        Random random = new Random();
                        int polygonColor = Color.rgb(
                                random.nextInt(156) + 100,
                                random.nextInt(156) + 100,
                                random.nextInt(156) + 100
                        );
                        PointData newPolygon = new PointData(currentPolygonName, 3, newPoint);
                        newPolygon.setColor(polygonColor);
                        polygonList.add(newPolygon);
                        Toast.makeText(this, "Начат новый полигон: " + currentPolygonName, Toast.LENGTH_SHORT).show();
                    } else {
                        boolean shouldClosePolygon = false;
                        if (currentPolygon.getData().length >= 16) {
                            byte[] firstPoint = Arrays.copyOfRange(currentPolygon.getData(), 0, 16);
                            if (Arrays.equals(firstPoint, newPoint) && currentPolygon.getData().length >= 32) {
                                shouldClosePolygon = true;
                            }
                        }

                        if (shouldClosePolygon) {
                            currentPolygon.setClosed(true);
                            byte[] firstPoint = Arrays.copyOfRange(currentPolygon.getData(), 0, 16);
                            byte[] existingData = currentPolygon.getData();
                            byte[] closedData = new byte[existingData.length + 16];
                            System.arraycopy(existingData, 0, closedData, 0, existingData.length);
                            System.arraycopy(firstPoint, 0, closedData, existingData.length, 16);
                            currentPolygon.setData(closedData);
                            Toast.makeText(this, "Полигон завершен: " + currentPolygonName, Toast.LENGTH_SHORT).show();
                            currentPolygonName = "";
                        } else {
                            byte[] existingData = currentPolygon.getData();
                            byte[] newData = new byte[existingData.length + 16];
                            System.arraycopy(existingData, 0, newData, 0, existingData.length);
                            System.arraycopy(newPoint, 0, newData, existingData.length, 16);
                            currentPolygon.setData(newData);
                            int pointCount = newData.length / 16;
                            String status = pointCount >= 3 ? " (готов к замыканию)" : "";
                            Toast.makeText(this, currentPolygonName + ": точка " + pointCount + " добавлена" + status, Toast.LENGTH_SHORT).show();
                        }
                    }
                }
                drawPolygonArea(pointsData);
                setupCenterConnection5();
            } else
            if (btnNamberStat.get() == 4) {
                List<PointData> missionList = pointsData.computeIfAbsent(4, k -> new ArrayList<>());

                // Если currentMissionName пустое, создаем новое имя
                if (currentMissionName == null || currentMissionName.isEmpty()) {
                    currentMissionName = "п/задание №" + pointTypeIncrement4.getAndIncrement();
                    missionPointsViewModel.setFileDataCreate(currentMissionName, new byte[0]);
                }

                PointData currentMission = null;
                for (PointData pd : missionList) {
                    if (pd.getName().equals(currentMissionName)) {
                        currentMission = pd;
                        break;
                    }
                }

                if (coords.length < 16) return;

                // Создаем полную структуру из 79 байт
                byte[] newPointData = new byte[79];
                ByteBuffer buffer = ByteBuffer.wrap(newPointData).order(ByteOrder.LITTLE_ENDIAN);

                // Получаем координаты из центра камеры
                CameraState cameraState = mapView.getMapboxMap().getCameraState();
                if (cameraState != null) {
                    Point center = cameraState.getCenter();
                    double lat = center.latitude();
                    double lng = center.longitude();

                    // Записываем координаты в правильные позиции
                    buffer.putDouble(lat);      // Позиции 0-7: широта
                    buffer.putDouble(lng);      // Позиции 8-15: долгота

                    // Если есть предыдущая точка, копируем её данные начиная с позиции 16
                    if (currentMission != null && currentMission.getData() != null &&
                            currentMission.getData().length >= 79) {

                        // Получаем последнюю точку
                        byte[] lastPointData = currentMission.getData();
                        int lastPointOffset = lastPointData.length - 79;

                        // Копируем остальные данные из последней точки (16-78 байты)
                        System.arraycopy(lastPointData, lastPointOffset + 16,
                                newPointData, 16, 63);
                    } else {
                        // Если это первая точка, заполняем значениями по умолчанию
                        buffer.putFloat(0.0f);    // Высота (16-19)
                        buffer.putFloat(0.0f);    // Радиус (20-23)
                        buffer.putInt(0);         // Loiter time (24-27)
                        buffer.putFloat(0.0f);    // Горизонтальная скорость (28-31)
                        buffer.putFloat(0.0f);    // Вертикальная скорость (32-35)
                        buffer.putDouble(0.0);    // Double field 1 (36-43)
                        buffer.putDouble(0.0);    // Double field 2 (44-51)
                        buffer.putFloat(0.0f);    // Float field 1 (52-55)
                        buffer.putFloat(0.0f);    // Float field 2 (56-59)
                        buffer.putInt(0);         // Integer field (60-63)
                        buffer.put((byte)0);      // Byte field 1 (64)
                        buffer.put((byte)0);      // Byte field 2 (65)
                        buffer.putFloat(0.0f);    // Float field 3 (66-69)
                        buffer.putFloat(0.0f);    // Float field 4 (70-73)
                        buffer.putFloat(0.0f);    // Float field 5 (74-77)
                        buffer.put((byte)2);      // Тип точки (78) - по умолчанию обычная точка
                    }
                }

                if (currentMission == null) {
                    PointData newMission = new PointData(currentMissionName, 4, newPointData);
                    missionList.add(newMission);
                } else {
                    byte[] existingData = currentMission.getData();
                    byte[] mergedData = new byte[existingData.length + 79];
                    System.arraycopy(existingData, 0, mergedData, 0, existingData.length);
                    System.arraycopy(newPointData, 0, mergedData, existingData.length, 79);
                    currentMission.setData(mergedData);
                }

                PointData updatedMission = null;
                int newPointIndex = -1;
                for (PointData pd : missionList) {
                    if (pd.getName().equals(currentMissionName)) {
                        updatedMission = pd;
                        newPointIndex = pd.getPointsCount() - 1; // Индекс новой точки (последняя)
                        break;
                    }
                }

                if (updatedMission != null) {
                    // Передаем индекс новой точки
                    missionPointsViewModel.setFileDataCreate(currentMissionName, updatedMission.getData(), newPointIndex);
                    Fragment newFragment = new MissionCreateFragment();
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, newFragment)
                            .addToBackStack(null)
                            .commit();
                }

                drawPZ(pointsData);
            }
            // Проверяем режим добавления в начало/конец для выделенного объекта

        });
        mapRedactDel.setOnClickListener(v -> {
            vibrate();
            deleteActivePoint();
        });
        missionPointsViewModel.getFileDataCreateLiveData().observe(this, fileData -> {
            if (fileData == null || fileData.getData() == null || fileData.getFileName() == null) {
                return;
            }
            currentMissionName = fileData.getFileName();
            String fileName = fileData.getFileName();
            byte[] updatedBytes = fileData.getData();

            Log.d("MainActivity", "Получены обновленные данные для файла: '" + fileName + "' размером " + updatedBytes.length + " байт");

            List<PointData> missionList = pointsData.computeIfAbsent(4, k -> new ArrayList<>());
            PointData targetMission = null;
            int targetIndex = -1;

            for (int i = 0; i < missionList.size(); i++) {
                if (missionList.get(i).getName().equals(currentMissionName)) {
                    targetMission = missionList.get(i);
                    targetIndex = i;
                    break;
                }
            }

            if (targetMission != null) {
                targetMission.setData(updatedBytes);
            } else {
                if (updatedBytes.length > 0) {
                    PointData newMission = new PointData(fileName, 4, updatedBytes);
                    missionList.add(newMission);
                }
            }
            drawPZ(pointsData);
            setupCenterConnection();
            Log.d("MainActivity", "Задание '" + fileName + "' обновлено. Точек: " + (updatedBytes.length / 79));
        });


        polylineClickListener = new OnPolylineAnnotationClickListener() {
            @Override
            public boolean onAnnotationClick(@NonNull PolylineAnnotation annotation) {
                Log.d("CLICK_TEST", "polylineClickListener СРАБОТАЛ!");
                JsonElement userDataElement = annotation.getData();
                String name = "";
                Integer index = null;
                String type = "";

                JsonObject userData = userDataElement.getAsJsonObject();
                type = String.valueOf(userData.get("type"));

                if (userData.get("type").getAsInt() == 4){
                    stateMapObject = 4;
                }

                if (userData.get("type").getAsInt() == 2){
                    stateMapObject = 2;
                }
                if (pointsData.get(2) != null){
                    drawLine(pointsData);
                }
                clearPoints();
                drawPoints(pointsData.get(1));
                clearAllMissionSelection(pointsData.get(2));
                deselectAllMissions();
                handlePolylineClick(annotation);
                // Снимаем выделение с полигонов (тип 3)
                List<PointData> polygonList = pointsData.get(3);
                if (polygonList != null) {
                    for (PointData polygon : polygonList) {
                        if (polygon.isLineSelected()) {
                            polygon.setLineSelected(false);
                            polygon.setLineColor(Color.RED);
                            polygon.setPointColor(Color.RED);
                            polygon.setSelectedPointIndex(-1);

                            removeMissionMarkers(polygon);
                        }
                    }
                }
                return true;
            }
        };


        polygonClickListener = new OnPolygonAnnotationClickListener() {
            @Override
            public boolean onAnnotationClick(@NonNull PolygonAnnotation annotation) {
                Log.d("POLYGON_DEBUG", "polygonClickListener СРАБОТАЛ!!!");
                stateMapObject = 3;
                drawPoints(pointsData.get(1));
                handlePolygonClick(annotation);
              //  clearAllMissionSelection(pointsData.get(2));
             //   deselectAllMissions();
                return true;
            }
        };

        if (missionPointManager != null) {
            missionPointManager.addClickListener(new OnPointAnnotationClickListener() {
                @Override
                public boolean onAnnotationClick(@NonNull PointAnnotation annotation) {
                    JsonElement data = annotation.getData();
                    if (data != null && data.isJsonObject()) {
                        JsonObject markerData = data.getAsJsonObject();
                        int type = markerData.get("type").getAsInt();
                        String missionName = markerData.get("missionName").getAsString();
                        int pointIndex = markerData.get("pointIndex").getAsInt();
                        int missionIndex = markerData.has("missionIndex") ? markerData.get("missionIndex").getAsInt() : -1;

                        // Сохраняем текущее выделение объекта
                        String savedObjectName = lastSelectedName;
                        int savedObjectType = lastSelectedType;
                        int savedObjectIndex = lastSelectedIndex;

                        // Устанавливаем активную точку
                        setActivePoint(missionName, type, pointIndex);

                        // Обработка удаления точки (режим 2)
                        if (mapRedactStat.get() == 2) {
                            // Вызываем удаление
                            deletePoint(missionName, type, pointIndex);

                            // После удаления восстанавливаем выделение объекта
                            if (savedObjectType != -1 && !savedObjectName.isEmpty()) {
                                // Ищем объект заново
                                List<PointData> objectList = pointsData.get(savedObjectType);
                                if (objectList != null) {
                                    int newIndex = -1;
                                    for (int i = 0; i < objectList.size(); i++) {
                                        if (objectList.get(i).getName().equals(savedObjectName)) {
                                            newIndex = i;
                                            break;
                                        }
                                    }
                                    if (newIndex != -1) {
                                        restoreSelection(savedObjectName, savedObjectType, newIndex);
                                    }
                                }
                            }

                            // Перерисовываем всё
                            redrawAllMapObjects();
                            return true;
                        }

                        // Восстанавливаем выделение для обычного клика
                        if (savedObjectType != -1 && !savedObjectName.isEmpty() && savedObjectIndex != -1) {
                            restoreSelection(savedObjectName, savedObjectType, savedObjectIndex);
                        }

                        // ТОЛЬКО ДЛЯ ТИПА 4 (миссии) открываем редактор миссии
                        if (type == 4) {
                            handleMissionPointClick(annotation);

                        }
                        // ДЛЯ ТИПА 2 (линии) - показываем редактор линии при клике на маркер
                        // только если не в режиме редактирования
                        else if (type == 2 && mapBtn2ClickState.get() != 1) {
                            Point point = annotation.getPoint();
                            // Находим индекс объекта в списке
                            int objectIndexForType2 = -1;
                            List<PointData> lineList = pointsData.get(2);
                            if (lineList != null) {
                                for (int i = 0; i < lineList.size(); i++) {
                                    if (lineList.get(i).getName().equals(missionName)) {
                                        objectIndexForType2 = i;
                                        break;
                                    }
                                }
                            }
                            showLineEditor(point, missionName, 2, objectIndexForType2);
                        }else if (type == 3 && mapBtn2ClickState.get() != 1) {
                            Point point = annotation.getPoint();

                            // Находим индекс объекта в списке
                            int objectIndexForType3 = -1;
                            List<PointData> polygonList = pointsData.get(3);
                            if (polygonList != null) {
                                for (int i = 0; i < polygonList.size(); i++) {
                                    if (polygonList.get(i).getName().equals(missionName)) {
                                        objectIndexForType3 = i;
                                        break;
                                    }
                                }
                            }


                            // Показываем редактор
                            showPolygonEditor(point, missionName, 3, objectIndexForType3);
                        }

                    }
                    return true;
                }
            });

            missionPointManager.addDragListener(new OnPointAnnotationDragListener() {
                @Override
                public void onAnnotationDragFinished(@NonNull Annotation<?> annotation) {
                    PointAnnotation pointAnnotation = (PointAnnotation) annotation;
                    Point newPoint = pointAnnotation.getPoint();

                    JsonElement data = pointAnnotation.getData();
                    if (data != null && data.isJsonObject()) {
                        JsonObject markerData = data.getAsJsonObject();

                        if (markerData.has("type") && markerData.has("missionIndex") &&
                                markerData.has("pointIndex") && markerData.has("missionName")) {

                            int type = markerData.get("type").getAsInt();
                            int missionIndex = markerData.get("missionIndex").getAsInt();
                            int pointIndex = markerData.get("pointIndex").getAsInt();
                            String missionName = markerData.get("missionName").getAsString();

                            // Проверяем режим редактирования
                            if (mapRedactMode == 4 && (type == 2 || type == 3 || type == 4)) {
                                // Режим перемещения всего объекта (линии, полигона или миссии)
                                Point oldPoint = getObjectPointByIndex(missionName, type, pointIndex);
                                if (oldPoint != null) {
                                    // Вычисляем смещение
                                    double deltaLat = newPoint.latitude() - oldPoint.latitude();
                                    double deltaLon = newPoint.longitude() - oldPoint.longitude();

                                    // Перемещаем весь объект
                                    moveEntireObject(missionName, type, deltaLat, deltaLon);

                                    // Маркеры обновятся в методе moveEntireObject
                                    Toast.makeText(MainActivity.this,
                                            "Весь объект перемещен", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                // Старый режим - редактирование одной точки
                                updatePolylinePointCoordinates(type, missionIndex, pointIndex, missionName, newPoint);

                                // Обновляем текст маркера
                                pointAnnotation.setTextField(String.valueOf(pointIndex + 1));
                                missionPointManager.update(pointAnnotation);

                                // Для миссий обновляем данные в ViewModel
                                if (type == 4) {
                                    List<PointData> missionList = pointsData.get(4);
                                    if (missionList != null && missionIndex < missionList.size()) {
                                        PointData mission = missionList.get(missionIndex);
                                        missionPointsViewModel.setFileDataCreate(missionName, mission.getData());
                                    }
                                }
                            }
                        }
                    }
                }


                @Override
                public void onAnnotationDragStarted(@NonNull Annotation<?> annotation) {
                    // Опционально: можно добавить визуальную обратную связь
                }

                @Override
                public void onAnnotationDrag(@NonNull Annotation<?> annotation) {
                    // Опционально: можно обновлять соединительную линию в реальном времени
                }
            });
        }

        if (pointAnnotationManager == null) {
            pointAnnotationManager = createPointAnnotationManager(annotationPlugin, new AnnotationConfig());
            clearPoints();
            pointAnnotationManager.addClickListener(new OnPointAnnotationClickListener() {
                @Override
                public boolean onAnnotationClick(@NonNull PointAnnotation annotation) {
                    JsonElement data = annotation.getData();
                    if (data != null && data.isJsonObject()) {
                        JsonObject markerData = data.getAsJsonObject();
                        int type = markerData.get("type").getAsInt();
                        String name = markerData.has("name") ? markerData.get("name").getAsString() : "";
                        Point point = annotation.getPoint();

                        // ===== СНАЧАЛА СБРАСЫВАЕМ ВЫДЕЛЕНИЕ С ДРУГИХ ОБЪЕКТОВ =====
                        // Снимаем выделение с линий (тип 2)
                        List<PointData> lineList = pointsData.get(2);
                        if (lineList != null) {
                            for (PointData line : lineList) {
                                if (line.isLineSelected()) {
                                    line.setLineSelected(false);
                                    line.setLineColor(line.getColor());
                                    line.setPointColor(line.getColor());
                                    line.setSelectedPointIndex(-1);
                                    removeMissionMarkers(line);
                                }
                            }
                        }

                        // Снимаем выделение с полигонов (тип 3)
                        List<PointData> polygonList = pointsData.get(3);
                        if (polygonList != null) {
                            for (PointData polygon : polygonList) {
                                if (polygon.isLineSelected()) {
                                    polygon.setLineSelected(false);
                                    polygon.setLineColor(polygon.getColor());
                                    polygon.setPointColor(polygon.getColor());
                                    polygon.setSelectedPointIndex(-1);
                                    removeMissionMarkers(polygon);
                                }
                            }
                        }

                        // Снимаем выделение с миссий (тип 4)
                        deselectAllMissions();
                        // =====================================================

                        Integer dataIndex = null;
                        if (pointsData.get(1) != null) {
                            for (int i = 0; i < pointsData.get(1).size(); i++) {
                                if (pointsData.get(1).get(i).getName().equals(name)) {
                                    dataIndex = i;
                                    break;
                                }
                            }
                        }

                        // Проверяем: кликнули по УЖЕ активной точке?
                        if (isActivePointSelected &&
                                activePointObjectName.equals(name) &&
                                activePointObjectType == 1) {
                            // Открываем редактор
                            if (mapBtn2ClickState.get() != 1) {
                                showPointEditor(point, name, 1, dataIndex);
                            }
                            return true;
                        }

                        // Иначе - делаем точку активной
                        setActivePoint(name, 1, 0);
                        stateMapObject = 1;

                        lastSelectedName = name;
                        lastSelectedType = 1;
                        lastSelectedIndex = dataIndex;

                        // Перерисовываем точки чтобы показать выделение
                        drawPoints(pointsData.get(1));
                        drawLine(pointsData);
                        drawPolygonArea(pointsData);
                        drawPZ(pointsData);
                    }
                    return true;
                }
            });
            pointAnnotationManager.addDragListener(new OnPointAnnotationDragListener() {
                @Override
                public void onAnnotationDragFinished(@NonNull Annotation<?> annotation) {
                    PointAnnotation pointAnnotation = (PointAnnotation) annotation;
                    Point newPoint = pointAnnotation.getPoint();

                    JsonElement data = pointAnnotation.getData();
                    if (data != null && data.isJsonObject()) {
                        JsonObject markerData = data.getAsJsonObject();
                        if (markerData.has("type") && markerData.get("type").getAsInt() == 1) {
                            String name = markerData.get("name").getAsString();

                            List<PointData> pointList = pointsData.get(1);
                            if (pointList != null) {
                                for (PointData pointData : pointList) {
                                    if (pointData.getName().equals(name)) {
                                        ByteBuffer buffer = ByteBuffer.allocate(16);
                                        buffer.order(ByteOrder.LITTLE_ENDIAN);
                                        buffer.putDouble(newPoint.latitude());
                                        buffer.putDouble(newPoint.longitude());
                                        pointData.setData(buffer.array());

                                        missionPointsViewModel.setPointsData(pointList);

                                        // Обновляем маркер
                                        pointAnnotation.setTextField(name);
                                        pointAnnotationManager.update(pointAnnotation);

                                        Toast.makeText(MainActivity.this, "Точка перемещена", Toast.LENGTH_SHORT).show();
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }

                @Override
                public void onAnnotationDragStarted(@NonNull Annotation<?> annotation) {}

                @Override
                public void onAnnotationDrag(@NonNull Annotation<?> annotation) {}
            });
        }

        updateMarkerRunnable = new Runnable() {
            @Override
            public void run() {
                if (mapboxMap != null && newStrings.get(67) != null && newStrings.get(68) != null  && newStrings.get(38) != null) {
                    double bearing = mapboxMap.getCameraState().getBearing();
                    addCustomMarkersTriangle(Double.parseDouble(newStrings.get(68)),  Double.parseDouble(newStrings.get(67)), Float.parseFloat(newStrings.get(38)), bearing);
                }
                handler.postDelayed(this, 500);
            }
        };
        handler.post(updateMarkerRunnable);


        // Настройка обработчика long-click для временных маркеров
        AnnotationPlugin tempAnnotationPlugin = getAnnotations(mapView);
        if (tempPointManager == null) {
            tempPointManager = createPointAnnotationManager(tempAnnotationPlugin, new AnnotationConfig());
        }

        tempPointManager.addLongClickListener(new OnPointAnnotationLongClickListener() {
            @Override
            public boolean onAnnotationLongClick(@NonNull PointAnnotation annotation) {
                JsonElement data = annotation.getData();
                if (data != null && data.isJsonObject()) {
                    JsonObject markerData = data.getAsJsonObject();
                    if (markerData.has("type") && "temp".equals(markerData.get("type").getAsString())) {
                        // Находим информацию о временной точке
                        String objectName = markerData.get("objectName").getAsString();
                        int segmentIndex = markerData.get("segmentIndex").getAsInt();
                        int objectType = markerData.get("objectType").getAsInt();

                        List<TempPointInfo> tempPoints = tempPointsMap.get(objectName);
                        if (tempPoints != null) {
                            for (TempPointInfo tempInfo : tempPoints) {
                                if (tempInfo.segmentIndex == segmentIndex) {
                                    // Превращаем временную точку в реальную
                                    convertTempPointToReal(annotation, tempInfo);

                                    // Вибрация для обратной связи
                                    vibrate();
                                    break;
                                }
                            }
                        }
                        return true;
                    }
                }
                return false;
            }
        });

        mapFragmentModel.getBtnNumber().observe(this, btnNamber -> {
            if(btnNamber == 1){
                btnNamberStat.set(btnNamber);
                mapBtn2.setImageResource(R.mipmap.a15);
            }
            if(btnNamber == 2){
                btnNamberStat.set(btnNamber);
                mapBtn2.setImageResource(R.mipmap.a16);
            }
            if(btnNamber == 3){
                btnNamberStat.set(btnNamber);
                mapBtn2.setImageResource(R.mipmap.a17);
            }
            if(btnNamber == 4){
                btnNamberStat.set(btnNamber);
                mapBtn2.setImageResource(R.mipmap.a14);
            }
        });
        loadDataFromSharedPreferences();
        // Если есть сохраненное состояние из Bundle (при повороте)
        if (savedInstanceState != null) {
            restorePointsDataFromBundle(savedInstanceState);
            restoreUIStateFromBundle(savedInstanceState);
        }
        checkAndRequestPermissions();
        checkConnectedUsbDevices();

        startListening();
        scannIP();
        checkAndExecute();
    }
    // Добавьте поле класса:
    List<PointData> exportData = new ArrayList<>();
    private AtomicBoolean isMeasuringMode = new AtomicBoolean(false);
    private void cleanupMeasuringMode() {
        Log.d("Cleanup", "=== Начало очистки измерительного режима ===");

        // 1. Останавливаем слушатель камеры
        if (cameraChangeListener != null) {
            try {
                mapView.getMapboxMap().removeOnCameraChangeListener(cameraChangeListener);
                Log.d("Cleanup", "Слушатель камеры удален");
            } catch (Exception e) {
                Log.e("Cleanup", "Ошибка удаления слушателя камеры: " + e.getMessage());
            }
            cameraChangeListener = null;
        }

        // 2. Удаляем соединительную линию
        if (connectionLine != null) {
            try {
                if (polylineAnnotationManager != null) {
                    polylineAnnotationManager.delete(connectionLine);
                    Log.d("Cleanup", "Соединительная линия удалена");
                }
            } catch (Exception e) {
                Log.e("Cleanup", "Ошибка удаления соединительной линии: " + e.getMessage());
            }
            connectionLine = null;
        }

        // 3. Удаляем ВСЕ измерительные линии с карты (тип 0)
        removeAllMeasuringLines();

        // 4. Очищаем данные измерительных линий из pointsData
        if (pointsData != null) {
            pointsData.remove(0); // Полностью удаляем тип 0
            Log.d("Cleanup", "Измерительные линии удалены из pointsData");
        }
        // Очищаем текстовые метки
        if (measureTextManager != null) {
            List<PointAnnotation> markers = measureTextManager.getAnnotations();
            if (markers != null) {
                for (PointAnnotation marker : markers) {
                    measureTextManager.delete(marker);
                }
            }
            dist = 0;
        }
        // 5. Сбрасываем состояние
        lastPoint = null;
        currentLineName = "";
        measuringLineCounter.set(1); // Сброс счетчика

        // 6. Обновляем UI
        btnCenter.setVisibility(GONE);
        btnNamberStat.set(1);
        isMeasuringMode.set(false);

        Log.d("Cleanup", "=== Очистка измерительного режима завершена ===");
    }

    private void removeAllMeasuringLines() {
        if (polylineAnnotationManager == null) {
            Log.d("Cleanup", "polylineAnnotationManager is null");
            return;
        }

        try {
            List<PolylineAnnotation> annotations = polylineAnnotationManager.getAnnotations();
            if (annotations != null && !annotations.isEmpty()) {
                List<PolylineAnnotation> toRemove = new ArrayList<>();

                for (PolylineAnnotation annotation : annotations) {
                    try {
                        JsonElement data = annotation.getData();
                        if (data != null && data.isJsonObject()) {
                            JsonObject json = data.getAsJsonObject();
                            if (json.has("type") && json.get("type").getAsInt() == 0) {
                                toRemove.add(annotation);
                            }
                        }
                    } catch (Exception e) {
                        Log.e("Cleanup", "Ошибка проверки аннотации: " + e.getMessage());
                    }
                }

                // Удаляем все найденные измерительные линии
                for (PolylineAnnotation annotation : toRemove) {
                    try {
                        polylineAnnotationManager.delete(annotation);
                        Log.d("Cleanup", "Удалена измерительная линия");
                    } catch (Exception e) {
                        Log.e("Cleanup", "Ошибка удаления аннотации: " + e.getMessage());
                    }
                }

                Log.d("Cleanup", "Удалено измерительных линий: " + toRemove.size());
            } else {
                Log.d("Cleanup", "Нет аннотаций для удаления");
            }
        } catch (Exception e) {
            Log.e("Cleanup", "Ошибка в removeAllMeasuringLines: " + e.getMessage());
        }
    }

    private void showFlightOptionsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Выберите тип полёта");

        final RadioGroup radioGroup = new RadioGroup(this);
        final RadioButton radioFlightTask = new RadioButton(this);
        radioFlightTask.setText("Полёт по заданию");
        final RadioButton radioTakeoff = new RadioButton(this);
        radioTakeoff.setText("Взлёт");
        radioGroup.addView(radioFlightTask);
        radioGroup.addView(radioTakeoff);
        radioTakeoff.setChecked(true);

        builder.setView(radioGroup);

        builder.setPositiveButton("ОК", new DialogInterface.OnClickListener() {
            @SuppressLint("SuspiciousIndentation")
            @Override
            public void onClick(DialogInterface dialog, int which) {
                int selectedId = radioGroup.getCheckedRadioButtonId();
                if (selectedId == radioFlightTask.getId()) {
                    if (copterIP.equals("000.000.000.000")){
                        Executors.newSingleThreadExecutor().execute(() -> {
                            systemCommandsUart.CMD_SET_NAV_MODE((short) 4);
                            systemCommandsUart.CMD_NAV_EXEC_POINT((short) 0);
                        });
                    } else {
                        Executors.newSingleThreadExecutor().execute(() -> {
                            systemCommands.CMD_SET_NAV_MODE(copterIP, 6600, (short) 4);
                            systemCommands.CMD_NAV_EXEC_POINT(copterIP, 6600, (short) 0);
                        });
                    }
                } else if (selectedId == radioTakeoff.getId()) {
                    showHeightInputDialog();
                }
            }
        });
        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showHeightInputDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Введите высоту взлёта");
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        builder.setView(input);

        builder.setPositiveButton("ОК", (dialog, which) -> {
            String height = input.getText().toString();
            handleHeightInput(height);
        });
        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    @SuppressLint("SuspiciousIndentation")
    private void handleHeightInput(String height) {
        float heightValue = parseStringToFloat(height);
        systemCommands = new SystemCommands();

        if (heightValue > 0) {
            if (copterIP.equals("000.000.000.000")){
                Executors.newSingleThreadExecutor().execute(() -> {
                    systemCommandsUart.CMD_NAV_TAKE_OFF(heightValue);
                });
            } else {
                Executors.newSingleThreadExecutor().execute(() -> {
                    systemCommands.CMD_NAV_TAKE_OFF(copterIP, 6600, heightValue);
                });
            }
        } else {
            Toast.makeText(this, "Некорректное значение высоты", Toast.LENGTH_SHORT).show();
        }
    }

    public void showFragmentWithHide(Class<?>... fragmentsToHide) {
        FragmentTransaction transaction = this.getSupportFragmentManager().beginTransaction();
        if (fragmentsToHide.length > 0) {
            hideSpecificFragments(transaction, fragmentsToHide);
        }
        transaction.commit();
    }

    private void hideSpecificFragments(FragmentTransaction transaction, Class<?>... fragmentsToHide) {
        List<Fragment> fragments = this.getSupportFragmentManager().getFragments();
        for (Fragment fragment : fragments) {
            if (fragment != null && fragment.isVisible()) {
                for (Class<?> fragmentClass : fragmentsToHide) {
                    if (fragmentClass.isInstance(fragment)) {
                        transaction.hide(fragment);
                        break;
                    }
                }
            }
        }
    }

    private float parseStringToFloat(String input) {
        if (input == null || input.trim().isEmpty()) {
            return 0;
        }

        input = input.trim().replace(',', '.');

        try {
            return Float.parseFloat(input);
        } catch (NumberFormatException e) {

            return 0;
        }
    }

    private String currentMissionName = "";
    private int missionCounter = 1;

    private OnPolygonAnnotationClickListener polygonClickListener;
    /**
     * Снимает выделение со всех миссий типа 4
     * Этот метод можно вызывать из любого места (по кнопке, при определенных событиях и т.д.)
     */
    public void deselectAllMissions() {
        Log.d("MainActivity", "deselectAllMissions called");

        boolean wasAnySelected = false;

        // Снимаем выделение с миссий (тип 4)
        List<PointData> missionList = pointsData.get(4);
        if (missionList != null) {
            for (PointData mission : missionList) {
                if (mission.isLineSelected()) {
                    mission.setLineSelected(false);
                    int originalColor = mission.getColor();
                    mission.setLineColor(originalColor);
                    mission.setPointColor(originalColor);
                    mission.setSelectedPointIndex(-1);
                    wasAnySelected = true;
                    removeMissionMarkers(mission);
                }
            }
        }

        // Снимаем выделение с полигонов (тип 3)
        List<PointData> polygonList = pointsData.get(3);
        if (polygonList != null) {
            for (PointData polygon : polygonList) {
                if (polygon.isLineSelected()) {
                    polygon.setLineSelected(false);
                    int originalColor = polygon.getColor();
                    polygon.setLineColor(originalColor);
                    polygon.setPointColor(originalColor);
                    polygon.setSelectedPointIndex(-1);
                    wasAnySelected = true;
                    removeMissionMarkers(polygon);
                }
            }
        }

        // Снимаем выделение с линий (тип 2)
        List<PointData> lineList = pointsData.get(2);
        if (lineList != null) {
            for (PointData line : lineList) {
                if (line.isLineSelected()) {
                    line.setLineSelected(false);
                    int originalColor = line.getColor();
                    line.setLineColor(originalColor);
                    line.setPointColor(originalColor);
                    line.setSelectedPointIndex(-1);
                    wasAnySelected = true;
                    removeMissionMarkers(line);
                }
            }
        }

        missionPointsViewModel.clearSelectedMission();

        // Сбрасываем lastSelected
        lastSelectedName = "";
        lastSelectedType = -1;
        lastSelectedIndex = -1;
    }

    private void handlePolylineClick(PolylineAnnotation annotation) {
        Log.d("CLICK_TEST", "handlePolylineClick ВЫЗВАН! Тип: " + annotation.getData());
        JsonElement userDataElement = annotation.getData();
        String name = "";
        Integer index = null;
        String type = "";

        JsonObject userData = userDataElement.getAsJsonObject();
        type = String.valueOf(userData.get("type"));

        if (userData.get("type").getAsInt() == 4){
            stateMapObject = 4;
        }

        if (userData.get("type").getAsInt() == 2){
            stateMapObject = 2;
        }

        // ===== СНАЧАЛА СБРАСЫВАЕМ ВСЕ ВЫДЕЛЕНИЯ =====
        // 1. Снимаем выделение с ТОЧЕК (тип 1)
        clearPointSelection();

        // 2. Снимаем выделение с линий (тип 2)
        List<PointData> allLines = pointsData.get(2);
        if (allLines != null) {
            for (PointData line : allLines) {
                if (line.isLineSelected()) {
                    line.setLineSelected(false);
                    line.setLineColor(line.getColor());
                    line.setPointColor(line.getColor());
                    line.setSelectedPointIndex(-1);
                    removeMissionMarkers(line);
                }
            }
        }

        // 3. Снимаем выделение с полигонов (тип 3)
        List<PointData> polygonList = pointsData.get(3);
        if (polygonList != null) {
            for (PointData polygon : polygonList) {
                if (polygon.isLineSelected()) {
                    polygon.setLineSelected(false);
                    polygon.setLineColor(polygon.getColor());
                    polygon.setPointColor(polygon.getColor());
                    polygon.setSelectedPointIndex(-1);
                    removeMissionMarkers(polygon);
                }
            }
        }

        // 4. Снимаем выделение с миссий (тип 4)
        List<PointData> allMissions = pointsData.get(4);
        if (allMissions != null) {
            for (PointData mission : allMissions) {
                if (mission.isLineSelected()) {
                    mission.setLineSelected(false);
                    mission.setLineColor(mission.getColor());
                    mission.setPointColor(mission.getColor());
                    mission.setSelectedPointIndex(-1);
                    removeMissionMarkers(mission);
                }
            }
        }

        // 5. Сбрасываем активную точку
        if (isActivePointSelected) {
            clearActivePoint();
        }
        // ===== КОНЕЦ СБРОСА ВСЕХ ВЫДЕЛЕНИЙ =====

        if (pointsData.get(2) != null){
            drawLine(pointsData);
        }
        clearPoints();
        drawPoints(pointsData.get(1));

        // ===== ТИП 4 (Миссии) =====
        if (userData.get("type").getAsInt() == 4) {
            index = userData.get("index").getAsInt();
            name = userData.get("name").getAsString();

            List<PointData> missionList = pointsData.get(4);
            if (missionList != null && index < missionList.size()) {
                PointData mission = missionList.get(index);

                // ===== ГЛАВНОЕ: СОХРАНЯЕМ ВЫДЕЛЕННУЮ МИССИЮ В VIEWMODEL =====
                missionPointsViewModel.setSelectedMission(mission);

                lastSelectedName = name;
                lastSelectedType = 4;
                lastSelectedIndex = index;

                mission.setLineSelected(true);
                mission.setLineColor(Color.GREEN);
                mission.setPointColor(Color.YELLOW);

                removeMissionMarkers(mission);
                addMissionMarkers(mission, index, name, 4);
                missionPointsViewModel.setIsMissionSelected(true);

                drawLine(pointsData);
                drawPoints(pointsData.get(1));
                drawPolygonArea(pointsData);
                drawPZ(pointsData);
            }
        }
        // ===== ТИП 2 (Линии) =====
        else if (userData.get("type").getAsInt() == 2) {
            index = userData.get("pointDataIndex").getAsInt();
            name = userData.get("name").getAsString();

            List<PointData> lineList = pointsData.get(2);
            if (lineList != null && index < lineList.size()) {
                PointData line = lineList.get(index);

                lastSelectedName = name;
                lastSelectedType = 2;
                lastSelectedIndex = index;

                line.setLineSelected(true);
                line.setLineColor(Color.GREEN);
                line.setPointColor(Color.BLUE);

                removeMissionMarkers(line);
                addMissionMarkers(line, index, name, 2);

                drawLine(pointsData);
                drawPoints(pointsData.get(1));
                drawPolygonArea(pointsData);
                drawPZ(pointsData);
            }
        }
        // ===== Остальные типы =====
        else {
            if (userData.has("name") && !userData.get("name").isJsonNull()) {
                name = userData.get("name").getAsString();
            }
            if (userData.has("pointDataIndex") && !userData.get("pointDataIndex").isJsonNull()) {
                index = userData.get("pointDataIndex").getAsInt();
            }

            List<Point> points = annotation.getPoints();
            int pointCount = points.size();
            double length = calculateLineLength(points);

            StringBuilder message = new StringBuilder();
            message.append("Название: ").append(name).append("\n");
            message.append("Тип: ").append(type).append("\n");
            message.append("Количество точек: ").append(pointCount).append("\n");
            message.append("Длина: ").append(String.format("%.1f м", length)).append("\n");

            if (pointCount > 0) {
                Point first = points.get(0);
                Point last = points.get(pointCount - 1);
                message.append("\nКоординаты:\n");
                message.append("Начало: ").append(String.format("%.6f, %.6f",
                        first.latitude(), first.longitude())).append("\n");
                message.append("Конец: ").append(String.format("%.6f, %.6f",
                        last.latitude(), last.longitude()));
            }
            stateMapObject = 2;
            showAnnotationInfoDialog("Информация о линии", message.toString(), annotation, index, 2);
        }
    }

    int stateMapObject = 0;
    /**
     * Снимает выделение со всех точек (тип 1)
     */
    private void clearPointSelection() {
        List<PointData> pointList = pointsData.get(1);
        if (pointList != null) {
            for (PointData point : pointList) {
                if (point.isLineSelected()) {
                    point.setLineSelected(false);
                    point.setLineColor(point.getColor());
                    point.setPointColor(point.getColor());
                    point.setSelectedPointIndex(-1);
                }
            }
        }

        // Сбрасываем активную точку
        if (isActivePointSelected) {
            clearActivePoint();
        }

        // Перерисовываем точки без выделения
        clearPoints();
        if (pointList != null && !pointList.isEmpty()) {
            drawPoints(pointList);
        }
    }


    private PointAnnotationManager missionPointManager;
    private void clearAllMissionSelection(List<PointData> missionList) {
        if (missionList != null) {
            for (PointData mission : missionList) {
                if (mission.isLineSelected()) {
                    mission.setLineSelected(false);

                    // Восстанавливаем исходный цвет
                    int originalColor = mission.getColor();
                    mission.setLineColor(originalColor);
                    mission.setPointColor(originalColor);
                    mission.setSelectedPointIndex(-1);

                    removeMissionMarkers(mission);
                }
            }
        }
    }
    private void removeMissionMarkers(PointData mission) {
        if (missionPointManager == null) return;

        List<PointAnnotation> markers = missionPointManager.getAnnotations();
        List<PointAnnotation> toRemove = new ArrayList<>();

        for (PointAnnotation marker : markers) {
            JsonElement data = marker.getData();
            if (data != null && data.isJsonObject()) {
                JsonObject markerData = data.getAsJsonObject();
                if (markerData.has("type") &&
                        (markerData.get("type").getAsInt() == 4 ||
                                markerData.get("type").getAsInt() == 2 ||
                                markerData.get("type").getAsInt() == 3)) { // Добавляем тип 3 (полигоны)
                    if (markerData.has("missionName") &&
                            mission.getName().equals(markerData.get("missionName").getAsString())) {
                        toRemove.add(marker);
                    }
                }
            }
        }

        for (PointAnnotation marker : toRemove) {
            missionPointManager.delete(marker);
        }
    }
    private double calculateLineLength(List<Point> points) {
        if (points.size() < 2) return 0;

        double totalLength = 0;
        for (int i = 0; i < points.size() - 1; i++) {
            Point p1 = points.get(i);
            Point p2 = points.get(i + 1);
            totalLength += calculateHaversineDistance(
                    p1.latitude(), p1.longitude(),
                    p2.latitude(), p2.longitude()
            );
        }
        return totalLength;
    }
    private double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon/2) * Math.sin(dLon/2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        return R * c;
    }
    private void showAnnotationInfoDialog(String title, String message, Object annotation, Integer dataIndex, int annotationType) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .setNeutralButton("Центрировать", (dialog, which) -> {
                    centerOnAnnotation(annotation, annotationType);
                })
                .setNegativeButton("Удалить", (dialog, which) -> {
                    deleteAnnotation(annotation, annotationType, dataIndex);
                });

        if (annotationType == 2 || annotationType == 3) {
            builder.setNeutralButton("Экспорт", (dialog, which) -> {
                exportAnnotationData(annotation, annotationType, dataIndex);
            });
        }

        builder.show();
    }

    private void centerOnAnnotation(Object annotation, int type) {
        Point centerPoint = null;

        switch(type) {
            case 1:
                if (annotation instanceof PointAnnotation) {
                    centerPoint = ((PointAnnotation) annotation).getPoint();
                }
                break;

            case 2:
                if (annotation instanceof PolylineAnnotation) {
                    List<Point> points = ((PolylineAnnotation) annotation).getPoints();
                    if (!points.isEmpty()) {
                        int middle = points.size() / 2;
                        centerPoint = points.get(middle);
                    }
                }
                break;

            case 3:
                if (annotation instanceof PolygonAnnotation) {
                    List<List<Point>> rings = ((PolygonAnnotation) annotation).getPoints();
                    if (!rings.isEmpty() && !rings.get(0).isEmpty()) {
                        centerPoint = rings.get(0).get(0);
                    }
                }
                break;
        }

        if (centerPoint != null) {
            mapboxMap.setCamera(new CameraOptions.Builder()
                    .center(centerPoint)
                    .zoom(18.0)
                    .build());
        }
    }

    private void removePointFromMission(PointData mission, int pointIndex) {
        if (mission == null || pointIndex < 0 || pointIndex >= mission.getPointsCount()) {
            return;
        }

        byte[] originalData = mission.getData();
        int pointSize = 79;

        if (originalData.length < (pointIndex + 1) * pointSize) {
            return;
        }

        byte[] newData = new byte[originalData.length - pointSize];
        System.arraycopy(originalData, 0, newData, 0, pointIndex * pointSize);
        System.arraycopy(originalData,
                (pointIndex + 1) * pointSize,
                newData,
                pointIndex * pointSize,
                originalData.length - (pointIndex + 1) * pointSize);

        mission.setData(newData);

        Log.d("MainActivity", "Удалена точка " + pointIndex + " из задания '" +
                mission.getName() + "'. Осталось точек: " + mission.getPointsCount());
    }

    private void exportAnnotationData(Object annotation, int type, Integer dataIndex) {
        StringBuilder exportText = new StringBuilder();

        switch(type) {
            case 2:
                if (annotation instanceof PolylineAnnotation) {
                    PolylineAnnotation line = (PolylineAnnotation) annotation;
                    exportText.append("Кривая\n");
                    exportText.append("Точек: ").append(line.getPoints().size()).append("\n");

                    for (Point point : line.getPoints()) {
                        exportText.append(String.format("%.6f,%.6f\n",
                                point.latitude(), point.longitude()));
                    }
                }
                break;

            case 3:
                if (annotation instanceof PolygonAnnotation) {
                    PolygonAnnotation polygon = (PolygonAnnotation) annotation;
                    List<List<Point>> rings = polygon.getPoints();
                    if (!rings.isEmpty()) {
                        exportText.append("Полигон\n");
                        exportText.append("Вершин: ").append(rings.get(0).size()-1).append("\n");
                        for (Point point : rings.get(0)) {
                            exportText.append(String.format("%.6f,%.6f\n",
                                    point.latitude(), point.longitude()));
                        }
                    }
                }
                break;
        }

        showExportDialog(exportText.toString());
    }

    private void showExportDialog(String data) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Экспорт данных")
                .setMessage("Скопируйте данные в буфер обмена:")
                .setView(createScrollableTextView(data))
                .setPositiveButton("Копировать", (dialog, which) -> {
                    copyToClipboard(data);
                    Toast.makeText(this, "Данные скопированы", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Закрыть", null)
                .show();
    }

    private View createScrollableTextView(String text) {
        ScrollView scrollView = new ScrollView(this);
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setPadding(20, 20, 20, 20);
        textView.setTextIsSelectable(true);
        scrollView.addView(textView);
        return scrollView;
    }

    private void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Геоданные", text);
        clipboard.setPrimaryClip(clip);
    }

    String currentLineName = "";
    String currentPolygonName = "";
    private PointDataAdapter adapter;
    private MainActivity.PointData selectedPointData;
    byte[] b = new byte[1024];
    AtomicInteger pointTypeIncrement1 = new AtomicInteger(1);
    AtomicInteger pointTypeIncrement2 = new AtomicInteger(1);
    AtomicInteger pointTypeIncrement3 = new AtomicInteger(1);
    AtomicInteger pointTypeIncrement4 = new AtomicInteger(1);
    AtomicInteger btnNamberStat = new AtomicInteger(1);
    AtomicInteger mapBtn2ClickState = new AtomicInteger(0);
    AtomicInteger mapBtn7Stat = new AtomicInteger();

    private void initLocationComponent() {
        LocationComponentPlugin locationComponentPlugin = mapView.getPlugin(String.valueOf(LocationComponentPlugin.class));
        if (locationComponentPlugin != null) {
            locationComponentPlugin.setEnabled(true);
            locationComponentPlugin.setLocationProvider(new DefaultLocationProvider(MainActivity.this));
            locationComponentPlugin.setPulsingEnabled(true);
            locationComponentPlugin.setLocationPuck(new LocationPuck2D());
        }
        getLocation();
    }

    private void getLocation() {
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                latitude = location.getLatitude();
                longitude = location.getLongitude();

                mapboxMap.setCamera(new CameraOptions.Builder()
                        .center(Point.fromLngLat(longitude, latitude))
                        .build());
                double currentZoom = mapboxMap.getCameraState().getZoom();

                if (mapBtn7Stat.get() == 0 || mapBtn7Stat.get() == 2) {
                    locationManager.removeUpdates(locationListener);
                }
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {}

            @Override
            public void onProviderEnabled(String provider) {}

            @Override
            public void onProviderDisabled(String provider) {}
        };

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);
            if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, locationListener);
            }
        }
    }

    private PolylineAnnotation connectionLine;
    private Point lastPoint;
    private OnCameraChangeListener cameraChangeListener;
    private void drawMeasuringLines(Map<Integer, List<PointData>> pointsData) {
        AnnotationPlugin annotationPlugin = getAnnotations(mapView);

        // Очищаем старые текстовые метки
        if (measureTextManager != null) {
            List<PointAnnotation> markers = measureTextManager.getAnnotations();
            if (markers != null) {
                for (PointAnnotation marker : markers) {
                    measureTextManager.delete(marker);
                }
            }
        }

        if (polylineAnnotationManager == null) {
            polylineAnnotationManager = PolylineAnnotationManagerKt.createPolylineAnnotationManager(
                    annotationPlugin, new AnnotationConfig());
            polylineAnnotationManager.addClickListener(polylineClickListener);
        }

        for (int i = 0; i < pointsData.get(0).size(); i++) {
            PointData lineData = pointsData.get(0).get(i);
            List<Point> points = new ArrayList<>();

            for (int j = 0; j < lineData.getData().length; j += 16) {
                ByteBuffer bb = ByteBuffer.wrap(lineData.getData()).order(ByteOrder.LITTLE_ENDIAN);
                double lat = bb.getDouble(j);
                double lon = bb.getDouble(j + 8);
                points.add(Point.fromLngLat(lon, lat));
            }

            if (points.isEmpty()) continue;

            // Рисуем линию
            PolylineAnnotationOptions lineOptions = new PolylineAnnotationOptions()
                    .withPoints(points)
                    .withLineColor(Color.GREEN)
                    .withLineWidth(6.0)
                    .withLineBlur(2.0)
                    .withLineOpacity(1.0);

            PolylineAnnotation annotation = polylineAnnotationManager.create(lineOptions);

            JsonObject userData = new JsonObject();
            userData.addProperty("type", 0);
            userData.addProperty("name", lineData.getName());
            userData.addProperty("index", i);
            annotation.setData(userData);
            polylineAnnotationManager.update(annotation);

            // ДЛЯ КАЖДОГО СЕГМЕНТА - добавляем текстовую метку
            for (int j = 0; j < points.size() - 1; j++) {
                Point p1 = points.get(j);
                Point p2 = points.get(j + 1);

                // Расстояние
                double segmentDist = calculateHaversineDistance(
                        p1.latitude(), p1.longitude(),
                        p2.latitude(), p2.longitude()
                );
                dist += segmentDist;

                // Азимут
                double dLon = Math.toRadians(p2.longitude() - p1.longitude());
                double lat1 = Math.toRadians(p1.latitude());
                double lat2 = Math.toRadians(p2.latitude());
                double x = Math.sin(dLon) * Math.cos(lat2);
                double y = Math.cos(lat1) * Math.sin(lat2) - Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLon);
                double azimuth = (Math.toDegrees(Math.atan2(x, y)) + 360) % 360;

                // Середина отрезка
                double midLat = (p1.latitude() + p2.latitude()) / 2.0;
                double midLon = (p1.longitude() + p2.longitude()) / 2.0;
                Point midPoint = Point.fromLngLat(midLon, midLat);

                // Текст для метки
                String text = String.format(Locale.US, "%.0fм\n%.0f°", segmentDist, azimuth);

                // Добавляем метку на карту
                addMeasureTextMarker(midPoint, text);
            }
        }
    }
    private PointAnnotationManager measureTextManager; // Менеджер для текстовых меток
    private void addMeasureTextMarker(Point point, String text) {
        AnnotationPlugin annotationPlugin = getAnnotations(mapView);

        if (measureTextManager == null) {
            measureTextManager = createPointAnnotationManager(annotationPlugin, new AnnotationConfig());
        }

        // Создаем Bitmap с текстом
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(40f);
        paint.setColor(Color.BLACK);
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.CENTER);

        android.graphics.Rect bounds = new android.graphics.Rect();
        paint.getTextBounds(text, 0, text.length(), bounds);

        int padding = 8;
        int width = bounds.width() + padding * 2;
        int height = bounds.height() + padding * 2;

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // Фон
        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(Color.parseColor("#CCFFFFFF"));
        bgPaint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(0, 0, width, height, 6, 6, bgPaint);

        // Текст
        float x = width / 2f;
        float y = (height / 2f) - ((paint.descent() + paint.ascent()) / 2f);
        canvas.drawText(text, x, y, paint);

        PointAnnotationOptions options = new PointAnnotationOptions()
                .withPoint(point)
                .withIconImage(bitmap)
                .withIconSize(1.0f)
                .withDraggable(false);

        measureTextManager.create(options);
    }
    private void drawLine(Map<Integer, List<PointData>> pointsData) {
        if(pointsData.get(2) == null ) return;
        AnnotationPlugin annotationPlugin = getAnnotations(mapView);

        if (polylineAnnotationManager == null) {
            polylineAnnotationManager = PolylineAnnotationManagerKt.createPolylineAnnotationManager(
                    annotationPlugin, new AnnotationConfig());
            polylineAnnotationManager.addClickListener(polylineClickListener);
        }

        // Очищаем старые линии
        List<PointData> linesToDraw = pointsData.get(2);
        for (PointData lineData : linesToDraw) {
            removeLinesByName(lineData.getName(), 2);
        }

        for (int i = 0; i < pointsData.get(2).size(); i++) {
            PointData lineData = pointsData.get(2).get(i);
            List<Point> points = new ArrayList<>();

            for(int j = 0; j < lineData.getData().length; j += 16){
                ByteBuffer bb = ByteBuffer.wrap(lineData.getData()).order(ByteOrder.LITTLE_ENDIAN);
                double lat = bb.getDouble(j + 0);
                double lon = bb.getDouble(j + 8);
                points.add(Point.fromLngLat(lon, lat));
            }

            if (points.isEmpty()) continue;

            // ПОЛУЧАЕМ ТОЛЩИНУ ЛИНИИ
            float lineWidth = getLineThickness(lineData.getName());

            int lineColor = lineData.isLineSelected() ? lineData.getLineColor() : lineData.getColor();

            PolylineAnnotationOptions mainLineOptions = new PolylineAnnotationOptions()
                    .withPoints(points)
                    .withLineColor(lineColor)
                    .withLineWidth(lineWidth)  // ИСПОЛЬЗУЕМ СОХРАНЕННУЮ ТОЛЩИНУ
                    .withLineBlur(2.0)
                    .withLineOpacity(1.0);

            PolylineAnnotation annotation = polylineAnnotationManager.create(mainLineOptions);

            JsonObject userData = new JsonObject();
            userData.addProperty("type", lineData.getPointType());
            userData.addProperty("name", lineData.getName());
            userData.addProperty("pointDataIndex", i);
            annotation.setData(userData);
            polylineAnnotationManager.update(annotation);
        }
    }

    double dist = 0;

    private void setupCenterConnection() {
        if (lastPoint == null) return;
        if (cameraChangeListener != null) return;

        cameraChangeListener = cameraChangedEvent -> {
            Point centerPoint = mapView.getMapboxMap().getCameraState().getCenter();
            List<Point> connectionPoints = Arrays.asList(lastPoint, centerPoint);

            double currentSegmentLength = calculateLineLength(connectionPoints);
            double totalLength = currentSegmentLength + dist; // dist - это уже сохраненная общая длина предыдущих сегментов
            // РАСЧЕТ АЗИМУТА текущего сегмента
            double dLon = Math.toRadians(centerPoint.longitude() - lastPoint.longitude());
            double lat1 = Math.toRadians(lastPoint.latitude());
            double lat2 = Math.toRadians(centerPoint.latitude());
            double x = Math.sin(dLon) * Math.cos(lat2);
            double y = Math.cos(lat1) * Math.sin(lat2) - Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLon);
            double azimuth = (Math.toDegrees(Math.atan2(x, y)) + 360) % 360;
            // КОНЕЦ РАСЧЕТА

            // ВЫВОДИМ ОБЩЕЕ расстояние + азимут
            updateDistanceWithThreshold(String.format(Locale.US, "%.1f м (%.0f°)", totalLength, azimuth));

            if (connectionLine == null) {
                PolylineAnnotationOptions options = new PolylineAnnotationOptions()
                        .withPoints(connectionPoints)
                        .withLineColor(Color.BLUE)
                        .withLineWidth(2.0);
                connectionLine = polylineAnnotationManager.create(options);
            } else {
                connectionLine.setPoints(connectionPoints);
                polylineAnnotationManager.update(connectionLine);
            }
        };

        mapView.getMapboxMap().addOnCameraChangeListener(cameraChangeListener);
    }
    private double lastDisplayedDistance = -1.0;
    private Handler handlerDist = new Handler(Looper.getMainLooper());
    private static final double UPDATE_THRESHOLD = 0.1; // 10 см

    // Замените этот метод:
    public void updateDistanceWithThreshold(String distanceStr) {
        if (distanceStr == null) return;

        // Выполняем в фоне для парсинга числа
        new Thread(() -> {
            try {
                handlerDist.post(() -> {
                    txtDistance.setText(distanceStr);
                });

            } catch (NumberFormatException e) {

            }
        }).start();
    }
    private void disableCenterConnection() {
        // 1. Удаляем слушатель камеры, чтобы код перерисовки не выполнялся
        if (cameraChangeListener != null) {
            mapView.getMapboxMap().removeOnCameraChangeListener(cameraChangeListener);
            cameraChangeListener = null;
        }

        // 2. Удаляем саму линию с карты
        if (connectionLine != null) {
            polylineAnnotationManager.delete(connectionLine);
            connectionLine = null;
        }

        // 3. Сбрасываем флаги режимов добавления
        isAddToBeginningMode = false;
        isAddToEndMode = false;
    }
    private void setupCenterConnection5() {
        if (cameraChangeListener != null) return;

        cameraChangeListener = cameraChangedEvent -> {
            List<PointData> missionList = pointsData.computeIfAbsent(5, k -> new ArrayList<>());
            Point centerPoint = mapView.getMapboxMap().getCameraState().getCenter();
            List<Point> connectionPoints = Arrays.asList(lastPoint, centerPoint);
            if (pointsData.get(3) != null && pointsData.get(5) != null && pointsData.get(3).size() != 0){

                byte[] centerCoord = getCenterCoordinate();
                byte[] reorderedBytes = new byte[16];

                for (int i = 0; i < 2; i++) {
                    byte[] doubleBytes = new byte[8];
                    System.arraycopy(centerCoord, i * 8, doubleBytes, 0, 8);
                    for (int j = 0; j < 8; j++) {
                        reorderedBytes[i * 8 + j] = doubleBytes[7 - j];
                    }
                }

                byte[] originalData = pointsData.get(3).get(pointsData.get(3).size() - 1).getData();
                byte[] newData = new byte[originalData.length + 16];
                System.arraycopy(originalData, 0, newData, 0, originalData.length);
                System.arraycopy(reorderedBytes, 0, newData, originalData.length, 16);

                PointData newPolygon = new PointData("presagaaaaa", 5, newData);
                pointsData.get(5).add(newPolygon);
                drawPolygonArea5(pointsData);
            }
        };

        mapView.getMapboxMap().addOnCameraChangeListener(cameraChangeListener);
    }
    private byte[] getCenterCoordinate() {
        CameraState cameraState = mapView.getMapboxMap().getCameraState();

        if (cameraState != null) {
            Point center = cameraState.getCenter();
            double lat = center.latitude();
            double lng = center.longitude();

            ByteBuffer buffer = ByteBuffer.allocate(16);
            buffer.putDouble(lat);
            buffer.putDouble(lng);
            return buffer.array();
        } else {
            return new byte[0];
        }
    }
    private void drawPolygonArea(Map<Integer, List<PointData>> pointsData) {
        AnnotationPlugin annotationPlugin = getAnnotations(mapView);
        if (polygonAnnotationManager == null) {
            polygonAnnotationManager = PolygonAnnotationManagerKt.createPolygonAnnotationManager(annotationPlugin, new AnnotationConfig());
        }
        polygonAnnotationManager.addClickListener(polygonClickListener);

        // Инициализируем polylineAnnotationManager если нужно (для контуров)
        if (polylineAnnotationManager == null) {
            polylineAnnotationManager = PolylineAnnotationManagerKt.createPolylineAnnotationManager(
                    annotationPlugin, new AnnotationConfig());
        }
        // НЕ добавляем слушатель для polylineAnnotationManager здесь

        // Удаляем ВСЕ полигоны типа 3 (заливки)
        removeAllPolygonsByType(3);
        // Удаляем ВСЕ контуры полигонов типа 3
        removeAllPolygonOutlines();

        List<PointData> allPoints = pointsData.get(3);
        if (allPoints == null || allPoints.isEmpty()) {
            return;
        }

        for (int i = 0; i < allPoints.size(); i++) {
            PointData polygonData = allPoints.get(i);
            List<Point> polygonPoints = new ArrayList<>();

            for (int j = 0; j < polygonData.getData().length; j += 16) {
                ByteBuffer bb = java.nio.ByteBuffer.wrap(polygonData.data).order(ByteOrder.LITTLE_ENDIAN);
                double lat = bb.getDouble(j + 0);
                double lon = bb.getDouble(j + 8);
                Point p = Point.fromLngLat(lon, lat);
                polygonPoints.add(p);
            }

            if (!polygonPoints.isEmpty()) {
                renderSinglePolygon(polygonPoints, polygonData, i);
            }
        }
    }
    private Bitmap createCircleBitmap(int color, int radius) {
        Bitmap bitmap = Bitmap.createBitmap(radius * 2, radius * 2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint();
        paint.setColor(color);
        paint.setAntiAlias(true);
        canvas.drawCircle(radius, radius, radius, paint);
        return bitmap;
    }

    private void removeAllPolygonsByType(int type) {
        if (polygonAnnotationManager == null) {
            return;
        }

        List<PolygonAnnotation> allAnnotations = polygonAnnotationManager.getAnnotations();
        if (allAnnotations == null) {
            return;
        }

        List<PolygonAnnotation> polygonsToRemove = new ArrayList<>();

        for (PolygonAnnotation annotation : allAnnotations) {
            JsonElement userDataElement = annotation.getData();
            if (userDataElement != null && userDataElement.isJsonObject()) {
                JsonObject userData = userDataElement.getAsJsonObject();
                if (userData.has("type") && userData.get("type").getAsInt() == type) {
                    polygonsToRemove.add(annotation);
                }
            }
        }

        for (PolygonAnnotation annotation : polygonsToRemove) {
            polygonAnnotationManager.delete(annotation);
        }

        Log.d("removeAllPolygonsByType", "Удалено полигонов типа " + type + ": " + polygonsToRemove.size());
    }
    private void drawPolygonArea5(Map<Integer, List<PointData>> pointsData) {
        AnnotationPlugin annotationPlugin = getAnnotations(mapView);
        if (polygonAnnotationManager == null) {
            polygonAnnotationManager = PolygonAnnotationManagerKt.createPolygonAnnotationManager(annotationPlugin, new AnnotationConfig());
        }
        polygonAnnotationManager.addClickListener(polygonClickListener);

        if (pointsData.get(5) != null && !pointsData.get(5).isEmpty()) {
            removePolygonsByName(pointsData.get(5).get(pointsData.get(5).size()-1).getName(), 5);
        }

        List<PointData> allPoints = pointsData.get(5);
        if (allPoints == null || allPoints.isEmpty()) return;

        List<Point> currentPolygonPoints = new ArrayList<>();
        if (!allPoints.isEmpty()) {
            removeLinesByName(allPoints.get(allPoints.size()-1).getName(), 5);
        }

        for (int i = 0; i < allPoints.get(allPoints.size()-1).getData().length; i += 16) {
            ByteBuffer bb = java.nio.ByteBuffer.wrap(pointsData.get(5).get(pointsData.get(5).size()-1).data).order(ByteOrder.LITTLE_ENDIAN);
            double lat = bb.getDouble(i+0);
            double lon = bb.getDouble(i+8);
            Point p = Point.fromLngLat(lon, lat);
            currentPolygonPoints.add(p);
        }

        if (!currentPolygonPoints.isEmpty()) {
            renderSinglePolygon5(currentPolygonPoints);
        }
    }
    private void removePolygonsByName(String polygonName, int type) {
        if (polygonAnnotationManager == null) {
            Log.w("removePolygonsByName", "polygonAnnotationManager is null");
            return;
        }

        List<PolygonAnnotation> allAnnotations = polygonAnnotationManager.getAnnotations();
        if (allAnnotations == null || allAnnotations.isEmpty()) {
            Log.d("removePolygonsByName", "No polygon annotations to remove");
            return;
        }

        List<PolygonAnnotation> polygonsToRemove = new ArrayList<>();

        for (PolygonAnnotation annotation : allAnnotations) {
            JsonElement userDataElement = annotation.getData();
            if (userDataElement != null && userDataElement.isJsonObject()) {
                JsonObject userData = userDataElement.getAsJsonObject();

                if (userData.has("type") && userData.get("type").getAsInt() == type &&
                        userData.has("name") && userData.get("name").getAsString().equals(polygonName)) {
                    polygonsToRemove.add(annotation);
                }
                if (userData.has("type") && userData.get("type").getAsInt() == type &&
                        userData.has("name") && userData.get("name").getAsString().equals("")) {
                    polygonsToRemove.add(annotation);
                }
            }
        }

        for (PolygonAnnotation annotation : polygonsToRemove) {
            polygonAnnotationManager.delete(annotation);
            Log.d("removePolygonsByName", "Удален полигон: " + polygonName + " (тип: " + type + ")");
        }

        if (!polygonsToRemove.isEmpty()) {
            Log.d("removePolygonsByName", "Удалено полигонов: " + polygonsToRemove.size());
        }
    }
    private void removeLinesByName(String lineName, int type) {
        if (polylineAnnotationManager == null) {
            Log.w("removeLinesByName", "polylineAnnotationManager is null");
            return;
        }

        List<PolylineAnnotation> allAnnotations = polylineAnnotationManager.getAnnotations();
        if (allAnnotations == null || allAnnotations.isEmpty()) {
            Log.d("removeLinesByName", "No annotations to remove");
            return;
        }

        List<PolylineAnnotation> linesToRemove = new ArrayList<>();

        for (PolylineAnnotation annotation : allAnnotations) {
            JsonElement userDataElement = annotation.getData();
            if (userDataElement != null && userDataElement.isJsonObject()) {
                JsonObject userData = userDataElement.getAsJsonObject();

                if (userData.has("type") && userData.get("type").getAsInt() == type) {
                    boolean shouldRemove = false;

                    if (lineName != null && !lineName.isEmpty()) {
                        // Удаляем только линии с указанным именем
                        if (userData.has("name") && userData.get("name").getAsString().equals(lineName)) {
                            shouldRemove = true;
                        }
                    } else {
                        // При пустом имени удаляем только линии с пустым или отсутствующим именем
                        if (!userData.has("name") ||
                                userData.get("name").isJsonNull() ||
                                userData.get("name").getAsString().isEmpty()) {
                            shouldRemove = true;
                        }
                    }

                    if (shouldRemove) {
                        linesToRemove.add(annotation);
                    }
                }
            }
        }

        for (PolylineAnnotation annotation : linesToRemove) {
            polylineAnnotationManager.delete(annotation);
        }
    }
    private void handlePolygonClick(PolygonAnnotation annotation) {
        Log.d("POLYGON_DEBUG", "handlePolygonClick ВЫЗВАН");
        JsonElement userDataElement = annotation.getData();

        if (userDataElement == null || !userDataElement.isJsonObject()) return;

        JsonObject userData = userDataElement.getAsJsonObject();
        if (userData.get("type").getAsInt() == 3) {
            int dataIndex = userData.get("pointDataIndex").getAsInt();
            String name = userData.get("name").getAsString();
            clearPointSelection();
            // ===== СНАЧАЛА СБРАСЫВАЕМ ВСЕ ВЫДЕЛЕНИЯ =====
            // Снимаем с линий (тип 2)
            List<PointData> lineList = pointsData.get(2);
            if (lineList != null) {
                for (PointData line : lineList) {
                    if (line.isLineSelected()) {
                        line.setLineSelected(false);
                        line.setLineColor(line.getColor());
                        line.setPointColor(line.getColor());
                        line.setSelectedPointIndex(-1);
                        removeMissionMarkers(line);
                    }
                }
            }

            // Снимаем с других полигонов (тип 3)
            List<PointData> polygonList = pointsData.get(3);
            if (polygonList != null) {
                for (PointData polygon : polygonList) {
                    if (polygon.isLineSelected()) {
                        polygon.setLineSelected(false);
                        polygon.setLineColor(polygon.getColor());
                        polygon.setPointColor(polygon.getColor());
                        polygon.setSelectedPointIndex(-1);
                        removeMissionMarkers(polygon);
                    }
                }
            }

            // Снимаем с миссий (тип 4)
            List<PointData> missionList = pointsData.get(4);
            if (missionList != null) {
                for (PointData mission : missionList) {
                    if (mission.isLineSelected()) {
                        mission.setLineSelected(false);
                        mission.setLineColor(mission.getColor());
                        mission.setPointColor(mission.getColor());
                        mission.setSelectedPointIndex(-1);
                        removeMissionMarkers(mission);
                    }
                }
            }
            // ===========================================

            // Теперь выделяем текущий полигон
            List<PointData> targetPolygonList = pointsData.get(3);
            if (targetPolygonList != null && dataIndex < targetPolygonList.size()) {
                PointData selectedPolygon = targetPolygonList.get(dataIndex);

                lastSelectedName = name;
                lastSelectedType = 3;
                lastSelectedIndex = dataIndex;

                selectedPolygon.setLineSelected(true);
                selectedPolygon.setLineColor(Color.GREEN);
                selectedPolygon.setPointColor(Color.BLUE);

                removeMissionMarkers(selectedPolygon);
                addMissionMarkers(selectedPolygon, dataIndex, name, 3);
                stateMapObject = 3;

                drawPolygonArea(pointsData);
                drawPoints(pointsData.get(1));
                drawLine(pointsData);
                drawPZ(pointsData);
            }
        }
    }
    private void drawPZ(Map<Integer, List<PointData>> pointsData) {
        AnnotationPlugin annotationPlugin = getAnnotations(mapView);

        if (polylineAnnotationManager == null) {
            polylineAnnotationManager = PolylineAnnotationManagerKt.createPolylineAnnotationManager(
                    annotationPlugin, new AnnotationConfig());
            polylineAnnotationManager.addClickListener(polylineClickListener);
        }
        removeLinesByName("", 4);
        if(pointsData.get(4).size() !=0 ){
            removeLinesByName(pointsData.get(4).get(pointsData.get(4).size()-1).getName(), 4);
        }

        // Используем Set для отслеживания уже нарисованных заданий
        Set<String> drawnMissions = new HashSet<>();

        // Находим выделенное задание
        PointData selectedMission = null;
        int selectedMissionIndex = -1;

        for (int i = 0; i < pointsData.get(4).size(); i++) {
            PointData mission = pointsData.get(4).get(i);
            if (mission.isLineSelected()) {
                selectedMission = mission;
                selectedMissionIndex = i;
                break;
            }
        }

        // Сначала удаляем старые маркеры выделенного задания
        if (selectedMission != null) {
            removeMissionMarkers(selectedMission);
        }

        for (int i = 0; i < pointsData.get(4).size(); i++) {
            if(pointsData.get(4).size() !=0 ){
                removeLinesByName(pointsData.get(4).get(i).getName(), 4);
            }

            PointData mission = pointsData.get(4).get(i);
            String missionName = mission.getName();

            // Пропускаем если уже нарисовали задание с таким именем
            if (drawnMissions.contains(missionName)) {
                Log.w("drawPZ", "Пропущено дублирующееся задание: " + missionName);
                continue;
            }

            drawnMissions.add(missionName);

            List<Point> points = new ArrayList<>();
            ByteBuffer bb = ByteBuffer.wrap(mission.getData()).order(ByteOrder.LITTLE_ENDIAN);

            for (int j = 0; j < mission.getData().length; j += 79) {
                double lat = bb.getDouble(j);
                double lon = bb.getDouble(j + 8);
                points.add(Point.fromLngLat(lon, lat));
            }

            if (points.isEmpty()) continue;

            int lineColor = mission.isLineSelected() ? Color.GREEN : Color.RED;

            PolylineAnnotationOptions mainLineOptions = new PolylineAnnotationOptions()
                    .withPoints(points)
                    .withLineColor(lineColor)
                    .withLineWidth(mission.isLineSelected() ? 10.0 : 10.0)
                    .withLineBlur(mission.isLineSelected() ? 7.0 : 7.0)
                    .withLineOpacity(1.0);

            PolylineAnnotation annotation = polylineAnnotationManager.create(mainLineOptions);

            JsonObject userData = new JsonObject();
            userData.addProperty("type", 4);
            userData.addProperty("name", missionName);
            userData.addProperty("index", i);
            annotation.setData(userData);
            polylineAnnotationManager.update(annotation);
        }

        // Если есть выделенное задание, добавляем его маркеры
        if (selectedMission != null && selectedMissionIndex != -1) {
            addMissionMarkers(selectedMission, selectedMissionIndex, selectedMission.getName(), 4);
        }

        disableCenterConnection();
    }

    private void renderSinglePolygon5(List<Point> points) {
        if (points.size() < 3) return;

        if (!points.get(0).equals(points.get(points.size() - 1))) {
            points.add(points.get(0));
        }

        List<List<Point>> rings = Collections.singletonList(new ArrayList<>(points));

        PolygonAnnotationOptions polygonOptions = new PolygonAnnotationOptions()
                .withPoints(rings)
                .withFillColor(Color.parseColor("#55FFFF00"))
                .withFillOutlineColor(Color.YELLOW)
                .withFillOpacity(5);

        PolygonAnnotation annotation = polygonAnnotationManager.create(polygonOptions);

        JsonObject userData = new JsonObject();
        userData.addProperty("type", pointsData.get(5).get(0).pointType);
        userData.addProperty("name", pointsData.get(5).get(0).getName());
        userData.addProperty("pointDataIndex", pointsData.get(5).size() - 1);
        annotation.setData(userData);
        polygonAnnotationManager.update(annotation);
    }

    private void renderSinglePolygon(List<Point> points, PointData polygonData, int index) {
        if (points.size() < 3) return;

        // Замыкаем полигон если нужно
        if (!points.get(0).equals(points.get(points.size() - 1))) {
            points.add(points.get(0));
        }

        // Получаем настройки полигона
        float outlineWidth = getLineThickness(polygonData.getName());

        // Проверяем, есть ли сохраненный цвет заливки
        int fillColor;
        float fillOpacity;

        if (polygonFillColorMap != null && polygonFillColorMap.containsKey(polygonData.getName())) {
            fillColor = polygonFillColorMap.get(polygonData.getName());
            fillOpacity = (polygonFillOpacityMap != null && polygonFillOpacityMap.containsKey(polygonData.getName())) ?
                    polygonFillOpacityMap.get(polygonData.getName()) : 0.33f;
        } else {
            fillColor = Color.YELLOW;
            fillOpacity = 0.33f;
        }

        int outlineColor = polygonData.isLineSelected() ?
                polygonData.getLineColor() : polygonData.getColor();

        // Конвертируем цвет заливки с прозрачностью
        int alpha = (int)(fillOpacity * 255);
        int fillWithAlpha = Color.argb(alpha,
                Color.red(fillColor),
                Color.green(fillColor),
                Color.blue(fillColor));

        // 1. Сначала удаляем старый контур и старую заливку этого полигона
        removePolygonFillByName(polygonData.getName());
        removePolygonOutlineByName(polygonData.getName());

        // 2. Рисуем заливку полигона (без контура)
        List<List<Point>> rings = Collections.singletonList(new ArrayList<>(points));

        PolygonAnnotationOptions polygonOptions = new PolygonAnnotationOptions()
                .withPoints(rings)
                .withFillColor(fillWithAlpha)
                .withFillOutlineColor(Color.TRANSPARENT)
                .withFillOpacity(1.0);

        PolygonAnnotation polygonAnnotation = polygonAnnotationManager.create(polygonOptions);

        JsonObject userData = new JsonObject();
        userData.addProperty("type", polygonData.getPointType());
        userData.addProperty("name", polygonData.getName());
        userData.addProperty("pointDataIndex", index);
        userData.addProperty("isFill", true);
        polygonAnnotation.setData(userData);
        polygonAnnotationManager.update(polygonAnnotation);

        // 3. Рисуем контур отдельной полилинией с нужной толщиной
        if (polylineAnnotationManager != null && outlineWidth > 0) {
            PolylineAnnotationOptions outlineOptions = new PolylineAnnotationOptions()
                    .withPoints(points)
                    .withLineColor(outlineColor)
                    .withLineWidth((double) outlineWidth)
                    .withLineBlur(0.0)
                    .withLineOpacity(1.0);

            PolylineAnnotation outlineAnnotation = polylineAnnotationManager.create(outlineOptions);

            JsonObject outlineUserData = new JsonObject();
            outlineUserData.addProperty("type", polygonData.getPointType());
            outlineUserData.addProperty("name", polygonData.getName());
            outlineUserData.addProperty("pointDataIndex", index);
            outlineUserData.addProperty("isOutline", true);
            outlineAnnotation.setData(outlineUserData);
            polylineAnnotationManager.update(outlineAnnotation);
        }
    }
    /**
     * Удаляет заливку полигона по имени
     */
    private void removePolygonFillByName(String polygonName) {
        if (polygonAnnotationManager == null) return;

        List<PolygonAnnotation> allAnnotations = polygonAnnotationManager.getAnnotations();
        if (allAnnotations == null || allAnnotations.isEmpty()) return;

        List<PolygonAnnotation> toRemove = new ArrayList<>();

        for (PolygonAnnotation annotation : allAnnotations) {
            JsonElement userDataElement = annotation.getData();
            if (userDataElement != null && userDataElement.isJsonObject()) {
                JsonObject userData = userDataElement.getAsJsonObject();
                if (userData.has("name") && userData.get("name").getAsString().equals(polygonName) &&
                        userData.has("isFill") && userData.get("isFill").getAsBoolean()) {
                    toRemove.add(annotation);
                }
            }
        }

        for (PolygonAnnotation annotation : toRemove) {
            polygonAnnotationManager.delete(annotation);
        }
    }
    /**
     * Удаляет контур полигона (полилинию) по имени
     */
    private void removePolygonOutlineByName(String polygonName) {
        if (polylineAnnotationManager == null) return;

        List<PolylineAnnotation> allAnnotations = polylineAnnotationManager.getAnnotations();
        if (allAnnotations == null || allAnnotations.isEmpty()) return;

        List<PolylineAnnotation> toRemove = new ArrayList<>();

        for (PolylineAnnotation annotation : allAnnotations) {
            JsonElement userDataElement = annotation.getData();
            if (userDataElement != null && userDataElement.isJsonObject()) {
                JsonObject userData = userDataElement.getAsJsonObject();
                if (userData.has("name") && userData.get("name").getAsString().equals(polygonName) &&
                        userData.has("isOutline") && userData.get("isOutline").getAsBoolean()) {
                    toRemove.add(annotation);
                }
            }
        }

        for (PolylineAnnotation annotation : toRemove) {
            polylineAnnotationManager.delete(annotation);
        }
    }

    private void addCustomMarkersTriangle(double longitude, double latitude, float droneAngle, double cameraBearing) {
        if (triangleMarker != null) {
            triangleMarkerManager.delete(triangleMarker);
            triangleMarker = null;
        }

        AnnotationPlugin annotationPlugin = getAnnotations(mapView);
        triangleMarkerManager = createPointAnnotationManager(annotationPlugin, new AnnotationConfig());

        float effectiveAngle = droneAngle - (float) cameraBearing;

        Bitmap triangleBitmap = createTriangleIcon(Color.YELLOW, spinner.getSelectedItem().toString(), effectiveAngle);
        Point locationPoint = Point.fromLngLat(longitude, latitude);
        PointAnnotationOptions options = new PointAnnotationOptions()
                .withPoint(locationPoint)
                .withIconImage(triangleBitmap)
                .withIconSize(1.0)
                .withTextSize(14.0)
                .withTextColor(Color.BLACK)
                .withIconRotate(effectiveAngle)
                .withTextHaloColor(Color.BLACK)
                .withTextHaloWidth(1.0)
                .withDraggable(pointRedact);
        triangleMarker = triangleMarkerManager.create(options);
    }
    private Bitmap createTriangleIcon(int color, String drName, float angle) {
        Paint paint = new Paint();
        paint.setColor(color);
        paint.setStyle(Paint.Style.FILL);
        paint.setAntiAlias(true);

        Bitmap bitmap = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        Path path = new Path();
        path.moveTo(100, 50);
        path.lineTo(50, 150);
        path.lineTo(100, 110);
        path.lineTo(150, 150);
        path.close();

        canvas.drawPath(path, paint);

        Paint textPaint = new Paint();
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(32.0f);
        textPaint.setAntiAlias(true);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        float x = bitmap.getWidth() / 2f;
        float y = (bitmap.getHeight() / 2f) + (textPaint.getTextSize() / 3f);
        canvas.drawText(drName, x, y, textPaint);
        return bitmap;
    }

    @Override
    protected void onStart() {
        super.onStart();
        mapView.onStart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onStop() {
        super.onStop();
        saveDataToSharedPreferences();
        saveCameraStateToSharedPreferences();
        mapView.onStop();
        if (locationManager != null && locationListener != null) {
            locationManager.removeUpdates(locationListener);
        }
    }
    @Override
    protected void onPause() {
        super.onPause();
        // Сохраняем данные при сворачивании приложения
        saveDataToSharedPreferences();
        saveCameraStateToSharedPreferences();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if(pointsData.get(5) != null){
            pointsData.get(5).clear();
        }

        saveDataToSharedPreferences();
        saveCameraStateToSharedPreferences();
        AnnotationPlugin annotationPlugin = getAnnotations(mapView);
        if (polylineAnnotationManager != null) {
            annotationPlugin.removeAnnotationManager(polylineAnnotationManager);
        }
        if (polygonAnnotationManager != null) {
            annotationPlugin.removeAnnotationManager(polygonAnnotationManager);
        }
        if (pointAnnotationManager != null) {
            annotationPlugin.removeAnnotationManager(pointAnnotationManager);
        }
        if (triangleMarkerManager != null) {
            annotationPlugin.removeAnnotationManager(triangleMarkerManager);
        }
        if (handler != null && updateMarkerRunnable != null) {
            handler.removeCallbacks(updateMarkerRunnable);
        }
        mapView.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            initLocationComponent();
            Toast.makeText(this, "Разрешение на локацию предоставлено", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Разрешение на локацию необходимо для карты", Toast.LENGTH_LONG).show();
        }
    }

    @SuppressLint("ResourceType")
    private void updateSpinnerAdapter(Map<String, String> data) {
        if (data == null || data.isEmpty()) {
            isUpdating = true;
            List<String> placeholder = new ArrayList<>();
            placeholder.add("Нет данных");
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.xml.spinner_item, placeholder) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    View view = super.getView(position, convertView, parent);
                    TextView textView = (TextView) view;
                    textView.setTextColor(Color.YELLOW);
                    return view;
                }

                @Override
                public View getDropDownView(int position, View convertView, ViewGroup parent) {
                    View view = super.getDropDownView(position, convertView, parent);
                    TextView textView = (TextView) view;
                    textView.setTextColor(Color.YELLOW);
                    return view;
                }
            };
            spinner.setAdapter(adapter);
            isUpdating = false;
            return;
        }

        if (spinner.getAdapter() != null && spinner.getAdapter().getCount() == data.size()) {
            Log.d("SpinnerDebug", "Adapter already has same data size, skipping update");
            return;
        }

        isUpdating = true;
        Log.d("SpinnerDebug", "Updating adapter with data size: " + data.size());

        List<String> allKeys = new ArrayList<>(data.keySet());
        List<String> filteredKeys = new ArrayList<>();
        for (String key : allKeys) {
            if (key != null && !key.trim().isEmpty()) {
                filteredKeys.add(key);
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.xml.spinner_item, filteredKeys) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(Color.YELLOW);
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(Color.BLACK);
                return view;
            }
        };

        adapter.setDropDownViewResource(R.xml.spinner_dropdown_item);

        spinner.setOnItemSelectedListener(null);

        spinner.setAdapter(adapter);

        if (copterIP != null && !copterIP.trim().isEmpty()) {
            int selectedIndex = -1;
            for (int i = 0; i < filteredKeys.size(); i++) {
                String key = filteredKeys.get(i);
                String value = data.get(key);
                if (value != null && value.equals(copterIP)) {
                    selectedIndex = i;
                    break;
                }
            }
            if (selectedIndex >= 0) {
                spinner.setSelection(selectedIndex);
                Log.d("SpinnerDebug", "Auto-selected copter at position: " + selectedIndex + " for IP: " + copterIP);
            } else {
                Log.d("SpinnerDebug", "No matching copter found for current IP: " + copterIP + ", staying at default (position 0)");
            }
        } else {
            Log.d("SpinnerDebug", "copterIP is null or empty, staying at default (position 0)");
        }

        spinner.setOnItemSelectedListener(spinnerListener);
        isUpdating = false;
        runOnUiThread(() -> Log.d("SpinnerDebug", "Spinner updated with " + data.size() + " copters"));
    }

    public void startListening() {
        new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket(PORTin)) {
                while (true) {
                    byte[] buffer = new byte[1024];
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);

                    int length = packet.getLength();
                    byte[] data = new byte[length];
                    System.arraycopy(buffer, 0, data, 0, length);

                    if (data.length >= 3 && data[0] == 'R' && data[1] == 'A' && data[2] == 'D') {
                        byteDataViewModel.setReceivedData(data);
                        new Handler(Looper.getMainLooper()).post(() -> {

                            if(data[7] == (byte) 0x24){
                                String senderIPLeb = packet.getAddress().getHostAddress();
                                settingsViewModel.setLebIp(senderIPLeb);
                                settingsViewModel.setPortLebIn(5600);
                                settingsViewModel.setPortLebOn(6600);
                            }
                            if(data[7] == (byte) 0x06 || data[7] == (byte) 0x03){
                                String senderIPkbk = packet.getAddress().getHostAddress();
                                settingsViewModel.setKbkIp(senderIPkbk);
                                settingsViewModel.setPortKBKin(5600);
                                settingsViewModel.setPortKBKon(6600);
                            }

                        });
                    }


                    if (data.length > 3 && data[0] == 'A' && data[1] == 'C' && data[2] == (byte) 0x35) {
                        String senderIP = packet.getAddress().getHostAddress();
                        new Handler(Looper.getMainLooper()).post(() -> processReceivedData(data, senderIP));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }


    private void saveFileToUri(Uri uri) {
        if (pointsData.get(4) != null && !pointsData.get(4).isEmpty()) {
            byte[] bytes = pointsData.get(4).get(pointsData.get(4).size()-1).getData();

            try (FileOutputStream fos = (FileOutputStream)this.getContentResolver().openOutputStream(uri)) {
                if (fos != null) {
                    fos.write(bytes);
                    Log.d("TAG", "Файл сохранён через SAF: " + uri.toString());
                    Toast.makeText(this, "Файл сохранён", Toast.LENGTH_SHORT).show();
                }
            } catch (IOException e) {
                Log.e("TAG", "Ошибка сохранения файла через SAF", e);
                Toast.makeText(this, "Ошибка сохранения файла", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openSerialPort(UsbDevice device) {
        try {
            if (serialPort != null) {
                closeSerialPort();
            }
            UsbSerialDriver driver = UsbSerialProber.getDefaultProber().probeDevice(device);
            if (driver == null) {
                appendUartText("Драйвер для устройства не найден\n");
                return;
            }
            serialPort = driver.getPorts().get(0);
            serialPort.open(usbManager.openDevice(device));
            serialPort.setParameters(115200, 8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE);
            appendUartText("Порт открыт, начинаю чтение...\n");

            systemCommandsUart = new SystemCommandsUart(serialPort);
            startListeningUSB();
            scannPort();
            checkAndExecute();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void startListeningUSB() {
        byte[] buffer = new byte[1024];
        new Thread(() -> {
            while (true) {
                try {
                    sleep(100);
                    int length = serialPort.read(buffer, 25);
                    if (length > 0) {
                        usbBuffer.write(buffer, 0, length);
                    }

                    byte[] accumulatedData = usbBuffer.toByteArray();
                    int startIndex = -1;
                    for (int i = 0; i <= accumulatedData.length - 3; i++) {
                        if (accumulatedData[i] == 'A' && accumulatedData[i+1] == 'C' && accumulatedData[i+2] == (byte) 0x35) {
                            startIndex = i;
                            break;
                        }
                    }
                    if (startIndex != -1) {
                        int messageLength = 100;
                        if (accumulatedData.length >= startIndex + messageLength) {
                            byte[] message = Arrays.copyOfRange(accumulatedData, startIndex, startIndex + messageLength);
                            if (message.length >= 3 && message[0] == 'A' && message[1] == 'C' && message[2] == (byte) 0x35) {
                                new Handler(Looper.getMainLooper()).post(() -> processReceivedData(message, "000.000.000.000"));
                            } else {
                                Log.d("TAG", "Данные null или пустые");
                            }

                            usbBuffer.reset();
                            usbBuffer.write(accumulatedData, startIndex + messageLength, accumulatedData.length - (startIndex + messageLength));
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    break;
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();
    }

    private void closeSerialPort() {
        if (readThread != null && !readThread.isInterrupted()) {
            readThread.interrupt();
        }
        if (serialPort != null) {
            try {
                serialPort.close();
                appendUartText("Порт закрыт\n");
            } catch (IOException e) {
                e.printStackTrace();
                appendUartText("Ошибка закрытия порта: " + e.getMessage() + "\n");
            }
            serialPort = null;
        }
    }

    private void appendUartText(String text) {
        Log.d("UART", text);
    }

    private void requestUsbPermission(UsbDevice device) {
        if (!usbManager.hasPermission(device)) {
            PendingIntent permissionIntent = PendingIntent.getBroadcast(
                    this,
                    0,
                    new Intent(ACTION_USB_PERMISSION),
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
            );

            usbManager.requestPermission(device, permissionIntent);
            appendUartText("Запрошено разрешение на устройство\n");
        } else {
            openSerialPort(device);
        }
    }

    private void checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            boolean fineLocationGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
            boolean coarseLocationGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

            if (!fineLocationGranted || !coarseLocationGranted) {
                ActivityCompat.requestPermissions(this,
                        new String[]{
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                        },
                        REQUEST_CODE_PERMISSIONS);
            }
        }
    }

    private void checkConnectedUsbDevices() {
        for (UsbDevice device : usbManager.getDeviceList().values()) {
            int vid = device.getVendorId();
            int pid = device.getProductId();
            appendUartText("VID = " + vid + ":  PID = " + pid + "\n");

            if (usbManager.hasPermission(device)) {
                if (serialPort == null) {
                    openSerialPort(device);
                }
            } else {
                requestUsbPermission(device);
            }
        }
    }

    @SuppressLint({"DefaultLocale", "SetTextI18n"})
    public void processReceivedData(byte[] data, String ip) {
        if (data == null || data.length < 20) {
            Log.e("processReceivedData", "Data too short: length=" + (data == null ? "null" : data.length));
            return;
        }

        int startIndex = 0;
        int endIndex = data.length - 3;
        int length = endIndex - startIndex + 1;

        if (length <= 0) {
            Log.e("processReceivedData", "Invalid length calculated: " + length);
            return;
        }

        btn1.setVisibility(VISIBLE);
        btn2.setVisibility(VISIBLE);
        btn3.setVisibility(VISIBLE);
        nSputnic.setVisibility(VISIBLE);
        deltaAnglOk.setVisibility(GONE);
        deltaAngl.setVisibility(GONE);
        btnSD.setVisibility(VISIBLE);
        byte[] destination = new byte[length];
        System.arraycopy(data, startIndex, destination, 0, length);

        if (!copterToIP.containsKey(format("%d", bytesToUShort(destination, 7)))) {

            copterToIP.values().removeIf(value -> value.equals(bytesToUShort(destination, 7)));
            copterToIP.put(format("%d", bytesToUShort(destination, 7)), ip);
            telemetryStorages.put(format("%d", bytesToUShort(data, 7)), new TelemetryStorage());
            telemetryStorages.get(format("%d", bytesToUShort(data, 7))).initializeParameters();
            runOnUiThread(() -> updateSpinnerAdapter(copterToIP));
        }

        byteModel.setByteArray(destination);  // Синхронно, в основном потоке

        if (destination[18] == 0x01 && destination[17] == 0x02){
            if (destination[19] == 0x00){
                byte[] trimmedArray = Arrays.copyOfRange(destination, 24, destination.length);
                preset1(trimmedArray, format("%d", bytesToUShort(data, 7)));
            } else if (destination[19] == 0x01){
                byte[] trimmedArray = Arrays.copyOfRange(destination, 24, destination.length);
                preset2(trimmedArray, format("%d", bytesToUShort(data, 7)));
            } else if (destination[19] == 0x02){
                byte[] trimmedArray = Arrays.copyOfRange(destination, 24, destination.length);
                preset3(trimmedArray, format("%d", bytesToUShort(data, 7)));
            } else if (destination[19] == 0x03){
                byte[] trimmedArray = Arrays.copyOfRange(destination, 24, destination.length);
                preset4(trimmedArray, format("%d", bytesToUShort(data, 7)));
            } else if (destination[19] == 0x04){
                byte[] trimmedArray = Arrays.copyOfRange(destination, 24, destination.length);
                preset5(trimmedArray, format("%d", bytesToUShort(data, 7)));
            }
            telemetryStorages.get(format("%d", bytesToUShort(data, 7))).printActiveParameters();
            Executors.newSingleThreadExecutor().execute(() -> {
                try {
                    sleep(150);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                systemCommands.CMD_TELEM_ENABLE(ip, PORTout, 31);
            });
        }

        if (telemetryStorages.containsKey(format("%d", bytesToUShort(data, 7)))) {
            String copter = format("%d", bytesToUShort(data, 7));
            if (destination[18] == 0x01 && destination[17] == 0x03 && !Objects.requireNonNull(telemetryStorages.get(copter).getActiveParameters().isEmpty()) && copter.equals(spinner.getSelectedItem().toString())) {


                if (destination[19] == 0x00){
                    int numberByte = 20;
                    String vel = "y";
                    telemetryStorages.get(copter).getActiveParameters().get(0).getValue4();
                    for (int i =0; i < telemetryStorages.get(copter).getActiveParameters().size(); i++){
                        if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue4().contains("1")){
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("double") && destination.length >= numberByte + 8){
                                vel = String.format(java.lang.String.valueOf(bytesToDouble(destination, numberByte)));
                                numberByte += 8;
                                newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("float") && destination.length >= numberByte + 4){
                                vel = String.format(java.lang.String.valueOf(bytesToFloat(destination, numberByte)));
                                numberByte += 4;
                                newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u8") && destination.length >= numberByte + 1){
                                vel = String.valueOf(bytesToU8(destination, numberByte));
                                numberByte += 1;
                                newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s8") && destination.length >= numberByte + 1){
                                vel = String.valueOf(bytesToS8(destination, numberByte));
                                numberByte += 1;
                                newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u16") && destination.length >= numberByte + 2){
                                vel = String.valueOf(bytesToUShort(destination, numberByte));
                                numberByte += 2;
                                newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s16") && destination.length >= numberByte + 2){
                                vel = String.valueOf(bytesToShort(destination, numberByte));
                                numberByte += 2;
                                newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u32") && destination.length >= numberByte + 4){
                                vel = String.valueOf(bytesToUInt(destination, numberByte));
                                numberByte += 4;
                                newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s32") && destination.length >= numberByte + 4){
                                vel = String.valueOf(bytesToInt(destination, numberByte));
                                numberByte += 4;
                                newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }
                            telemetryStorages.get(copter).getActiveParameters().get(i).getId();

                        }

                    }

                }

                if (destination[19] == 0x01){
                    int numberByte = 20;
                    String vel = "y";
                    telemetryStorages.get(copter).getActiveParameters().get(0).getValue4();
                    for (int i =0; i < telemetryStorages.get(copter).getActiveParameters().size(); i++){
                        if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue4().contains("2")){
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("double") && destination.length >= numberByte + 8){
                                vel = String.format(java.lang.String.valueOf(bytesToDouble(destination, numberByte)));
                                numberByte += 8;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("float") && destination.length >= numberByte + 4){
                                vel = String.format(java.lang.String.valueOf(bytesToFloat(destination, numberByte)));
                                numberByte += 4;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u8") && destination.length >= numberByte + 1){
                                vel = String.valueOf(bytesToU8(destination, numberByte));
                                numberByte += 1;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s8") && destination.length >= numberByte + 1){
                                vel = String.valueOf(bytesToS8(destination, numberByte));
                                numberByte += 1;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u16") && destination.length >= numberByte + 2){
                                vel = String.valueOf(bytesToUShort(destination, numberByte));
                                numberByte += 2;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s16") && destination.length >= numberByte + 2){
                                vel = String.valueOf(bytesToShort(destination, numberByte));
                                numberByte += 2;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u32") && destination.length >= numberByte + 4){
                                vel = String.valueOf(bytesToUInt(destination, numberByte));
                                numberByte += 4;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s32") && destination.length >= numberByte + 4){
                                vel = String.valueOf(bytesToInt(destination, numberByte));
                                numberByte += 4;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }
                        }

                    }

                }

                if (destination[19] == 0x02){
                    String vel = "y";
                    int numberByte = 20;
                    for (int i =0; i < telemetryStorages.get(copter).getActiveParameters().size(); i++) {
                        if (telemetryStorages.get(copter).getActiveParameters().get(i).getValue4().contains("3")){
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("double") && destination.length >= numberByte + 8){
                                vel = String.format(java.lang.String.valueOf(bytesToDouble(destination, numberByte)));
                                numberByte += 8;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("float") && destination.length >= numberByte + 4){
                                vel = String.format(java.lang.String.valueOf(bytesToFloat(destination, numberByte)));
                                numberByte += 4;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u8") && destination.length >= numberByte + 1){
                                vel = String.valueOf(bytesToU8(destination, numberByte));
                                numberByte += 1;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s8") && destination.length >= numberByte + 1){
                                vel = String.valueOf(bytesToS8(destination, numberByte));
                                numberByte += 1;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u16") && destination.length >= numberByte + 2){
                                vel = String.valueOf(bytesToUShort(destination, numberByte));
                                numberByte += 2;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s16") && destination.length >= numberByte + 2){
                                vel = String.valueOf(bytesToShort(destination, numberByte));
                                numberByte += 2;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u32") && destination.length >= numberByte + 4){
                                vel = String.valueOf(bytesToUInt(destination, numberByte));
                                numberByte += 4;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s32") && destination.length >= numberByte + 4){
                                vel = String.valueOf(bytesToInt(destination, numberByte));
                                numberByte += 4;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }

                        }
                    }

                }

                if (destination[19] == 0x03){
                    String vel = "y";
                    int numberByte = 20;
                    telemetryStorages.get(copter).getActiveParameters().get(0).getValue4();
                    for (int i =0; i < telemetryStorages.get(copter).getActiveParameters().size(); i++) {
                        if (telemetryStorages.get(copter).getActiveParameters().get(i).getValue4().contains("4")) {
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("double") && destination.length >= numberByte + 8){
                                vel = String.format(java.lang.String.valueOf(bytesToDouble(destination, numberByte)));
                                numberByte += 8;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("float") && destination.length >= numberByte + 4 ){
                                vel = String.format(java.lang.String.valueOf(bytesToFloat(destination, numberByte)));
                                numberByte += 4;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u8") && destination.length >= numberByte + 1){
                                vel = String.valueOf(bytesToU8(destination, numberByte));
                                numberByte += 1;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s8") && destination.length >= numberByte + 1){
                                vel = String.valueOf(bytesToS8(destination, numberByte));
                                numberByte += 1;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u16") && destination.length >= numberByte + 2){
                                vel = String.valueOf(bytesToUShort(destination, numberByte));
                                numberByte += 2;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s16") && destination.length >= numberByte + 2){
                                vel = String.valueOf(bytesToShort(destination, numberByte));
                                numberByte += 2;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u32") && destination.length >= numberByte + 4){
                                vel = String.valueOf(bytesToUInt(destination, numberByte));
                                numberByte += 4;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s32") && destination.length >= numberByte + 4){
                                vel = String.valueOf(bytesToInt(destination, numberByte));
                                numberByte += 4;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }
                        }
                    }
                }

                if (destination[19] == 0x04){
                    String vel = "y";
                    int numberByte = 20;
                    telemetryStorages.get(copter).getActiveParameters().get(0).getValue4();
                    for (int i =0; i < telemetryStorages.get(copter).getActiveParameters().size(); i++) {
                        if (telemetryStorages.get(copter).getActiveParameters().get(i).getValue4().contains("5")) {
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("double") && destination.length >= numberByte + 8){
                                vel = String.format(java.lang.String.valueOf(bytesToDouble(destination, numberByte)));
                                numberByte += 8;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("float") && destination.length >= numberByte+3){
                                vel = String.format(java.lang.String.valueOf(bytesToFloat(destination, numberByte)));
                                numberByte += 4;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u8") && destination.length >= numberByte){
                                vel = String.valueOf(bytesToU8(destination, numberByte));
                                numberByte += 1;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s8") && destination.length >= numberByte){
                                vel = String.valueOf(bytesToS8(destination, numberByte));
                                numberByte += 1;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u16") && destination.length >= numberByte + 1){
                                vel = String.valueOf(bytesToUShort(destination, numberByte));
                                numberByte += 2;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s16") && destination.length >= numberByte + 1){
                                vel = String.valueOf(bytesToShort(destination, numberByte));
                                numberByte += 2;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("u32") && destination.length >= numberByte + 3){
                                vel = String.valueOf(bytesToUInt(destination, numberByte));
                                numberByte += 4;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }else
                            if(telemetryStorages.get(copter).getActiveParameters().get(i).getValue2().equals("s32") && destination.length >= numberByte + 3){
                                vel = String.valueOf(bytesToInt(destination, numberByte));
                                numberByte += 4;newStrings.set(telemetryStorages.get(copter).getActiveParameters().get(i).getId(), vel);
                            }
                        }
                    }
                }

                runOnUiThread(() -> {
                    u.setText("U=" + formatToTwoDecimals(newStrings.get(0)));
                    distanse.setText("L=" + formatToTwoDecimals(newStrings.get(86)));
                    h.setText("H=" + formatToTwoDecimals(newStrings.get(47)) + "/" + formatToTwoDecimals(newStrings.get(50)));
                    azimut.setText("Курс=" + formatToTwoDecimals(newStrings.get(38)));

                    if ( gpsStat == true){
                        nSputnic.setText("GPS=" + newStrings.get(93) + "/" + formatToTwoDecimals(newStrings.get(70)));
                        nSputnic.setTextColor(Color.YELLOW);
                    }
                    if ( gpsStat == false) {
                        nSputnic.setTextColor(Color.parseColor("#00BFFF"));
                        nSputnic.setText("GPS отключен");

                    }
                //    nSputnic.setText("GPS=" + newStrings.get(93) + "/" + formatToTwoDecimals(newStrings.get(70)));

                    if (newStrings.get(11) != null && newStrings.get(12) != null) {
                        try {
                            float pitch = Float.parseFloat(newStrings.get(11));
                            float roll = Float.parseFloat(newStrings.get(12));
                            if (attitudeView != null) {
                                attitudeView.setAttitude(-pitch, roll);
                                attitudeView.setVisibility(VISIBLE);
                            }
                        } catch (NumberFormatException e) {
                            Log.e("UI_UPDATE", "Ошибка парсинга pitch/roll: " + e.getMessage());
                        }
                    }

                    if (newStrings.get(15) != null && newStrings.get(16) != null) {
                        List<String> decodeSystemStateFlags = Collections.singletonList(DroneTelemetryDecoder.decodeSystemStateFlags(Integer.parseInt(newStrings.get(15))));
                        long uint32Value = Long.parseLong(newStrings.get(16));
                        List<String> decodeSystemFlags = Collections.singletonList(DroneTelemetryDecoder.decodeSystemFlags((int) uint32Value));

                        for (String flag : decodeSystemStateFlags) {
                            if (flag.contains("DISARMED")) {
                                btn2Flag = false;
                                btn2.setImageResource(R.mipmap.a33);
                                btn2.setBackgroundResource(R.drawable.button_border_green);
                            } else {
                                btn2Flag = true;
                                btn2.setImageResource(R.mipmap.a35);
                                btn2.setBackgroundResource(R.drawable.button_border_green);
                            }
                        }
                        controlFragmentViewModel.setStrings(decodeSystemFlags);
                        for (String flag : decodeSystemFlags) {

                            if (flag.contains("SD_CARD_WORKED")) {
                                btnSD.setBackgroundResource(R.mipmap.a63);
                                // Сделать некликабельной
                                btnSD.setClickable(false);
                            } else {
                                btnSD.setClickable(true);
                                btnSD.setBackgroundResource(R.mipmap.a62);
                            }
                            if (!flag.contains("GPS_USE")) {
                                nSputnic.setTextColor(Color.parseColor("#00BFFF"));
                            }//else nSputnic.setTextColor(Color.YELLOW);
                        }
                    }
                });
            }
        }

        updateMarkerRunnable = new Runnable() {
            @Override
            public void run() {
                String selectedCopter = spinner.getSelectedItem() != null ? spinner.getSelectedItem().toString() : "";
                if (mapboxMap != null && newStrings.get(67) != null && newStrings.get(68) != null && newStrings.get(38) != null) {
                    double bearing = mapboxMap.getCameraState().getBearing();
                    double lonVal = Double.parseDouble(newStrings.get(67));
                    double latVal = Double.parseDouble(newStrings.get(68));
                    float angVal = Float.parseFloat(newStrings.get(38));
                    addCustomMarkersTriangle(lonVal, latVal, angVal, bearing);
                }
                handler.postDelayed(this, 1000);
            }
        };
    }

    private void checkAndExecute() {
        Executors.newSingleThreadExecutor().execute(() -> {
            if(copterIP.equals("000.000.000.000")){
                systemCommandsUart.CMD_CONFIG_GET_PARAMS_VALUE((short)1412, (short)1);
            }else
                systemCommands.CMD_CONFIG_GET_PARAMS_VALUE(copterIP, 6600, (short)1412, (short)1);
        });
        byteModel = new ViewModelProvider(this).get(ByteModel.class);
        // Наблюдаем за изменениями массива байтов
        byteModel.getByteArrayLiveData().observe(this, bytes -> {
            // Обработка обновленного массива байтов

            if (bytes != null && bytes[17] == 0x21 && bytes[18] == 0x01) {
                if (bytes[19] == -124 && bytes[20] == 5 && bytes[25] == -128 && bytes[26] == 63) {
                    gpsStat = true;
                } else if (bytes[19] == -124 && bytes[20] == 5 && bytes[25] == 0 && bytes[26] == 0) {
                    gpsStat = false;
                }
            }
        });

    }
    private void vibrate() {
        Vibrator vibrator = (Vibrator) this.getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                VibrationEffect effect = VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE);
                vibrator.vibrate(effect);
            } else {
                vibrator.vibrate(300);
            }
        }
    }

    byte[] allBytes;

    private void handleBinFile(Uri uri) {
        try (InputStream inputStream = this.getContentResolver().openInputStream(uri)) {
            if (inputStream == null) {
                Toast.makeText(this, "Не удалось открыть .bin файл", Toast.LENGTH_SHORT).show();
                return;
            }

            allBytes = readAllBytes(inputStream);
            String fileName = queryFileName(uri);
            performParsing(allBytes, fileName);
            Toast.makeText(this, ".bin файл успешно прочитан и преобразован в CSV (см. логи)", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Ошибка при чтении .bin файла", Toast.LENGTH_SHORT).show();
        }
    }

    private byte[] readAllBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[4096];
        int nRead;
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }

    private void performParsing(byte[] data, String fileName) {
        final int BLOCK_SIZE = 79;
        if (data.length % BLOCK_SIZE != 0) {
            throw new IllegalArgumentException("Длина массива должна быть кратна 79");
        }
        List<PointData> missionList = pointsData.computeIfAbsent(4, k -> new ArrayList<>());
        ByteBuffer buffer = ByteBuffer.wrap(data);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        PointData newMission = new PointData(currentMissionName, 4, data);
        // missionList.add(newMission);
        pointsData.get(4).add(new PointData(fileName, 4, data));
        drawPZ(pointsData);
        disableCenterConnection();
    }

    private String queryFileName(Uri uri) {
        String result = null;
        try (Cursor cursor = this.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) {
                    result = cursor.getString(index);
                }
            }
        }
        if (result == null) {
            result = uri.getLastPathSegment();
        }
        return result;
    }

    private String formatToTwoDecimals(String input) {
        if (input == null) {
            return "";
        }
        try {
            float value = Float.parseFloat(input);
            return format("%.1f", value);
        } catch (NumberFormatException e) {
            return input;
        }
    }

    public void scannIP() {
        new Thread(() -> {
            String subnet = "192.168.1.255";
            String subnet4 = "192.168.4.255";
            int port = 6600;

            systemCommands = new SystemCommands();

            String ip = subnet;
            final String currentIp = ip;
            Executors.newSingleThreadExecutor().execute(() -> {
                try {
                    sleep(2000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }

                systemCommands.CMD_TELEM_DISABLE(currentIp, port);
                try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                systemCommands.CMD_GET_DEVICE_INFO(currentIp, port);
                try { sleep(1000); } catch (InterruptedException e) { throw new RuntimeException(e); }

                for (int i = 0; i <= 4; i++) {
                    systemCommands.CMD_FC_TELEM_READ_CONFIG(currentIp, port, i);
                    try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                }
                try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                systemCommands.CMD_CONFIG_GET_PARAMS_VALUE(currentIp, port, (short)1412, (short)1);
                try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                systemCommands.CMD_NAV_GET_WP_COUNT(currentIp, port);
                try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                systemCommands.CMD_TELEM_ENABLE(currentIp, port,31);
            });

            ip = subnet4;
            final String currentIp2 = ip;
            Executors.newSingleThreadExecutor().execute(() -> {
                try {
                    sleep(2000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }

                systemCommands.CMD_TELEM_DISABLE(currentIp2, port);
                try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                systemCommands.CMD_GET_DEVICE_INFO(currentIp2, port);
                try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                for (int i = 0; i <= 4; i++) {
                    systemCommands.CMD_FC_TELEM_READ_CONFIG(currentIp2, port, i);
                    try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                }
                try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                systemCommands.CMD_CONFIG_GET_PARAMS_VALUE(currentIp2, port, (short)1412, (short)1);
                try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                systemCommands.CMD_NAV_CLEAR_WP(currentIp2, port);
                systemCommands.CMD_CONFIG_GET_PARAMS_VALUE(currentIp2, port, (short)1412, (short)1);
                try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                systemCommands.CMD_NAV_GET_WP_COUNT(currentIp2, port);
                try { sleep(150); } catch (InterruptedException e) { throw new RuntimeException(e); }
                systemCommands.CMD_TELEM_ENABLE(currentIp2, port,31);
            });
        }).start();
    }

    public void scannPort() {
        new Thread(() -> {
            systemCommandsUart = new SystemCommandsUart(serialPort);
            if (serialPort != null){
                Executors.newSingleThreadExecutor().execute(() -> {
                    try { sleep(2000); } catch (InterruptedException e) {throw new RuntimeException(e);}
                    systemCommandsUart.CMD_TELEM_DISABLE();
                    try { sleep(350); } catch (InterruptedException e) {throw new RuntimeException(e);}
                    systemCommandsUart.CMD_GET_DEVICE_INFO();
                    try { sleep(150); } catch (InterruptedException e) {throw new RuntimeException(e);}
                    systemCommandsUart.CMD_FC_TELEM_READ_CONFIG(0);
                    try { sleep(250); } catch (InterruptedException e) {throw new RuntimeException(e);}
                    systemCommandsUart.CMD_FC_TELEM_READ_CONFIG(1);
                    try { sleep(150); } catch (InterruptedException e) {throw new RuntimeException(e);}
                    systemCommandsUart.CMD_FC_TELEM_READ_CONFIG(2);
                    try { sleep(150); } catch (InterruptedException e) {throw new RuntimeException(e);}
                    systemCommandsUart.CMD_FC_TELEM_READ_CONFIG(3);
                    try { sleep(150); } catch (InterruptedException e) {throw new RuntimeException(e);}
                    systemCommandsUart.CMD_FC_TELEM_READ_CONFIG(4);
                    try { sleep(550); } catch (InterruptedException e) {throw new RuntimeException(e);}
                    systemCommandsUart.CMD_CONFIG_GET_PARAMS_VALUE((short)1412, (short)1);
                    try { sleep(50); } catch (InterruptedException e) { throw new RuntimeException(e); }
                    systemCommandsUart.CMD_NAV_GET_WP_COUNT();
                    try { sleep(550); } catch (InterruptedException e) {throw new RuntimeException(e);}
                    systemCommandsUart.CMD_TELEM_ENABLE(31);

                });
            }
        }).start();
    }

    public String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(b & 0xFF);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString().toUpperCase();
    }

    private float bytesToFloat(byte[] src, int index) {
        ByteBuffer buffer = ByteBuffer.wrap(src, index, 4).order(ByteOrder.LITTLE_ENDIAN);
        return buffer.getFloat();
    }

    private double bytesToDouble(byte[] src, int index) {
        ByteBuffer buffer = ByteBuffer.wrap(src, index, 8).order(ByteOrder.LITTLE_ENDIAN);
        return buffer.getDouble();
    }

    public int bytesToUShort(byte[] bytes, int index) {
        return ((bytes[index + 1] & 0xFF) << 8) |
                (bytes[index] & 0xFF);
    }

    public short bytesToShort(byte[] bytes, int index) {
        return (short)(((bytes[index+1] & 0xFF) << 8) |
                (bytes[index] & 0xFF));
    }

    public long bytesToUInt(byte[] bytes, int index) {
        return ((long)(bytes[index + 3] & 0xFF) << 24) |
                ((long)(bytes[index + 2] & 0xFF) << 16) |
                ((long)(bytes[index + 1] & 0xFF) << 8) |
                ((long)(bytes[index] & 0xFF));
    }

    public static int bytesToInt(byte[] bytes, int index) {
        return ((bytes[index + 3] & 0xFF) << 24) |
                ((bytes[index + 2] & 0xFF) << 16) |
                ((bytes[index + 1] & 0xFF) << 8) |
                (bytes[index] & 0xFF);
    }

    public static int bytesToU8(byte[] bytes, int index) {
        return bytes[index] & 0xFF;
    }

    public static byte bytesToS8(byte[] bytes, int index) {
        return bytes[index];
    }

    public void preset1(byte[] destination, String copter){
        decodeBitmask1(destination, copter);
    }

    public void preset2(byte[] destination, String copter){
        decodeBitmask2(destination, copter);
    }

    public void preset3(byte[] destination, String copter){
        decodeBitmask3(destination, copter);
    }

    public void preset4(byte[] destination, String copter){
        decodeBitmask4(destination, copter);
    }

    public void preset5(byte[] destination, String copter){
        decodeBitmask5(destination, copter);
    }

    private void decodeBitmask1(byte[] bytesArray, String copter) {
        int index = 0;
        for (byte byteValue : bytesArray) {
            for (int bit = 0; bit < 8; bit++) {
                boolean isActiv = false;
                if ((byteValue & (1 << bit)) != 0) {
                    isActiv = true;
                    telemetryStorages.get(copter).updateParameter(index, isActiv, "0","1");
                }
                index++;
            }
        }
    }

    private void decodeBitmask2(byte[] bytesArray, String copter) {
        int index = 0;
        for (byte byteValue : bytesArray) {
            for (int bit = 0; bit < 8; bit++) {
                boolean isActiv = false;
                if ((byteValue & (1 << bit)) != 0) {
                    isActiv = true;
                    telemetryStorages.get(copter).updateParameter(index, isActiv, "0", "2");
                }
                index++;
            }
        }
    }

    private void decodeBitmask3(byte[] bytesArray, String copter) {
        int index = 0;
        for (byte byteValue : bytesArray) {
            for (int bit = 0; bit < 8; bit++) {
                boolean isActiv = false;
                if ((byteValue & (1 << bit)) != 0) {
                    isActiv = true;
                    telemetryStorages.get(copter).updateParameter(index, isActiv, "0", "3");
                }
                index++;
            }
        }
    }

    private void decodeBitmask4(byte[] bytesArray, String copter) {
        int index = 0;
        for (byte byteValue : bytesArray) {
            for (int bit = 0; bit < 8; bit++) {
                boolean isActiv = false;
                if ((byteValue & (1 << bit)) != 0) {
                    isActiv = true;
                    telemetryStorages.get(copter).updateParameter(index, isActiv, "0", "4");
                }
                index++;
            }
        }
    }

    private void decodeBitmask5(byte[] bytesArray, String copter) {
        int index = 0;
        for (byte byteValue : bytesArray) {
            for (int bit = 0; bit < 8; bit++) {
                boolean isActiv = false;
                if ((byteValue & (1 << bit)) != 0) {
                    isActiv = true;
                    telemetryStorages.get(copter).updateParameter(index, isActiv, "0","5");
                }
                index++;
            }
        }
    }

    private void handleNavigationItemSelected(@NonNull MenuItem item) {
        String tag = null;
        Fragment fragment = null;
        int id = item.getItemId();
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();

        if (id == R.id.nav_kbk) {
            tag = "kbk_tag";
            fragment = fm.findFragmentByTag(tag);
            if (fragment == null) {
                fragment = new KBK_Fragment();
                ft.add(R.id.fragment_container, fragment, tag);
            } else {
                ft.show(fragment);
            }
        }if (id == R.id.nav_video) {
            tag = "VideoFragment";
            fragment = fm.findFragmentByTag(tag);
            if (fragment == null) {
                fragment = new VideoFragment();
                ft.add(R.id.fragment_container, fragment, tag);
            } else {
                ft.show(fragment);
            }
        }



        if (id == R.id.nav_wifi) {
            tag = "wifi_tag";
            fragment = fm.findFragmentByTag(tag);
            if (fragment == null) {
                fragment = new WifiFragment();
                ft.add(R.id.fragment_container, fragment, tag);
            } else {
                ft.show(fragment);
            }
        }

        if (id == R.id.nav_gbl) {
            tag = "gbl_tag";
            fragment = fm.findFragmentByTag(tag);
            if (fragment == null) {
                fragment = new GblFragment();
                ft.add(R.id.fragment_container, fragment, tag);
            } else {
                ft.show(fragment);
            }
        }

        if (id == R.id.nav_map) {
            tag = "map_tag";
            fragment = fm.findFragmentByTag(tag);
            if (fragment == null) {
                fragment = new MapDouwnladFragment();
                ft.add(R.id.fragment_container, fragment, tag);
            } else {
                ft.show(fragment);
            }
        }
        ft.commit();
    }

    private static final int REQUEST_CODE_OVERLAY_PERMISSION = 1234;

    String numCop="";

    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    private static final String ACTION_UPDATE_DATA = "com.torhristis.astacopter.ACTION_UPDATE_DATA";
    private static final String EXTRA_DATA = "extra_data";


    // Парсинг координат из строки KML
    private void parseCoordinates(String coordinatesText, List<Point> points) {
        if (coordinatesText == null || coordinatesText.isEmpty()) {
            Log.d("KMLParser", "Coordinates text is empty or null");
            return;
        }

        Log.d("KMLParser", "Raw coordinates: " + coordinatesText);

        // Очищаем от лишних пробелов и переносов строк
        coordinatesText = coordinatesText.trim();

        // Разделяем координаты по пробелам, запятым или новой строке
        // KML формат может содержать координаты как "lon,lat,alt lon,lat,alt" или "lon,lat,alt\nlon,lat,alt"
        String[] coordinatePairs = coordinatesText.split("\\s+"); // Разделяем по любому whitespace

        Log.d("KMLParser", "Found " + coordinatePairs.length + " coordinate pairs");

        int parsedCount = 0;
        for (String pair : coordinatePairs) {
            pair = pair.trim();
            if (pair.isEmpty()) {
                continue;
            }

            Log.d("KMLParser", "Processing pair: '" + pair + "'");

            // Удаляем возможные лишние запятые в начале/конце
            pair = pair.replaceAll("^,+|,+$", "");

            String[] parts = pair.split(",");

            if (parts.length >= 2) {
                try {
                    // KML формат: долгота, широта, высота (опционально)
                    double lon = Double.parseDouble(parts[0].trim());
                    double lat = Double.parseDouble(parts[1].trim());

                    Point point = Point.fromLngLat(lon, lat);
                    points.add(point);
                    parsedCount++;

                    Log.d("KMLParser", "Parsed point: " + lat + ", " + lon);
                } catch (NumberFormatException e) {
                    Log.e("KMLParser", "Invalid coordinate format: " + pair + ", error: " + e.getMessage());
                    // Попробуем альтернативный формат с точкой с запятой
                    if (pair.contains(";")) {
                        String[] altParts = pair.split(";");
                        if (altParts.length >= 2) {
                            try {
                                double lon = Double.parseDouble(altParts[0].trim());
                                double lat = Double.parseDouble(altParts[1].trim());
                                points.add(Point.fromLngLat(lon, lat));
                                parsedCount++;
                            } catch (NumberFormatException e2) {
                                Log.e("KMLParser", "Failed to parse with semicolon: " + pair);
                            }
                        }
                    }
                }
            } else {
                Log.e("KMLParser", "Invalid coordinate pair (less than 2 parts): " + pair);
            }
        }

        Log.d("KMLParser", "Successfully parsed " + parsedCount + " points from " + coordinatePairs.length + " pairs");
    }

    private byte[] convertPointsToBytes(List<Point> points, int kmlType) {
        if (points == null || points.isEmpty()) {
            return new byte[0];
        }

        // Определяем размер точки в зависимости от типа
        int pointSize;
        if (kmlType == 4) {
            pointSize = 79; // Для миссий
        } else {
            pointSize = 16; // Для точек, линий, полигонов
        }

        ByteBuffer buffer = ByteBuffer.allocate(points.size() * pointSize);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        for (int i = 0; i < points.size(); i++) {
            Point point = points.get(i);

            if (kmlType == 4) {
                // Для миссий нужно заполнить 79 байт
                buffer.putDouble(point.latitude());   // 0-7: широта
                buffer.putDouble(point.longitude());  // 8-15: долгота
                // Остальные 63 байта нужно заполнить нулями или другими данными
                for (int j = 16; j < 79; j++) {
                    buffer.put((byte) 0);
                }
            } else {
                // Для обычных точек
                buffer.putDouble(point.latitude());   // Широта
                buffer.putDouble(point.longitude());  // Долгота
            }
        }

        return buffer.array();
    }
    private String escapeXml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
    private void handleSelectedFile(Uri uri) {
        if (uri == null) {
            Toast.makeText(this, "Ошибка: URI файла пуст", Toast.LENGTH_SHORT).show();
            return;
        }

        String fileName = queryFileName(uri);
        Log.d(TAG, "Selected file name: " + fileName + ", URI: " + uri.toString());

        if (fileName != null) {
            runOnUiThread(() -> Toast.makeText(this, "Выбран файл: " + fileName, Toast.LENGTH_SHORT).show());

            String lowerName = fileName.toLowerCase(Locale.ROOT);

            // Определяем тип файла по расширению
            if (lowerName.endsWith(".bin")) {
                Log.d(TAG, "Processing as BIN file");
                handleBinFile(uri);
            } else if (lowerName.endsWith(".kml") || lowerName.endsWith(".kmz")) {
                Log.d(TAG, "Processing as KML/KMZ file");
                handleKmlFile(uri);
            } else {
                // Пробуем определить тип по содержимому или MIME-типу
                String mimeType = getContentResolver().getType(uri);
                Log.d(TAG, "MIME type: " + mimeType);

                if (mimeType != null) {
                    if (mimeType.equals("application/vnd.google-earth.kml+xml") ||
                            mimeType.equals("application/vnd.google-earth.kmz") ||
                            mimeType.contains("xml")) {
                        Log.d(TAG, "Processing as KML by MIME type");
                        handleKmlFile(uri);
                    } else if (mimeType.equals("application/octet-stream")) {
                        // Может быть как BIN, так и KMZ
                        Log.d(TAG, "Processing as BIN (octet-stream)");
                        handleBinFile(uri);
                    } else {
                        runOnUiThread(() -> Toast.makeText(this,
                                "Неподдерживаемый тип файла: " + mimeType,
                                Toast.LENGTH_SHORT).show());
                    }
                } else {
                    // Если не можем определить MIME-тип, пробуем оба варианта
                    Log.d(TAG, "Unknown MIME type, trying both formats");
                    try {
                        handleBinFile(uri);
                    } catch (Exception e1) {
                        Log.d(TAG, "Not a BIN file, trying KML");
                        try {
                            handleKmlFile(uri);
                        } catch (Exception e2) {
                            runOnUiThread(() -> Toast.makeText(this,
                                    "Не удалось определить формат файла",
                                    Toast.LENGTH_SHORT).show());
                        }
                    }
                }
            }
        } else {
            runOnUiThread(() -> Toast.makeText(this, "Не удалось определить имя файла", Toast.LENGTH_SHORT).show());
        }
    }

    private void openFilePicker() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Выберите тип загрузки");

        String[] options = {"Файл (.bin, .kml, .kmz)", "Папка с TIF картой"};

        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                // Выбор файла - ЭТО УЖЕ РАБОТАЕТ
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                        "application/octet-stream",
                        "application/vnd.google-earth.kml+xml",
                        "application/vnd.google-earth.kmz"
                });
                openDocumentLauncher.launch(intent);
            } else {
                // Выбор папки с TIF - НОВЫЙ КОД
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                openDocumentLauncher.launch(intent);
            }
        });

        builder.show();
    }

    private void debugPointsData() {
        Log.d("PointsDataDebug", "=== Текущее состояние pointsData ===");

        // Проверяем все типы от 1 до 5
        for (int type = 1; type <= 5; type++) {
            List<PointData> list = pointsData.get(type);
            if (list != null && !list.isEmpty()) {
                Log.d("PointsDataDebug", "Тип " + type + " (" + list.size() + " объектов):");

                for (int i = 0; i < list.size(); i++) {
                    PointData pd = list.get(i);
                    Log.d("PointsDataDebug", "  [" + i + "] " + pd.getName() +
                            " - байт: " + pd.getData().length +
                            ", точек: " + pd.getPointsCount());

                    // Для точек типа 1 покажем координаты
                    if (type == 1) {
                        List<Point> points = pd.getPointsList();
                        if (!points.isEmpty()) {
                            Point p = points.get(0);
                            Log.d("PointsDataDebug", "    Координаты: lat=" + p.latitude() + ", lon=" + p.longitude());
                        }
                    }
                }
            } else {
                Log.d("PointsDataDebug", "Тип " + type + ": пусто");
            }
        }
    }
    private List<PointData> parseKmlFile(InputStream inputStream, String fileName) {
        List<PointData> result = new ArrayList<>();
        Log.d("KMLParser", "Starting KML parsing for file: " + fileName);

        try {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(inputStream, "UTF-8");

            int eventType = parser.getEventType();
            String currentName = "";
            int currentType = -1; // Используем стандартные типы: 1, 2, 3
            List<Point> currentPoints = new ArrayList<>();
            boolean insidePlacemark = false;
            boolean insidePolygon = false;
            boolean insideLineString = false;
            boolean insidePoint = false;
            boolean insideLinearRing = false;
            boolean insideCoordinates = false;
            StringBuilder coordinatesBuilder = new StringBuilder();
            int placemarkCount = 0;

            while (eventType != XmlPullParser.END_DOCUMENT) {
                String tagName = parser.getName();

                switch (eventType) {
                    case XmlPullParser.START_TAG:
                        if ("Placemark".equalsIgnoreCase(tagName)) {
                            insidePlacemark = true;
                            currentName = "";
                            currentPoints.clear();
                            currentType = -1;
                            placemarkCount++;
                            Log.d("KMLParser", "Found Placemark #" + placemarkCount);
                        } else if ("name".equalsIgnoreCase(tagName) && insidePlacemark) {
                            currentName = parser.nextText();
                            Log.d("KMLParser", "Placemark name: " + currentName);
                        } else if ("Point".equalsIgnoreCase(tagName) && insidePlacemark) {
                            insidePoint = true;
                            currentType = 1; // Точка = тип 1
                            Log.d("KMLParser", "Found Point -> Type 1");
                        } else if ("LineString".equalsIgnoreCase(tagName) && insidePlacemark) {
                            insideLineString = true;
                            currentType = 2; // Линия = тип 2
                        } else if ("Polygon".equalsIgnoreCase(tagName) && insidePlacemark) {
                            insidePolygon = true;
                            currentType = 3; // Полигон = тип 3
                        } else if ("LinearRing".equalsIgnoreCase(tagName) && insidePlacemark) {
                            // LinearRing обрабатываем как полигон
                            insideLinearRing = true;
                            currentType = 3; // LinearRing = тоже тип 3 (полигон)
                            Log.d("KMLParser", "Found LinearRing -> Type 3");
                        } else if ("coordinates".equalsIgnoreCase(tagName)) {
                            // Координаты могут быть внутри Point, LineString, LinearRing
                            if (insidePoint || insideLineString || insideLinearRing) {
                                insideCoordinates = true;
                                coordinatesBuilder.setLength(0);
                                Log.d("KMLParser", "Starting coordinates tag");
                            }
                        }
                        break;

                    case XmlPullParser.TEXT:
                        if (insideCoordinates) {
                            coordinatesBuilder.append(parser.getText());
                        }
                        break;

                    case XmlPullParser.END_TAG:
                        if ("coordinates".equalsIgnoreCase(tagName) && insideCoordinates) {
                            insideCoordinates = false;
                            String coordinatesText = coordinatesBuilder.toString().trim();
                            if (!coordinatesText.isEmpty()) {
                                int previousSize = currentPoints.size();
                                parseCoordinates(coordinatesText, currentPoints);
                            }
                        }
                        else if ("LinearRing".equalsIgnoreCase(tagName) && insideLinearRing) {
                            insideLinearRing = false;
                        }
                        else if ("Polygon".equalsIgnoreCase(tagName) && insidePolygon) {
                            insidePolygon = false;
                        }
                        else if ("LineString".equalsIgnoreCase(tagName) && insideLineString) {
                            insideLineString = false;
                        }
                        else if ("Point".equalsIgnoreCase(tagName) && insidePoint) {
                            insidePoint = false;
                        }
                        else if ("Placemark".equalsIgnoreCase(tagName) && insidePlacemark) {
                            // Сохраняем объект только если есть точки и известен тип
                            if (!currentPoints.isEmpty() && currentType != -1) {
                                byte[] data = convertPointsToBytes(currentPoints, currentType);
                                String finalName = currentName.isEmpty() ?
                                        fileName + "_" + UUID.randomUUID().toString().substring(0, 8) :
                                        currentName;

                                PointData pointData = new PointData(
                                        finalName,
                                        currentType, // Используем стандартный тип
                                        data
                                );

                                result.add(pointData);

                            } else {
                                Log.d("KMLParser", "Placemark '" + currentName + "' has no points or unknown type, skipping");
                            }

                            // Сбрасываем состояние
                            insidePlacemark = false;
                            insidePoint = false;
                            insideLineString = false;
                            insidePolygon = false;
                            insideLinearRing = false;
                            insideCoordinates = false;
                            currentPoints.clear();
                            coordinatesBuilder.setLength(0);
                            currentType = -1;
                            currentName = "";
                        }
                        break;
                }

                eventType = parser.next();
            }

            return result;

        } catch (Exception e) {
            e.printStackTrace();
            Log.e("KMLParser", "Ошибка парсинга KML: " + e.getMessage(), e);
            return null;
        }
    }
    private void clearPoints() {
        if (pointAnnotationManager != null) {
            List<PointAnnotation> markers = pointAnnotationManager.getAnnotations();
            if (markers != null && !markers.isEmpty()) {
                for (PointAnnotation marker : markers) {
                    pointAnnotationManager.delete(marker);
                }
                Log.d("clearPoints", "Все точки очищены");
            }
        }
    }
    private void removePointsByName(String pointName) {
        if (pointAnnotationManager == null) {
            Log.w("removePointsByName", "pointAnnotationManager is null");
            return;
        }

        List<PointAnnotation> markers = pointAnnotationManager.getAnnotations();
        if (markers == null || markers.isEmpty()) {
            Log.d("removePointsByName", "No point annotations to remove");
            return;
        }

        List<PointAnnotation> pointsToRemove = new ArrayList<>();

        for (PointAnnotation marker : markers) {
            JsonElement data = marker.getData();
            if (data != null && data.isJsonObject()) {
                JsonObject markerData = data.getAsJsonObject();

                // Проверяем, является ли это точкой (тип 1) и совпадает ли имя
                if (markerData.has("type") && markerData.get("type").getAsInt() == 1) {
                    if (markerData.has("name") && markerData.get("name").getAsString().equals(pointName)) {
                        pointsToRemove.add(marker);
                        Log.d("removePointsByName", "Найдена точка для удаления: " + pointName);
                    }
                }
            }
        }

        for (PointAnnotation marker : pointsToRemove) {
            pointAnnotationManager.delete(marker);
            Log.d("removePointsByName", "Удалена точка: " + pointName);
        }

        if (!pointsToRemove.isEmpty()) {
            Log.d("removePointsByName", "Удалено точек: " + pointsToRemove.size());
        }
    }
    private void deleteAnnotation(Object annotation, int type, Integer dataIndex) {
        if (type == 0 && annotation instanceof PolylineAnnotation && dataIndex != null) {
            // Удаление измерительной линии
            List<PointData> lineList = pointsData.get(0);
            if (lineList != null && dataIndex >= 0 && dataIndex < lineList.size()) {
                lineList.remove((int) dataIndex);
            }

            if (polylineAnnotationManager != null) {
                polylineAnnotationManager.delete((PolylineAnnotation) annotation);
            }

            drawMeasuringLines(pointsData);

        } else
        if (type == 4 && annotation instanceof PolylineAnnotation && dataIndex != null) {
            // Удаление миссии
            List<PointData> missionList = pointsData.get(4);
            if (missionList != null && dataIndex >= 0 && dataIndex < missionList.size()) {
                PointData mission = missionList.get(dataIndex);
                removeMissionMarkers(mission);

                if (mission.getSelectedPointIndex() >= 0) {
                    removePointFromMission(mission, mission.getSelectedPointIndex());

                    if (mission.getPointsCount() > 0) {
                        missionPointsViewModel.setFileDataCreate(mission.getName(), mission.getData());
                        mission.setSelectedPointIndex(-1);
                    } else {
                        missionList.remove((int) dataIndex);
                    }
                } else {
                    missionList.remove((int) dataIndex);
                }
            }

            if (polylineAnnotationManager != null) {
                polylineAnnotationManager.delete((PolylineAnnotation) annotation);
            }

            drawPZ(pointsData);

        } else

        if (type == 2 && annotation instanceof PolylineAnnotation && dataIndex != null) {
            // Удаление линии
            List<PointData> list = pointsData.get(type);
            if (list != null && dataIndex >= 0 && dataIndex < list.size()) {
                list.remove((int) dataIndex);
            }

            // Удаляем аннотацию с карты
            if (polylineAnnotationManager != null) {
                polylineAnnotationManager.delete((PolylineAnnotation) annotation);
            }

            // Перерисовываем линии
            drawLine(pointsData);

        } else
        if (type == 3 && annotation instanceof PolygonAnnotation && dataIndex != null) {
            // Удаление полигона
            List<PointData> list = pointsData.get(type);
            if (list != null && dataIndex >= 0 && dataIndex < list.size()) {
                // Получаем имя полигона перед удалением
                String polygonName = list.get(dataIndex).getName();

                // Удаляем из списка данных
                list.remove((int) dataIndex);

                // Удаляем аннотацию с карты
                if (polygonAnnotationManager != null) {
                    polygonAnnotationManager.delete((PolygonAnnotation) annotation);
                }

                // Также удаляем все полигоны с таким именем (на случай дублирования)
                removePolygonsByName(polygonName, type);

                Log.d("DeletePolygon", "Удален полигон: " + polygonName + " с индексом " + dataIndex);
            }

            // Перерисовываем полигоны
            drawPolygonArea(pointsData);

        } else if (type == 1 && annotation instanceof PointAnnotation) {
            // Удаление точки - ДОБАВЬТЕ ЭТОТ БЛОК
            Log.d("DeletePoint", "Начало удаления точки...");

            // Получаем данные из аннотации
            JsonElement data = ((PointAnnotation) annotation).getData();
            if (data != null && data.isJsonObject()) {
                JsonObject markerData = data.getAsJsonObject();
                String name = markerData.has("name") ? markerData.get("name").getAsString() : "";
                int pointType = markerData.has("type") ? markerData.get("type").getAsInt() : -1;

                Log.d("DeletePoint", "Имя точки для удаления: " + name + ", тип: " + pointType);

                // Получаем список точек
                List<PointData> pointList = pointsData.get(1);
                if (pointList != null && !pointList.isEmpty()) {
                    Log.d("DeletePoint", "Всего точек в списке: " + pointList.size());

                    // Ищем точку по имени
                    PointData pointToRemove = null;
                    int removeIndex = -1;

                    for (int i = 0; i < pointList.size(); i++) {
                        PointData pd = pointList.get(i);
                        if (pd.getName().equals(name)) {
                            pointToRemove = pd;
                            removeIndex = i;
                            Log.d("DeletePoint", "Найдена точка для удаления на позиции " + i);
                            break;
                        }
                    }

                    if (pointToRemove != null && removeIndex >= 0) {
                        // Удаляем из списка данных
                        pointList.remove(removeIndex);
                        Log.d("DeletePoint", "Точка удалена из списка данных");

                        // Удаляем аннотацию с карты
                        if (pointAnnotationManager != null) {
                            pointAnnotationManager.delete((PointAnnotation) annotation);
                            Log.d("DeletePoint", "Аннотация удалена с карты");
                        } else {
                            Log.d("DeletePoint", "pointAnnotationManager is null!");
                        }

                        // Также удаляем все аннотации с таким именем (на случай дублирования)
                        removePointsByName(name);

                        // Если список стал пустым, удаляем ключ
                        if (pointList.isEmpty()) {
                            pointsData.remove(1);
                            Log.d("DeletePoint", "Список точек стал пустым, ключ удален");
                        }

                        // Перерисовываем точки, если они еще остались
                        if (!pointList.isEmpty()) {
                            drawPoints(pointList);
                            Log.d("DeletePoint", "Точки перерисованы");
                        } else {
                            // Очищаем отображение
                            clearPoints();
                            Log.d("DeletePoint", "Все точки удалены, очищено отображение");
                        }

                        Toast.makeText(this, "Точка '" + name + "' удалена", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.d("DeletePoint", "Точка не найдена в списке данных");
                        Toast.makeText(this, "Точка не найдена", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.d("DeletePoint", "Список точек пуст или равен null");
                    Toast.makeText(this, "Список точек пуст", Toast.LENGTH_SHORT).show();
                }
            } else {
                Log.d("DeletePoint", "Нет данных в аннотации");
                Toast.makeText(this, "Не удалось получить данные точки", Toast.LENGTH_SHORT).show();
            }
        }

        Toast.makeText(this, "Объект удален", Toast.LENGTH_SHORT).show();
    }
    private void handleKmlFile(Uri uri) {
        new Thread(() -> {
            try (InputStream inputStream = this.getContentResolver().openInputStream(uri)) {
                if (inputStream == null) {
                    runOnUiThread(() -> Toast.makeText(this, "Не удалось открыть KML файл", Toast.LENGTH_SHORT).show());
                    return;
                }

                String fileName = queryFileName(uri);
                Log.d(TAG, "Parsing KML file: " + fileName);

                List<PointData> kmlData = parseKmlFile(inputStream, fileName);

                if (kmlData != null && !kmlData.isEmpty()) {
                    runOnUiThread(() -> {
                        Log.d("KMLImport", "=== Импорт KML: " + kmlData.size() + " объектов ===");

                        // Импортируем данные в pointsData
                        for (PointData pointData : kmlData) {
                            int type = pointData.getPointType();
                            String name = pointData.getName();

                            // Получаем список для данного типа
                            List<PointData> typeList = pointsData.computeIfAbsent(type, k -> new ArrayList<>());

                            // Проверяем дубликаты
                            boolean duplicate = false;
                            for (PointData existing : typeList) {
                                if (existing.getName().equals(name)) {
                                    duplicate = true;
                                    break;
                                }
                            }

                            if (!duplicate) {
                                // Добавляем в pointsData
                                typeList.add(pointData);
                                Log.d("KMLImport", "Добавлен: " + name + " (тип: " + type + ")");
                            } else {
                                Log.d("KMLImport", "Пропущен дубликат: " + name);
                            }
                        }

                        // Используем СУЩЕСТВУЮЩИЕ методы для отрисовки
                        drawImportedKmlData();

                        // Выводим статистику
                        debugPointsData();

                        Toast.makeText(MainActivity.this,
                                "Импортировано " + kmlData.size() + " объектов из KML",
                                Toast.LENGTH_SHORT).show();
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this,
                            "KML файл пуст или не содержит объектов",
                            Toast.LENGTH_SHORT).show());
                }
            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this,
                        "Ошибка при чтении KML файла: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this,
                        "Ошибка обработки KML: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
    private void drawImportedKmlData() {
        // Отрисовываем точки (тип 1) используя СУЩЕСТВУЮЩИЙ метод addCustomMarkers
        if (pointsData.get(1) != null && !pointsData.get(1).isEmpty()) {
            drawPoints(pointsData.get(1));
        }

        // Отрисовываем линии (тип 2)
        if (pointsData.get(2) != null && !pointsData.get(2).isEmpty()) {
            drawLine(pointsData);
        }

        // Отрисовываем полигоны (тип 3)
        if (pointsData.get(3) != null && !pointsData.get(3).isEmpty()) {
            drawPolygonArea(pointsData);
        }

        // Отрисовываем задания (тип 4)
        if (pointsData.get(4) != null && !pointsData.get(4).isEmpty()) {
            drawPZ(pointsData);
        }
    }

    private String getFileNameFromUri(Uri uri) {
        String fileName = null;

        try {
            // Попробуем получить имя из URI
            if (uri != null) {
                // Для Content URI (SAF)
                if (DocumentsContract.isDocumentUri(this, uri)) {
                    String displayName = DocumentsContract.getDocumentId(uri);
                    if (displayName != null && displayName.contains(":")) {
                        displayName = displayName.split(":")[1];
                    }
                    fileName = displayName;
                } else if (uri.getScheme() != null && uri.getScheme().equals("content")) {
                    // Для content:// URIs
                    Cursor cursor = getContentResolver().query(
                            uri,
                            null,
                            null,
                            null,
                            null
                    );
                    if (cursor != null && cursor.moveToFirst()) {
                        int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                        if (nameIndex >= 0) {
                            fileName = cursor.getString(nameIndex);
                        }
                        cursor.close();
                    }
                } else if (uri.getScheme() != null && uri.getScheme().equals("file")) {
                    // Для file:// URIs
                    fileName = uri.getLastPathSegment();
                }
            }
        } catch (Exception e) {
            Log.e("ExportDebug", "Error getting file name from URI: " + e.getMessage());
        }

        Log.d("ExportDebug", "Extracted file name: " + fileName);
        return fileName;
    }
    private void saveAsKml(Uri uri, List<PointData> dataToExport, String fileName) {
        Log.d("KMLExport", "=== Сохранение KML ===");
        Log.d("KMLExport", "URI: " + uri);
        Log.d("KMLExport", "Имя файла: " + fileName);
        Log.d("KMLExport", "Объектов для экспорта: " + (dataToExport != null ? dataToExport.size() : 0));

        if (dataToExport == null || dataToExport.isEmpty()) {
            Log.e("KMLExport", "Нет данных для экспорта!");
            runOnUiThread(() -> Toast.makeText(this,
                    "Нет данных для экспорта в KML",
                    Toast.LENGTH_LONG).show());
            return;
        }

        // Выводим детальную информацию о данных
        for (int i = 0; i < dataToExport.size(); i++) {
            PointData pd = dataToExport.get(i);
            Log.d("KMLExport", "Данные " + i + ": " + pd.getName() +
                    ", тип: " + pd.getPointType() +
                    ", точек: " + pd.getPointsCount() +
                    ", байт: " + pd.getData().length);
        }

        try {
            // Генерируем реальный KML из данных
            String kmlContent = generateRealKml(dataToExport);
            Log.d("KMLExport", "Сгенерированный KML размер: " + kmlContent.length() + " символов");

            if (kmlContent.length() < 100) {
                Log.w("KMLExport", "KML слишком короткий, возможно ошибка генерации!");
                Log.d("KMLExport", "KML content: " + kmlContent);
            }

            // Пытаемся записать файл
            OutputStream outputStream = getContentResolver().openOutputStream(uri);
            if (outputStream == null) {
                Log.e("KMLExport", "Не удалось открыть OutputStream для URI: " + uri);
                runOnUiThread(() -> Toast.makeText(this,
                        "Ошибка: не удалось открыть файл для записи",
                        Toast.LENGTH_LONG).show());
                return;
            }

            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, "UTF-8"));
            writer.write(kmlContent);
            writer.flush();
            writer.close();

            Log.d("KMLExport", "KML файл записан успешно! Размер: " + kmlContent.length() + " символов");

            // Показываем уведомление
            runOnUiThread(() -> {
                Toast.makeText(this, "KML файл сохранен: " + fileName, Toast.LENGTH_LONG).show();
            });

        } catch (Exception e) {
            Log.e("KMLExport", "Ошибка сохранения KML: " + e.getMessage(), e);
            runOnUiThread(() -> Toast.makeText(this,
                    "Ошибка сохранения: " + e.getMessage(),
                    Toast.LENGTH_LONG).show());
        }
    }
    private String generateRealKml(List<PointData> data) {
        StringBuilder kml = new StringBuilder();

        kml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        kml.append("<kml xmlns=\"http://www.opengis.net/kml/2.2\">\n");
        kml.append("<Document>\n");
        kml.append("<name>Экспорт из AstraCopter</name>\n");
        kml.append("<description>Создан " +
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) +
                "</description>\n");

        int objectsExported = 0;

        // Проходим по всем данным
        for (int i = 0; i < data.size(); i++) {
            PointData pointData = data.get(i);
            int type = pointData.getPointType();
            String name = pointData.getName();
            List<Point> points = pointData.getPointsList();

            Log.d("KMLGenerator", "Обработка объекта " + i + ": " + name +
                    ", тип: " + type + ", точек: " + points.size());

            if (points.isEmpty()) {
                Log.w("KMLGenerator", "Пропуск объекта " + name + " - нет точек");
                continue;
            }

            // Начинаем новый Placemark
            kml.append("<Placemark>\n");
            kml.append("  <name>").append(escapeXml(name)).append("</name>\n");
            kml.append("  <description>Тип: ").append(type).append(", точек: ").append(points.size()).append("</description>\n");

            // В зависимости от типа объекта
            switch (type) {
                case 1: // Точка
                    if (points.size() == 1) {
                        Point p = points.get(0);
                        kml.append("  <Point>\n");
                        kml.append("    <coordinates>")
                                .append(p.longitude()).append(",")
                                .append(p.latitude()).append(",0")
                                .append("</coordinates>\n");
                        kml.append("  </Point>\n");
                        objectsExported++;
                    } else {
                        Log.w("KMLGenerator", "Точка " + name + " содержит " + points.size() + " точек вместо 1");
                    }
                    break;

                case 2: // Линия
                    if (points.size() >= 2) {
                        kml.append("  <LineString>\n");
                        kml.append("    <coordinates>\n");
                        for (Point p : points) {
                            kml.append("      ").append(p.longitude()).append(",")
                                    .append(p.latitude()).append(",0\n");
                        }
                        kml.append("    </coordinates>\n");
                        kml.append("  </LineString>\n");
                        objectsExported++;
                    } else {
                        Log.w("KMLGenerator", "Линия " + name + " содержит " + points.size() + " точек, нужно минимум 2");
                    }
                    break;

                case 3: // Полигон
                case 5: // Полигон (тип 5)
                    if (points.size() >= 3) {
                        kml.append("  <Polygon>\n");
                        kml.append("    <outerBoundaryIs>\n");
                        kml.append("      <LinearRing>\n");
                        kml.append("        <coordinates>\n");

                        // Добавляем все точки
                        for (Point p : points) {
                            kml.append("          ").append(p.longitude()).append(",")
                                    .append(p.latitude()).append(",0\n");
                        }

                        // Замыкаем полигон (добавляем первую точку в конец)
                        if (!points.isEmpty()) {
                            Point first = points.get(0);
                            Point last = points.get(points.size() - 1);
                            if (!first.equals(last)) {
                                kml.append("          ").append(first.longitude()).append(",")
                                        .append(first.latitude()).append(",0\n");
                            }
                        }

                        kml.append("        </coordinates>\n");
                        kml.append("      </LinearRing>\n");
                        kml.append("    </outerBoundaryIs>\n");
                        kml.append("  </Polygon>\n");
                        objectsExported++;
                    } else {
                        Log.w("KMLGenerator", "Полигон " + name + " содержит " + points.size() + " точек, нужно минимум 3");
                    }
                    break;

                case 4: // Миссия (как линия с высотой)
                    if (!points.isEmpty()) {
                        kml.append("  <LineString>\n");
                        kml.append("    <extrude>1</extrude>\n"); // Включаем выдавливание
                        kml.append("    <tessellate>1</tessellate>\n"); // Следуем рельефу
                        kml.append("    <altitudeMode>relativeToGround</altitudeMode>\n");
                        kml.append("    <coordinates>\n");

                        ByteBuffer bb = ByteBuffer.wrap(pointData.getData()).order(ByteOrder.LITTLE_ENDIAN);
                        int pointCount = pointData.getData().length / 79;

                        for (int j = 0; j < pointCount; j++) {
                            int offset = j * 79;
                            double lat = bb.getDouble(offset);
                            double lon = bb.getDouble(offset + 8);
                            float alt = bb.getFloat(offset + 16);

                            kml.append("      ").append(lon).append(",")
                                    .append(lat).append(",")
                                    .append(alt).append("\n");
                        }

                        kml.append("    </coordinates>\n");
                        kml.append("  </LineString>\n");
                        objectsExported++;
                    }
                    break;

                default:
                    Log.w("KMLGenerator", "Неизвестный тип объекта: " + type);
                    break;
            }

            kml.append("</Placemark>\n");
        }

        // Если не экспортировали ни одного объекта, добавляем тестовую точку
        if (objectsExported == 0) {
            Log.w("KMLGenerator", "Не экспортировано ни одного объекта, добавляем тестовые данные");
            kml.append("<Placemark>\n");
            kml.append("  <name>Тест (данные не найдены)</name>\n");
            kml.append("  <description>Реальные данные не были сгенерированы</description>\n");
            kml.append("  <Point>\n");
            kml.append("    <coordinates>37.6176,55.7558,0</coordinates>\n");
            kml.append("  </Point>\n");
            kml.append("</Placemark>\n");
        }

        kml.append("</Document>\n");
        kml.append("</kml>");

        Log.d("KMLGenerator", "Экспортировано объектов: " + objectsExported + " из " + data.size());
        return kml.toString();
    }
    private void drawPoints(List<PointData> pointsList) {
        if (pointsList == null) return;
        clearPoints();

        for (PointData pointData : pointsList) {
            List<Point> points = pointData.getPointsList();
            if (points.isEmpty()) continue;

            String pointName = pointData.getName();
            int fillColor = getPointFillColor(pointName);           // цвет заливки
            int strokeColor = getPointStrokeColor(pointName);      // цвет ободка
            int strokeWidth = getPointStrokeWidth(pointName);      // толщина ободка
            int markerSize = getPointMarkerSize(pointName);        // размер маркера
            int textSize = getPointTextSize(pointName);            // размер текста
            int textColor = getPointTextColor(pointName);          // цвет текста

            if (isActivePointSelected && pointName.equals(activePointObjectName)) {
                strokeColor = Color.RED;
                fillColor = Color.RED;
            }

            for (Point point : points) {
                Bitmap iconBitmap = createCircleBitmapWithStroke(fillColor, markerSize, strokeWidth, strokeColor);

                PointAnnotationOptions options = new PointAnnotationOptions()
                        .withPoint(point)
                        .withIconImage(iconBitmap)
                        .withIconSize(1.0)
                        .withTextField(pointName)
                        .withTextSize((float) textSize)
                        .withTextColor(textColor)
                        .withTextHaloColor(Color.BLACK)
                        .withTextHaloWidth(1.0)
                        .withDraggable(pointRedact);

                PointAnnotation marker = pointAnnotationManager.create(options);

                JsonObject markerData = new JsonObject();
                markerData.addProperty("type", pointData.getPointType());
                markerData.addProperty("name", pointName);
                marker.setData(markerData);
                pointAnnotationManager.update(marker);
            }
        }
    }

    // Метод для создания кружка с ободком заданного цвета и толщины
    private Bitmap createCircleBitmapWithStroke(int fillColor, int radius, int strokeWidth, int strokeColor) {
        Bitmap bitmap = Bitmap.createBitmap(radius * 2, radius * 2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // Заливка (внутренность)
        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(fillColor);
        fillPaint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(radius, radius, radius - (float) strokeWidth / 2, fillPaint);

        // Ободок (линия)
        Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setColor(strokeColor);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(strokeWidth);
        canvas.drawCircle(radius, radius, radius - (float) strokeWidth / 2, strokePaint);

        return bitmap;
    }


    private void savePointsDataToBundle(Bundle outState) {
        try {
            // Конвертируем pointsData в JSON для сохранения
            JsonObject pointsDataJson = new JsonObject();

            for (Map.Entry<Integer, List<PointData>> entry : pointsData.entrySet()) {
                int type = entry.getKey();
                List<PointData> pointDataList = entry.getValue();

                JsonArray typeArray = new JsonArray();
                for (PointData pointData : pointDataList) {
                    JsonObject pointDataJson = new JsonObject();
                    pointDataJson.addProperty("name", pointData.getName());
                    pointDataJson.addProperty("type", pointData.getPointType());
                    pointDataJson.addProperty("color", pointData.getColor());
                    pointDataJson.addProperty("closed", pointData.isClosed());
                    pointDataJson.addProperty("completed", pointData.isCompleted());
                    pointDataJson.addProperty("lineSelected", pointData.isLineSelected());
                    pointDataJson.addProperty("selectedPointIndex", pointData.getSelectedPointIndex());
                    pointDataJson.addProperty("lineColor", pointData.getLineColor());
                    pointDataJson.addProperty("pointColor", pointData.getPointColor());

                    // Сохраняем байтовые данные как Base64
                    if (pointData.getData() != null) {
                        String base64Data = Base64.encodeToString(pointData.getData(), Base64.DEFAULT);
                        pointDataJson.addProperty("data", base64Data);
                    }

                    typeArray.add(pointDataJson);
                }

                pointsDataJson.add(String.valueOf(type), typeArray);
            }

            outState.putString("pointsData", pointsDataJson.toString());
            outState.putString("currentMissionName", currentMissionName);
            outState.putString("currentLineName", currentLineName);
            outState.putString("currentPolygonName", currentPolygonName);

            Log.d("SaveState", "Сохранено типов объектов: " + pointsData.size());

        } catch (Exception e) {
            Log.e("SaveState", "Ошибка сохранения состояния: " + e.getMessage());
        }
    }

    private void saveUIStateToBundle(Bundle outState) {
        outState.putInt("btnNamberStat", btnNamberStat.get());
        outState.putInt("mapBtn2ClickState", mapBtn2ClickState.get());
        outState.putInt("mapBtn7Stat", mapBtn7Stat.get());
        outState.putBoolean("btn2Flag", btn2Flag);
        outState.putString("copterIP", copterIP);

        // Сохраняем состояние счетчиков
        outState.putInt("pointTypeIncrement1", pointTypeIncrement1.get());
        outState.putInt("pointTypeIncrement2", pointTypeIncrement2.get());
        outState.putInt("pointTypeIncrement3", pointTypeIncrement3.get());
        outState.putInt("pointTypeIncrement4", pointTypeIncrement4.get());
        outState.putInt("measuringLineCounter", measuringLineCounter.get());
    }

    private void restorePointsDataFromBundle(Bundle savedInstanceState) {
        try {
            String pointsDataJsonString = savedInstanceState.getString("pointsData");
            if (pointsDataJsonString != null) {
                JsonObject pointsDataJson = JsonParser.parseString(pointsDataJsonString).getAsJsonObject();
                pointsData.clear();

                for (String key : pointsDataJson.keySet()) {
                    int type = Integer.parseInt(key);
                    JsonArray typeArray = pointsDataJson.getAsJsonArray(key);
                    List<PointData> pointDataList = new ArrayList<>();

                    for (JsonElement element : typeArray) {
                        JsonObject pointDataJson = element.getAsJsonObject();

                        String name = pointDataJson.get("name").getAsString();
                        int pointType = pointDataJson.get("type").getAsInt();
                        int color = pointDataJson.get("color").getAsInt();
                        boolean closed = pointDataJson.get("closed").getAsBoolean();

                        byte[] data = null;
                        if (pointDataJson.has("data") && !pointDataJson.get("data").isJsonNull()) {
                            String base64Data = pointDataJson.get("data").getAsString();
                            data = Base64.decode(base64Data, Base64.DEFAULT);
                        }

                        PointData pointData = new PointData(name, pointType, data, closed, color);

                        // Восстанавливаем дополнительные свойства
                        if (pointDataJson.has("completed")) {
                            pointData.setCompleted(pointDataJson.get("completed").getAsBoolean());
                        }
                        if (pointDataJson.has("lineSelected")) {
                            pointData.setLineSelected(pointDataJson.get("lineSelected").getAsBoolean());
                        }
                        if (pointDataJson.has("selectedPointIndex")) {
                            pointData.setSelectedPointIndex(pointDataJson.get("selectedPointIndex").getAsInt());
                        }
                        if (pointDataJson.has("lineColor")) {
                            pointData.setLineColor(pointDataJson.get("lineColor").getAsInt());
                        }
                        if (pointDataJson.has("pointColor")) {
                            pointData.setPointColor(pointDataJson.get("pointColor").getAsInt());
                        }

                        pointDataList.add(pointData);
                    }

                    pointsData.put(type, pointDataList);
                }

                // Восстанавливаем строковые значения
                currentMissionName = savedInstanceState.getString("currentMissionName", "");
                currentLineName = savedInstanceState.getString("currentLineName", "");
                currentPolygonName = savedInstanceState.getString("currentPolygonName", "");

                Log.d("RestoreState", "Восстановлено типов объектов: " + pointsData.size());

                // Перерисовываем все объекты на карте
                redrawAllMapObjects();
            }
        } catch (Exception e) {
            Log.e("RestoreState", "Ошибка восстановления состояния: " + e.getMessage());
        }
    }

    private void restoreUIStateFromBundle(Bundle savedInstanceState) {
        btnNamberStat.set(savedInstanceState.getInt("btnNamberStat", 1));
        mapBtn2ClickState.set(savedInstanceState.getInt("mapBtn2ClickState", 0));
        mapBtn7Stat.set(savedInstanceState.getInt("mapBtn7Stat", 0));
        btn2Flag = savedInstanceState.getBoolean("btn2Flag", false);
        copterIP = savedInstanceState.getString("copterIP", "");

        // Восстанавливаем счетчики
        pointTypeIncrement1.set(savedInstanceState.getInt("pointTypeIncrement1", 1));
        pointTypeIncrement2.set(savedInstanceState.getInt("pointTypeIncrement2", 1));
        pointTypeIncrement3.set(savedInstanceState.getInt("pointTypeIncrement3", 1));
        pointTypeIncrement4.set(savedInstanceState.getInt("pointTypeIncrement4", 1));
        measuringLineCounter.set(savedInstanceState.getInt("measuringLineCounter", 1));

        // Восстанавливаем UI состояния
        updateUIFromState();
    }

    private void updateUIFromState() {
        runOnUiThread(() -> {
            // Обновляем видимость кнопок
            if (btn2Flag) {
                btn2.setImageResource(R.mipmap.a35);
                btn2.setBackgroundResource(R.drawable.button_border_red);
            } else {
                btn2.setImageResource(R.mipmap.a33);
                btn2.setBackgroundResource(R.drawable.button_border_green);
            }

            // Обновляем состояние кнопок карты
            switch (mapBtn2ClickState.get()) {
                case 0:
                    mapBtn2.setBackgroundResource(R.drawable.button_border);
                    btnCenter.setVisibility(GONE);
                    break;
                case 1:
                    mapBtn2.setBackgroundResource(R.drawable.button_border_yellow);
                    btnCenter.setVisibility(VISIBLE);
                    break;
            }

            switch (mapBtn7Stat.get()) {
                case 0:
                    mapBtn7.setBackgroundResource(R.drawable.button_border);
                    break;
                case 1:
                    mapBtn7.setBackgroundResource(R.drawable.button_border_yellow);
                    break;
            }
        });
    }


    private void clearAllMapAnnotations() {
        if (polylineAnnotationManager != null) {
            List<PolylineAnnotation> polylineAnnotations = polylineAnnotationManager.getAnnotations();
            if (polylineAnnotations != null) {
                for (PolylineAnnotation annotation : polylineAnnotations) {
                    polylineAnnotationManager.delete(annotation);
                }
            }
        }

        if (polygonAnnotationManager != null) {
            List<PolygonAnnotation> polygonAnnotations = polygonAnnotationManager.getAnnotations();
            if (polygonAnnotations != null) {
                for (PolygonAnnotation annotation : polygonAnnotations) {
                    polygonAnnotationManager.delete(annotation);
                }
            }
        }

        if (pointAnnotationManager != null) {
            List<PointAnnotation> pointAnnotations = pointAnnotationManager.getAnnotations();
            if (pointAnnotations != null) {
                for (PointAnnotation annotation : pointAnnotations) {
                    pointAnnotationManager.delete(annotation);
                }
            }
        }

        if (missionPointManager != null) {
            List<PointAnnotation> missionAnnotations = missionPointManager.getAnnotations();
            if (missionAnnotations != null) {
                for (PointAnnotation annotation : missionAnnotations) {
                    missionPointManager.delete(annotation);
                }
            }
        }

        if (triangleMarkerManager != null) {
            if (triangleMarker != null) {
                triangleMarkerManager.delete(triangleMarker);
                triangleMarker = null;
            }
        }
        if (tempPointManager != null) {
            List<PointAnnotation> tempAnnotations = tempPointManager.getAnnotations();
            if (tempAnnotations != null) {
                for (PointAnnotation annotation : tempAnnotations) {
                    tempPointManager.delete(annotation);
                }
            }
        }
        Log.d("ClearMap", "Все аннотации очищены");
    }

    private static final String PREFS_NAME = "MapDataPrefs";
    private static final String KEY_POINTS_DATA = "points_data";
    private static final String KEY_COUNTERS = "counters";
    private static final String KEY_UI_STATE = "ui_state";


    private void saveCameraStateToBundle(Bundle outState) {
        if (mapboxMap != null) {
            CameraState cameraState = mapboxMap.getCameraState();
            if (cameraState != null) {
                Point center = cameraState.getCenter();
                outState.putDouble("cameraLat", center.latitude());
                outState.putDouble("cameraLon", center.longitude());
                outState.putDouble("cameraZoom", cameraState.getZoom());
                outState.putDouble("cameraBearing", cameraState.getBearing());
                outState.putDouble("cameraPitch", cameraState.getPitch());

                Log.d("CameraState", "Сохранено состояние камеры: " +
                        "lat=" + center.latitude() +
                        ", lon=" + center.longitude() +
                        ", zoom=" + cameraState.getZoom());
            }
        }
    }

    private void restoreCameraStateFromBundle(Bundle savedInstanceState) {
        if (mapboxMap != null && savedInstanceState != null) {
            double lat = savedInstanceState.getDouble("cameraLat", Double.NaN);
            double lon = savedInstanceState.getDouble("cameraLon", Double.NaN);
            double zoom = savedInstanceState.getDouble("cameraZoom", Double.NaN);
            double bearing = savedInstanceState.getDouble("cameraBearing", 0);
            double pitch = savedInstanceState.getDouble("cameraPitch", 0);

            if (!Double.isNaN(lat) && !Double.isNaN(lon) && !Double.isNaN(zoom)) {
                CameraOptions cameraOptions = new CameraOptions.Builder()
                        .center(Point.fromLngLat(lon, lat))
                        .zoom(zoom)
                        .bearing(bearing)
                        .pitch(pitch)
                        .build();

                mapboxMap.setCamera(cameraOptions);

                Log.d("CameraState", "Восстановлено состояние камеры: " +
                        "lat=" + lat +
                        ", lon=" + lon +
                        ", zoom=" + zoom);
            }
        }
    }

    private void saveCameraStateToSharedPreferences() {
        if (mapboxMap != null) {
            CameraState cameraState = mapboxMap.getCameraState();
            if (cameraState != null) {
                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();

                Point center = cameraState.getCenter();
                editor.putFloat("cameraLat", (float) center.latitude());
                editor.putFloat("cameraLon", (float) center.longitude());
                editor.putFloat("cameraZoom", (float) cameraState.getZoom());
                editor.putFloat("cameraBearing", (float) cameraState.getBearing());
                editor.putFloat("cameraPitch", (float) cameraState.getPitch());

                editor.apply();
            }
        }
    }

    private void restoreCameraStateFromSharedPreferences() {
        if (mapboxMap != null) {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

            float lat = prefs.getFloat("cameraLat", Float.NaN);
            float lon = prefs.getFloat("cameraLon", Float.NaN);
            float zoom = prefs.getFloat("cameraZoom", Float.NaN);
            float bearing = prefs.getFloat("cameraBearing", 0);
            float pitch = prefs.getFloat("cameraPitch", 0);

            if (!Float.isNaN(lat) && !Float.isNaN(lon) && !Float.isNaN(zoom)) {
                // Ждем загрузки стиля карты
                mapboxMap.loadStyle(Style.STANDARD_SATELLITE, style -> {
                    CameraOptions cameraOptions = new CameraOptions.Builder()
                            .center(Point.fromLngLat((double) lon, (double) lat))
                            .zoom((double) zoom)
                            .bearing((double) bearing)
                            .pitch((double) pitch)
                            .build();

                    mapboxMap.setCamera(cameraOptions);

                });
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);

        // Сохраняем данные точек
        savePointsDataToBundle(outState);

        // Сохраняем текущее состояние UI
        saveUIStateToBundle(outState);

        // Сохраняем состояние камеры
        saveCameraStateToBundle(outState);

    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);

        // Восстанавливаем данные точек
        restorePointsDataFromBundle(savedInstanceState);

        // Восстанавливаем состояние UI
        restoreUIStateFromBundle(savedInstanceState);

        // Восстанавливаем состояние камеры
        restoreCameraStateFromBundle(savedInstanceState);

    }

    private void saveDataToSharedPreferences() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        try {
            // Сохраняем pointsData в JSON
            JsonObject pointsDataJson = new JsonObject();
            for (Map.Entry<Integer, List<PointData>> entry : pointsData.entrySet()) {
                int type = entry.getKey();
                List<PointData> pointDataList = entry.getValue();

                JsonArray typeArray = new JsonArray();
                for (PointData pointData : pointDataList) {
                    JsonObject pointDataJson = new JsonObject();
                    pointDataJson.addProperty("name", pointData.getName());
                    pointDataJson.addProperty("type", pointData.getPointType());
                    pointDataJson.addProperty("color", pointData.getColor());
                    pointDataJson.addProperty("closed", pointData.isClosed());

                    if (pointData.getData() != null) {
                        String base64Data = Base64.encodeToString(pointData.getData(), Base64.DEFAULT);
                        pointDataJson.addProperty("data", base64Data);
                    }

                    typeArray.add(pointDataJson);
                }
                pointsDataJson.add(String.valueOf(type), typeArray);
            }

            editor.putString(KEY_POINTS_DATA, pointsDataJson.toString());

            // Сохраняем счетчики
            JsonObject countersJson = new JsonObject();
            countersJson.addProperty("pointTypeIncrement1", pointTypeIncrement1.get());
            countersJson.addProperty("pointTypeIncrement2", pointTypeIncrement2.get());
            countersJson.addProperty("pointTypeIncrement3", pointTypeIncrement3.get());
            countersJson.addProperty("pointTypeIncrement4", pointTypeIncrement4.get());
            countersJson.addProperty("measuringLineCounter", measuringLineCounter.get());

            editor.putString(KEY_COUNTERS, countersJson.toString());

            // Сохраняем UI состояние
            JsonObject uiStateJson = new JsonObject();
            uiStateJson.addProperty("currentMissionName", currentMissionName);
            uiStateJson.addProperty("currentLineName", currentLineName);
            uiStateJson.addProperty("currentPolygonName", currentPolygonName);

            editor.putString(KEY_UI_STATE, uiStateJson.toString());

            // Сохраняем карту толщины линий
            if (lineThicknessMap != null && !lineThicknessMap.isEmpty()) {
                JsonObject thicknessJson = new JsonObject();
                for (Map.Entry<String, Float> entry : lineThicknessMap.entrySet()) {
                    thicknessJson.addProperty(entry.getKey(), entry.getValue());
                }
                editor.putString("line_thickness", thicknessJson.toString());
            } else {
                editor.remove("line_thickness");
            }

            // Сохраняем карту цветов заливки полигонов
            if (polygonFillColorMap != null && !polygonFillColorMap.isEmpty()) {
                JsonObject fillColorJson = new JsonObject();
                for (Map.Entry<String, Integer> entry : polygonFillColorMap.entrySet()) {
                    fillColorJson.addProperty(entry.getKey(), entry.getValue());
                }
                editor.putString("polygon_fill_color", fillColorJson.toString());
            } else {
                editor.remove("polygon_fill_color");
            }

            // Сохраняем карту прозрачности заливки полигонов
            if (polygonFillOpacityMap != null && !polygonFillOpacityMap.isEmpty()) {
                JsonObject opacityJson = new JsonObject();
                for (Map.Entry<String, Float> entry : polygonFillOpacityMap.entrySet()) {
                    opacityJson.addProperty(entry.getKey(), entry.getValue());
                }
                editor.putString("polygon_fill_opacity", opacityJson.toString());
            } else {
                editor.remove("polygon_fill_opacity");
            }

            // ===== НОВОЕ: Сохраняем настройки точек (тип 1) =====

            // Цвет заливки (внутренность)
            if (pointFillColorMap != null && !pointFillColorMap.isEmpty()) {
                JsonObject fillColorJson = new JsonObject();
                for (Map.Entry<String, Integer> entry : pointFillColorMap.entrySet()) {
                    fillColorJson.addProperty(entry.getKey(), entry.getValue());
                }
                editor.putString("point_fill_color", fillColorJson.toString());
            } else {
                editor.remove("point_fill_color");
            }

            // Цвет ободка (линии)
            if (pointStrokeColorMap != null && !pointStrokeColorMap.isEmpty()) {
                JsonObject strokeColorJson = new JsonObject();
                for (Map.Entry<String, Integer> entry : pointStrokeColorMap.entrySet()) {
                    strokeColorJson.addProperty(entry.getKey(), entry.getValue());
                }
                editor.putString("point_stroke_color", strokeColorJson.toString());
            } else {
                editor.remove("point_stroke_color");
            }

            // Толщина ободка
            if (pointStrokeWidthMap != null && !pointStrokeWidthMap.isEmpty()) {
                JsonObject strokeWidthJson = new JsonObject();
                for (Map.Entry<String, Integer> entry : pointStrokeWidthMap.entrySet()) {
                    strokeWidthJson.addProperty(entry.getKey(), entry.getValue());
                }
                editor.putString("point_stroke_width", strokeWidthJson.toString());
            } else {
                editor.remove("point_stroke_width");
            }

            // Размер маркера
            if (pointMarkerSizeMap != null && !pointMarkerSizeMap.isEmpty()) {
                JsonObject markerSizeJson = new JsonObject();
                for (Map.Entry<String, Integer> entry : pointMarkerSizeMap.entrySet()) {
                    markerSizeJson.addProperty(entry.getKey(), entry.getValue());
                }
                editor.putString("point_marker_size", markerSizeJson.toString());
            } else {
                editor.remove("point_marker_size");
            }

            // Размер текста
            if (pointTextSizeMap != null && !pointTextSizeMap.isEmpty()) {
                JsonObject textSizeJson = new JsonObject();
                for (Map.Entry<String, Integer> entry : pointTextSizeMap.entrySet()) {
                    textSizeJson.addProperty(entry.getKey(), entry.getValue());
                }
                editor.putString("point_text_size", textSizeJson.toString());
            } else {
                editor.remove("point_text_size");
            }

            // Цвет текста
            if (pointTextColorMap != null && !pointTextColorMap.isEmpty()) {
                JsonObject textColorJson = new JsonObject();
                for (Map.Entry<String, Integer> entry : pointTextColorMap.entrySet()) {
                    textColorJson.addProperty(entry.getKey(), entry.getValue());
                }
                editor.putString("point_text_color", textColorJson.toString());
            } else {
                editor.remove("point_text_color");
            }

            // Сохраняем состояние камеры
            saveCameraStateToSharedPreferences();

            editor.apply();

        } catch (Exception e) {
            Log.e("SharedPrefs", "Ошибка сохранения в SharedPreferences: " + e.getMessage());
        }
    }

    private void loadDataFromSharedPreferences() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        try {
            // Загружаем pointsData
            String pointsDataJsonString = prefs.getString(KEY_POINTS_DATA, null);
            if (pointsDataJsonString != null) {
                JsonObject pointsDataJson = JsonParser.parseString(pointsDataJsonString).getAsJsonObject();
                pointsData.clear();

                for (String key : pointsDataJson.keySet()) {
                    int type = Integer.parseInt(key);
                    JsonArray typeArray = pointsDataJson.getAsJsonArray(key);
                    List<PointData> pointDataList = new ArrayList<>();

                    for (JsonElement element : typeArray) {
                        JsonObject pointDataJson = element.getAsJsonObject();

                        String name = pointDataJson.get("name").getAsString();
                        int pointType = pointDataJson.get("type").getAsInt();
                        int color = pointDataJson.get("color").getAsInt();
                        boolean closed = pointDataJson.get("closed").getAsBoolean();

                        byte[] data = null;
                        if (pointDataJson.has("data") && !pointDataJson.get("data").isJsonNull()) {
                            String base64Data = pointDataJson.get("data").getAsString();
                            data = Base64.decode(base64Data, Base64.DEFAULT);
                        }

                        PointData pointData = new PointData(name, pointType, data, closed, color);
                        pointDataList.add(pointData);
                    }

                    pointsData.put(type, pointDataList);
                }
            }

            // Загружаем счетчики
            String countersJsonString = prefs.getString(KEY_COUNTERS, null);
            if (countersJsonString != null) {
                JsonObject countersJson = JsonParser.parseString(countersJsonString).getAsJsonObject();
                pointTypeIncrement1.set(countersJson.get("pointTypeIncrement1").getAsInt());
                pointTypeIncrement2.set(countersJson.get("pointTypeIncrement2").getAsInt());
                pointTypeIncrement3.set(countersJson.get("pointTypeIncrement3").getAsInt());
                pointTypeIncrement4.set(countersJson.get("pointTypeIncrement4").getAsInt());
                measuringLineCounter.set(countersJson.get("measuringLineCounter").getAsInt());
            }

            // Загружаем UI состояние
            String uiStateJsonString = prefs.getString(KEY_UI_STATE, null);
            if (uiStateJsonString != null) {
                JsonObject uiStateJson = JsonParser.parseString(uiStateJsonString).getAsJsonObject();
                currentMissionName = uiStateJson.get("currentMissionName").getAsString();
                currentLineName = uiStateJson.get("currentLineName").getAsString();
                currentPolygonName = uiStateJson.get("currentPolygonName").getAsString();
            }

            // Загружаем карту толщины линий
            String thicknessJsonString = prefs.getString("line_thickness", null);
            if (thicknessJsonString != null) {
                JsonObject thicknessJson = JsonParser.parseString(thicknessJsonString).getAsJsonObject();
                lineThicknessMap = new HashMap<>();
                for (String key : thicknessJson.keySet()) {
                    lineThicknessMap.put(key, thicknessJson.get(key).getAsFloat());
                }
            } else {
                lineThicknessMap = new HashMap<>();
            }

            // Загружаем карту цветов заливки полигонов
            String fillColorJsonString = prefs.getString("polygon_fill_color", null);
            if (fillColorJsonString != null) {
                JsonObject fillColorJson = JsonParser.parseString(fillColorJsonString).getAsJsonObject();
                polygonFillColorMap = new HashMap<>();
                for (String key : fillColorJson.keySet()) {
                    polygonFillColorMap.put(key, fillColorJson.get(key).getAsInt());
                }
            } else {
                polygonFillColorMap = new HashMap<>();
            }

            // Загружаем карту прозрачности заливки полигонов
            String opacityJsonString = prefs.getString("polygon_fill_opacity", null);
            if (opacityJsonString != null) {
                JsonObject opacityJson = JsonParser.parseString(opacityJsonString).getAsJsonObject();
                polygonFillOpacityMap = new HashMap<>();
                for (String key : opacityJson.keySet()) {
                    polygonFillOpacityMap.put(key, opacityJson.get(key).getAsFloat());
                }
            } else {
                polygonFillOpacityMap = new HashMap<>();
            }

            // ===== НОВОЕ: Загружаем настройки точек (тип 1) =====

            // Цвет заливки
            String pointFillColorJsonString = prefs.getString("point_fill_color", null);
            if (pointFillColorJsonString != null) {
                JsonObject fillColorJson = JsonParser.parseString(pointFillColorJsonString).getAsJsonObject();
                pointFillColorMap = new HashMap<>();
                for (String key : fillColorJson.keySet()) {
                    pointFillColorMap.put(key, fillColorJson.get(key).getAsInt());
                }
            } else {
                pointFillColorMap = new HashMap<>();
            }

            // Цвет ободка
            String pointStrokeColorJsonString = prefs.getString("point_stroke_color", null);
            if (pointStrokeColorJsonString != null) {
                JsonObject strokeColorJson = JsonParser.parseString(pointStrokeColorJsonString).getAsJsonObject();
                pointStrokeColorMap = new HashMap<>();
                for (String key : strokeColorJson.keySet()) {
                    pointStrokeColorMap.put(key, strokeColorJson.get(key).getAsInt());
                }
            } else {
                pointStrokeColorMap = new HashMap<>();
            }

            // Толщина ободка
            String pointStrokeWidthJsonString = prefs.getString("point_stroke_width", null);
            if (pointStrokeWidthJsonString != null) {
                JsonObject strokeWidthJson = JsonParser.parseString(pointStrokeWidthJsonString).getAsJsonObject();
                pointStrokeWidthMap = new HashMap<>();
                for (String key : strokeWidthJson.keySet()) {
                    pointStrokeWidthMap.put(key, strokeWidthJson.get(key).getAsInt());
                }
            } else {
                pointStrokeWidthMap = new HashMap<>();
            }

            // Размер маркера
            String pointMarkerSizeJsonString = prefs.getString("point_marker_size", null);
            if (pointMarkerSizeJsonString != null) {
                JsonObject markerSizeJson = JsonParser.parseString(pointMarkerSizeJsonString).getAsJsonObject();
                pointMarkerSizeMap = new HashMap<>();
                for (String key : markerSizeJson.keySet()) {
                    pointMarkerSizeMap.put(key, markerSizeJson.get(key).getAsInt());
                }
            } else {
                pointMarkerSizeMap = new HashMap<>();
            }

            // Размер текста
            String pointTextSizeJsonString = prefs.getString("point_text_size", null);
            if (pointTextSizeJsonString != null) {
                JsonObject textSizeJson = JsonParser.parseString(pointTextSizeJsonString).getAsJsonObject();
                pointTextSizeMap = new HashMap<>();
                for (String key : textSizeJson.keySet()) {
                    pointTextSizeMap.put(key, textSizeJson.get(key).getAsInt());
                }
            } else {
                pointTextSizeMap = new HashMap<>();
            }

            // Цвет текста
            String pointTextColorJsonString = prefs.getString("point_text_color", null);
            if (pointTextColorJsonString != null) {
                JsonObject textColorJson = JsonParser.parseString(pointTextColorJsonString).getAsJsonObject();
                pointTextColorMap = new HashMap<>();
                for (String key : textColorJson.keySet()) {
                    pointTextColorMap.put(key, textColorJson.get(key).getAsInt());
                }
            } else {
                pointTextColorMap = new HashMap<>();
            }

        } catch (Exception e) {
            Log.e("SharedPrefs", "Ошибка загрузки из SharedPreferences: " + e.getMessage());
        }
    }

    private void redrawAllMapObjects() {
        runOnUiThread(() -> {
            if (mapboxMap == null) return;

            if (mapboxMap.getStyle() == null) {
                mapboxMap.loadStyle(Style.STANDARD_SATELLITE, style -> {
                    drawAllMapObjects();
                    // После отрисовки, если в режиме редактирования, восстанавливаем временные маркеры
                    if (mapBtn2ClickState.get() == 1 && stateMapObject != 0) {
                        createTempMarkersForSelectedObject();
                    }
                });
            } else {
                drawAllMapObjects();
                if (mapBtn2ClickState.get() == 1 && stateMapObject != 0) {
                    createTempMarkersForSelectedObject();
                }
            }
        });
    }

    private void drawAllMapObjects() {
        // Очищаем все существующие аннотации
        clearAllMapAnnotations();

        // Рисуем точки (тип 1)
        if (pointsData.get(1) != null && !pointsData.get(1).isEmpty()) {
            drawPoints(pointsData.get(1));
        }

        // Рисуем линии (тип 2)
        if (pointsData.get(2) != null && !pointsData.get(2).isEmpty()) {
            drawLine(pointsData);
        }

        // Рисуем полигоны (тип 3)
        if (pointsData.get(3) != null && !pointsData.get(3).isEmpty()) {
            drawPolygonArea(pointsData);
        }

        // Рисуем миссии (тип 4)
        if (pointsData.get(4) != null && !pointsData.get(4).isEmpty()) {
            drawPZ(pointsData);
        }
        // Рисуем миссии (тип 0) линейка
        if (isMeasuringMode.get() && pointsData.get(0) != null && !pointsData.get(0).isEmpty()) {
            drawMeasuringLines(pointsData);
        }
        Log.d("RedrawMap", "Все объекты перерисованы");
    }
    private void setupCameraChangeListener() {
        if (mapboxMap != null) {
            mapboxMap.addOnCameraChangeListener(new OnCameraChangeListener() {
                @Override
                public void onCameraChanged(@NonNull CameraChangedEventData cameraChangedEventData) {
                    CameraState cameraState = mapboxMap.getCameraState();
                    if (cameraState != null) {
                        // Можно ограничить частоту сохранения, например, раз в 2 секунды
                        saveCameraStateToSharedPreferences();
                    }
                }
            });
        }
    }

    private void updatePolylinePointCoordinates(int type, int missionIndex, int pointIndex,
                                                String missionName, Point newPoint) {

        if (type == 4) { // Для миссий (тип 4)
            List<PointData> missionList = pointsData.get(4);
            if (missionList != null && missionIndex < missionList.size()) {
                PointData mission = missionList.get(missionIndex);

                // Получаем текущие данные миссии
                byte[] missionData = mission.getData();

                // Для типа 4 каждая точка занимает 79 байт
                if (missionData != null && pointIndex * 79 + 16 <= missionData.length) {
                    ByteBuffer buffer = ByteBuffer.wrap(missionData).order(ByteOrder.LITTLE_ENDIAN);

                    // Обновляем широту и долготу в нужном месте
                    buffer.putDouble(pointIndex * 79, newPoint.latitude());     // Позиция 0-7: широта
                    buffer.putDouble(pointIndex * 79 + 8, newPoint.longitude()); // Позиция 8-15: долгота

                    // Обновляем данные в объекте
                    mission.setData(buffer.array());

                    // Обновляем в ViewModel
                    missionPointsViewModel.setFileDataCreate(missionName, mission.getData());

                    // Перерисовываем линию с обновленными координатами
                    drawPZ(pointsData);

                    // ОБНОВЛЯЕМ ВРЕМЕННЫЕ МАРКЕРЫ после перемещения точки
                    if (mapBtn2ClickState.get() == 1 && stateMapObject != 0) {
                        clearTempMarkers();
                        createTempMarkersForSelectedObject();
                    }

                    Toast.makeText(this, "Точка миссии обновлена", Toast.LENGTH_SHORT).show();
                }
            }
        }
        else if (type == 2) { // Для обычных полилиний (тип 2)
            List<PointData> lineList = pointsData.get(2);
            if (lineList != null && missionIndex < lineList.size()) {
                PointData line = lineList.get(missionIndex);

                // Для типа 2 каждая точка занимает 16 байт
                byte[] lineData = line.getData();
                if (lineData != null && pointIndex * 16 + 16 <= lineData.length) {
                    ByteBuffer buffer = ByteBuffer.wrap(lineData).order(ByteOrder.LITTLE_ENDIAN);

                    // Обновляем широту и долготу
                    buffer.putDouble(pointIndex * 16, newPoint.latitude());     // Позиция 0-7: широта
                    buffer.putDouble(pointIndex * 16 + 8, newPoint.longitude()); // Позиция 8-15: долгота

                    // Обновляем данные
                    line.setData(buffer.array());

                    // Перерисовываем линию
                    drawLine(pointsData);

                    // ОБНОВЛЯЕМ ВРЕМЕННЫЕ МАРКЕРЫ после перемещения точки
                    if (mapBtn2ClickState.get() == 1 && stateMapObject != 0) {
                        clearTempMarkers();
                        createTempMarkersForSelectedObject();
                    }
                }
            }
        }
        else if (type == 3){ // ДЛЯ ПОЛИГОНОВ
            List<PointData> polygonList = pointsData.get(3);
            if (polygonList != null && missionIndex < polygonList.size()) {
                PointData polygon = polygonList.get(missionIndex);

                byte[] polygonData = polygon.getData();
                if (polygonData != null && pointIndex * 16 + 16 <= polygonData.length) {
                    ByteBuffer buffer = ByteBuffer.wrap(polygonData).order(ByteOrder.LITTLE_ENDIAN);

                    // Обновляем широту и долготу
                    buffer.putDouble(pointIndex * 16, newPoint.latitude());
                    buffer.putDouble(pointIndex * 16 + 8, newPoint.longitude());

                    // Обновляем данные
                    polygon.setData(buffer.array());

                    // Перерисовываем полигон
                    drawPolygonArea(pointsData);

                    // ОБНОВЛЯЕМ ВРЕМЕННЫЕ МАРКЕРЫ после перемещения точки
                    if (mapBtn2ClickState.get() == 1 && stateMapObject != 0) {
                        clearTempMarkers();
                        createTempMarkersForSelectedObject();
                    }

                    Toast.makeText(this, "Точка полигона обновлена", Toast.LENGTH_SHORT).show();
                }
            }
        }
        else if (type == 1) { // ДЛЯ ОДИНОКИХ ТОЧЕК
            List<PointData> pointList = pointsData.get(1);
            if (pointList != null && missionIndex < pointList.size()) {
                PointData point = pointList.get(missionIndex);

                // Создаем новые данные с обновленными координатами
                ByteBuffer buffer = ByteBuffer.allocate(16);
                buffer.order(ByteOrder.LITTLE_ENDIAN);
                buffer.putDouble(newPoint.latitude());
                buffer.putDouble(newPoint.longitude());

                point.setData(buffer.array());

                // Обновляем в ViewModel
                missionPointsViewModel.setPointsData(pointList);

                // Перерисовываем точки
                drawPoints(pointList);

                Toast.makeText(this, "Точка перемещена", Toast.LENGTH_SHORT).show();
            }
        }
    }
    private void moveEntireObject(String objectName, int objectType, double deltaLat, double deltaLon) {
        List<PointData> objectList = pointsData.get(objectType);
        if (objectList == null || objectList.isEmpty()) {
            Toast.makeText(this, "Нет объектов для перемещения", Toast.LENGTH_SHORT).show();
            return;
        }

        // Находим объект по имени
        PointData objectToMove = null;
        int objectIndex = -1;

        for (int i = 0; i < objectList.size(); i++) {
            if (objectList.get(i).getName().equals(objectName)) {
                objectToMove = objectList.get(i);
                objectIndex = i;
                break;
            }
        }

        if (objectToMove == null) {
            Toast.makeText(this, "Объект не найден: " + objectName, Toast.LENGTH_SHORT).show();
            return;
        }

        // Получаем текущие точки объекта
        List<Point> currentPoints = objectToMove.getPointsList();
        if (currentPoints.isEmpty()) {
            Toast.makeText(this, "Объект не содержит точек", Toast.LENGTH_SHORT).show();
            return;
        }

        // Определяем размер точки в зависимости от типа
        int pointSize;
        switch (objectType) {
            case 4: // Миссия
                pointSize = 79;
                break;
            case 2: // Линия
            case 3: // Полигон
            default:
                pointSize = 16;
                break;
        }

        byte[] originalData = objectToMove.getData();
        if (originalData == null || originalData.length < currentPoints.size() * pointSize) {
            Toast.makeText(this, "Некорректные данные объекта", Toast.LENGTH_SHORT).show();
            return;
        }

        // Создаем новые данные со смещенными координатами
        ByteBuffer buffer = ByteBuffer.allocate(currentPoints.size() * pointSize);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        List<Point> newPoints = new ArrayList<>();

        if (objectType == 4) {
            // Для миссий нужно обрабатывать специальную структуру
            ByteBuffer originalBuffer = ByteBuffer.wrap(originalData).order(ByteOrder.LITTLE_ENDIAN);

            for (int i = 0; i < currentPoints.size(); i++) {
                Point point = currentPoints.get(i);
                double newLat = point.latitude() + deltaLat;
                double newLon = point.longitude() + deltaLon;

                int offset = i * 79;

                // Широта (0-7)
                buffer.putDouble(newLat);
                // Долгота (8-15)
                buffer.putDouble(newLon);

                // Устанавливаем позицию в оригинальном буфере для чтения оставшихся данных
                originalBuffer.position(offset + 16);

                // Копируем остальные данные (16-78) - 63 байта
                for (int j = 0; j < 63; j++) {
                    if (originalBuffer.hasRemaining()) {
                        buffer.put(originalBuffer.get());
                    } else {
                        buffer.put((byte) 0);
                    }
                }

                newPoints.add(Point.fromLngLat(newLon, newLat));
            }
        } else {
            // Для линий и полигонов просто обновляем координаты
            for (Point point : currentPoints) {
                double newLat = point.latitude() + deltaLat;
                double newLon = point.longitude() + deltaLon;

                buffer.putDouble(newLat);
                buffer.putDouble(newLon);
                newPoints.add(Point.fromLngLat(newLon, newLat));
            }
        }

        // Обновляем данные объекта
        objectToMove.setData(buffer.array());

        // Обновляем список
        objectList.set(objectIndex, objectToMove);

        // Перерисовываем объект в зависимости от типа
        switch (objectType) {
            case 2:
                drawLine(pointsData);
                break;
            case 3:
                drawPolygonArea(pointsData);
                break;
            case 4:
                drawPZ(pointsData);
                break;
        }

        // Обновляем маркеры точек
        updateObjectMarkers(objectName, objectType, objectIndex, newPoints);

        // ОБНОВЛЯЕМ ВРЕМЕННЫЕ МАРКЕРЫ после перемещения
        if (mapBtn2ClickState.get() == 1 && stateMapObject != 0) {
            // Сначала очищаем старые временные маркеры
            clearTempMarkers();
            // Создаем новые на обновленном объекте
            createTempMarkersForSelectedObject();
        }

        // Для миссий обновляем данные в ViewModel
        if (objectType == 4) {
            missionPointsViewModel.setFileDataCreate(objectName, objectToMove.getData());
        }

        String typeName = getTypeName(objectType);
        Log.d("MoveObject", typeName + " '" + objectName + "' перемещен на deltaLat=" + deltaLat + ", deltaLon=" + deltaLon);
    }


    /**
     * Обновляет маркеры точек объекта после перемещения
     */
    private void updateObjectMarkers(String objectName, int objectType, int objectIndex, List<Point> newPoints) {
        if (missionPointManager == null || newPoints == null || newPoints.isEmpty()) {
            return;
        }

        // Удаляем старые маркеры этого объекта
        removeObjectMarkers(objectName, objectType);

        // Добавляем новые маркеры
        List<PointData> objectList = pointsData.get(objectType);
        if (objectList != null && objectIndex >= 0 && objectIndex < objectList.size()) {
            PointData object = objectList.get(objectIndex);
            addMissionMarkers(object, objectIndex, objectName, objectType);
        }
    }

    /**
     * Удаляет все маркеры указанного объекта
     */
    private void removeObjectMarkers(String objectName, int objectType) {
        if (missionPointManager == null) return;

        List<PointAnnotation> toRemove = new ArrayList<>();
        List<PointAnnotation> allMarkers = missionPointManager.getAnnotations();

        if (allMarkers != null) {
            for (PointAnnotation marker : allMarkers) {
                JsonElement data = marker.getData();
                if (data != null && data.isJsonObject()) {
                    JsonObject markerData = data.getAsJsonObject();
                    if (markerData.has("type") && markerData.get("type").getAsInt() == objectType &&
                            markerData.has("missionName") && markerData.get("missionName").getAsString().equals(objectName)) {
                        toRemove.add(marker);
                    }
                }
            }

            for (PointAnnotation marker : toRemove) {
                missionPointManager.delete(marker);
            }
        }
    }
    /**
     * Получает точку объекта по индексу
     */
    private Point getObjectPointByIndex(String objectName, int objectType, int pointIndex) {
        List<PointData> objectList = pointsData.get(objectType);
        if (objectList == null) return null;

        for (PointData objectData : objectList) {
            if (objectData.getName().equals(objectName)) {
                return objectData.getPointAtIndex(pointIndex);
            }
        }
        return null;
    }


    /**
     * Перевыделяет последний выделенный объект
     */
    // Просто храним последние данные
    private String lastSelectedName = "";
    private int lastSelectedType = -1; // 1-точка, 2-линия, 3-полигон, 4-миссия
    private int lastSelectedIndex = -1;

    private void addMissionMarkers(PointData mission, int missionIndex, String missionName, int type) {
        AnnotationPlugin annotationPlugin = getAnnotations(mapView);

        removeMissionMarkers(mission);

        int pointCount = mission.getPointsCount();
        boolean isInEditMode = (mapBtn2ClickState.get() == 1 && stateMapObject != 0);

        // Для типов 2, 3, 4 - добавляем все точки с номерами
        if (type == 2 || type == 3 || type == 4) {
            if (missionPointManager == null) {
                missionPointManager = createPointAnnotationManager(annotationPlugin, new AnnotationConfig());
            }
            for (int i = 0; i < pointCount; i++) {
                Point point = mission.getPointAtIndex(i);

                int pointColor;
                if (isActivePointSelected &&
                        missionName.equals(activePointObjectName) &&
                        type == activePointObjectType &&
                        i == activePointIndex) {
                    pointColor = Color.RED; // Активная точка - красная
                } else if (mission.isLineSelected()) {
                    pointColor = Color.BLUE;

                    if ( mission.getPointType() == 4){
                        if(mission.getData()[(i+1)*79-15] == -1){
                            pointColor = Color.GREEN;
                        }
                        if(mission.getData()[(i+1)*79-1] == 2){
                            pointColor = Color.YELLOW;
                        }
                    }


                } else if (isInEditMode && mapRedactMode != 0) {
                    pointColor = Color.RED;
                }else {
                    pointColor = mission.getPointColor();
                }
                Bitmap iconBitmap = createCircleBitmap(pointColor, 28);

                PointAnnotationOptions options = new PointAnnotationOptions()
                        .withPoint(point)
                        .withIconImage(iconBitmap)
                        .withIconSize(1.0)
                        .withTextField(String.valueOf(i + 1))
                        .withTextSize(12.0)
                        .withTextColor(Color.WHITE)
                        .withTextHaloColor(Color.BLACK)
                        .withTextHaloWidth(1.0)
                        .withDraggable(pointRedact && (mapRedactMode == 4 || mapRedactMode == 1));

                PointAnnotation marker = missionPointManager.create(options);

                JsonObject markerData = new JsonObject();
                markerData.addProperty("type", type);
                markerData.addProperty("missionIndex", missionIndex);
                markerData.addProperty("missionName", missionName);
                markerData.addProperty("pointIndex", i);
                marker.setData(markerData);
                missionPointManager.update(marker);
            }
        }
    }

    public void deletePoint(String name, int type, int pointNumber) {
        Log.d("DeletePoint", "Удаление: тип=" + type + ", имя=" + name + ", номер точки=" + pointNumber);

        List<PointData> typeList = pointsData.get(type);
        if (typeList == null || typeList.isEmpty()) {
            Toast.makeText(this, "Нет объектов типа " + type, Toast.LENGTH_SHORT).show();
            return;
        }

        // Находим объект по имени
        PointData objectToEdit = null;
        int objectIndex = -1;

        for (int i = 0; i < typeList.size(); i++) {
            if (typeList.get(i).getName().equals(name)) {
                objectToEdit = typeList.get(i);
                objectIndex = i;
                break;
            }
        }

        if (objectToEdit == null) {
            Toast.makeText(this, "Объект не найден: " + name, Toast.LENGTH_SHORT).show();
            return;
        }

        int totalPoints = objectToEdit.getPointsCount();
        if (pointNumber < 0 || pointNumber >= totalPoints) {
            Toast.makeText(this, "Неверный номер точки: " + pointNumber + " (всего точек: " + totalPoints + ")", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            byte[] originalData = objectToEdit.getData();
            if (originalData == null) {
                Toast.makeText(this, "Данные объекта повреждены", Toast.LENGTH_SHORT).show();
                return;
            }

            int pointSize;
            switch (type) {
                case 4:
                    pointSize = 79;
                    break;
                case 1:
                case 2:
                case 3:
                default:
                    pointSize = 16;
                    break;
            }

            if (type == 1 && totalPoints == 1) {
                typeList.remove(objectIndex);
                // Очищаем аннотацию с карты
                removePointsByName(name);
                // Если список стал пустым, удаляем ключ
                if (typeList.isEmpty()) {
                    pointsData.remove(1);
                }

                // Перерисовываем
                redrawAllMapObjects();
                return;
            }

            int newDataLength = originalData.length - pointSize;
            byte[] newData = new byte[newDataLength];

            System.arraycopy(originalData, 0, newData, 0, pointNumber * pointSize);

            int remainingBytes = originalData.length - ((pointNumber + 1) * pointSize);
            if (remainingBytes > 0) {
                System.arraycopy(
                        originalData,
                        (pointNumber + 1) * pointSize,
                        newData,
                        pointNumber * pointSize,
                        remainingBytes
                );
            }

            objectToEdit.setData(newData);

            if (objectToEdit.isLineSelected() && objectToEdit.getSelectedPointIndex() == pointNumber) {
                objectToEdit.setSelectedPointIndex(-1);
            }

            if (type == 4) {
                missionPointsViewModel.setFileDataCreate(name, newData);
            }

            if (newDataLength == 0) {
                typeList.remove(objectIndex);
            }

            // НЕ ВЫЗЫВАЕМ redrawAllMapObjects() здесь!

        } catch (Exception e) {
            Log.e("DeletePoint", "Ошибка удаления точки: " + e.getMessage(), e);
        }
    }

    private void addPointToEndOfObject(PointData object, String name, int type) {
        int totalPoints = object.getPointsCount();
        byte[] originalData = object.getData();
        int pointSize = (type == 4) ? 79 : 16;


        // Создаем новые данные
        byte[] newData = new byte[originalData.length + pointSize];
        System.arraycopy(originalData, 0, newData, 0, originalData.length);

        ByteBuffer buffer = ByteBuffer.wrap(newData).order(ByteOrder.LITTLE_ENDIAN);
        buffer.position(originalData.length);

        if (totalPoints > 0) {
            // Есть предыдущие точки - добавляем рядом с последней
            Point lastPoint = object.getPointAtIndex(totalPoints - 1);
            buffer.putDouble(lastPoint.latitude() + 0.0020);
            buffer.putDouble(lastPoint.longitude() + 0.0020);
        } else {
            // Первая точка - используем центр камеры
            CameraState cameraState = mapView.getMapboxMap().getCameraState();
            if (cameraState != null) {
                Point center = cameraState.getCenter();
                buffer.putDouble(center.latitude());
                buffer.putDouble(center.longitude());
            } else {
                buffer.putDouble(0.0);
                buffer.putDouble(0.0);
            }
        }

        // Для миссий заполняем параметры
        if (type == 4) {
            fillMissionPointData(buffer, object, Math.max(0, totalPoints - 1));
        }

        // Обновляем объект
        object.setData(newData);

        if (type == 4) {
            missionPointsViewModel.setFileDataCreate(name, newData);
        }

        Toast.makeText(this, "Добавлена точка в " + name, Toast.LENGTH_SHORT).show();
        redrawAllMapObjects();
    }
    private void addPointBetween(PointData object, String name, int type, int insertAfterPoint) {
        // Получаем точки между которыми вставляем
        Point pointBefore = object.getPointAtIndex(insertAfterPoint);
        Point pointAfter = object.getPointAtIndex(insertAfterPoint + 1);

        // Вычисляем середину
        double midLat = (pointBefore.latitude() + pointAfter.latitude()) / 2.0;
        double midLon = (pointBefore.longitude() + pointAfter.longitude()) / 2.0;

        byte[] originalData = object.getData();
        int pointSize = (type == 4) ? 79 : 16;

        // Вставляем точку
        byte[] newData = insertPointIntoData(originalData, insertAfterPoint, type, midLat, midLon, object);
        object.setData(newData);

        if (type == 4) {
            missionPointsViewModel.setFileDataCreate(name, newData);
        }

        Toast.makeText(this,
                "Добавлена точка между " + (insertAfterPoint + 1) + " и " + (insertAfterPoint + 2),
                Toast.LENGTH_SHORT).show();

        redrawAllMapObjects();
    }
    private byte[] insertPointIntoData(byte[] originalData, int insertAfterPoint, int objectType, double lat, double lon, PointData referenceObject) {

        // Определяем размер точки в зависимости от типа объекта
        int pointSize;
        if (objectType == 4) {
            pointSize = 79; // Миссия: 79 байт на точку
        } else {
            pointSize = 16; // Линия/полигон: 16 байт на точку (lat + lon)
        }

        // Создаем новый массив данных (на 1 точку больше)
        byte[] newData = new byte[originalData.length + pointSize];

        // 1. Копируем данные ДО точки вставки
        int copyLengthBefore = (insertAfterPoint + 1) * pointSize;
        System.arraycopy(originalData, 0, newData, 0, copyLengthBefore);

        // 2. Вставляем новую точку
        int insertPosition = copyLengthBefore;
        ByteBuffer buffer = ByteBuffer.wrap(newData).order(ByteOrder.LITTLE_ENDIAN);
        buffer.position(insertPosition);

        // Записываем координаты новой точки
        buffer.putDouble(lat);  // Широта
        buffer.putDouble(lon);  // Долгота

        if (objectType == 4) {
            // Для миссий заполняем остальные 63 байта
            fillMissionPointData(buffer, referenceObject, insertAfterPoint);
        }

        // 3. Копируем данные ПОСЛЕ точки вставки
        int remainingBytes = originalData.length - copyLengthBefore;
        if (remainingBytes > 0) {
            System.arraycopy(
                    originalData,           // источник
                    copyLengthBefore,       // позиция в источнике
                    newData,                // назначение
                    insertPosition + pointSize, // позиция в назначении
                    remainingBytes          // сколько копировать
            );
        }

        return newData;
    }
    private void fillMissionPointData(ByteBuffer buffer, PointData mission, int referencePointIndex) {
        // Получаем данные миссии
        byte[] missionData = mission.getData();
        if (missionData == null || missionData.length < 79) {
            // Если данных нет, заполняем нулями
            fillDefaultMissionData(buffer);
            return;
        }

        // Определяем, откуда брать параметры
        // Лучше брать параметры из следующей точки (referencePointIndex + 1)
        int sourcePointIndex = referencePointIndex + 1;
        int sourceOffset = sourcePointIndex * 79;

        if (sourceOffset + 79 > missionData.length) {
            // Если следующей точки нет, берем предыдущую
            sourcePointIndex = referencePointIndex;
            sourceOffset = sourcePointIndex * 79;
        }

        if (sourceOffset + 79 <= missionData.length) {
            // Копируем параметры из существующей точки
            ByteBuffer sourceBuffer = ByteBuffer.wrap(missionData).order(ByteOrder.LITTLE_ENDIAN);
            sourceBuffer.position(sourceOffset + 16); // Пропускаем координаты (первые 16 байт)

            // Копируем оставшиеся 63 байта
            for (int i = 0; i < 63; i++) {
                if (sourceBuffer.hasRemaining()) {
                    buffer.put(sourceBuffer.get());
                } else {
                    buffer.put((byte) 0);
                }
            }
        } else {
            // Заполняем значениями по умолчанию
            fillDefaultMissionData(buffer);
        }

    }
    private void fillDefaultMissionData(ByteBuffer buffer) {
        // Высота (16-19) - 4 байта
        buffer.putFloat(0.0f);

        // Радиус (20-23) - 4 байта
        buffer.putFloat(0.0f);

        // Loiter time (24-27) - 4 байта
        buffer.putInt(0);

        // Горизонтальная скорость (28-31) - 4 байта
        buffer.putFloat(0.0f);

        // Вертикальная скорость (32-35) - 4 байта
        buffer.putFloat(0.0f);

        // Double field 1 (36-43) - 8 байт
        buffer.putDouble(0.0);

        // Double field 2 (44-51) - 8 байт
        buffer.putDouble(0.0);

        // Float field 1 (52-55) - 4 байта
        buffer.putFloat(0.0f);

        // Float field 2 (56-59) - 4 байта
        buffer.putFloat(0.0f);

        // Integer field (60-63) - 4 байта
        buffer.putInt(0);

        // Byte field 1 (64) - 1 байт
        buffer.put((byte) 0);

        // Byte field 2 (65) - 1 байт
        buffer.put((byte) 0);

        // Float field 3 (66-69) - 4 байта
        buffer.putFloat(0.0f);

        // Float field 4 (70-73) - 4 байта
        buffer.putFloat(0.0f);

        // Float field 5 (74-77) - 4 байта
        buffer.putFloat(0.0f);

        // Тип точки (78) - 1 байт (2 = обычная точка)
        buffer.put((byte) 2);
    }

    private void showDeleteOptionsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Выберите тип удаления");

        // Создаем список опций
        String[] options = {
                "Очистить всю карту",
                "Удалить все объекты на экране",
                "Удалить объекты, касающиеся краев экрана",
                "Удалить выделенный объект"
        };

        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0: // Очистить всю карту
                    clearEntireMap();
                    break;
                case 1: // Удалить все объекты на экране
                    deleteObjectsOnScreen();
                    break;
                case 2: // Удалить объекты, касающиеся краев экрана
                    deleteObjectsTouchingScreenEdges();
                    break;
                case 3: // Удалить выделенный объект
                    deleteSelectedObject();
                    break;
            }
        });

        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    // 1. Очистить всю карту
    private void clearEntireMap() {
        new AlertDialog.Builder(this)
                .setTitle("Очистка карты")
                .setMessage("Вы уверены, что хотите удалить ВСЕ объекты с карты?")
                .setPositiveButton("Да", (dialog, which) -> {
                    // Очищаем все данные
                    pointsData.clear();

                    // Очищаем отображение
                    clearAllMapAnnotations();

                    // Сбрасываем счетчики
                    resetCounters();

                    // Сбрасываем выделения
                    resetSelections();

                    Toast.makeText(this, "Все объекты удалены с карты", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    // 2. Удалить все объекты на экране
    private void deleteObjectsOnScreen() {
        new AlertDialog.Builder(this)
                .setTitle("Удаление объектов на экране")
                .setMessage("Удалить все объекты, которые полностью видны на экране?")
                .setPositiveButton("Да", (dialog, which) -> {
                    int deletedCount = deleteObjectsByBounds(false); // false = полностью в пределах экрана
                    Toast.makeText(this, "Удалено объектов: " + deletedCount, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    // 3. Удалить объекты, касающиеся краев экрана
    private void deleteObjectsTouchingScreenEdges() {
        new AlertDialog.Builder(this)
                .setTitle("Удаление объектов по краям")
                .setMessage("Удалить объекты, которые касаются или пересекают границы экрана?")
                .setPositiveButton("Да", (dialog, which) -> {
                    int deletedCount = deleteObjectsByBounds(true); // true = касаются границ
                    Toast.makeText(this, "Удалено объектов: " + deletedCount, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    // 4. Удалить выделенный объект
    private void deleteSelectedObject() {
        if (lastSelectedType == -1 || lastSelectedName.isEmpty()) {
            Toast.makeText(this, "Нет выделенного объекта для удаления", Toast.LENGTH_SHORT).show();
            return;
        }

        String typeName = getTypeName(lastSelectedType);

        new AlertDialog.Builder(this)
                .setTitle("Удаление объекта")
                .setMessage("Вы уверены, что хотите удалить " + typeName + " '" + lastSelectedName + "'?")
                .setPositiveButton("Да", (dialog, which) -> {
                    // Находим и удаляем объект
                    List<PointData> objectList = pointsData.get(lastSelectedType);
                    if (objectList != null) {
                        boolean found = false;
                        for (int i = 0; i < objectList.size(); i++) {
                            if (objectList.get(i).getName().equals(lastSelectedName)) {
                                objectList.remove(i);
                                found = true;
                                break;
                            }
                        }

                        if (found) {
                            // Если список стал пустым, удаляем ключ
                            if (objectList.isEmpty()) {
                                pointsData.remove(lastSelectedType);
                            }

                            // Удаляем с карты
                            removeObjectFromMap(lastSelectedName, lastSelectedType);

                            // Сбрасываем выделение
                            resetSelections();

                            // Перерисовываем карту
                            redrawAllMapObjects();

                            Toast.makeText(this, typeName + " '" + lastSelectedName + "' удален", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
    // Универсальный метод удаления объектов по границам экрана
    private int deleteObjectsByBounds(boolean touchEdges) {
        if (mapboxMap == null) return 0;

        int deletedCount = 0;

        // Получаем границы видимой области экрана
        CameraState cameraState = mapboxMap.getCameraState();
        double[] bounds = getVisibleBounds(cameraState);
        double minLon = bounds[0];
        double maxLon = bounds[1];
        double minLat = bounds[2];
        double maxLat = bounds[3];

        // Проходим по всем типам объектов
        for (int type = 1; type <= 5; type++) {
            List<PointData> objectList = pointsData.get(type);
            if (objectList == null || objectList.isEmpty()) continue;

            List<PointData> objectsToKeep = new ArrayList<>();

            for (PointData object : objectList) {
                if (shouldDeleteObject(object, minLon, maxLon, minLat, maxLat, touchEdges)) {
                    // Удаляем объект с карты
                    removeObjectFromMap(object.getName(), type);
                    deletedCount++;
                } else {
                    objectsToKeep.add(object);
                }
            }

            // Обновляем список
            if (objectsToKeep.isEmpty()) {
                pointsData.remove(type);
            } else {
                pointsData.put(type, objectsToKeep);
            }
        }

        // Перерисовываем карту
        redrawAllMapObjects();

        return deletedCount;
    }

    // Определяет, нужно ли удалять объект
    private boolean shouldDeleteObject(PointData object, double minLon, double maxLon,
                                       double minLat, double maxLat, boolean touchEdges) {
        List<Point> points = object.getPointsList();
        if (points.isEmpty()) return false;

        // Находим границы объекта
        double objMinLon = Double.MAX_VALUE;
        double objMaxLon = -Double.MAX_VALUE;
        double objMinLat = Double.MAX_VALUE;
        double objMaxLat = -Double.MAX_VALUE;

        for (Point point : points) {
            double lon = point.longitude();
            double lat = point.latitude();

            if (lon < objMinLon) objMinLon = lon;
            if (lon > objMaxLon) objMaxLon = lon;
            if (lat < objMinLat) objMinLat = lat;
            if (lat > objMaxLat) objMaxLat = lat;
        }

        if (touchEdges) {
            // Удаляем если объект касается или пересекает границы экрана
            return objMinLon <= maxLon && objMaxLon >= minLon &&
                    objMinLat <= maxLat && objMaxLat >= minLat;
        } else {
            // Удаляем если объект полностью внутри экрана
            return objMinLon >= minLon && objMaxLon <= maxLon &&
                    objMinLat >= minLat && objMaxLat <= maxLat;
        }
    }


    // Удаляет объект с карты
    private void removeObjectFromMap(String objectName, int objectType) {
        // Удаляем линии
        if (polylineAnnotationManager != null) {
            List<PolylineAnnotation> lines = polylineAnnotationManager.getAnnotations();
            if (lines != null) {
                for (PolylineAnnotation line : lines) {
                    JsonElement data = line.getData();
                    if (data != null && data.isJsonObject()) {
                        JsonObject json = data.getAsJsonObject();
                        if (json.has("name") && json.get("name").getAsString().equals(objectName) &&
                                json.has("type") && json.get("type").getAsInt() == objectType) {
                            polylineAnnotationManager.delete(line);
                        }
                    }
                }
            }
        }

        // Удаляем полигоны
        if (polygonAnnotationManager != null) {
            List<PolygonAnnotation> polygons = polygonAnnotationManager.getAnnotations();
            if (polygons != null) {
                for (PolygonAnnotation polygon : polygons) {
                    JsonElement data = polygon.getData();
                    if (data != null && data.isJsonObject()) {
                        JsonObject json = data.getAsJsonObject();
                        if (json.has("name") && json.get("name").getAsString().equals(objectName) &&
                                json.has("type") && json.get("type").getAsInt() == objectType) {
                            polygonAnnotationManager.delete(polygon);
                        }
                    }
                }
            }
        }

        // Удаляем точки
        if (pointAnnotationManager != null) {
            List<PointAnnotation> points = pointAnnotationManager.getAnnotations();
            if (points != null) {
                for (PointAnnotation point : points) {
                    JsonElement data = point.getData();
                    if (data != null && data.isJsonObject()) {
                        JsonObject json = data.getAsJsonObject();
                        if (json.has("name") && json.get("name").getAsString().equals(objectName) &&
                                json.has("type") && json.get("type").getAsInt() == objectType) {
                            pointAnnotationManager.delete(point);
                        }
                    }
                }
            }
        }

        // Удаляем маркеры миссий
        if (missionPointManager != null) {
            List<PointAnnotation> markers = missionPointManager.getAnnotations();
            if (markers != null) {
                for (PointAnnotation marker : markers) {
                    JsonElement data = marker.getData();
                    if (data != null && data.isJsonObject()) {
                        JsonObject json = data.getAsJsonObject();
                        if (json.has("missionName") && json.get("missionName").getAsString().equals(objectName) &&
                                json.has("type") && json.get("type").getAsInt() == objectType) {
                            missionPointManager.delete(marker);
                        }
                    }
                }
            }
        }
    }

    // Сбрасывает счетчики
    private void resetCounters() {
        pointTypeIncrement1.set(1);
        pointTypeIncrement2.set(1);
        pointTypeIncrement3.set(1);
        pointTypeIncrement4.set(1);
        measuringLineCounter.set(1);

        currentMissionName = "";
        currentLineName = "";
        currentPolygonName = "";
    }

    // Сбрасывает выделения
    private void resetSelections() {
        lastSelectedName = "";
        lastSelectedType = -1;
        lastSelectedIndex = -1;

        // Сбрасываем выделение во всех объектах
        for (int type = 1; type <= 5; type++) {
            List<PointData> objectList = pointsData.get(type);
            if (objectList != null) {
                for (PointData object : objectList) {
                    object.resetVisualState();
                }
            }
        }

        // Сбрасываем выделение миссий
        deselectAllMissions();
    }

    // Получает читаемое название типа объекта
    private String getTypeName(int type) {
        switch (type) {
            case 1: return "Точка";
            case 2: return "Кривая";
            case 3: return "Полигон";
            case 4: return "Задание";
            case 5: return "Полигон (тип 5)";
            case 0: return "Измерительная линия";
            default: return "Объект";
        }
    }

    private void showSaveOptionsDialog(String missionName, boolean isMissionOnly) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Выберите что сохранить");

        // Создаем список опций
        String[] options = {
                "Сохранить ВСЕ объекты",
                "Сохранить объекты на экране",
                "Сохранить объекты, касающиеся экрана"
        };

        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0: // Сохранить ВСЕ объекты
                    saveAllObjects(missionName, isMissionOnly);
                    break;
                case 1: // Сохранить объекты на экране
                    saveObjectsOnScreen(missionName, isMissionOnly, false); // false = полностью на экране
                    break;
                case 2: // Сохранить объекты, касающиеся экрана
                    saveObjectsOnScreen(missionName, isMissionOnly, true); // true = касаются экрана
                    break;
            }
        });

        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void saveAllObjects(String missionName, boolean isMissionOnly) {
        if (isMissionOnly && !missionName.isEmpty()) {
            // Сохраняем только выделенную миссию в BIN
            saveSelectedMissionAsBin(missionName);
        } else {
            // Сохраняем ВСЕ данные в KML (существующий функционал)
            saveAllToKml();
        }
    }

    private void saveSelectedMissionAsBin(String missionName) {
        List<PointData> missionList = pointsData.get(4);
        if (missionList != null) {
            // Находим данные выбранной миссии
            PointData selectedMission = null;
            for (PointData mission : missionList) {
                if (mission.isLineSelected() && mission.getName().equals(missionName)) {
                    selectedMission = mission;
                    break;
                }
            }

            if (selectedMission != null && selectedMission.getData() != null) {
                // Создаем имя файла из названия миссии
                String safeFileName = missionName
                        .replaceAll("[^a-zA-Z0-9а-яА-Я\\s-]", "")
                        .replaceAll("\\s+", "_")
                        .trim();

                if (safeFileName.isEmpty()) {
                    safeFileName = "mission";
                }

                String fileName = safeFileName + ".bin";

                // Создаем Intent для сохранения BIN файла
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/octet-stream");
                intent.putExtra(Intent.EXTRA_TITLE, fileName);

                // Сохраняем данные для экспорта
                exportData = new ArrayList<>();
                exportData.add(selectedMission);

                // Запускаем диалог сохранения
                createDocumentLauncher.launch(intent);

                // Показываем уведомление
                Toast.makeText(this, "Сохранение задания: " + missionName, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveAllToKml() {
        // Существующий код для сохранения всех данных в KML
        List<PointData> allData = new ArrayList<>();

        Log.d("ExportDebug", "=== Начало сбора данных для KML ===");

        // Собираем ВСЕ данные из ВСЕХ типов для KML
        for (int type = 1; type <= 5; type++) {
            List<PointData> list = pointsData.get(type);
            if (list != null && !list.isEmpty()) {
                Log.d("ExportDebug", "Добавляем тип " + type + ": " + list.size() + " объектов");
                allData.addAll(list);

                for (PointData pd : list) {
                    Log.d("ExportDebug", "  Объект: " + pd.getName() +
                            ", тип: " + pd.getPointType() +
                            ", точек: " + pd.getPointsCount());
                }
            }
        }

        Log.d("ExportDebug", "Всего собрано объектов для KML: " + allData.size());

        if (allData.isEmpty()) {
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this,
                        "Нет данных для экспорта. Добавьте точки, линии или полигоны на карту.",
                        Toast.LENGTH_LONG).show();
            });
            return;
        }

        String currentFileName = "export_all.kml";

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/vnd.google-earth.kml+xml");
        intent.putExtra(Intent.EXTRA_TITLE, currentFileName);

        // Сохраняем данные во временную переменную класса
        exportData = allData;

        // Запускаем сохранение
        createDocumentLauncher.launch(intent);
    }

    private void saveObjectsOnScreen(String missionName, boolean isMissionOnly, boolean touchEdges) {
        if (mapboxMap == null) {
            Toast.makeText(this, "Карта не загружена", Toast.LENGTH_SHORT).show();
            return;
        }

        // Получаем границы видимой области экрана
        CameraState cameraState = mapboxMap.getCameraState();
        double[] bounds = getVisibleBounds(cameraState);
        double minLon = bounds[0];
        double maxLon = bounds[1];
        double minLat = bounds[2];
        double maxLat = bounds[3];

        List<PointData> filteredData = new ArrayList<>();

        if (isMissionOnly && !missionName.isEmpty()) {
            // Фильтруем только выделенную миссию
            List<PointData> missionList = pointsData.get(4);
            if (missionList != null) {
                for (PointData mission : missionList) {
                    if (mission.isLineSelected() && mission.getName().equals(missionName)) {
                        if (shouldExportObject(mission, minLon, maxLon, minLat, maxLat, touchEdges)) {
                            filteredData.add(mission);
                        }
                        break;
                    }
                }
            }

            if (!filteredData.isEmpty()) {
                // Сохраняем отфильтрованную миссию как BIN
                saveFilteredMissionAsBin(missionName, filteredData);
            } else {
                Toast.makeText(this, "Выделенная миссия не входит в видимую область", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Фильтруем все объекты
            for (int type = 1; type <= 5; type++) {
                List<PointData> objectList = pointsData.get(type);
                if (objectList == null || objectList.isEmpty()) continue;

                for (PointData object : objectList) {
                    if (shouldExportObject(object, minLon, maxLon, minLat, maxLat, touchEdges)) {
                        filteredData.add(object);
                    }
                }
            }

            if (!filteredData.isEmpty()) {
                // Сохраняем отфильтрованные объекты как KML
                saveFilteredToKml(filteredData, touchEdges);
            } else {
                Toast.makeText(this, "Нет объектов в видимой области", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Определяет, нужно ли экспортировать объект
    private boolean shouldExportObject(PointData object, double minLon, double maxLon,
                                       double minLat, double maxLat, boolean touchEdges) {
        List<Point> points = object.getPointsList();
        if (points.isEmpty()) return false;

        // Находим границы объекта
        double objMinLon = Double.MAX_VALUE;
        double objMaxLon = -Double.MAX_VALUE;
        double objMinLat = Double.MAX_VALUE;
        double objMaxLat = -Double.MAX_VALUE;

        for (Point point : points) {
            double lon = point.longitude();
            double lat = point.latitude();

            if (lon < objMinLon) objMinLon = lon;
            if (lon > objMaxLon) objMaxLon = lon;
            if (lat < objMinLat) objMinLat = lat;
            if (lat > objMaxLat) objMaxLat = lat;
        }

        if (touchEdges) {
            // Экспортируем если объект касается или пересекает границы экрана
            return objMinLon <= maxLon && objMaxLon >= minLon &&
                    objMinLat <= maxLat && objMaxLat >= minLat;
        } else {
            // Экспортируем если объект полностью внутри экрана
            return objMinLon >= minLon && objMaxLon <= maxLon &&
                    objMinLat >= minLat && objMaxLat <= maxLat;
        }
    }

    private void saveFilteredMissionAsBin(String missionName, List<PointData> filteredData) {
        if (filteredData.isEmpty() || filteredData.get(0).getData() == null) {
            Toast.makeText(this, "Нет данных для сохранения", Toast.LENGTH_SHORT).show();
            return;
        }

        // Создаем имя файла
        String fileName = missionName + ".bin";

        // Создаем Intent для сохранения BIN файла
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/octet-stream");
        intent.putExtra(Intent.EXTRA_TITLE, fileName);

        // Сохраняем данные для экспорта
        exportData = filteredData;

        // Запускаем диалог сохранения
        createDocumentLauncher.launch(intent);

        Toast.makeText(this, "Сохранение миссии с экрана: " + missionName, Toast.LENGTH_SHORT).show();
    }

    private void saveFilteredToKml(List<PointData> filteredData, boolean touchEdges) {
        if (filteredData.isEmpty()) {
            Toast.makeText(this, "Нет данных для экспорта", Toast.LENGTH_SHORT).show();
            return;
        }

        String areaType = touchEdges ? "touching" : "inside";
        String currentFileName = "export.kml";

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/vnd.google-earth.kml+xml");
        intent.putExtra(Intent.EXTRA_TITLE, currentFileName);

        // Сохраняем данные во временную переменную класса
        exportData = filteredData;

        // Запускаем сохранение
        createDocumentLauncher.launch(intent);

        String message = touchEdges ?
                "Сохранение объектов, касающихся экрана" :
                "Сохранение объектов на экране";
        Toast.makeText(this, message + " (" + filteredData.size() + " объектов)", Toast.LENGTH_SHORT).show();
    }

    private double[] getVisibleBounds(CameraState cameraState) {
        // Получаем центр и зум
        Point center = cameraState.getCenter();
        double zoom = cameraState.getZoom();

        // Примерные расчеты границ
        double lonDelta = 360.0 / Math.pow(2, zoom) / 2.0;
        double latDelta = lonDelta * 0.6; // Примерное соотношение

        double minLon = center.longitude() - lonDelta;
        double maxLon = center.longitude() + lonDelta;
        double minLat = center.latitude() - latDelta;
        double maxLat = center.latitude() + latDelta;

        return new double[]{minLon, maxLon, minLat, maxLat};
    }
    private void handleMissionPointClick(PointAnnotation annotation) {
        JsonElement data = annotation.getData();
        if (data == null || !data.isJsonObject()) return;

        JsonObject markerData = data.getAsJsonObject();
        int missionIndex = markerData.get("missionIndex").getAsInt();
        String missionName = markerData.get("missionName").getAsString();
        int pointIndex = markerData.get("pointIndex").getAsInt();

        List<PointData> missionList = pointsData.get(4);
        if (missionList != null && missionIndex < missionList.size()) {
            PointData mission = missionList.get(missionIndex);
            mission.setSelectedPointIndex(pointIndex);

            byte[] missionData = mission.getData();

            // ИЗМЕНЕНО: передаем индекс выбранной точки
            missionPointsViewModel.setFileDataCreate(missionName, missionData, pointIndex);

            // ДОБАВЬТЕ ЭТУ СТРОКУ - сохраняем выделение объекта
            lastSelectedName = missionName;
            lastSelectedType = 4;
            lastSelectedIndex = missionIndex;

            Fragment newFragment = new MissionCreateFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, newFragment)
                    .addToBackStack(null)
                    .commit();
        }
    }

    /**
     * Создает временные маркеры (пустые кружки) на середине каждого сегмента выделенного объекта
     */
    private void createTempMarkersForSelectedObject() {
        if (tempPointManager == null) {
            AnnotationPlugin annotationPlugin = getAnnotations(mapView);
            tempPointManager = createPointAnnotationManager(annotationPlugin, new AnnotationConfig());
        }

        clearTempMarkers();

        if (lastSelectedType == -1 || lastSelectedName.isEmpty()) {
            return;
        }

        List<PointData> objectList = pointsData.get(lastSelectedType);
        if (objectList == null || lastSelectedIndex < 0 || lastSelectedIndex >= objectList.size()) {
            return;
        }

        PointData selectedObject = objectList.get(lastSelectedIndex);
        List<Point> points = selectedObject.getPointsList();

        if (points.size() < 2) return;

        List<TempPointInfo> tempPoints = new ArrayList<>();

        // Для каждого сегмента между точками создаем временную точку посередине
        for (int i = 0; i < points.size() - 1; i++) {
            Point p1 = points.get(i);
            Point p2 = points.get(i + 1);

            double midLat = (p1.latitude() + p2.latitude()) / 2.0;
            double midLon = (p1.longitude() + p2.longitude()) / 2.0;
            Point midPoint = Point.fromLngLat(midLon, midLat);

            Bitmap emptyCircleBitmap = createEmptyCircleBitmap(28);

            PointAnnotationOptions options = new PointAnnotationOptions()
                    .withPoint(midPoint)
                    .withIconImage(emptyCircleBitmap)
                    .withIconSize(1.0)
                    .withDraggable(false);

            PointAnnotation marker = tempPointManager.create(options);

            TempPointInfo tempInfo = new TempPointInfo(midPoint, i,
                    lastSelectedName, lastSelectedType, lastSelectedIndex);
            tempPoints.add(tempInfo);

            JsonObject markerData = new JsonObject();
            markerData.addProperty("type", "temp");
            markerData.addProperty("objectName", lastSelectedName);
            markerData.addProperty("objectType", lastSelectedType);
            markerData.addProperty("segmentIndex", i);
            marker.setData(markerData);

            tempPointManager.update(marker);
        }

        // Для полигонов (тип 3) добавляем замыкающий сегмент между последней и первой точкой
        if (lastSelectedType == 3 && points.size() >= 3) {
            Point p1 = points.get(points.size() - 1); // последняя точка
            Point p2 = points.get(0); // первая точка

            double midLat = (p1.latitude() + p2.latitude()) / 2.0;
            double midLon = (p1.longitude() + p2.longitude()) / 2.0;
            Point midPoint = Point.fromLngLat(midLon, midLat);

            Bitmap emptyCircleBitmap = createEmptyCircleBitmap(28);

            PointAnnotationOptions options = new PointAnnotationOptions()
                    .withPoint(midPoint)
                    .withIconImage(emptyCircleBitmap)
                    .withIconSize(1.0)
                    .withDraggable(false);

            PointAnnotation marker = tempPointManager.create(options);

            // Используем индекс points.size() - 1 для замыкающего сегмента
            TempPointInfo tempInfo = new TempPointInfo(midPoint, points.size() - 1,
                    lastSelectedName, lastSelectedType, lastSelectedIndex);
            tempPoints.add(tempInfo);

            JsonObject markerData = new JsonObject();
            markerData.addProperty("type", "temp");
            markerData.addProperty("objectName", lastSelectedName);
            markerData.addProperty("objectType", lastSelectedType);
            markerData.addProperty("segmentIndex", points.size() - 1);
            marker.setData(markerData);

            tempPointManager.update(marker);

            Log.d("TempMarkers", "Добавлен замыкающий маркер для полигона между точками " +
                    (points.size() - 1) + " и 0");
        }

        tempPointsMap.put(lastSelectedName, tempPoints);
        Log.d("TempMarkers", "Создано " + tempPoints.size() + " временных маркеров для " + lastSelectedName);
    }
    /**
     * Создает пустой кружок (только контур, прозрачный внутри)
     */
    private Bitmap createEmptyCircleBitmap(int radius) {
        Bitmap bitmap = Bitmap.createBitmap(radius * 2, radius * 2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // Рисуем прозрачный фон
        canvas.drawColor(Color.TRANSPARENT);

        // Рисуем контур круга
        Paint paint = new Paint();
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3);
        paint.setAntiAlias(true);
        canvas.drawCircle(radius, radius, radius - 2, paint);

        return bitmap;
    }

    /**
     * Превращает временную точку в реальную
     */
    private void convertTempPointToReal(PointAnnotation tempMarker, TempPointInfo tempInfo) {
        if (tempInfo == null) return;

        // Сохраняем информацию о текущем выделении
        String savedName = lastSelectedName;
        int savedType = lastSelectedType;
        int savedIndex = lastSelectedIndex;

        // Удаляем временный маркер
        if (tempPointManager != null) {
            tempPointManager.delete(tempMarker);
        }

        // Удаляем из хранилища
        List<TempPointInfo> tempPoints = tempPointsMap.get(tempInfo.objectName);
        if (tempPoints != null) {
            tempPoints.removeIf(t -> t.segmentIndex == tempInfo.segmentIndex);
            if (tempPoints.isEmpty()) {
                tempPointsMap.remove(tempInfo.objectName);
            }
        }

        // Добавляем реальную точку в объект (этот метод теперь тоже будет восстанавливать выделение)
        addPointToObjectAtSegment(tempInfo.objectName, tempInfo.objectType, tempInfo.segmentIndex, tempInfo.point);


        // Перерисовываем
        if (lastSelectedType == 2) {
            drawLine(pointsData);
        } else if (lastSelectedType == 4) {
            drawPZ(pointsData);
        }

        // ВОССТАНАВЛИВАЕМ ВЫДЕЛЕНИЕ
        restoreSelection(savedName, savedType, savedIndex);

        // Обновляем временные маркеры
        if (stateMapObject != 0) {
            clearTempMarkers();
            createTempMarkersForSelectedObject();
        }




        Toast.makeText(this, "Точка добавлена", Toast.LENGTH_SHORT).show();
    }

    /**
     * Добавляет точку в объект в указанную позицию (после segmentIndex)
     */
    private void addPointToObjectAtSegment(String objectName, int objectType, int segmentIndex, Point newPoint) {
        List<PointData> objectList = pointsData.get(objectType);
        if (objectList == null) return;

        // Сохраняем информацию о выделении
        String savedName = lastSelectedName;
        int savedType = lastSelectedType;
        int savedIndex = lastSelectedIndex;

        PointData targetObject = null;
        int objectIndex = -1;

        for (int i = 0; i < objectList.size(); i++) {
            if (objectList.get(i).getName().equals(objectName)) {
                targetObject = objectList.get(i);
                objectIndex = i;
                break;
            }
        }

        if (targetObject == null) return;

        int pointSize = (objectType == 4) ? 79 : 16;
        byte[] originalData = targetObject.getData();

        int insertPosition = (segmentIndex + 1) * pointSize;
        byte[] newData = new byte[originalData.length + pointSize];

        System.arraycopy(originalData, 0, newData, 0, insertPosition);

        ByteBuffer buffer = ByteBuffer.wrap(newData).order(ByteOrder.LITTLE_ENDIAN);
        buffer.position(insertPosition);
        buffer.putDouble(newPoint.latitude());
        buffer.putDouble(newPoint.longitude());

        if (objectType == 4) {
            fillMissionPointDataFromNeighbor(buffer, targetObject, segmentIndex);
        }

        System.arraycopy(originalData, insertPosition, newData, insertPosition + pointSize,
                originalData.length - insertPosition);

        targetObject.setData(newData);

        if (objectType == 4) {
            missionPointsViewModel.setFileDataCreate(objectName, newData);
        }

        // ВОССТАНАВЛИВАЕМ ВЫДЕЛЕНИЕ
        restoreSelection(savedName, savedType, savedIndex);

        Log.d("AddPoint", "Точка добавлена в " + objectName + " после сегмента " + segmentIndex);
    }
    /**
     * Заполняет данные для новой точки миссии на основе соседних точек
     */
    private void fillMissionPointDataFromNeighbor(ByteBuffer buffer, PointData mission, int segmentIndex) {
        byte[] missionData = mission.getData();
        int pointSize = 79;

        // Берем параметры из следующей точки (или из предыдущей, если следующей нет)
        int sourceIndex = Math.min(segmentIndex + 1, mission.getPointsCount() - 1);
        int sourceOffset = sourceIndex * pointSize;

        if (sourceOffset + pointSize <= missionData.length) {
            // Копируем параметры (пропуская координаты)
            for (int i = 16; i < pointSize; i++) {
                if (sourceOffset + i < missionData.length) {
                    buffer.put(missionData[sourceOffset + i]);
                } else {
                    buffer.put((byte) 0);
                }
            }
        } else {
            // Заполняем значениями по умолчанию
            for (int i = 0; i < pointSize - 16; i++) {
                buffer.put((byte) 0);
            }
        }
    }
    /**
     * Очищает все временные маркеры
     */
    private void clearTempMarkers() {
        if (tempPointManager != null) {
            List<PointAnnotation> markers = tempPointManager.getAnnotations();
            if (markers != null) {
                for (PointAnnotation marker : markers) {
                    tempPointManager.delete(marker);
                }
            }
        }
        tempPointsMap.clear();
    }

    private void addPointToEndOfSelectedObject() {
        if (lastSelectedType == -1 || lastSelectedName.isEmpty()) {
            Toast.makeText(this, "Сначала выделите объект", Toast.LENGTH_SHORT).show();
            return;
        }

        // Сохраняем информацию о выделении
        String savedName = lastSelectedName;
        int savedType = lastSelectedType;
        int savedIndex = lastSelectedIndex;

        List<PointData> objectList = pointsData.get(lastSelectedType);
        if (objectList == null || lastSelectedIndex < 0 || lastSelectedIndex >= objectList.size()) {
            Toast.makeText(this, "Объект не найден", Toast.LENGTH_SHORT).show();
            return;
        }

        PointData selectedObject = objectList.get(lastSelectedIndex);

        CameraState cameraState = mapView.getMapboxMap().getCameraState();
        if (cameraState == null) return;

        Point center = cameraState.getCenter();
        double newLat = center.latitude();
        double newLon = center.longitude();

        int pointSize = (lastSelectedType == 4) ? 79 : 16;
        byte[] originalData = selectedObject.getData();
        byte[] newData = new byte[originalData.length + pointSize];

        System.arraycopy(originalData, 0, newData, 0, originalData.length);

        ByteBuffer buffer = ByteBuffer.wrap(newData).order(ByteOrder.LITTLE_ENDIAN);
        buffer.position(originalData.length);
        buffer.putDouble(newLat);
        buffer.putDouble(newLon);

        if (lastSelectedType == 4) {
            if (selectedObject.getPointsCount() > 0) {
                fillMissionPointDataFromNeighbor(buffer, selectedObject, selectedObject.getPointsCount() - 1);
            } else {
                fillDefaultMissionData(buffer);
            }
        }

        selectedObject.setData(newData);

        if (lastSelectedType == 4) {
            missionPointsViewModel.setFileDataCreate(lastSelectedName, newData);
        }

        // Перерисовываем
        if (lastSelectedType == 2) {
            drawLine(pointsData);
        } else if (lastSelectedType == 4) {
            drawPZ(pointsData);
        }

        // ВОССТАНАВЛИВАЕМ ВЫДЕЛЕНИЕ
        restoreSelection(savedName, savedType, savedIndex);

        // Обновляем временные маркеры
        if (stateMapObject != 0) {
            clearTempMarkers();
            createTempMarkersForSelectedObject();
        }

        Toast.makeText(this, "Точка добавлена в конец", Toast.LENGTH_SHORT).show();
    }
    /**
     * Добавляет точку в начало выделенного объекта (полилинии или миссии)
     * Использует текущий центр камеры
     */
    private void addPointToBeginningOfSelectedObject() {
        if (lastSelectedType == -1 || lastSelectedName.isEmpty()) {
            Toast.makeText(this, "Сначала выделите объект", Toast.LENGTH_SHORT).show();
            return;
        }

        // Сохраняем информацию о выделении
        String savedName = lastSelectedName;
        int savedType = lastSelectedType;
        int savedIndex = lastSelectedIndex;

        List<PointData> objectList = pointsData.get(lastSelectedType);
        if (objectList == null || lastSelectedIndex < 0 || lastSelectedIndex >= objectList.size()) {
            Toast.makeText(this, "Объект не найден", Toast.LENGTH_SHORT).show();
            return;
        }

        PointData selectedObject = objectList.get(lastSelectedIndex);

        CameraState cameraState = mapView.getMapboxMap().getCameraState();
        if (cameraState == null) return;

        Point center = cameraState.getCenter();
        double newLat = center.latitude();
        double newLon = center.longitude();

        int pointSize = (lastSelectedType == 4) ? 79 : 16;
        byte[] originalData = selectedObject.getData();
        byte[] newData = new byte[originalData.length + pointSize];

        ByteBuffer buffer = ByteBuffer.wrap(newData).order(ByteOrder.LITTLE_ENDIAN);
        buffer.putDouble(newLat);
        buffer.putDouble(newLon);

        if (lastSelectedType == 4) {
            if (selectedObject.getPointsCount() > 0) {
                fillMissionPointDataFromNeighbor(buffer, selectedObject, 0);
            } else {
                fillDefaultMissionData(buffer);
            }
        }

        System.arraycopy(originalData, 0, newData, pointSize, originalData.length);

        selectedObject.setData(newData);

        if (lastSelectedType == 4) {
            missionPointsViewModel.setFileDataCreate(lastSelectedName, newData);
        }

        // Перерисовываем
        if (lastSelectedType == 2) {
            drawLine(pointsData);
        } else if (lastSelectedType == 4) {
            drawPZ(pointsData);
        }

        // ВОССТАНАВЛИВАЕМ ВЫДЕЛЕНИЕ
        restoreSelection(savedName, savedType, savedIndex);

        // Обновляем временные маркеры
        if (stateMapObject != 0) {
            clearTempMarkers();
            createTempMarkersForSelectedObject();
        }

        Toast.makeText(this, "Точка добавлена в начало", Toast.LENGTH_SHORT).show();
    }

    /**
     * Восстанавливает выделение объекта после операций редактирования
     */
    private void restoreSelection(String objectName, int objectType, int objectIndex) {
        if (objectType == -1 || objectName.isEmpty() || objectIndex == -1) {
            return;
        }

        List<PointData> objectList = pointsData.get(objectType);
        if (objectList == null || objectIndex >= objectList.size()) {
            return;
        }

        PointData object = objectList.get(objectIndex);

        // Восстанавливаем выделение
        object.setLineSelected(true);
        object.setLineColor(Color.GREEN);
        object.setPointColor(Color.BLUE);

        // Восстанавливаем lastSelected поля
        lastSelectedName = objectName;
        lastSelectedType = objectType;
        lastSelectedIndex = objectIndex;

        // Для точек (тип 1) используем другой менеджер
        if (objectType == 1) {
            // Перерисовываем точки с новым цветом
            drawPoints(objectList);
        } else {
            // Для линий, полигонов, миссий
            removeMissionMarkers(object);
            addMissionMarkers(object, objectIndex, objectName, objectType);
        }

        // Для миссий обновляем ViewModel
        if (objectType == 4) {
            missionPointsViewModel.setIsMissionSelected(true);
        }

        // Перерисовываем объект в зависимости от типа
        if (objectType == 2) {
            drawLine(pointsData);
        } else if (objectType == 3) {
            drawPolygonArea(pointsData);
        } else if (objectType == 4) {
            drawPZ(pointsData);
        }
        // Для типа 1 уже перерисовали выше

        Log.d("RestoreSelection", "Восстановлено выделение для " + objectName + " (тип " + objectType + ")");
    }


    /**
     * Копирует DocumentFile во временный файл
     */
    private File copyDocumentToTempFile(DocumentFile source, File destDir) {
        try {
            String name = source.getName();
            if (name == null) return null;

            File destFile = new File(destDir, name);
            try (InputStream is = getContentResolver().openInputStream(source.getUri());
                 FileOutputStream os = new FileOutputStream(destFile)) {
                byte[] buffer = new byte[8192];
                int length;
                while ((length = is.read(buffer)) > 0) {
                    os.write(buffer, 0, length);
                }
            }
            return destFile;
        } catch (IOException e) {
            Log.e(TAG, "Ошибка копирования: " + source.getName(), e);
            return null;
        }
    }




    /**
     * Основной метод обработки выбранной папки
     */
  private void handleSelectedFolder(Uri folderUri) {
      try {
          getContentResolver().takePersistableUriPermission(folderUri,
                  Intent.FLAG_GRANT_READ_URI_PERMISSION);

          DocumentFile pickedDir = DocumentFile.fromTreeUri(this, folderUri);
          if (pickedDir == null) {
              Toast.makeText(this, "Не удалось открыть папку", Toast.LENGTH_SHORT).show();
              return;
          }

          File tempDir = new File(getCacheDir(), "geotiff_" + System.currentTimeMillis());
          tempDir.mkdirs();

          Map<String, File> tiffFiles = new HashMap<>();
          Map<String, File> worldFiles = new HashMap<>();

          // Сканируем файлы
          for (DocumentFile file : pickedDir.listFiles()) {
              String name = file.getName();
              if (name == null) continue;

              String lowerName = name.toLowerCase(Locale.ROOT);

              // Получаем имя БЕЗ расширения
              String baseName = name;
              int dotIndex = baseName.lastIndexOf('.');
              if (dotIndex > 0) {
                  baseName = baseName.substring(0, dotIndex);
              }
              baseName = baseName.trim();

              // TIFF/PNG файлы
              if (lowerName.endsWith(".tif") || lowerName.endsWith(".tiff") || lowerName.endsWith(".png")) {
                  File tiffFile = copyDocumentToTempFile(file, tempDir);
                  if (tiffFile != null && tiffFile.exists()) {
                      tiffFiles.put(baseName, tiffFile);
                      Log.d(TAG, "TIFF добавлен: '" + baseName + "'");
                  }
              }
              // World файлы
              else if (lowerName.endsWith(".@@@") ||
                      lowerName.endsWith(".jgw") ||
                      lowerName.endsWith(".pgw") ||
                      lowerName.endsWith(".wld")) {
                  File worldFile = copyDocumentToTempFile(file, tempDir);
                  if (worldFile != null && worldFile.exists()) {
                      worldFiles.put(baseName, worldFile);
                      Log.d(TAG, "World добавлен: '" + baseName + "'");
                  }
              }
          }

          Log.d(TAG, "Найдено TIFF файлов: " + tiffFiles.size());
          Log.d(TAG, "Найдено World файлов: " + worldFiles.size());

          // Загружаем пары — ИСПРАВЛЕННАЯ ЛОГИКА
          int loadedCount = 0;

          for (String tiffKey : tiffFiles.keySet()) {
              File tiffFile = tiffFiles.get(tiffKey);

              // Ищем соответствующий world файл
              File matchedWorldFile = null;
              String matchedWorldKey = null;

              // Способ 1: по полному совпадению имени
              if (worldFiles.containsKey(tiffKey)) {
                  matchedWorldFile = worldFiles.get(tiffKey);
                  matchedWorldKey = tiffKey;
                  Log.d(TAG, "Совпадение по полному имени: " + tiffKey);
              }
              // Способ 2: world файл начинается с имени TIFF
              else {
                  for (String worldKey : worldFiles.keySet()) {
                      if (worldKey.startsWith(tiffKey)) {
                          matchedWorldFile = worldFiles.get(worldKey);
                          matchedWorldKey = worldKey;
                          Log.d(TAG, "Совпадение по префиксу: " + tiffKey + " -> " + worldKey);
                          break;
                      }
                  }
              }

              // Способ 3: если world файл один, берем его
              if (matchedWorldFile == null && worldFiles.size() == 1) {
                  matchedWorldFile = worldFiles.values().iterator().next();
                  matchedWorldKey = worldFiles.keySet().iterator().next();
                  Log.d(TAG, "Используем единственный world файл: " + matchedWorldKey);
              }

              if (tiffFile != null && matchedWorldFile != null) {
                  Log.d(TAG, "Найдена пара: TIFF='" + tiffKey + "' + World='" + matchedWorldKey + "'");

                  // Получаем размеры изображения
                  BitmapFactory.Options options = new BitmapFactory.Options();
                  options.inJustDecodeBounds = true;
                  BitmapFactory.decodeFile(tiffFile.getAbsolutePath(), options);
                  int imageWidth = options.outWidth;
                  int imageHeight = options.outHeight;

                  if (imageWidth > 0 && imageHeight > 0) {
                      List<List<Double>> coordinates = parseCoordinatesFromWorldFile(matchedWorldFile, imageWidth, imageHeight);
                      if (tiffFile != null && matchedWorldFile != null) {
                          Log.d(TAG, "Найдена пара: TIFF='" + tiffKey + "' + World='" + matchedWorldKey + "'");
                          processGeoTiffWithTiling(tiffFile, matchedWorldFile, tiffKey);
                          loadedCount++;
                      }
                  }
              } else {
                  Log.w(TAG, "Нет пары для TIFF: " + tiffKey);
              }
          }

          final int finalLoadedCount = loadedCount;
          runOnUiThread(() -> {
              if (finalLoadedCount > 0) {
                  Toast.makeText(this, "Загружено GeoTIFF: " + finalLoadedCount, Toast.LENGTH_SHORT).show();
              } else {
                  Toast.makeText(this, "Не найдено пар TIFF+world файл", Toast.LENGTH_LONG).show();
              }
          });

          // Очищаем временную папку через 5 секунд
          new Handler(Looper.getMainLooper()).postDelayed(() -> {
              deleteRecursive(tempDir);
          }, 5000);

      } catch (Exception e) {
          Log.e(TAG, "Ошибка", e);
          Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
      }
  }

    /**
     * Обработка GeoTIFF с созданием тайлов
     */
    private void processGeoTiffWithTiling(File tiffFile, File worldFile, String key) {
        if (isSlicingInProgress) {
            Toast.makeText(this, "Нарезка уже выполняется, подождите...", Toast.LENGTH_SHORT).show();
            return;
        }

        isSlicingInProgress = true;
        currentSlicingKey = key;

        // Показываем прогресс
        AlertDialog progressDialog = new AlertDialog.Builder(this)
                .setTitle("Обработка карты")
                .setMessage("Нарезка тайлов для " + key + "...\nЭто может занять несколько минут.")
                .setCancelable(false)
                .create();
        progressDialog.show();

        new Thread(() -> {
            try {
                // 1. Получаем размеры изображения
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(tiffFile.getAbsolutePath(), options);
                int imageWidth = options.outWidth;
                int imageHeight = options.outHeight;

                if (imageWidth <= 0 || imageHeight <= 0) {
                    runOnUiThread(() -> {
                        progressDialog.dismiss();
                        Toast.makeText(MainActivity.this, "Ошибка: не удалось прочитать размеры изображения", Toast.LENGTH_LONG).show();
                    });
                    isSlicingInProgress = false;
                    return;
                }

                // 2. Парсим world-файл
                List<List<Double>> coordinates = parseCoordinatesFromWorldFile(worldFile, imageWidth, imageHeight);
                if (coordinates == null) {
                    runOnUiThread(() -> {
                        progressDialog.dismiss();
                        Toast.makeText(MainActivity.this, "Ошибка: не удалось прочитать world-файл", Toast.LENGTH_LONG).show();
                    });
                    isSlicingInProgress = false;
                    return;
                }

                // 3. Создаем папку для тайлов
                File tilesBaseDir = new File(getExternalFilesDir(null), "maps");
                if (!tilesBaseDir.exists()) {
                    tilesBaseDir.mkdirs();
                }

                String safeKey = key.replaceAll("[^a-zA-Z0-9]", "_");
                File tilesDir = new File(tilesBaseDir, safeKey);

                // 4. Проверяем, есть ли уже тайлы
                boolean tilesExist = new File(tilesDir, "0/0/0.png").exists();

                if (!tilesExist) {
                    // 5. Конвертируем TIFF в PNG
                    Bitmap bitmap = convertTiffToBitmap(tiffFile);
                    if (bitmap == null) {
                        runOnUiThread(() -> {
                            progressDialog.dismiss();
                            Toast.makeText(MainActivity.this, "Ошибка: не удалось загрузить TIFF файл", Toast.LENGTH_LONG).show();
                        });
                        isSlicingInProgress = false;
                        return;
                    }

                    // 6. Нарезаем на тайлы (только один уровень зума для начала)
                    // Для простоты нарезаем только для зума 10-18
                ///    runOnUiThread(() -> progressDialog.setMessage("Нарезка тайлов для " + key + "...\nЭто может занять время."));

                    sliceBitmapToTiles(bitmap, tilesDir, coordinates);
                    createDummyTiles(tilesDir);
                    debugTileStructure(tilesDir);
                    bitmap.recycle();
                }

                // 7. Добавляем на карту
                runOnUiThread(() -> {
                    addTilesToMap(tilesDir.getAbsolutePath(), coordinates);
                    testSimpleTile();
                    drawAreaPolygon(coordinates);
                    progressDialog.dismiss();
                    Toast.makeText(MainActivity.this, "Карта '" + key + "' загружена", Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {
                Log.e("GeoTiff", "Ошибка: " + e.getMessage(), e);
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Toast.makeText(MainActivity.this, "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            } finally {
                isSlicingInProgress = false;
            }
        }).start();
    }
    /**
     * Конвертирует TIFF файл в Bitmap
     */
    private Bitmap convertTiffToBitmap(File tiffFile) {
        try {
            // Пробуем через BitmapFactory (может не работать с TIFF)
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap bitmap = BitmapFactory.decodeFile(tiffFile.getAbsolutePath(), options);

            if (bitmap != null) {
                return bitmap;
            }

            // Если не сработало, пробуем через ImageDecoder (Android 13+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ImageDecoder.Source source = ImageDecoder.createSource(tiffFile);
                return ImageDecoder.decodeBitmap(source);
            }

            return null;

        } catch (Exception e) {
            Log.e("GeoTiff", "Ошибка конвертации TIFF: " + e.getMessage());
            return null;
        }
    }


    // Затем замените функцию metersToLonLat() на:
    /**
     * Конвертация координат из МСК-67 (зона 3) в WGS84 (градусы)
     * @param x координата X в метрах (долгота в МСК-67, ~36,463,060)
     * @param y координата Y в метрах (широта в МСК-67, ~6,023,164)
     * @return массив [долгота, широта] в градусах
     */
    private double[] metersToLonLat(double x, double y) {
        // Параметры МСК-67 для Смоленской области (зона 3)
        // Осевой меридиан: 32.5°, ложный восток: 3650000 (с учетом кода региона 36)
        final double lon0 = 32.5;           // Осевой меридиан зоны в градусах
        final double a = 6378245.0;         // Большая полуось эллипсоида Красовского
        final double alpha = 1.0 / 298.3;   // Сжатие эллипсоида Красовского
        final double e2 = 2 * alpha - alpha * alpha;  // Квадрат эксцентриситета

        // Параметры зоны
        final double zoneNumber = 36.0;      // Код региона (должен быть удален из X)
        final double falseEasting = 3650000.0; // Ложный восток (с учетом кода зоны)

        // Удаляем номер зоны из координаты X
        double metersX = x - falseEasting;
        double metersY = y;

        Log.d(TAG, "МСК-67 после удаления зоны: X=" + metersX + ", Y=" + metersY);

        // Вычисляем долготу
        double lon = lon0 + (metersX / (a * Math.cos(Math.toRadians(0)))) * (180.0 / Math.PI);

        // Вычисляем широту (приближенная формула для Гаусса-Крюгера)
        double latRad = metersY / a;
        double lat = Math.toDegrees(latRad);

        // Корректировка широты (итеративный метод)
        for (int i = 0; i < 5; i++) {
            double sinLat = Math.sin(latRad);
            double N = a / Math.sqrt(1 - e2 * sinLat * sinLat);
            double M = a * ((1 - e2/4 - 3*e2*e2/64 - 5*e2*e2*e2/256) * latRad
                    - (3*e2/8 + 3*e2*e2/32 + 45*e2*e2*e2/1024) * Math.sin(2*latRad)
                    + (15*e2*e2/256 + 45*e2*e2*e2/1024) * Math.sin(4*latRad)
                    - (35*e2*e2*e2/3072) * Math.sin(6*latRad));

            double deltaLat = (metersY - M) / N;
            latRad = latRad + deltaLat;
            if (Math.abs(deltaLat) < 1e-12) break;
        }

        lat = Math.toDegrees(latRad);

        Log.d(TAG, String.format("Конвертация МСК-67 (X=%.2f, Y=%.2f) -> WGS84 (lon=%.6f, lat=%.6f)",
                x, y, lon, lat));

        return new double[]{lon, lat};
    }

    private void sliceBitmapToTiles(Bitmap bitmap, File outputDir, List<List<Double>> wgs84Coordinates) {
        int tileSize = 256;
        int fullWidth = bitmap.getWidth();
        int fullHeight = bitmap.getHeight();

        // Получаем границы изображения в WGS84
        // wgs84Coordinates: [NW, NE, SE, SW] в формате [lon, lat]
        double minLon = Math.min(wgs84Coordinates.get(0).get(0), wgs84Coordinates.get(3).get(0));
        double maxLon = Math.max(wgs84Coordinates.get(1).get(0), wgs84Coordinates.get(2).get(0));
        double maxLat = Math.max(wgs84Coordinates.get(0).get(1), wgs84Coordinates.get(1).get(1));
        double minLat = Math.min(wgs84Coordinates.get(2).get(1), wgs84Coordinates.get(3).get(1));

        Log.d("TileSlicer", "Границы изображения: lon=[" + minLon + ", " + maxLon + "], lat=[" + minLat + ", " + maxLat + "]");
        Log.d("TileSlicer", "Размер изображения: " + fullWidth + "x" + fullHeight);

        // Уровни зума для нарезки (только те, что есть в ваших файлах: 15, 16, 17)
        int[] zoomLevels = {15, 16, 17};

        for (int zoom : zoomLevels) {
            // Вычисляем глобальные индексы тайлов для границ изображения
            int startTileX = getTileX(minLon, zoom);
            int endTileX = getTileX(maxLon, zoom);
            int startTileY = getTileY(maxLat, zoom);
            int endTileY = getTileY(minLat, zoom);

            Log.d("TileSlicer", "Zoom " + zoom + ": X=[" + startTileX + ".." + endTileX +
                    "] (" + (endTileX - startTileX + 1) + " шт), Y=[" + startTileY + ".." + endTileY +
                    "] (" + (endTileY - startTileY + 1) + " шт)");

            // Создаем папку для этого уровня зума
            File zoomDir = new File(outputDir, String.valueOf(zoom));
            zoomDir.mkdirs();

            int tilesCreated = 0;

            for (int tx = startTileX; tx <= endTileX; tx++) {
                File xDir = new File(zoomDir, String.valueOf(tx));
                xDir.mkdirs();

                for (int ty = startTileY; ty <= endTileY; ty++) {
                    // Вычисляем географические границы этого тайла
                    double tileMinLon = tileXToLon(tx, zoom);
                    double tileMaxLon = tileXToLon(tx + 1, zoom);
                    double tileMaxLat = tileYToLat(ty, zoom);
                    double tileMinLat = tileYToLat(ty + 1, zoom);

                    // Вычисляем, какая часть изображения соответствует этому тайлу
                    double imageLeft = (tileMinLon - minLon) / (maxLon - minLon);
                    double imageRight = (tileMaxLon - minLon) / (maxLon - minLon);
                    double imageTop = (maxLat - tileMaxLat) / (maxLat - minLat);
                    double imageBottom = (maxLat - tileMinLat) / (maxLat - minLat);

                    // Проверяем пересечение с изображением
                    if (imageRight <= 0 || imageLeft >= 1 || imageBottom <= 0 || imageTop >= 1) {
                        continue;
                    }

                    // Ограничиваем координаты в пределах [0, 1]
                    imageLeft = Math.max(0, Math.min(1, imageLeft));
                    imageRight = Math.max(0, Math.min(1, imageRight));
                    imageTop = Math.max(0, Math.min(1, imageTop));
                    imageBottom = Math.max(0, Math.min(1, imageBottom));

                    // Конвертируем в пиксельные координаты изображения
                    int srcX = (int)(imageLeft * fullWidth);
                    int srcY = (int)(imageTop * fullHeight);
                    int srcW = (int)((imageRight - imageLeft) * fullWidth);
                    int srcH = (int)((imageBottom - imageTop) * fullHeight);

                    if (srcW < 1 || srcH < 1) continue;

                    try {
                        // Вырезаем область из исходного изображения
                        Bitmap tileBitmap = Bitmap.createBitmap(bitmap, srcX, srcY, srcW, srcH);

                        // Масштабируем до 256x256
                        Bitmap scaledTile = Bitmap.createScaledBitmap(tileBitmap, tileSize, tileSize, true);
                        tileBitmap.recycle();

                        // Сохраняем тайл
                        File tileFile = new File(xDir, ty + ".png");
                        try (FileOutputStream fos = new FileOutputStream(tileFile)) {
                            scaledTile.compress(Bitmap.CompressFormat.PNG, 90, fos);
                        }
                        scaledTile.recycle();
                        tilesCreated++;

                        if (tilesCreated % 50 == 0) {
                            Log.d("TileSlicer", "Zoom " + zoom + ": создано " + tilesCreated + " тайлов");
                        }
                    } catch (Exception e) {
                        Log.e("TileSlicer", "Ошибка создания тайла " + tx + "/" + ty + ": " + e.getMessage());
                    }
                }
            }

            Log.d("TileSlicer", "Zoom " + zoom + ": создано " + tilesCreated + " тайлов");

            // Проверяем, что первый тайл создан с правильными индексами
            File firstTile = new File(zoomDir, String.valueOf(startTileX) + "/" + startTileY + ".png");
            Log.d("TileSlicer", "Первый тайл для зума " + zoom + ": " + firstTile.getAbsolutePath() + " существует: " + firstTile.exists());
        }
    }

    // Вспомогательные методы
    private double tileXToLon(int x, int zoom) {
        return (x / Math.pow(2.0, zoom)) * 360.0 - 180.0;
    }

    private double tileYToLat(int y, int zoom) {
        double n = Math.PI - (2.0 * Math.PI * y) / Math.pow(2.0, zoom);
        return Math.toDegrees(Math.atan(Math.sinh(n)));
    }

    // Вспомогательные методы для конвертации между координатами и индексами тайлов

    private int getTileX(double lon, int zoom) {
        return (int) Math.floor((lon + 180.0) / 360.0 * (1 << zoom));
    }

    private int getTileY(double lat, int zoom) {
        return (int) Math.floor((1.0 - Math.log(Math.tan(Math.toRadians(lat)) + 1.0 / Math.cos(Math.toRadians(lat))) / Math.PI) / 2.0 * (1 << zoom));
    }
    private void debugTileStructure(File tilesDir) {
        Log.d("TileDebug", "=== СТРУКТУРА ТАЙЛОВ ===");
        File[] zoomLevels = tilesDir.listFiles();
        if (zoomLevels != null) {
            for (File zoomDir : zoomLevels) {
                if (zoomDir.isDirectory()) {
                    Log.d("TileDebug", "Zoom: " + zoomDir.getName());
                    File[] xDirs = zoomDir.listFiles();
                    if (xDirs != null && xDirs.length > 0) {
                        // Сортируем чтобы увидеть диапазон
                        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
                        for (File xDir : xDirs) {
                            try {
                                int x = Integer.parseInt(xDir.getName());
                                minX = Math.min(minX, x);
                                maxX = Math.max(maxX, x);
                            } catch (NumberFormatException e) {}
                        }
                        Log.d("TileDebug", "  X диапазон: " + minX + ".." + maxX);

                        // Проверяем первый X каталог
                        if (xDirs.length > 0) {
                            File firstXDir = xDirs[0];
                            File[] yFiles = firstXDir.listFiles();
                            if (yFiles != null && yFiles.length > 0) {
                                Log.d("TileDebug", "  Пример пути: " + zoomDir.getName() + "/" + firstXDir.getName() + "/" + yFiles[0].getName());
                            }
                        }
                    }
                }
            }
        }
    }
    private void createDummyTiles(File tilesDir) {
        try {
            // Создаем прозрачный PNG 256x256
            Bitmap dummyBitmap = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(dummyBitmap);
            canvas.drawColor(Color.TRANSPARENT);

            // Для уровней зума 15, 16, 17
            int[] zooms = {15, 16, 17};

            for (int zoom : zooms) {
                // Путь: 15/0/0.png, 16/0/0.png, 17/0/0.png
                File dummyDir = new File(tilesDir, zoom + "/0");
                if (!dummyDir.exists()) {
                    dummyDir.mkdirs();
                }

                File dummyFile = new File(dummyDir, "0.png");
                if (!dummyFile.exists()) {
                    FileOutputStream fos = new FileOutputStream(dummyFile);
                    dummyBitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                    fos.close();
                    Log.d("GeoTiff", "Создан фиктивный тайл: " + dummyFile.getAbsolutePath());
                }
            }

            dummyBitmap.recycle();

        } catch (Exception e) {
            Log.e("GeoTiff", "Ошибка создания фиктивных тайлов: " + e.getMessage());
        }
    }
    private void addTilesToMap(String tilesPath, List<List<Double>> wgs84Coordinates) {
        if (mapboxMap == null || tilesPath == null) return;

        // Останавливаем старый сервер если есть
        if (tileServer != null) {
            tileServer.stop();
            tileServer = null;
        }

        try {
            tileServer = new LocalTileServer(8080, tilesPath);
            tileServer.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false);
            Log.d("GeoTiff", "Локальный веб-сервер запущен на порту 8080");
        } catch (IOException e) {
            Log.e("GeoTiff", "Не удалось запустить локальный сервер", e);
            return;
        }

        // Вычисляем границы области
        double minLon = Math.min(wgs84Coordinates.get(0).get(0), wgs84Coordinates.get(3).get(0));
        double maxLon = Math.max(wgs84Coordinates.get(1).get(0), wgs84Coordinates.get(2).get(0));
        double minLat = Math.min(wgs84Coordinates.get(2).get(1), wgs84Coordinates.get(3).get(1));
        double maxLat = Math.max(wgs84Coordinates.get(0).get(1), wgs84Coordinates.get(1).get(1));

        String tileUrl = "http://localhost:8080/tiles/{z}/{x}/{y}.png";
        String sourceId = "geotiff_source_" + System.currentTimeMillis();

        mapboxMap.getStyle(style -> {
            // Очищаем старые слои
            if (style.styleLayerExists(GEOTIFF_LAYER_ID)) {
                style.removeStyleLayer(GEOTIFF_LAYER_ID);
            }
            if (currentGeoTiffSourceId != null && style.styleSourceExists(currentGeoTiffSourceId)) {
                style.removeStyleSource(currentGeoTiffSourceId);
            }

            try {
                // Создаем JSON источника
                JsonObject sourceJsonObj = new JsonObject();
                sourceJsonObj.addProperty("type", "raster");

                JsonArray tilesArray = new JsonArray();
                tilesArray.add(tileUrl);
                sourceJsonObj.add("tiles", tilesArray);
                sourceJsonObj.addProperty("tileSize", 256);

                // Добавляем bounds
                JsonArray boundsArray = new JsonArray();
                boundsArray.add(minLon);
                boundsArray.add(minLat);
                boundsArray.add(maxLon);
                boundsArray.add(maxLat);
                sourceJsonObj.add("bounds", boundsArray);

                sourceJsonObj.addProperty("minzoom", 15);
                sourceJsonObj.addProperty("maxzoom", 17);

                Log.d("GeoTiff", String.format("Bounds: [%.6f, %.6f, %.6f, %.6f]", minLon, minLat, maxLon, maxLat));

                Value sourceValue = Value.valueOf(sourceJsonObj.toString());
                style.addStyleSource(sourceId, sourceValue);

                // Создаем raster слой
                JsonObject layerJson = new JsonObject();
                layerJson.addProperty("id", GEOTIFF_LAYER_ID);
                layerJson.addProperty("type", "raster");
                layerJson.addProperty("source", sourceId);

                Value layerValue = Value.valueOf(layerJson.toString());
                style.addStyleLayer(layerValue, null);

                currentGeoTiffSourceId = sourceId;
                Log.d("GeoTiff", "Растровый слой добавлен на карту");

            } catch (Exception e) {
                Log.e("GeoTiff", "Ошибка инициализации стилей: " + e.getMessage(), e);
            }
        });

        // ===== КЛЮЧЕВОЕ: Принудительно перемещаем камеру в нужную область =====
        double centerLon = (minLon + maxLon) / 2;
        double centerLat = (minLat + maxLat) / 2;

        // Сначала устанавливаем камеру с большим приближением
        mapboxMap.setCamera(new CameraOptions.Builder()
                .center(Point.fromLngLat(centerLon, centerLat))
                .zoom(15.0)
                .build());

        // Затем после небольшой задержки немного отдаляем, чтобы триггернуть загрузку тайлов
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            CameraState state = mapboxMap.getCameraState();
            mapboxMap.setCamera(new CameraOptions.Builder()
                    .center(state.getCenter())
                    .zoom(state.getZoom() - 0.1)
                    .build());

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                mapboxMap.setCamera(new CameraOptions.Builder()
                        .center(state.getCenter())
                        .zoom(state.getZoom())
                        .build());
            }, 100);
        }, 1000);

        Log.d("GeoTiff", "Камера установлена на область карты");
    }
    // Для управления GeoTIFF слоями
    private static final String GEOTIFF_LAYER_ID = "geotiff_layer";
    private String currentGeoTiffSourceId = null;

    // Для отслеживания процесса нарезки
    private boolean isSlicingInProgress = false;
    private String currentSlicingKey = "";

    /**
     * Рекурсивно удаляет файл или директорию
     */
    private void deleteRecursive(File fileOrDirectory) {
        if (fileOrDirectory == null) return;

        if (fileOrDirectory.isDirectory()) {
            File[] children = fileOrDirectory.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursive(child);
                }
            }
        }
        boolean deleted = fileOrDirectory.delete();
        if (deleted) {
            Log.d(TAG, "Удалено: " + fileOrDirectory.getAbsolutePath());
        }
    }
    // Добавьте эти поля рядом с другими полями класса (примерно в районе строки 150-160)
    private String activePointObjectName = "";  // Имя объекта, которому принадлежит активная точка
    private int activePointObjectType = -1;      // Тип объекта (1,2,3,4)
    private int activePointIndex = -1;            // Индекс активной точки в объекте
    private boolean isActivePointSelected = false; // Флаг, что есть активная точка

    // Добавьте метод для установки активной точки
    private void setActivePoint(String objectName, int objectType, int pointIndex) {
        // Сначала сбрасываем предыдущую активную точку (если есть)
        clearActivePoint();

        // Устанавливаем новую активную точку
        activePointObjectName = objectName;
        activePointObjectType = objectType;
        activePointIndex = pointIndex;
        isActivePointSelected = true;

        // Перерисовываем объекты, чтобы показать активную точку
        redrawAllMapObjects();

        Log.d("ActivePoint", "Активная точка: объект=" + objectName +
                ", тип=" + objectType + ", индекс=" + pointIndex);
    }

    // Метод для сброса активной точки
    private void clearActivePoint() {
        activePointObjectName = "";
        activePointObjectType = -1;
        activePointIndex = -1;
        isActivePointSelected = false;
    }

    // Метод для удаления активной точки
    private void deleteActivePoint() {
        if (!isActivePointSelected || activePointObjectType == -1 || activePointIndex == -1) {
            Toast.makeText(this, "Нет активной точки для удаления", Toast.LENGTH_SHORT).show();
            return;
        }

        // Сохраняем информацию о выделенном объекте (чтобы восстановить выделение)
        String savedObjectName = lastSelectedName;
        int savedObjectType = lastSelectedType;
        int savedObjectIndex = lastSelectedIndex;

        // Сохраняем данные активной точки
        String pointObjectName = activePointObjectName;
        int pointObjectType = activePointObjectType;
        int pointIndex = activePointIndex;

        Log.d("DeleteActivePoint", "Удаление активной точки: объект=" + pointObjectName +
                ", тип=" + pointObjectType + ", индекс=" + pointIndex);

        // Вызываем существующий метод удаления точки
        deletePoint(pointObjectName, pointObjectType, pointIndex);

        // Сбрасываем активную точку
        clearActivePoint();
        // Перерисовываем все объекты
        redrawAllMapObjects();

        // Восстанавливаем выделение объекта (если он был выделен)
        if (savedObjectType != -1 && !savedObjectName.isEmpty() && savedObjectIndex != -1) {
            restoreSelection(savedObjectName, savedObjectType, savedObjectIndex);
        }

    }

    /**
     * Устанавливает lastPoint на последнюю точку выделенного объекта
     */
    private void setLastPointToObjectEnd() {
        if (lastSelectedType == -1 || lastSelectedName.isEmpty()) {
            Log.w("AddPoint", "Нет выделенного объекта");
            return;
        }

        List<PointData> objectList = pointsData.get(lastSelectedType);
        if (objectList == null || lastSelectedIndex < 0 || lastSelectedIndex >= objectList.size()) {
            Log.w("AddPoint", "Объект не найден");
            return;
        }

        PointData selectedObject = objectList.get(lastSelectedIndex);
        int pointCount = selectedObject.getPointsCount();

        if (pointCount == 0) {
            Log.w("AddPoint", "Объект не содержит точек");
            return;
        }

        // Получаем последнюю точку
        Point lastObjectPoint = selectedObject.getPointAtIndex(pointCount - 1);
        if (lastObjectPoint != null) {
            lastPoint = lastObjectPoint;
            Log.d("AddPoint", "lastPoint установлен на последнюю точку: " +
                    lastPoint.latitude() + ", " + lastPoint.longitude());
        }
    }

    /**
     * Устанавливает lastPoint на первую точку выделенного объекта
     */
    private void setLastPointToObjectStart() {
        if (lastSelectedType == -1 || lastSelectedName.isEmpty()) {
            Log.w("AddPoint", "Нет выделенного объекта");
            return;
        }

        List<PointData> objectList = pointsData.get(lastSelectedType);
        if (objectList == null || lastSelectedIndex < 0 || lastSelectedIndex >= objectList.size()) {
            Log.w("AddPoint", "Объект не найден");
            return;
        }

        PointData selectedObject = objectList.get(lastSelectedIndex);
        int pointCount = selectedObject.getPointsCount();

        if (pointCount == 0) {
            Log.w("AddPoint", "Объект не содержит точек");
            return;
        }

        // Получаем первую точку
        Point firstObjectPoint = selectedObject.getPointAtIndex(0);
        if (firstObjectPoint != null) {
            lastPoint = firstObjectPoint;
            Log.d("AddPoint", "lastPoint установлен на первую точку: " +
                    lastPoint.latitude() + ", " + lastPoint.longitude());
        }
    }

    /**
     * Редактор для типа 1 - ТОЧКА
     */
    private void showPointEditor(Point point, String objectName, int objectType, int objectIndex) {
        if (objectName == null || objectName.isEmpty()) return;

        // Получаем текущие настройки точки
        List<PointData> pointList = pointsData.get(1);
        PointData currentPoint = null;
        if (pointList != null && objectIndex >= 0 && objectIndex < pointList.size()) {
            currentPoint = pointList.get(objectIndex);
        }

        final int[] selectedStrokeColor = {getPointStrokeColor(objectName)};     // цвет ободка (линии)
        final int[] selectedFillColor = {currentPoint != null ? currentPoint.getColor() : Color.RED}; // цвет заливки
        final int[] strokeWidth = {getPointStrokeWidth(objectName)};             // толщина ободка
        final int[] markerSize = {getPointMarkerSize(objectName)};               // размер маркера
        final int[] textSize = {getPointTextSize(objectName)};                   // размер текста
        final int[] selectedTextColor = {getPointTextColor(objectName)};         // цвет текста

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Точка");

        ScrollView scrollView = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 30, 60, 30);

        // ===== Название =====
        TextView nameLabel = new TextView(this);
        nameLabel.setText("Название");
        nameLabel.setTextSize(14);
        nameLabel.setTextColor(Color.BLACK);
        nameLabel.setPadding(0, 0, 0, 5);
        layout.addView(nameLabel);

        EditText nameInput = new EditText(this);
        nameInput.setText(objectName);
        nameInput.setBackground(createEditTextBackground());
        nameInput.setPadding(20, 12, 20, 12);
        nameInput.setTextSize(14);
        layout.addView(nameInput);

        // ===== Долгота =====
        TextView lonLabel = new TextView(this);
        lonLabel.setText("Долгота");
        lonLabel.setTextSize(14);
        lonLabel.setTextColor(Color.BLACK);
        lonLabel.setPadding(0, 15, 0, 5);
        layout.addView(lonLabel);

        EditText lonInput = new EditText(this);
        lonInput.setText(String.format(Locale.US, "%.7f", point.longitude()).replace('.', ','));
        lonInput.setBackground(createEditTextBackground());
        lonInput.setPadding(20, 12, 20, 12);
        lonInput.setTextSize(14);
        lonInput.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_CLASS_NUMBER);
        layout.addView(lonInput);

        // ===== Широта =====
        TextView latLabel = new TextView(this);
        latLabel.setText("Широта");
        latLabel.setTextSize(14);
        latLabel.setTextColor(Color.BLACK);
        latLabel.setPadding(0, 15, 0, 5);
        layout.addView(latLabel);

        EditText latInput = new EditText(this);
        latInput.setText(String.format(Locale.US, "%.7f", point.latitude()).replace('.', ','));
        latInput.setBackground(createEditTextBackground());
        latInput.setPadding(20, 12, 20, 12);
        latInput.setTextSize(14);
        latInput.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_CLASS_NUMBER);
        layout.addView(latInput);

        // ===== Высота(m) =====
        TextView altLabel = new TextView(this);
        altLabel.setText("Высота(m)");
        altLabel.setTextSize(14);
        altLabel.setTextColor(Color.BLACK);
        altLabel.setPadding(0, 15, 0, 5);
        layout.addView(altLabel);

        EditText altInput = new EditText(this);
        float currentAltitude = getPointAltitude(objectName, objectType, objectIndex);
        altInput.setText(String.format(Locale.US, "%.1f", currentAltitude).replace('.', ','));
        altInput.setBackground(createEditTextBackground());
        altInput.setPadding(20, 12, 20, 12);
        altInput.setTextSize(14);
        altInput.setInputType(InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_CLASS_NUMBER);
        layout.addView(altInput);

        // ===== Цвет линии (ободок) =====
        TextView strokeColorLabel = new TextView(this);
        strokeColorLabel.setText("Цвет линии");
        strokeColorLabel.setTextSize(14);
        strokeColorLabel.setTextColor(Color.BLACK);
        strokeColorLabel.setPadding(0, 20, 0, 10);
        layout.addView(strokeColorLabel);

        LinearLayout strokeColorLayout = createColorPickerLayout(selectedStrokeColor[0], selectedStrokeColor);
        layout.addView(strokeColorLayout);

        // ===== Цвет заливки (внутренность) =====
        TextView fillColorLabel = new TextView(this);
        fillColorLabel.setText("Цвет заливки");
        fillColorLabel.setTextSize(14);
        fillColorLabel.setTextColor(Color.BLACK);
        fillColorLabel.setPadding(0, 20, 0, 10);
        layout.addView(fillColorLabel);

        LinearLayout fillColorLayout = createColorPickerLayout(selectedFillColor[0], selectedFillColor);
        layout.addView(fillColorLayout);

        // ===== Толщина линии (ободка) =====
        TextView strokeWidthLabel = new TextView(this);
        strokeWidthLabel.setText("Толщина линии");
        strokeWidthLabel.setTextSize(14);
        strokeWidthLabel.setTextColor(Color.BLACK);
        strokeWidthLabel.setPadding(0, 20, 0, 5);
        layout.addView(strokeWidthLabel);

        LinearLayout strokeWidthLayout = new LinearLayout(this);
        strokeWidthLayout.setOrientation(LinearLayout.HORIZONTAL);
        strokeWidthLayout.setGravity(Gravity.CENTER_VERTICAL);

        SeekBar strokeWidthSeekBar = new SeekBar(this);
        strokeWidthSeekBar.setMax(20);
        strokeWidthSeekBar.setProgress(strokeWidth[0]);

        TextView strokeWidthValue = new TextView(this);
        strokeWidthValue.setText(String.valueOf(strokeWidth[0]));
        strokeWidthValue.setTextSize(14);
        strokeWidthValue.setPadding(15, 0, 0, 0);
        strokeWidthValue.setMinWidth(40);

        strokeWidthSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                strokeWidthValue.setText(String.valueOf(progress));
                strokeWidth[0] = progress;
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        strokeWidthLayout.addView(strokeWidthSeekBar, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        strokeWidthLayout.addView(strokeWidthValue);
        layout.addView(strokeWidthLayout);

        // ===== Размер маркера =====
        TextView markerSizeLabel = new TextView(this);
        markerSizeLabel.setText("Размер маркера");
        markerSizeLabel.setTextSize(14);
        markerSizeLabel.setTextColor(Color.BLACK);
        markerSizeLabel.setPadding(0, 20, 0, 5);
        layout.addView(markerSizeLabel);

        LinearLayout markerSizeLayout = new LinearLayout(this);
        markerSizeLayout.setOrientation(LinearLayout.HORIZONTAL);
        markerSizeLayout.setGravity(Gravity.CENTER_VERTICAL);

        SeekBar markerSizeSeekBar = new SeekBar(this);
        markerSizeSeekBar.setMax(100);
        markerSizeSeekBar.setProgress(markerSize[0]);

        TextView markerSizeValue = new TextView(this);
        markerSizeValue.setText(String.valueOf(markerSize[0]));
        markerSizeValue.setTextSize(14);
        markerSizeValue.setPadding(15, 0, 0, 0);
        markerSizeValue.setMinWidth(40);

        markerSizeSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                markerSizeValue.setText(String.valueOf(progress));
                markerSize[0] = progress;
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        markerSizeLayout.addView(markerSizeSeekBar, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        markerSizeLayout.addView(markerSizeValue);
        layout.addView(markerSizeLayout);

        // ===== Цвет текста =====
        TextView textColorLabel = new TextView(this);
        textColorLabel.setText("Цвет текста");
        textColorLabel.setTextSize(14);
        textColorLabel.setTextColor(Color.BLACK);
        textColorLabel.setPadding(0, 20, 0, 10);
        layout.addView(textColorLabel);

        LinearLayout textColorLayout = createColorPickerLayout(selectedTextColor[0], selectedTextColor);
        layout.addView(textColorLayout);

        // ===== Размер текста =====
        TextView textSizeLabel = new TextView(this);
        textSizeLabel.setText("Размер текста");
        textSizeLabel.setTextSize(14);
        textSizeLabel.setTextColor(Color.BLACK);
        textSizeLabel.setPadding(0, 20, 0, 5);
        layout.addView(textSizeLabel);

        LinearLayout textSizeLayout = new LinearLayout(this);
        textSizeLayout.setOrientation(LinearLayout.HORIZONTAL);
        textSizeLayout.setGravity(Gravity.CENTER_VERTICAL);

        SeekBar textSizeSeekBar = new SeekBar(this);
        textSizeSeekBar.setMax(48);
        textSizeSeekBar.setProgress(textSize[0]);

        TextView textSizeValue = new TextView(this);
        textSizeValue.setText(String.valueOf(textSize[0]));
        textSizeValue.setTextSize(14);
        textSizeValue.setPadding(15, 0, 0, 0);
        textSizeValue.setMinWidth(40);

        textSizeSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textSizeValue.setText(String.valueOf(progress));
                textSize[0] = progress;
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        textSizeLayout.addView(textSizeSeekBar, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        textSizeLayout.addView(textSizeValue);
        layout.addView(textSizeLayout);

        // ===== Кнопки =====
        LinearLayout btnLayout = new LinearLayout(this);
        btnLayout.setOrientation(LinearLayout.HORIZONTAL);
        btnLayout.setPadding(0, 40, 0, 10);
        btnLayout.setWeightSum(3);

        Button deleteBtn = new Button(this);
        deleteBtn.setText("УДАЛИТЬ");
        deleteBtn.setTextColor(Color.WHITE);
        deleteBtn.setBackgroundColor(Color.parseColor("#E53935"));
        deleteBtn.setAllCaps(false);
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        deleteParams.setMargins(0, 0, 10, 0);
        deleteBtn.setLayoutParams(deleteParams);
        deleteBtn.setPadding(10, 12, 10, 12);

        Button cancelBtn = new Button(this);
        cancelBtn.setText("ОТМЕНА");
        cancelBtn.setTextColor(Color.BLACK);
        cancelBtn.setBackgroundColor(Color.parseColor("#E0E0E0"));
        cancelBtn.setAllCaps(false);
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        cancelParams.setMargins(10, 0, 10, 0);
        cancelBtn.setLayoutParams(cancelParams);
        cancelBtn.setPadding(10, 12, 10, 12);

        Button okBtn = new Button(this);
        okBtn.setText("OK");
        okBtn.setTextColor(Color.WHITE);
        okBtn.setBackgroundColor(Color.parseColor("#2196F3"));
        okBtn.setAllCaps(false);
        LinearLayout.LayoutParams okParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        okParams.setMargins(10, 0, 0, 0);
        okBtn.setLayoutParams(okParams);
        okBtn.setPadding(10, 12, 10, 12);

        btnLayout.addView(deleteBtn);
        btnLayout.addView(cancelBtn);
        btnLayout.addView(okBtn);
        layout.addView(btnLayout);

        scrollView.addView(layout);
        builder.setView(scrollView);

        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));
        }

        deleteBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Удаление")
                    .setMessage("Удалить точку '" + objectName + "'?")
                    .setPositiveButton("Да", (d, w) -> {
                        deletePoint(objectName, objectType, 0);
                        redrawAllMapObjects();
                        dialog.dismiss();
                    })
                    .setNegativeButton("Нет", null)
                    .show();
        });

        cancelBtn.setOnClickListener(v -> dialog.dismiss());

        okBtn.setOnClickListener(v -> {
            try {
                String newName = nameInput.getText().toString().trim();
                if (newName.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Название не может быть пустым", Toast.LENGTH_SHORT).show();
                    return;
                }

                double newLon = Double.parseDouble(lonInput.getText().toString().trim().replace(',', '.'));
                double newLat = Double.parseDouble(latInput.getText().toString().trim().replace(',', '.'));

                List<PointData> pointDataList = pointsData.get(1);
                if (pointDataList != null && objectIndex >= 0 && objectIndex < pointDataList.size()) {
                    PointData pointData = pointDataList.get(objectIndex);

                    // Обновляем координаты
                    byte[] newData = new byte[16];
                    ByteBuffer bb = ByteBuffer.wrap(newData).order(ByteOrder.LITTLE_ENDIAN);
                    bb.putDouble(0, newLat);
                    bb.putDouble(8, newLon);
                    pointData.setData(newData);

                    // Обновляем название
                    pointData.setName(newName);

                    // Обновляем цвет заливки (внутренность)
                    pointData.setColor(selectedFillColor[0]);
                    pointData.setLineColor(selectedStrokeColor[0]); // цвет ободка
                    pointData.setPointColor(selectedFillColor[0]);

                    // Сохраняем настройки отображения
                    setPointStrokeColor(newName, selectedStrokeColor[0]);      // цвет ободка
                    setPointFillColor(newName, selectedFillColor[0]);          // цвет заливки
                    setPointStrokeWidth(newName, strokeWidth[0]);              // толщина ободка
                    setPointMarkerSize(newName, markerSize[0]);                // размер маркера
                    setPointTextSize(newName, textSize[0]);                    // размер текста
                    setPointTextColor(newName, selectedTextColor[0]);          // цвет текста
                }

                redrawAllMapObjects();
                saveDataToSharedPreferences();

                Toast.makeText(MainActivity.this, "Сохранено", Toast.LENGTH_SHORT).show();
                dialog.dismiss();

            } catch (NumberFormatException e) {
                Toast.makeText(MainActivity.this, "Ошибка в формате данных", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }
    // ===== Хранилища настроек для точек (тип 1) =====
    private Map<String, Integer> pointStrokeColorMap = new HashMap<>();   // цвет ободка
    private Map<String, Integer> pointFillColorMap = new HashMap<>();     // цвет заливки
    private Map<String, Integer> pointStrokeWidthMap = new HashMap<>();   // толщина ободка
    private Map<String, Integer> pointMarkerSizeMap = new HashMap<>();    // размер маркера
    private Map<String, Integer> pointTextSizeMap = new HashMap<>();      // размер текста
    private Map<String, Integer> pointTextColorMap = new HashMap<>();     // цвет текста

    private int getPointStrokeColor(String pointName) {
        return pointStrokeColorMap.getOrDefault(pointName, Color.BLACK);
    }

    private void setPointStrokeColor(String pointName, int color) {
        pointStrokeColorMap.put(pointName, color);
    }

    private int getPointFillColor(String pointName) {
        return pointFillColorMap.getOrDefault(pointName, Color.GREEN);
    }

    private void setPointFillColor(String pointName, int color) {
        pointFillColorMap.put(pointName, color);
    }

    private int getPointStrokeWidth(String pointName) {
        return pointStrokeWidthMap.getOrDefault(pointName, 3);
    }

    private void setPointStrokeWidth(String pointName, int width) {
        pointStrokeWidthMap.put(pointName, width);
    }

    private int getPointMarkerSize(String pointName) {
        return pointMarkerSizeMap.getOrDefault(pointName, 28);
    }

    private void setPointMarkerSize(String pointName, int size) {
        pointMarkerSizeMap.put(pointName, size);
    }

    private int getPointTextSize(String pointName) {
        return pointTextSizeMap.getOrDefault(pointName, 14);
    }

    private void setPointTextSize(String pointName, int size) {
        pointTextSizeMap.put(pointName, size);
    }

    private int getPointTextColor(String pointName) {
        return pointTextColorMap.getOrDefault(pointName, Color.WHITE);
    }

    private void setPointTextColor(String pointName, int color) {
        pointTextColorMap.put(pointName, color);
    }
      /**
     * Создает панель выбора цвета с цветными кружками
     */
    private LinearLayout createColorPickerLayout(int defaultColor, final int[] selectedColorHolder) {
        LinearLayout colorLayout = new LinearLayout(this);
        colorLayout.setOrientation(LinearLayout.HORIZONTAL);
        colorLayout.setPadding(0, 5, 0, 5);

        int[] colors = {
                Color.parseColor("#E53935"), // Красный
                Color.parseColor("#43A047"), // Зеленый
                Color.parseColor("#1E88E5"), // Синий
                Color.parseColor("#FDD835"), // Желтый
                Color.parseColor("#8E24AA"), // Фиолетовый
                Color.parseColor("#FB8C00"), // Оранжевый
                Color.parseColor("#000000"), // Черный
                Color.parseColor("#9E9E9E")  // Серый
        };

        selectedColorHolder[0] = defaultColor;

        for (int color : colors) {
            Button colorBtn = new Button(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(70, 70);
            params.setMargins(8, 5, 8, 5);
            colorBtn.setLayoutParams(params);

            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(color);
            if (color == defaultColor) {
                circle.setStroke(5, Color.BLACK);
            }
            colorBtn.setBackground(circle);

            colorBtn.setOnClickListener(v -> {
                // Снимаем выделение со всех
                LinearLayout parent = (LinearLayout) colorBtn.getParent();
                for (int j = 0; j < parent.getChildCount(); j++) {
                    Button btn = (Button) parent.getChildAt(j);
                    GradientDrawable bg = (GradientDrawable) btn.getBackground();
                    int btnColor = bg.getColor().getDefaultColor();
                    GradientDrawable newCircle = new GradientDrawable();
                    newCircle.setShape(GradientDrawable.OVAL);
                    newCircle.setColor(btnColor);
                    btn.setBackground(newCircle);
                }
                // Выделяем выбранную
                GradientDrawable selectedCircle = new GradientDrawable();
                selectedCircle.setShape(GradientDrawable.OVAL);
                selectedCircle.setColor(color);
                selectedCircle.setStroke(5, Color.BLACK);
                colorBtn.setBackground(selectedCircle);

                selectedColorHolder[0] = color;
            });

            colorLayout.addView(colorBtn);
        }

        return colorLayout;
    }

    private GradientDrawable createEditTextBackground() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor("#F5F5F5"));
        drawable.setCornerRadius(8);
        drawable.setStroke(1, Color.parseColor("#E0E0E0"));
        return drawable;
    }

    /**
     * Получает высоту точки (Altitude) из данных точки
     */
    private float getPointAltitude(String objectName, int objectType, int objectIndex) {
        if (objectType == 1) {
            List<PointData> pointList = pointsData.get(1);
            if (pointList != null && objectIndex >= 0 && objectIndex < pointList.size()) {
                PointData pointData = pointList.get(objectIndex);
                byte[] data = pointData.getData();
                // Если данных больше 16 байт, значит есть высота
                if (data != null && data.length >= 20) {
                    ByteBuffer bb = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
                    return bb.getFloat(16);
                }
            }
        }
        return 0.0f;
    }

    /**
     * Редактор для типа 2 - ЛИНИЯ
     */
    private void showLineEditor(Point point, String objectName, int objectType, int objectIndex) {
        if (objectName == null || objectName.isEmpty()) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Редактор линии");

        ScrollView scrollView = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        // Название
        TextView nameLabel = new TextView(this);
        nameLabel.setText("Название линии:");
        nameLabel.setTextSize(14);
        layout.addView(nameLabel);

        EditText nameInput = new EditText(this);
        nameInput.setText(objectName);
        nameInput.setSingleLine(true);
        nameInput.setPadding(10, 10, 10, 10);
        nameInput.setBackgroundResource(android.R.drawable.edit_text);
        layout.addView(nameInput);

        // Координаты
        if (point != null) {
            TextView coordText = new TextView(this);
            coordText.setText(String.format(Locale.US, "📍 %.6f, %.6f",
                    point.latitude(), point.longitude()));
            coordText.setTextSize(14);
            coordText.setTextColor(Color.DKGRAY);
            coordText.setPadding(0, 10, 0, 0);
            layout.addView(coordText);
        }

        // Цвет линии
        TextView colorLabel = new TextView(this);
        colorLabel.setText("Цвет линии:");
        colorLabel.setTextSize(14);
        colorLabel.setPadding(0, 15, 0, 5);
        layout.addView(colorLabel);

        Spinner colorSpinner = new Spinner(this);
        ColorSpinnerAdapter colorAdapter = new ColorSpinnerAdapter(this, COLOR_NAMES, COLOR_VALUES);
        colorSpinner.setAdapter(colorAdapter);

        int currentColor = getCurrentObjectColor(objectName, objectType);
        for (int i = 0; i < COLOR_VALUES.length; i++) {
            if (COLOR_VALUES[i] == currentColor) {
                colorSpinner.setSelection(i);
                break;
            }
        }
        layout.addView(colorSpinner);

        // Толщина линии
        TextView thicknessLabel = new TextView(this);
        thicknessLabel.setText("Толщина линии:");
        thicknessLabel.setTextSize(14);
        thicknessLabel.setPadding(0, 15, 0, 5);
        layout.addView(thicknessLabel);

        TextView thicknessValue = new TextView(this);
        float currentThickness = getLineThickness(objectName);
        thicknessValue.setText(String.format(Locale.US, "%.1f", currentThickness));
        thicknessValue.setTextSize(14);
        thicknessValue.setGravity(Gravity.CENTER);
        layout.addView(thicknessValue);

        SeekBar thicknessSeekBar = new SeekBar(this);
        thicknessSeekBar.setMax(90); // 1.0 - 10.0
        thicknessSeekBar.setProgress((int)((currentThickness - 1.0f) * 10));
        final float[] selectedThickness = {currentThickness};
        thicknessSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedThickness[0] = 1.0f + (progress / 10.0f);
                thicknessValue.setText(String.format(Locale.US, "%.1f", selectedThickness[0]));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        layout.addView(thicknessSeekBar);

        // Стиль линии
        TextView styleLabel = new TextView(this);
        styleLabel.setText("Стиль линии:");
        styleLabel.setTextSize(14);
        styleLabel.setPadding(0, 15, 0, 5);
        layout.addView(styleLabel);

        String[] lineStyles = {"Сплошная", "Пунктирная", "Точечная"};
        Spinner styleSpinner = new Spinner(this);
        ArrayAdapter<String> styleAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, lineStyles);
        styleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        styleSpinner.setAdapter(styleAdapter);
        layout.addView(styleSpinner);

        final EditText finalNameInput = nameInput;
        final int[] selectedColorIndex = {colorSpinner.getSelectedItemPosition()};
        colorSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedColorIndex[0] = position;
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Кнопка "Применить"
        Button applyBtn = new Button(this);
        applyBtn.setText("Применить");
        applyBtn.setTextColor(Color.WHITE);
        applyBtn.setBackgroundColor(Color.parseColor("#4CAF50"));
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        btnParams.setMargins(0, 20, 0, 10);
        applyBtn.setLayoutParams(btnParams);
        applyBtn.setOnClickListener(v -> {
            String newName = finalNameInput.getText().toString().trim();
            if (newName.isEmpty()) {
                Toast.makeText(MainActivity.this, "Название не может быть пустым", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!newName.equals(objectName)) {
                if (lineThicknessMap.containsKey(objectName)) {
                    lineThicknessMap.put(newName, lineThicknessMap.remove(objectName));
                }
                renameObject(objectName, newName, objectType, objectIndex);
            }
            applyColorToObject(newName, objectType, COLOR_VALUES[selectedColorIndex[0]]);
            applyLineThickness(newName, objectType, selectedThickness[0]);
            redrawAllMapObjects();
            saveDataToSharedPreferences();
            Toast.makeText(MainActivity.this, "Изменения применены", Toast.LENGTH_SHORT).show();
        });
        layout.addView(applyBtn);

        // Кнопка "Удалить линию"
        Button deleteBtn = new Button(this);
        deleteBtn.setText("🗑 Удалить линию");
        deleteBtn.setTextColor(Color.WHITE);
        deleteBtn.setBackgroundColor(Color.parseColor("#F44336"));
        deleteBtn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        deleteBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Подтверждение удаления")
                    .setMessage("Вы уверены, что хотите полностью удалить линию '" + objectName + "'?")
                    .setPositiveButton("Да", (d, w) -> {
                        deleteObjectByName(objectName, objectType);
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        });
        layout.addView(deleteBtn);

        scrollView.addView(layout);
        builder.setView(scrollView);
        builder.setNegativeButton("Закрыть", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
    /**
     * Редактор для типа 3 - ПОЛИГОН
     */
    private void showPolygonEditor(Point point, String objectName, int objectType, int objectIndex) {
        if (objectName == null || objectName.isEmpty()) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Редактор полигона");

        ScrollView scrollView = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        // Название
        TextView nameLabel = new TextView(this);
        nameLabel.setText("Название полигона:");
        nameLabel.setTextSize(14);
        layout.addView(nameLabel);

        EditText nameInput = new EditText(this);
        nameInput.setText(objectName);
        nameInput.setSingleLine(true);
        nameInput.setPadding(10, 10, 10, 10);
        nameInput.setBackgroundResource(android.R.drawable.edit_text);
        layout.addView(nameInput);

        // Координаты
        if (point != null) {
            TextView coordText = new TextView(this);
            coordText.setText(String.format(Locale.US, "📍 %.6f, %.6f",
                    point.latitude(), point.longitude()));
            coordText.setTextSize(14);
            coordText.setTextColor(Color.DKGRAY);
            coordText.setPadding(0, 10, 0, 0);
            layout.addView(coordText);
        }

        // Цвет контура
        TextView outlineColorLabel = new TextView(this);
        outlineColorLabel.setText("Цвет контура:");
        outlineColorLabel.setTextSize(14);
        outlineColorLabel.setPadding(0, 15, 0, 5);
        layout.addView(outlineColorLabel);

        Spinner outlineColorSpinner = new Spinner(this);
        ColorSpinnerAdapter outlineColorAdapter = new ColorSpinnerAdapter(this, COLOR_NAMES, COLOR_VALUES);
        outlineColorSpinner.setAdapter(outlineColorAdapter);

        int currentColor = getCurrentObjectColor(objectName, objectType);
        for (int i = 0; i < COLOR_VALUES.length; i++) {
            if (COLOR_VALUES[i] == currentColor) {
                outlineColorSpinner.setSelection(i);
                break;
            }
        }
        layout.addView(outlineColorSpinner);

        // Толщина контура
        TextView thicknessLabel = new TextView(this);
        thicknessLabel.setText("Толщина контура:");
        thicknessLabel.setTextSize(14);
        thicknessLabel.setPadding(0, 15, 0, 5);
        layout.addView(thicknessLabel);

        TextView thicknessValue = new TextView(this);
        float currentThickness = getLineThickness(objectName);
        thicknessValue.setText(String.format(Locale.US, "%.1f", currentThickness));
        thicknessValue.setTextSize(14);
        thicknessValue.setGravity(Gravity.CENTER);
        layout.addView(thicknessValue);

        SeekBar thicknessSeekBar = new SeekBar(this);
        thicknessSeekBar.setMax(90);
        thicknessSeekBar.setProgress((int)((currentThickness - 1.0f) * 10));
        final float[] selectedThickness = {currentThickness};
        thicknessSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedThickness[0] = 1.0f + (progress / 10.0f);
                thicknessValue.setText(String.format(Locale.US, "%.1f", selectedThickness[0]));
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        layout.addView(thicknessSeekBar);

        // Цвет заливки
        TextView fillColorLabel = new TextView(this);
        fillColorLabel.setText("Цвет заливки:");
        fillColorLabel.setTextSize(14);
        fillColorLabel.setPadding(0, 15, 0, 5);
        layout.addView(fillColorLabel);

        Spinner fillColorSpinner = new Spinner(this);
        ColorSpinnerAdapter fillColorAdapter = new ColorSpinnerAdapter(this, COLOR_NAMES, COLOR_VALUES);
        fillColorSpinner.setAdapter(fillColorAdapter);

        int savedFillColor = getPolygonFillColor(objectName);
        for (int i = 0; i < COLOR_VALUES.length; i++) {
            if (COLOR_VALUES[i] == savedFillColor) {
                fillColorSpinner.setSelection(i);
                break;
            }
        }
        layout.addView(fillColorSpinner);

        // Прозрачность заливки
        TextView opacityLabel = new TextView(this);
        opacityLabel.setText("Прозрачность заливки:");
        opacityLabel.setTextSize(14);
        opacityLabel.setPadding(0, 15, 0, 5);
        layout.addView(opacityLabel);

        TextView opacityValue = new TextView(this);
        float savedOpacity = getPolygonFillOpacity(objectName);
        int opacityPercent = (int)(savedOpacity * 100);
        opacityValue.setText(opacityPercent + "%");
        opacityValue.setTextSize(14);
        opacityValue.setGravity(Gravity.CENTER);
        layout.addView(opacityValue);

        SeekBar opacitySeekBar = new SeekBar(this);
        opacitySeekBar.setMax(100);
        opacitySeekBar.setProgress(opacityPercent);
        final int[] selectedOpacity = {opacityPercent};
        opacitySeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedOpacity[0] = progress;
                opacityValue.setText(progress + "%");
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        layout.addView(opacitySeekBar);

        final EditText finalNameInput = nameInput;
        final int[] selectedOutlineColorIndex = {outlineColorSpinner.getSelectedItemPosition()};
        final int[] selectedFillColorIndex = {fillColorSpinner.getSelectedItemPosition()};

        outlineColorSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedOutlineColorIndex[0] = position;
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        fillColorSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedFillColorIndex[0] = position;
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Кнопка "Применить"
        Button applyBtn = new Button(this);
        applyBtn.setText("Применить");
        applyBtn.setTextColor(Color.WHITE);
        applyBtn.setBackgroundColor(Color.parseColor("#4CAF50"));
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        btnParams.setMargins(0, 20, 0, 10);
        applyBtn.setLayoutParams(btnParams);
        applyBtn.setOnClickListener(v -> {
            String newName = finalNameInput.getText().toString().trim();
            if (newName.isEmpty()) {
                Toast.makeText(MainActivity.this, "Название не может быть пустым", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!newName.equals(objectName)) {
                // Переносим данные при переименовании
                if (polygonFillColorMap.containsKey(objectName)) {
                    polygonFillColorMap.put(newName, polygonFillColorMap.remove(objectName));
                }
                if (polygonFillOpacityMap.containsKey(objectName)) {
                    polygonFillOpacityMap.put(newName, polygonFillOpacityMap.remove(objectName));
                }
                if (lineThicknessMap.containsKey(objectName)) {
                    lineThicknessMap.put(newName, lineThicknessMap.remove(objectName));
                }
                renameObject(objectName, newName, objectType, objectIndex);
            }
            int outlineColor = COLOR_VALUES[selectedOutlineColorIndex[0]];
            int fillColor = COLOR_VALUES[selectedFillColorIndex[0]];
            applyColorToObject(newName, objectType, outlineColor);
            applyLineThickness(newName, objectType, selectedThickness[0]);
            applyPolygonFill(newName, fillColor, selectedOpacity[0] / 100.0f);
            redrawAllMapObjects();
            if (polygonAnnotationManager != null) {
                removeAllPolygonsByType(3);
                removeAllPolygonOutlines();
            }
            drawPolygonArea(pointsData);
            drawPoints(pointsData.get(1));
            drawLine(pointsData);
            saveDataToSharedPreferences();
            Toast.makeText(MainActivity.this, "Изменения применены", Toast.LENGTH_SHORT).show();
        });
        layout.addView(applyBtn);

        // Кнопка "Удалить полигон"
        Button deleteBtn = new Button(this);
        deleteBtn.setText("🗑 Удалить полигон");
        deleteBtn.setTextColor(Color.WHITE);
        deleteBtn.setBackgroundColor(Color.parseColor("#F44336"));
        deleteBtn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        deleteBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Подтверждение удаления")
                    .setMessage("Вы уверены, что хотите полностью удалить полигон '" + objectName + "'?")
                    .setPositiveButton("Да", (d, w) -> {
                        deleteObjectByName(objectName, objectType);
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        });
        layout.addView(deleteBtn);

        scrollView.addView(layout);
        builder.setView(scrollView);
        builder.setNegativeButton("Закрыть", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    // Для удаления всех контуров полигонов
    private void removeAllPolygonOutlines() {
        if (polylineAnnotationManager == null) return;

        List<PolylineAnnotation> allAnnotations = polylineAnnotationManager.getAnnotations();
        if (allAnnotations == null || allAnnotations.isEmpty()) return;

        List<PolylineAnnotation> toRemove = new ArrayList<>();

        for (PolylineAnnotation annotation : allAnnotations) {
            JsonElement userDataElement = annotation.getData();
            if (userDataElement != null && userDataElement.isJsonObject()) {
                JsonObject userData = userDataElement.getAsJsonObject();
                if (userData.has("isOutline") && userData.get("isOutline").getAsBoolean()) {
                    toRemove.add(annotation);
                }
            }
        }

        for (PolylineAnnotation annotation : toRemove) {
            polylineAnnotationManager.delete(annotation);
        }

        Log.d("PolygonOutline", "Удалено контуров полигонов: " + toRemove.size());
    }


    // Добавьте поля класса:
    private Map<String, Integer> polygonFillColorMap = new HashMap<>();
    private Map<String, Float> polygonFillOpacityMap = new HashMap<>();

// Добавьте методы:
    /**
     * Применяет цвет заливки и прозрачность к полигону
     */
    private void applyPolygonFill(String objectName, int fillColor, float opacity) {
        polygonFillColorMap.put(objectName, fillColor);
        polygonFillOpacityMap.put(objectName, opacity);
    }

    /**
     * Получает цвет заливки полигона
     */
    private int getPolygonFillColor(String objectName) {
        if (polygonFillColorMap.containsKey(objectName)) {
            return polygonFillColorMap.get(objectName);
        }
        return Color.YELLOW; // По умолчанию желтый
    }

    /**
     * Получает прозрачность заливки полигона
     */
    private float getPolygonFillOpacity(String objectName) {
        if (polygonFillOpacityMap.containsKey(objectName)) {
            return polygonFillOpacityMap.get(objectName);
        }
        return 0.33f; // По умолчанию 33%
    }

    /**
     * Получает текущий цвет объекта
     */
    private int getCurrentObjectColor(String objectName, int objectType) {
        List<PointData> objectList = pointsData.get(objectType);
        if (objectList != null) {
            for (PointData object : objectList) {
                if (object.getName().equals(objectName)) {
                    return object.getColor();
                }
            }
        }
        return Color.RED; // Цвет по умолчанию
    }

    /**
     * Применяет цвет к объекту
     */
    private void applyColorToObject(String objectName, int objectType, int color) {
        List<PointData> objectList = pointsData.get(objectType);
        if (objectList != null) {
            for (PointData object : objectList) {
                if (object.getName().equals(objectName)) {
                    object.setColor(color);
                    object.setLineColor(color);
                    object.setPointColor(color);
                    break;
                }
            }
        }
    }

    /**
     * Полностью удаляет объект по имени и типу
     */
    private void deleteObjectByName(String objectName, int objectType) {
        List<PointData> objectList = pointsData.get(objectType);
        if (objectList != null) {
            boolean found = false;
            for (int i = 0; i < objectList.size(); i++) {
                if (objectList.get(i).getName().equals(objectName)) {
                    // Удаляем маркеры
                    removeMissionMarkers(objectList.get(i));
                    removeObjectFromMap(objectName, objectType);

                    // Удаляем из списка
                    objectList.remove(i);
                    found = true;
                    break;
                }
            }

            if (found) {
                // Если список стал пустым, удаляем ключ
                if (objectList.isEmpty()) {
                    pointsData.remove(objectType);
                }

                // Сбрасываем выделение
                if (lastSelectedName.equals(objectName) && lastSelectedType == objectType) {
                    resetSelections();
                }

                // Перерисовываем
                redrawAllMapObjects();
                Toast.makeText(this, "Объект '" + objectName + "' удален", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Переименовывает объект
     */
    private void renameObject(String oldName, String newName, int objectType, int objectIndex) {
        List<PointData> objectList = pointsData.get(objectType);
        if (objectList == null || objectIndex < 0 || objectIndex >= objectList.size()) return;

        PointData object = objectList.get(objectIndex);
        object.setName(newName);

        // Обновляем lastSelectedName если нужно
        if (lastSelectedName.equals(oldName)) {
            lastSelectedName = newName;
        }

        Log.d("RenameObject", "Объект '" + oldName + "' переименован в '" + newName + "'");
    }

    /**
     * Применяет толщину линии к объекту
     */
    private void applyLineThickness(String objectName, int objectType, float thickness) {
        // Толщина сохраняется в объекте как дополнительное свойство
        List<PointData> objectList = pointsData.get(objectType);
        if (objectList == null) return;

        for (PointData object : objectList) {
            if (object.getName().equals(objectName)) {
                // Используем lineColor для хранения толщины (можно добавить отдельное поле)
                // Но лучше создать Map для хранения толщины
                if (lineThicknessMap == null) {
                    lineThicknessMap = new HashMap<>();
                }
                lineThicknessMap.put(objectName, thickness);
                break;
            }
        }
    }

    // Добавьте поле класса:
    private Map<String, Float> lineThicknessMap = new HashMap<>();

    /**
     * Получает толщину линии для объекта
     */
    private float getLineThickness(String objectName) {
        if (lineThicknessMap != null && lineThicknessMap.containsKey(objectName)) {
            return lineThicknessMap.get(objectName);
        }
        return 5.0f; // Толщина по умолчанию
    }
    /**
     * Рисует красный полигон по координатам из world файла
     * Вызывается после парсинга .@@@ файла
     */
    private void drawAreaPolygon(List<List<Double>> metersCoordinates) {
        if (mapboxMap == null || metersCoordinates == null || metersCoordinates.size() != 4) {
            Log.e(TAG, "drawAreaPolygon: неверные координаты");
            return;
        }

        // Конвертируем метры в градусы
        List<Point> points = new ArrayList<>();
        for (List<Double> coord : metersCoordinates) {
            points.add(Point.fromLngLat(coord.get(0), coord.get(1)));
            Log.d(TAG, "Угол: " + coord.get(0) + ", " + coord.get(1) + " -> " + coord.get(0) + ", " + coord.get(1));
        }
        // Замыкаем полигон (добавляем первую точку в конец)
        points.add(points.get(0));

        // Получаем менеджер полигонов
        AnnotationPlugin annotationPlugin = getAnnotations(mapView);
        if (polygonAnnotationManager == null) {
            polygonAnnotationManager = PolygonAnnotationManagerKt.createPolygonAnnotationManager(
                    annotationPlugin, new AnnotationConfig());
        }

        List<List<Point>> rings = Collections.singletonList(points);

        PolygonAnnotationOptions options = new PolygonAnnotationOptions()
                .withPoints(rings)
                .withFillColor(Color.parseColor("#55FF0000"))  // полупрозрачный красный
                .withFillOutlineColor(Color.RED)
                .withFillOpacity(0.5f);

        polygonAnnotationManager.create(options);

        // Центрируем камеру на область
        double centerLon = (points.get(0).longitude() + points.get(2).longitude()) / 2;
        double centerLat = (points.get(0).latitude() + points.get(2).latitude()) / 2;
        mapboxMap.setCamera(new CameraOptions.Builder()
                .center(Point.fromLngLat(centerLon, centerLat))
                .zoom(15.0)
                .build());

        runOnUiThread(() ->
                Toast.makeText(this, "Область отмечена на карте", Toast.LENGTH_SHORT).show()
        );
    }

    private List<List<Double>> parseCoordinatesFromWorldFile(File worldFile, int imageWidth, int imageHeight) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(worldFile));
            List<double[]> gcps = new ArrayList<>();
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                int commentIndex = line.indexOf('#');
                if (commentIndex >= 0) {
                    line = line.substring(0, commentIndex).trim();
                }
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\s+");

                if (parts.length >= 4) {
                    try {
                        double pixelX = Double.parseDouble(parts[0]);
                        double pixelY = Double.parseDouble(parts[1]);
                        double val1 = Double.parseDouble(parts[2]);
                        double val2 = Double.parseDouble(parts[3]);

                        // Определяем где широта (~6 млн), а где долгота (~36 млн)
                        double metersLat, metersLon;

                        if (val1 > 1000000 && val1 < 10000000 && val2 > 10000000) {
                            metersLat = val1;
                            metersLon = val2;
                        } else if (val2 > 1000000 && val2 < 10000000 && val1 > 10000000) {
                            metersLat = val2;
                            metersLon = val1;
                        } else {
                            continue;
                        }

                        // АВТОМАТИЧЕСКИ ОПРЕДЕЛЯЕМ НОМЕР ЗОНЫ
                        String lonStr = String.valueOf((long) metersLon);
                        int zoneNumber = Integer.parseInt(lonStr.substring(0, 2)); // 36 или 32

                        // Удаляем номер зоны
                        double lonWithoutZone = metersLon - (zoneNumber * 1000000.0);

                        // Сохраняем всё вместе с номером зоны
                        gcps.add(new double[]{pixelX, pixelY, lonWithoutZone, metersLat, zoneNumber});

                        Log.d(TAG, String.format("Зона %d: (%.1f, %.1f) -> lon=%.2f, lat=%.2f",
                                zoneNumber, pixelX, pixelY, lonWithoutZone, metersLat));

                    } catch (NumberFormatException e) {
                        Log.w(TAG, "Ошибка парсинга: " + line);
                    }
                }
            }
            reader.close();

            if (gcps.size() < 4) {
                Log.e(TAG, "Найдено только " + gcps.size() + " GCP точек");
                return null;
            }

            // Берем 4 угловые точки
            List<double[]> corners = new ArrayList<>();
            int startIndex = Math.max(0, gcps.size() - 4);
            for (int i = startIndex; i < gcps.size(); i++) {
                corners.add(gcps.get(i));
            }

            // Находим средний номер зоны (должен быть одинаков)
            int zoneNumber = (int) corners.get(0)[4];

            // Находим границы
            double minLonMeters = Double.MAX_VALUE, maxLonMeters = -Double.MAX_VALUE;
            double minLatMeters = Double.MAX_VALUE, maxLatMeters = -Double.MAX_VALUE;

            for (double[] gcp : corners) {
                minLonMeters = Math.min(minLonMeters, gcp[2]);
                maxLonMeters = Math.max(maxLonMeters, gcp[2]);
                minLatMeters = Math.min(minLatMeters, gcp[3]);
                maxLatMeters = Math.max(maxLatMeters, gcp[3]);
            }

            Log.d(TAG, String.format("Зона %d, Долгота: %.2f - %.2f м, Широта: %.2f - %.2f м",
                    zoneNumber, minLonMeters, maxLonMeters, minLatMeters, maxLatMeters));

            // Конвертируем в градусы
            double[] nw = metersToLonLat(minLonMeters, maxLatMeters, zoneNumber);
            double[] ne = metersToLonLat(maxLonMeters, maxLatMeters, zoneNumber);
            double[] se = metersToLonLat(maxLonMeters, minLatMeters, zoneNumber);
            double[] sw = metersToLonLat(minLonMeters, minLatMeters, zoneNumber);

            Log.d(TAG, "=== КОНЕЧНЫЕ КООРДИНАТЫ В ГРАДУСАХ ===");
            Log.d(TAG, "NW: " + nw[0] + ", " + nw[1]);
            Log.d(TAG, "NE: " + ne[0] + ", " + ne[1]);
            Log.d(TAG, "SE: " + se[0] + ", " + se[1]);
            Log.d(TAG, "SW: " + sw[0] + ", " + sw[1]);

            List<List<Double>> coordinates = new ArrayList<>();
            coordinates.add(Arrays.asList(nw[0], nw[1]));
            coordinates.add(Arrays.asList(ne[0], ne[1]));
            coordinates.add(Arrays.asList(se[0], se[1]));
            coordinates.add(Arrays.asList(sw[0], sw[1]));

            return coordinates;

        } catch (Exception e) {
            Log.e(TAG, "Ошибка: " + e.getMessage(), e);
            return null;
        }
    }

    private double[] metersToLonLat(double metersLon, double metersLat, int zoneNumber) {
        try {
            // ВАШ ЛОГ ОДНОЗНАЧНО УКАЗЫВАЕТ НА UTM ZONE 36N (EPSG:32636)
            // Убираем ручные сдвиги. Задаем параметры чистой международной проекции UTM 36
            String utm36Params = "+proj=utm +zone=36 +datum=WGS84 +units=m +no_defs";

            CRSFactory crsFactory = new CRSFactory();
            CoordinateReferenceSystem srcCrs = crsFactory.createFromParameters("UTM_36N", utm36Params);
            CoordinateReferenceSystem dstCrs = crsFactory.createFromName("EPSG:4326");

            CoordinateTransformFactory ctFactory = new CoordinateTransformFactory();
            CoordinateTransform transform = ctFactory.createTransform(srcCrs, dstCrs);

            // Распределяем оси (В UTM: X — это восток (~463 тыс), Y — это север (~6 млн))
            double realX = (metersLon < metersLat) ? metersLon : metersLat; // Меньшее число — это Восток (X)
            double realY = (metersLon < metersLat) ? metersLat : metersLon; // Большее число — это Север (Y)

            ProjCoordinate source = new ProjCoordinate(realX, realY);
            ProjCoordinate target = new ProjCoordinate();

            transform.transform(source, target);

            Log.d("Proj4J", String.format("🎯 Точка Шаталово найдена! Долгота = %.6f, Широта = %.6f", target.x, target.y));

            // Возвращаем результат: массив [Долгота, Широта]
            return new double[]{target.x, target.y};

        } catch (Exception e) {
            Log.e("Proj4J", "Ошибка проекции UTM: " + e.getMessage(), e);
            return new double[]{0.0, 0.0};
        }
    }

    // Временно добавьте этот метод и вызовите его после загрузки карты
    private void testSimpleTile() {
        new Thread(() -> {
            try {
                // Проверяем файл
                File testFile = new File("/storage/emulated/0/Android/data/com.torhristis.astacopter/files/maps/15/15/0/0.png");
                Log.e("TEST", "Файл существует: " + testFile.exists());
                Log.e("TEST", "Путь: " + testFile.getAbsolutePath());

                // Читаем первые 100 байт
                if (testFile.exists()) {
                    FileInputStream fis = new FileInputStream(testFile);
                    byte[] header = new byte[100];
                    fis.read(header);
                    fis.close();

                    // PNG сигнатура: 137 80 78 71 13 10 26 10
                    Log.e("TEST", "PNG сигнатура: " +
                            (header[0] & 0xFF) + " " +
                            (header[1] & 0xFF) + " " +
                            (header[2] & 0xFF) + " " +
                            (header[3] & 0xFF));
                }
            } catch (Exception e) {
                Log.e("TEST", "Ошибка: " + e.getMessage());
            }
        }).start();
    }
}