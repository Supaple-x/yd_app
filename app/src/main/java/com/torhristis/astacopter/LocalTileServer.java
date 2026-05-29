package com.torhristis.astacopter; // Проверьте, чтобы пакет совпадал с вашим проектом

import android.util.Log;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

// ИСПРАВЛЕНО: Корректные импорты для версии NanoHTTPD 2.3.1
import fi.iki.elonen.NanoHTTPD;

public class LocalTileServer extends NanoHTTPD {
    private final String basePath;
    private boolean isRunning = false;

    public LocalTileServer(int port, String basePath) {
        super(port);
        this.basePath = basePath;
        Log.d("LocalTileServer", "Создан сервер с basePath: " + basePath);
    }

    @Override
    public void start() throws IOException {
        super.start();
        isRunning = true;
        Log.d("LocalTileServer", "Сервер запущен на порту " + getListeningPort());
        Log.d("LocalTileServer", "URL: http://localhost:" + getListeningPort() + "/");
    }

    @Override
    public void stop() {
        super.stop();
        isRunning = false;
        Log.d("LocalTileServer", "Сервер остановлен");
    }

    @Override
    public Response serve(IHTTPSession session) {
        String uri = session.getUri();
        Log.d("LocalTileServer", "=== ЗАПРОС: " + uri + " ===");
        Log.d("LocalTileServer", "Метод: " + session.getMethod());

        // Проверяем корневой путь
        if ("/".equals(uri)) {
            String html = "<html><body><h1>Tile Server Running</h1><p>Base path: " + basePath + "</p></body></html>";
            return newFixedLengthResponse(Response.Status.OK, "text/html", html);
        }

        // Обрабатываем запросы тайлов
        if (uri.startsWith("/tiles/")) {
            String relativePath = uri.substring(7); // убираем "/tiles/"
            File tileFile = new File(basePath, relativePath);

            Log.d("LocalTileServer", "Ищем файл: " + tileFile.getAbsolutePath());
            Log.d("LocalTileServer", "Файл существует: " + tileFile.exists());

            if (tileFile.exists() && tileFile.isFile()) {
                try {
                    FileInputStream fis = new FileInputStream(tileFile);
                    Log.d("LocalTileServer", "✅ Тайл найден, размер: " + tileFile.length());
                    return newFixedLengthResponse(Response.Status.OK, "image/png", fis, tileFile.length());
                } catch (IOException e) {
                    Log.e("LocalTileServer", "Ошибка чтения: " + e.getMessage());
                }
            } else {
                Log.e("LocalTileServer", "❌ Файл не найден: " + tileFile.getAbsolutePath());

                // Выводим список доступных файлов для отладки
                File zoomDir = tileFile.getParentFile();
                if (zoomDir != null && zoomDir.exists()) {
                    File[] files = zoomDir.listFiles();
                    if (files != null && files.length > 0) {
                        Log.d("LocalTileServer", "Доступные файлы в папке:");
                        for (File f : files) {
                            Log.d("LocalTileServer", "  - " + f.getName());
                        }
                    } else {
                        Log.d("LocalTileServer", "Папка пуста или не существует");
                    }
                }
            }
        }

        return newFixedLengthResponse(Response.Status.NOT_FOUND, NanoHTTPD.MIME_PLAINTEXT,
                "Not found: " + uri);
    }
}