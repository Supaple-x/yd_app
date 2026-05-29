package com.torhristis.astacopter.video;

import android.annotation.SuppressLint;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.ScaleGestureDetector;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.torhristis.astacopter.R;

import org.videolan.libvlc.LibVLC;
import org.videolan.libvlc.Media;
import org.videolan.libvlc.MediaPlayer;
import org.videolan.libvlc.interfaces.IVLCVout;

import java.util.ArrayList;

public class VideoFragment extends Fragment {

    private SurfaceView surfaceView;
    private FrameLayout videoContainer;
    private ProgressBar progressBar;
    private TextView errorText;
    private View overlayView;
    private ImageButton cam1, cam2, cam3, camSettings, camClosed;

    private LibVLC libVlc;
    private MediaPlayer mediaPlayer;
    private IVLCVout vlcVout;

    private VideoFragmentModel viewModel;

    private ScaleGestureDetector scaleGestureDetector;
    private float currentZoom = 1.0f;

    private boolean isPlaying = false;
    private boolean isViewCreated = false;
    private boolean isRetrying = false;
    private Handler mainHandler;

    private int currentSizeIndex = 0;
    private final int[][] VIDEO_SIZES = {
            {320, 240},
            {400, 300},
            {640, 480},
            {800, 600},
    };

    public static VideoFragment newInstance() {
        return new VideoFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mainHandler = new Handler(Looper.getMainLooper());
        viewModel = new ViewModelProvider(requireActivity()).get(VideoFragmentModel.class);
    }

    @SuppressLint("MissingInflatedId")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_video, container, false);

        surfaceView = view.findViewById(R.id.surface_view);
        videoContainer = view.findViewById(R.id.video_container);
        progressBar = view.findViewById(R.id.progress_bar);
        errorText = view.findViewById(R.id.error_text);
        overlayView = view.findViewById(R.id.overlay_view);
        cam1 = view.findViewById(R.id.cam1);
        cam2 = view.findViewById(R.id.cam2);
        cam3 = view.findViewById(R.id.cam3);
        camSettings = view.findViewById(R.id.camSettings);
        camClosed = view.findViewById(R.id.camClosed);

        setupButtons();
        setupPinchZoom();

        SurfaceHolder holder = surfaceView.getHolder();
        holder.setKeepScreenOn(true);

        isViewCreated = true;
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        observeViewModel();
        initializeVLC();
        startPlayback();
    }

    private void observeViewModel() {
        viewModel.getCameraUrl().observe(getViewLifecycleOwner(), url -> {
            if (url != null && isViewCreated && isPlaying) {
                restartPlayback();
            }
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                errorText.setText(error);
                errorText.setVisibility(View.VISIBLE);
            } else {
                errorText.setVisibility(View.GONE);
            }
        });

        viewModel.getIsBuffering().observe(getViewLifecycleOwner(), buffering -> {
            progressBar.setVisibility(buffering != null && buffering ? View.VISIBLE : View.GONE);
        });

        viewModel.getCurrentCamera().observe(getViewLifecycleOwner(), camera -> {
            if (camera != null) updateCameraButtons(camera);
        });
    }

    private void setupButtons() {
        cam1.setOnClickListener(v -> switchToCamera(1));
        cam2.setOnClickListener(v -> switchToCamera(2));
        cam3.setOnClickListener(v -> switchToCamera(3));

        camSettings.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new VideoSettingsFragment())
                        .addToBackStack(null)
                        .commit();
            }
        });

        camClosed.setOnClickListener(v -> {
            releaseResources();
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .remove(VideoFragment.this)
                        .commit();
            }
        });

     //   cam1.setOnLongClickListener(v -> { cycleVideoSize(); return true; });
     //   cam2.setOnLongClickListener(v -> { cycleVideoSize(); return true; });
     //   cam3.setOnLongClickListener(v -> { cycleVideoSize(); return true; });
    }

    private void cycleVideoSize() {
        currentSizeIndex = (currentSizeIndex + 1) % VIDEO_SIZES.length;
        int[] size = VIDEO_SIZES[currentSizeIndex];
        setVideoSize(size[0], size[1]);
    }

    public void setVideoSize(int widthDp, int heightDp) {
        if (videoContainer == null || surfaceView == null || getContext() == null) return;

        currentZoom = 1.0f;
        if (mediaPlayer != null && isPlaying) {
            mediaPlayer.setScale(1.0f);
        }

        float density = getResources().getDisplayMetrics().density;
        int px = (int) (widthDp * density);
        int py = (int) (heightDp * density);

        // Меняем videoContainer
        ViewGroup.LayoutParams cp = videoContainer.getLayoutParams();
        cp.width = px;
        cp.height = py;
        videoContainer.setLayoutParams(cp);

        // Меняем surfaceView — явно задаём px, не MATCH_PARENT
        ViewGroup.LayoutParams sp = surfaceView.getLayoutParams();
        sp.width = px;
        sp.height = py;
        surfaceView.setLayoutParams(sp);

        // Синхронно применяем
        videoContainer.measure(
                View.MeasureSpec.makeMeasureSpec(px, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(py, View.MeasureSpec.EXACTLY)
        );
        videoContainer.layout(
                videoContainer.getLeft(), videoContainer.getTop(),
                videoContainer.getLeft() + px, videoContainer.getTop() + py
        );

        surfaceView.measure(
                View.MeasureSpec.makeMeasureSpec(px, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(py, View.MeasureSpec.EXACTLY)
        );
        surfaceView.layout(
                surfaceView.getLeft(), surfaceView.getTop(),
                surfaceView.getLeft() + px, surfaceView.getTop() + py
        );
    }
    private void setupPinchZoom() {
        scaleGestureDetector = new ScaleGestureDetector(requireContext(),
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    @Override
                    public boolean onScale(ScaleGestureDetector detector) {
                        currentZoom *= detector.getScaleFactor();
                        currentZoom = Math.max(1.0f, Math.min(currentZoom, 5.0f));

                        // Зум через VLC — видео масштабируется внутри SurfaceView
                        if (mediaPlayer != null && isPlaying) {
                            mediaPlayer.setScale(currentZoom);
                        }
                        return true;
                    }
                });

        // Вешаем на videoContainer — он не меняет размер, только ловит касания
        videoContainer.setOnTouchListener((v, event) -> {
            scaleGestureDetector.onTouchEvent(event);
            return true;
        });
    }

    private void switchToCamera(int cameraNumber) {
        Integer current = viewModel.getCurrentCamera().getValue();
        if (current != null && current == cameraNumber) return;
        viewModel.setCurrentCamera(cameraNumber);
        restartPlayback();
    }

    private void updateCameraButtons(int currentCamera) {
        cam1.setImageResource(currentCamera == 1 ?
                android.R.drawable.presence_video_online :
                android.R.drawable.presence_video_busy);

        cam2.setImageResource(currentCamera == 2 ?
                android.R.drawable.presence_video_online :
                android.R.drawable.presence_video_busy);

        cam3.setImageResource(currentCamera == 3 ?
                android.R.drawable.presence_video_online :
                android.R.drawable.presence_video_busy);
    }

    private void initializeVLC() {
        if (libVlc != null) return;
        ArrayList<String> options = new ArrayList<>();
        options.add("--rtsp-tcp");
        options.add("--network-caching=300");
        options.add("--live-caching=300");
        options.add("--no-audio");
        options.add("--avcodec-hw=any");
        options.add("--rtsp-timeout=30");
        try {
            libVlc = new LibVLC(requireContext(), options);
        } catch (Exception e) {
            viewModel.setErrorMessage("VLC init failed");
        }
    }

    private void startPlayback() {
        if (libVlc == null) return;

        detachVlcView();
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
        }

        String url = viewModel.getCameraUrl().getValue();
        if (url == null || url.isEmpty()) return;

        try {
            viewModel.setIsBuffering(true);
            viewModel.clearError();

            mediaPlayer = new MediaPlayer(libVlc);
            mediaPlayer.setEventListener(event -> {
                switch (event.type) {
                    case MediaPlayer.Event.Playing:
                        isPlaying = true;
                        isRetrying = false;
                        mainHandler.post(() -> {
                            viewModel.setIsBuffering(false);
                            viewModel.setIsPlaying(true);
                            viewModel.clearError();
                            // Применяем зум после старта
                            if (currentZoom != 1.0f) {
                                mediaPlayer.setScale(currentZoom);
                            }
                        });
                        break;
                    case MediaPlayer.Event.EncounteredError:
                        isPlaying = false;
                        mainHandler.post(() -> {
                            if (!isRetrying) retryPlayback();
                        });
                        break;
                    case MediaPlayer.Event.Buffering:
                        mainHandler.post(() -> viewModel.setIsBuffering(event.getBuffering() < 100));
                        break;
                }
            });

            Media media = new Media(libVlc, Uri.parse(url));
            media.addOption(":network-caching=300");
            media.addOption(":rtsp-tcp");
            media.setHWDecoderEnabled(true, false);
            mediaPlayer.setMedia(media);
            media.release();

            if (isViewCreated && surfaceView != null) {
                vlcVout = mediaPlayer.getVLCVout();
                vlcVout.setVideoView(surfaceView);
                vlcVout.attachViews();
            }

            mediaPlayer.play();
        } catch (Exception e) {
            viewModel.setErrorMessage("Ошибка: " + e.getMessage());
        }
    }

    private void detachVlcView() {
        if (vlcVout != null) {
            vlcVout.detachViews();
            vlcVout = null;
        }
    }

    private void restartPlayback() {
        currentZoom = 1.0f;
        mainHandler.postDelayed(() -> {
            if (isAdded()) startPlayback();
        }, 500);
    }

    private void retryPlayback() {
        if (isRetrying || !isAdded()) return;
        isRetrying = true;
        detachVlcView();
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        mainHandler.postDelayed(() -> {
            isRetrying = false;
            if (isAdded() && isViewCreated) startPlayback();
        }, 3000);
    }

    private void releaseResources() {
        currentZoom = 1.0f;
        detachVlcView();
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (libVlc != null) {
            libVlc.release();
            libVlc = null;
        }
        isPlaying = false;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isViewCreated && mediaPlayer != null && !isPlaying) {
            if (vlcVout == null && surfaceView != null) {
                vlcVout = mediaPlayer.getVLCVout();
                vlcVout.setVideoView(surfaceView);
                vlcVout.attachViews();
            }
            mediaPlayer.play();
            isPlaying = true;
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            isPlaying = false;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        isViewCreated = false;
        detachVlcView();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        releaseResources();
        mainHandler.removeCallbacksAndMessages(null);
    }
}