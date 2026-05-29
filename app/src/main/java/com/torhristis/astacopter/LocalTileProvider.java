package com.torhristis.astacopter;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.util.Log;

import androidx.annotation.NonNull;

import com.mapbox.geojson.Point;
import com.mapbox.maps.MapView;
import com.mapbox.maps.Style;
import com.mapbox.maps.plugin.annotation.AnnotationConfig;
import com.mapbox.maps.plugin.annotation.AnnotationPlugin;
import com.mapbox.maps.plugin.annotation.AnnotationsUtils;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotation;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManager;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManagerKt;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions;
import com.mapbox.maps.plugin.annotation.generated.PolygonAnnotation;
import com.mapbox.maps.plugin.annotation.generated.PolygonAnnotationManager;
import com.mapbox.maps.plugin.annotation.generated.PolygonAnnotationManagerKt;
import com.mapbox.maps.plugin.annotation.generated.PolygonAnnotationOptions;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LocalTileProvider {
    private static final String TAG = "LocalTileProvider";

    private final File tileDirectory;
    private final Map<Integer, File> tifFiles = new HashMap<>();
    private double[] kmlBounds = null;
    private boolean isLoaded = false;
    private PointAnnotationManager tileMarkerManager;
    private PolygonAnnotationManager boundsPolygonManager;

    public LocalTileProvider(@NonNull File directory) {
        this.tileDirectory = directory;
        loadTifFiles();
        loadKmlBounds();
    }

    private void loadTifFiles() {
        File[] files = tileDirectory.listFiles((dir, name) ->
                name.toLowerCase().endsWith(".tif") || name.toLowerCase().endsWith(".tiff"));

        if (files == null || files.length == 0) {
            Log.w(TAG, "TIF файлы не найдены");
            return;
        }

        for (File tifFile : files) {
            String name = tifFile.getName();
            try {
                int zoom = Integer.parseInt(name.replaceAll("(?i)\\.tiff?$", ""));
                tifFiles.put(zoom, tifFile);
                Log.d(TAG, "Найден TIF для зума " + zoom);
            } catch (NumberFormatException e) {
                Log.w(TAG, "Пропущен файл: " + name);
            }
        }

        isLoaded = !tifFiles.isEmpty();
        Log.d(TAG, "Загружено TIF: " + tifFiles.keySet());
    }

    private void loadKmlBounds() {
        File[] kmlFiles = tileDirectory.listFiles((dir, name) ->
                name.toLowerCase().endsWith(".kml"));

        if (kmlFiles == null || kmlFiles.length == 0) {
            Log.w(TAG, "KML файл не найден");
            kmlBounds = new double[]{-180, -90, 180, 90};
            return;
        }

        double minLon = Double.MAX_VALUE;
        double minLat = Double.MAX_VALUE;
        double maxLon = -Double.MAX_VALUE;
        double maxLat = -Double.MAX_VALUE;

        try {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(new FileReader(kmlFiles[0]));

            int eventType = parser.getEventType();
            boolean inCoordinates = false;

            while (eventType != XmlPullParser.END_DOCUMENT) {
                String tagName = parser.getName();

                if (eventType == XmlPullParser.START_TAG && "coordinates".equalsIgnoreCase(tagName)) {
                    inCoordinates = true;
                } else if (eventType == XmlPullParser.END_TAG && "coordinates".equalsIgnoreCase(tagName)) {
                    inCoordinates = false;
                } else if (eventType == XmlPullParser.TEXT && inCoordinates) {
                    String coords = parser.getText();
                    String[] points = coords.trim().split("\\s+");

                    for (String point : points) {
                        String[] parts = point.split(",");
                        if (parts.length >= 2) {
                            try {
                                double lon = Double.parseDouble(parts[0].trim());
                                double lat = Double.parseDouble(parts[1].trim());

                                if (lon < minLon) minLon = lon;
                                if (lon > maxLon) maxLon = lon;
                                if (lat < minLat) minLat = lat;
                                if (lat > maxLat) maxLat = lat;
                            } catch (NumberFormatException e) {
                                Log.w(TAG, "Ошибка парсинга: " + point);
                            }
                        }
                    }
                }
                eventType = parser.next();
            }

            if (minLon != Double.MAX_VALUE) {
                kmlBounds = new double[]{minLon, minLat, maxLon, maxLat};
                Log.d(TAG, "Границы: " + minLon + "," + minLat + " -> " + maxLon + "," + maxLat);
            } else {
                kmlBounds = new double[]{-180, -90, 180, 90};
            }

        } catch (Exception e) {
            Log.e(TAG, "Ошибка парсинга KML", e);
            kmlBounds = new double[]{-180, -90, 180, 90};
        }
    }

    public void addToMap(@NonNull MapView mapView) {
        if (!isLoaded || kmlBounds == null) {
            Log.e(TAG, "Не загружены данные");
            return;
        }

        double currentZoom = mapView.getMapboxMap().getCameraState().getZoom();
        int bestZoom = findBestZoomLevel(currentZoom);

        File tifFile = tifFiles.get(bestZoom);
        if (tifFile == null) {
            Log.e(TAG, "Нет TIF для зума " + bestZoom);
            drawBoundsPolygon(mapView);
            return;
        }

        mapView.getMapboxMap().loadStyle(Style.STANDARD_SATELLITE, style -> {
            addTifAsMarker(mapView, tifFile, bestZoom);
        });
    }

    private void addTifAsMarker(MapView mapView, File tifFile, int zoom) {
        try {
            Bitmap bitmap = BitmapFactory.decodeFile(tifFile.getAbsolutePath());
            if (bitmap == null) {
                Log.e(TAG, "Не удалось загрузить TIF");
                drawBoundsPolygon(mapView);
                return;
            }

            // Масштабируем для производительности
            Bitmap thumbnail = Bitmap.createScaledBitmap(bitmap, 256, 256, true);
            bitmap.recycle();

            // Центр области
            double centerLon = (kmlBounds[0] + kmlBounds[2]) / 2;
            double centerLat = (kmlBounds[1] + kmlBounds[3]) / 2;
            Point centerPoint = Point.fromLngLat(centerLon, centerLat);

            AnnotationPlugin annotationPlugin = AnnotationsUtils.getAnnotations(mapView);

            if (tileMarkerManager != null) {
                tileMarkerManager.deleteAll();
            }

            tileMarkerManager = PointAnnotationManagerKt.createPointAnnotationManager(
                    annotationPlugin, new AnnotationConfig());

            PointAnnotationOptions options = new PointAnnotationOptions()
                    .withPoint(centerPoint)
                    .withIconImage(thumbnail)
                    .withIconSize(0.8)
                    .withTextField("Зум " + zoom)
                    .withTextSize(14f)
                    .withTextColor(Color.WHITE)
                    .withTextHaloColor(Color.BLACK)
                    .withTextHaloWidth(1.0);

            tileMarkerManager.create(options);

            Log.d(TAG, "Добавлен маркер TIF для зума " + zoom);
            drawBoundsPolygon(mapView);

        } catch (Exception e) {
            Log.e(TAG, "Ошибка", e);
            drawBoundsPolygon(mapView);
        }
    }

    private void drawBoundsPolygon(MapView mapView) {
        if (kmlBounds == null) return;

        List<Point> points = new ArrayList<>();
        points.add(Point.fromLngLat(kmlBounds[0], kmlBounds[1]));
        points.add(Point.fromLngLat(kmlBounds[2], kmlBounds[1]));
        points.add(Point.fromLngLat(kmlBounds[2], kmlBounds[3]));
        points.add(Point.fromLngLat(kmlBounds[0], kmlBounds[3]));
        points.add(Point.fromLngLat(kmlBounds[0], kmlBounds[1]));

        List<List<Point>> rings = new ArrayList<>();
        rings.add(points);

        AnnotationPlugin annotationPlugin = AnnotationsUtils.getAnnotations(mapView);

        if (boundsPolygonManager == null) {
            boundsPolygonManager = PolygonAnnotationManagerKt.createPolygonAnnotationManager(
                    annotationPlugin, new AnnotationConfig());
        } else {
            boundsPolygonManager.deleteAll();
        }

        PolygonAnnotationOptions options = new PolygonAnnotationOptions()
                .withPoints(rings)
                .withFillColor(Color.parseColor("#3300FF00"))
                .withFillOutlineColor(Color.GREEN)
                .withFillOpacity(0.3f);

        boundsPolygonManager.create(options);
        Log.d(TAG, "Полигон границ добавлен");
    }

    private int findBestZoomLevel(double currentZoom) {
        if (tifFiles.isEmpty()) return 15;

        int bestZoom = 15;
        int minDiff = Integer.MAX_VALUE;

        for (int zoom : tifFiles.keySet()) {
            int diff = (int) Math.abs(zoom - currentZoom);
            if (diff < minDiff) {
                minDiff = diff;
                bestZoom = zoom;
            }
        }
        return bestZoom;
    }

    public void removeFromMap(@NonNull MapView mapView) {
        if (tileMarkerManager != null) {
            tileMarkerManager.deleteAll();
            tileMarkerManager = null;
        }
        if (boundsPolygonManager != null) {
            boundsPolygonManager.deleteAll();
        }
    }

    public boolean isLoaded() {
        return isLoaded;
    }

    public Set<Integer> getAvailableZoomLevels() {
        return tifFiles.keySet();
    }

    public double[] getBounds() {
        return kmlBounds;
    }
}