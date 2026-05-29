package com.torhristis.astacopter.kbk;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.torhristis.astacopter.KBK_Comands;
import com.torhristis.astacopter.R;
import com.torhristis.astacopter.SettingsViewModel;

import java.util.Timer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class KBK_Fragment extends Fragment {

    private KBK_Comands kbk_comands;

    private ImageButton kbkFrClosed, winchUp, winchDown, winchStop, btnKBK_OnOff;
    private CheckBox checkBoxKbk, chBoxVel5b0, chBoxVel5b1, chBoxVel5b5;
    private TextView txtDataKBK, txtDataWinch, stopwatchTextView, txtCount5bit, txtWarn, txtGraf;
    private EditText editTextInput2;
    private View view;
    private int count = 0;
    private ByteDataViewModel viewModel;

    private byte[] dataFromActivity;

    private GestureDetector gestureDetector;
    private static final String PREFS_NAME = "MyPrefs";
    private String kbkIp, lebIp;
    private int kbkPortOut, lebPortOut;

    private static final long DOUBLE_CLICK_TIME_DELTA = 300;
    private long lastClickTime = 0;
    private long lastDataTime = System.currentTimeMillis();
    private Handler timeoutHandler1 = new Handler(Looper.getMainLooper());

    private Handler timeoutHandler = new Handler();
    private Runnable timeoutRunnable;
    private static final long TIMEOUT_DELAY = 10000;
    ConstraintLayout constraintLayout;
    private ExecutorService commandExecutor;
    private boolean isCommandInProgress = false;

    private int countTimer = 0;
    private Handler handler = new Handler();
    private Runnable runnable;

    // Таймер для 5-го бита
    private Timer timer;
    private boolean isTimerRunning = false;
    private int countBit5 = 0;
    private int parsedB = 0;

    // Промежуточный счетчик для 5-го бита
    private int intermediateCounter = 0;
    private Handler intermediateHandler = new Handler(Looper.getMainLooper());
    private Runnable intermediateRunnable;
    private boolean isIntermediateTimerRunning = false;

    // Флаги для чекбоксов
    private boolean ee0 = false;
    private boolean ee1 = false;
    private boolean ee5 = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        commandExecutor = Executors.newSingleThreadExecutor();
        startTimeoutChecker();
        startIntermediateCounterReset();
    }

    @SuppressLint("ClickableViewAccessibility")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @NonNull ViewGroup container,
                             @NonNull Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.fragment_kbk, container, false);
        initializeViews(view);
        setupViewModel();
        setupClickListeners();
        setupCheckboxListeners();
        setupTimer();
        setupGestureDetector();

        return view;
    }

    private void initializeViews(View view) {
        btnKBK_OnOff = view.findViewById(R.id.btnKBK_OnOff_Id);
        txtCount5bit = view.findViewById(R.id.txtCount5bit);
        txtWarn = view.findViewById(R.id.txtWarn);
        txtDataKBK = view.findViewById(R.id.txtDataKBK);
        txtDataWinch = view.findViewById(R.id.txtDataWinch);
        kbkFrClosed = view.findViewById(R.id.kbkFrClosed);
        checkBoxKbk = view.findViewById(R.id.checkBoxKbk);
        winchUp = view.findViewById(R.id.btnUp);
        winchDown = view.findViewById(R.id.btnDown);
        winchStop = view.findViewById(R.id.btnStop);
        stopwatchTextView = view.findViewById(R.id.stopwatchTextView);
        txtGraf = view.findViewById(R.id.txtGraf);
        // Новые элементы из сервиса
        chBoxVel5b0 = view.findViewById(R.id.chBoxVel5b0);
        chBoxVel5b1 = view.findViewById(R.id.chBoxVel5b1);
        chBoxVel5b5 = view.findViewById(R.id.chBoxVel5b5);
        editTextInput2 = view.findViewById(R.id.editTextInput2);
        constraintLayout = view.findViewById(R.id.idCL);

        txtDataKBK.setTextColor(Color.GRAY);
        txtDataKBK.setText("КБК выключено!");
        txtDataWinch.setText("0 0 0 0 0");
        stopwatchTextView.setText("000");
      //  txtCount5bit.setText("00");

        // Настройка фокуса для EditText
        setupEditTextFocus();
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(requireActivity()).get(ByteDataViewModel.class);
        viewModel.getReceivedData().observe(getViewLifecycleOwner(), data -> {
            if (data != null) {
                updateDataFromActivity(data);
                lastDataTime = System.currentTimeMillis();

                if (data.length == 16) {
                    btnKBK_OnOff.setImageResource(R.mipmap.c68b);
                } else if (data.length == 11) {
                    btnKBK_OnOff.setImageResource(R.mipmap.c68a);
                } else if (data.length == 12) {
                    if (data[7] == (byte) 6) {
                        btnKBK_OnOff.setImageResource(R.mipmap.c68);
                    }
                    if (data[7] == (byte) 5) {
                        btnKBK_OnOff.setImageResource(R.mipmap.c68b);
                    }
                }
            }
        });

        SettingsViewModel settingsViewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);
        settingsViewModel.getKbkIp().observe(getViewLifecycleOwner(), ip -> kbkIp = ip);
        settingsViewModel.getPortKBKon().observe(getViewLifecycleOwner(), port -> kbkPortOut = port);
        settingsViewModel.getLebIp().observe(getViewLifecycleOwner(), ip -> lebIp = ip);
        settingsViewModel.getPortLebOn().observe(getViewLifecycleOwner(), port -> lebPortOut = port);
    }

    private void setupClickListeners() {
        kbk_comands = new KBK_Comands();

        btnKBK_OnOff.setOnClickListener(v -> {
            if (isCommandInProgress) {
                showMessage("Команда уже выполняется");
                return;
            }
            count++;
            if (count > 2) count = 1;
            kbk_OnOff();
        });

        kbkFrClosed.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .remove(this)
                    .commit();
        });

        winchUp.setOnClickListener(v -> new Thread(() -> {
            try {
                winchUp.setImageResource(R.mipmap.c65a);
                winchDown.setImageResource(R.mipmap.c64);
                winchStop.setImageResource(R.mipmap.c67);
                kbk_comands.CMD_KBK_OFF(lebIp, lebPortOut, (byte) 31);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start());

        winchDown.setOnClickListener(v -> new Thread(() -> {
            try {
                winchUp.setImageResource(R.mipmap.c65);
                winchDown.setImageResource(R.mipmap.c64a);
                winchStop.setImageResource(R.mipmap.c67);
                kbk_comands.CMD_KBK_OFF(lebIp, lebPortOut, (byte) 30);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start());

        winchStop.setOnClickListener(v -> new Thread(() -> {
            try {
                winchUp.setImageResource(R.mipmap.c65);
                winchDown.setImageResource(R.mipmap.c64);
                winchStop.setImageResource(R.mipmap.c67a);
                kbk_comands.CMD_KBK_OFF(lebIp, lebPortOut, (byte) 32);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start());
    }

    private void setupCheckboxListeners() {
        checkBoxKbk.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int visibility = isChecked ? View.GONE : View.VISIBLE;
            stopwatchTextView.setVisibility(visibility);
            txtDataWinch.setVisibility(visibility);
            editTextInput2.setVisibility(visibility);
            chBoxVel5b0.setVisibility(visibility);
            chBoxVel5b1.setVisibility(visibility);
            chBoxVel5b5.setVisibility(visibility);
        });

        chBoxVel5b0.setOnCheckedChangeListener((buttonView, isChecked) -> ee0 = isChecked);
        chBoxVel5b1.setOnCheckedChangeListener((buttonView, isChecked) -> ee1 = isChecked);
        chBoxVel5b5.setOnCheckedChangeListener((buttonView, isChecked) -> ee5 = isChecked);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupEditTextFocus() {
        editTextInput2.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                editTextInput2.setFocusable(true);
                editTextInput2.setFocusableInTouchMode(true);
                editTextInput2.requestFocus();

                InputMethodManager imm = (InputMethodManager) requireContext()
                        .getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(editTextInput2, InputMethodManager.SHOW_IMPLICIT);
                }
            }
            return false;
        });

        editTextInput2.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                InputMethodManager imm = (InputMethodManager) requireContext()
                        .getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(editTextInput2.getWindowToken(), 0);
                }
            }
        });
    }

    private void setupTimer() {
        runnable = new Runnable() {
            @Override
            public void run() {
                if (countTimer < 999) {
                    countTimer++;
                    stopwatchTextView.setText(String.format("%04d", countTimer));
                    handler.postDelayed(this, 1000);
                }
            }
        };
    }

    private void setupGestureDetector() {
        gestureDetector = new GestureDetector(requireContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override
            public void onLongPress(MotionEvent e) {
                super.onLongPress(e);
                kbkFrClosed.setVisibility(View.VISIBLE);

                Vibrator vibrator = (Vibrator) requireContext().getSystemService(Context.VIBRATOR_SERVICE);
                if (vibrator != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE));
                    } else {
                        vibrator.vibrate(100);
                    }
                }
            }
        });
    }

    private void startTimeoutChecker() {
        Runnable timeoutRunnable = new Runnable() {
            @Override
            public void run() {
                if (System.currentTimeMillis() - lastDataTime > 10000) {
                    requireActivity().runOnUiThread(() ->
                            btnKBK_OnOff.setImageResource(R.mipmap.c68)
                    );
                }
                timeoutHandler1.postDelayed(this, 1000);
            }
        };
        timeoutHandler1.post(timeoutRunnable);
    }

    // Запуск таймера обнуления промежуточного счетчика каждые 4 секунды
    private void startIntermediateCounterReset() {
        isIntermediateTimerRunning = true;
        intermediateRunnable = new Runnable() {
            @Override
            public void run() {
                intermediateCounter = 0;
                if (isIntermediateTimerRunning) {
                    intermediateHandler.postDelayed(this, 4000);
                }
            }
        };
        intermediateHandler.postDelayed(intermediateRunnable, 4000);
    }

    private void showMessage(String message) {
        requireActivity().runOnUiThread(() -> {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
            txtDataKBK.setTextColor(Color.BLUE);
            txtDataKBK.setText(message);
        });
    }

    private void kbk_OnOff() {
        kbk_comands = new KBK_Comands();
        new Thread(() -> {
            try {
                if (count == 1) {
                    kbk_comands.CMD_KBK_OFF(kbkIp, kbkPortOut, (byte) 1);
                    requireActivity().runOnUiThread(() -> {
                        txtDataKBK.setText("КБК включается!");
                        btnKBK_OnOff.setImageResource(R.mipmap.c68a);
                        handler.post(runnable);
                    });
                } else if (count == 2) {
                    kbk_comands.CMD_KBK_OFF(kbkIp, kbkPortOut, (byte) 2);
                    requireActivity().runOnUiThread(() -> {
                        btnKBK_OnOff.setImageResource(R.mipmap.c68);
                        handler.removeCallbacks(runnable);
                        stopTimer();
                        txtDataKBK.setText("КБК выключено!");
                        txtDataWinch.setText("0 0 0 0 0");
                        stopwatchTextView.setText("000");
                        countBit5 = 0;
                        txtCount5bit.setText("00");
                        txtGraf.setText("00");
                        countTimer = 0;
                        count = 0;
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }



    public void updateDataFromActivity(byte[] data) {
        this.dataFromActivity = data;
        timeoutHandler.removeCallbacks(timeoutRunnable);
        processData(data);

        timeoutRunnable = () -> requireActivity().runOnUiThread(() -> {
            if (btnKBK_OnOff != null) {
                // btnKBK_OnOff.setBackgroundColor(Color.GRAY);
            }
        });
        timeoutHandler.postDelayed(timeoutRunnable, TIMEOUT_DELAY);
    }
    // Добавьте в начало класса вместе с другими переменными
    private long lastDangerTime = 0;

    @SuppressLint("SuspiciousIndentation")
    private void processData(byte[] dataFromActivity) {
        requireActivity().runOnUiThread(() -> {
            if (btnKBK_OnOff != null) {
                // btnKBK_OnOff.setBackgroundColor(Color.GRAY);
            }

            if (dataFromActivity == null) {
                if (txtDataKBK != null) {
                    txtDataKBK.setText("Нет данных");
                }
                return;
            }
            try {
                if (dataFromActivity.length == 16) {
                    txtDataKBK.setTextColor(Color.BLACK);

                    int a = 0, aa = 0, c = 0, d = 0;
                    byte e2 = 0;
                    int b = 77;

                    // Определение позиции байта 65 (0x41)
                    if (dataFromActivity[9] == 65) {
                        a = dataFromActivity[9];
                        b = dataFromActivity[10] & 0x7F;
                        aa = dataFromActivity[10] & 0xFF;
                        c = dataFromActivity[11] & 0xFF;
                        d = dataFromActivity[12] & 0xFF;
                        e2 = (byte) (dataFromActivity[13] & 0xFF);
                    } else if (dataFromActivity[10] == 65) {
                        a = dataFromActivity[10];
                        b = dataFromActivity[11] & 0x7F;
                        aa = dataFromActivity[11] & 0xFF;
                        c = dataFromActivity[12] & 0xFF;
                        d = dataFromActivity[13] & 0xFF;
                        e2 = (byte) (dataFromActivity[9] & 0xFF);
                    } else if (dataFromActivity[11] == 65) {
                        a = dataFromActivity[11];
                        b = dataFromActivity[12] & 0x7F;
                        aa = dataFromActivity[12] & 0xFF;
                        c = dataFromActivity[13] & 0xFF;
                        d = dataFromActivity[9] & 0xFF;
                        e2 = (byte) (dataFromActivity[10] & 0xFF);
                    } else if (dataFromActivity[12] == 65) {
                        a = dataFromActivity[12];
                        b = dataFromActivity[13] & 0x7F;
                        aa = dataFromActivity[13] & 0xFF;
                        c = dataFromActivity[9] & 0xFF;
                        d = dataFromActivity[10] & 0xFF;
                        e2 = (byte) (dataFromActivity[11] & 0xFF);
                    } else if (dataFromActivity[13] == 65) {
                        a = dataFromActivity[13];
                        b = dataFromActivity[9] & 0x7F;
                        aa = dataFromActivity[9] & 0xFF;
                        c = dataFromActivity[10] & 0xFF;
                        d = dataFromActivity[11] & 0xFF;
                        e2 = (byte) (dataFromActivity[12] & 0xFF);
                    }
                    txtGraf.setText(String.valueOf(aa & 0xFF));
                    txtGraf.setTextColor(Color.RED);
                    // Принудительная установка 5-го бита если чекбокс включен
                    if (ee5) {
                        e2 |= (1 << 5);
                    }

                    // Обработка 5-го бита с инкрементом раз в 4 секунды
                    int bit5 = (e2 >> 5) & 1;
                    if (bit5 == 1) {
                        long currentTime = System.currentTimeMillis();
                        if (lastDangerTime == 0 || (currentTime - lastDangerTime) >= 4000) {
                            countBit5++;
                            txtCount5bit.setText(String.format("%02d", countBit5));
                            txtCount5bit.setTextColor(Color.RED);
                            lastDangerTime = currentTime;
                            txtWarn.setText("ОПАСНО");
                            txtWarn.setTextColor(Color.RED);
                            handler.postDelayed(() -> {
                                txtWarn.setText("");
                            }, 2000);
                        }


                    } else {
                        // Сброс таймера когда бит 5 == 0 (опционально)
                        lastDangerTime = 0;
                    }

                    if (!editTextInput2.getText().toString().isEmpty()) {
                        try {
                         /*   parsedB = Integer.parseInt(editTextInput2.getText().toString());
                            b = parsedB;
                            if (parsedB == 3) {*/
                                stopTimer();
                                txtDataKBK.setText("Гр. определены");

                                if (ee0) e2 |= (1 << 0);
                                else e2 &= ~(0 << 0);

                                if (ee1) e2 |= (1 << 1);
                                else e2 &= ~(0 << 1);

                                updateDataFromActivity5byte(3, e2);
                         //   }
                        } catch (NumberFormatException e) {
                            // Игнорируем некорректный ввод
                        }
                    }

                  //  if (ee5) b = 6;

                    switch (b) {
                        case 0:
                            txtDataKBK.setText("U ниже нормы");
                            txtCount5bit.setTextColor(Color.BLACK);
                            break;
                        case 1:
                            txtDataKBK.setText("Неисправен");
                            txtCount5bit.setTextColor(Color.BLACK);
                            break;
                        case 2:
                            txtDataKBK.setText("Антрацен");
                            txtCount5bit.setTextColor(Color.BLACK);
                            break;
                        case 3:
                            updateDataFromActivity5byte(3, e2);
                            txtCount5bit.setTextColor(Color.BLACK);
                            if (ee5) {
                                e2 |= (1 << 5);
                            } else {
                                e2 &= ~(0 << 5);
                            }
                            break;
                        case 4:
                            txtDataKBK.setText("Опр-е групп");
                            txtCount5bit.setTextColor(Color.BLACK);
                            break;
                        case 5:
                           // txtWarn.setText("ОПАСНО");
                          //  txtCount5bit.setTextColor(Color.RED);
                            break;
                        case 6:
                            txtDataKBK.setText("Работа");
                            txtCount5bit.setTextColor(Color.BLACK);
                         /*   if (ee5) {
                                e2 |= (1 << 5);
                            } else {
                                e2 &= ~(0 << 5);
                            }*/
                            break;
                        case 7:
                            txtDataKBK.setText("Проверка");
                            txtCount5bit.setTextColor(Color.BLACK);
                            break;
                        case 8:
                            txtDataKBK.setText("Замена ПСС");
                            txtCount5bit.setTextColor(Color.BLACK);
                            break;
                        case 9:
                            txtDataKBK.setText("Пробоотбор");
                            txtCount5bit.setTextColor(Color.BLACK);
                            break;
                        case 10:
                            txtDataKBK.setText("нет информации");
                            txtCount5bit.setTextColor(Color.BLACK);
                            break;
                        default:
                            txtDataKBK.setText("Неизвестно: " + b);
                            txtCount5bit.setTextColor(Color.BLACK);
                            break;
                    }

                    txtDataWinch.setText(String.format(" %d, %d, %d, %d, %d", a, b, c, d, e2));

                } else if (dataFromActivity.length == 12) {
                    byte state = dataFromActivity[10];
                    if (state == (byte) 1) {
                        count = 1;
                        btnKBK_OnOff.setImageResource(R.mipmap.c68b);
                    } else if (state == (byte) 2) {
                        count = 0;
                        btnKBK_OnOff.setImageResource(R.mipmap.c68a);
                        stopTimer();
                        txtDataKBK.setText("КБК выключено!");
                        txtDataWinch.setText("0 0 0 0 0");
                        stopwatchTextView.setText("000");
                        countTimer = 0;
                    }
                } else if (dataFromActivity.length == 11) {
                    if (dataFromActivity[7] == (byte) 6) {
                        btnKBK_OnOff.setImageResource(R.mipmap.c68);
                        stopTimer();
                        txtDataKBK.setText("КБК выключено!");
                        txtDataWinch.setText("0 0 0 0 0");
                        stopwatchTextView.setText("000");
                        countTimer = 0;
                        count = 0;
                    } else if (dataFromActivity[7] == (byte) 5) {
                        btnKBK_OnOff.setImageResource(R.mipmap.c68b);
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                txtDataKBK.setText("Ошибка обработки данных");
            }
        });
    }






    private void stopTimer() {
        isTimerRunning = false;
        // countBit5 = 0; // Не сбрасываем здесь
    }

    // Новый метод для периодического увеличения счетчика
    private void startBit5Counter() {
        if (isTimerRunning) {
            return;
        }
        isTimerRunning = true;

        Runnable bit5Runnable = new Runnable() {
            @Override
            public void run() {
                if (!isTimerRunning) {
                    return;
                }

                // Проверяем актуальное состояние 5-го бита
                if (dataFromActivity != null && dataFromActivity.length == 16) {
                    byte e2 = extractE2FromData(dataFromActivity);
                    int bit5 = (e2 >> 5) & 1;
                    if (bit5 == 1) {
                        countBit5++;
                        requireActivity().runOnUiThread(() -> {
                            txtCount5bit.setText(String.format("%02d", countBit5));
                            txtCount5bit.setTextColor(Color.RED);
                            handler.postDelayed(() -> txtCount5bit.setTextColor(Color.BLACK), 500);
                        });
                        handler.postDelayed(this, 1000);
                    } else {
                        isTimerRunning = false;
                    }
                } else {
                    isTimerRunning = false;
                }
            }
        };

        handler.post(bit5Runnable);
    }

    // Вспомогательный метод для извлечения e2
    private byte extractE2FromData(byte[] data) {
        if (data[9] == 65) return data[13];
        if (data[10] == 65) return data[9];
        if (data[11] == 65) return data[10];
        if (data[12] == 65) return data[11];
        if (data[13] == 65) return data[12];
        return 0;
    }

    public void updateDataFromActivity5byte(int b, byte c) {
        int bit0 = (c >> 0) & 1;
        int bit1 = (c >> 1) & 1;

      /*  if (b == 3 && bit0 == 0 && bit1 == 0) {
            txtDataKBK.setText("Гр. определены");
        } else if (b == 3 && bit0 == 1 && bit1 == 0) {
            txtWarn.setText("Группа 1");
        } else if (b == 3 && bit0 == 0 && bit1 == 1) {
            txtWarn.setText("Группа 2");
        } else if (b == 3 && bit0 == 1 && bit1 == 1) {
            txtDataKBK.setText("Гр. определены");
        }*/

        if (bit0 == 1 && bit1 == 0) {
            txtWarn.setText("Группа 1");
        } else if (bit0 == 0 && bit1 == 1) {
            txtWarn.setText("Группа 2");
        } else if (bit0 == 1 && bit1 == 1) {
            txtDataKBK.setText("Гр. определены");
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        timeoutHandler.removeCallbacks(timeoutRunnable);
        timeoutHandler1.removeCallbacksAndMessages(null);

        if (commandExecutor != null) {
            commandExecutor.shutdownNow();
        }

        if (handler != null) {
            handler.removeCallbacks(runnable);
        }

        isIntermediateTimerRunning = false;
        if (intermediateRunnable != null) {
            intermediateHandler.removeCallbacks(intermediateRunnable);
        }

        stopTimer();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupDraggableView(view);
    }

    private void setupDraggableView(View view) {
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
    }
}