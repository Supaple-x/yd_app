package com.torhristis.astacopter.kbk;

import androidx.fragment.app.Fragment;

public class KBK_Fragment extends Fragment {
/*
    private KBK_Comands kbk_comands;

    private ImageButton kbkFrClosed, winchUp, winchDown, winchStop, btnKBK_OnOff;
    private CheckBox checkBoxKbk;
    private TextView txtDataKBK, txtDataWinch;
    private View view;
    private int count = 0;
    private ByteDataViewModel viewModel;
    private SettingsViewModel settingsViewModel;
    private byte[] dataFromActivity;

    private GestureDetectorCompat gestureDetector;
    private static final String PREFS_NAME = "MyPrefs";
    private String kbkIp, lebIp;
    private int kbkPortOut, lebPortOut; // Порт для отправки команд
    // Для определения двойного клика
    private static final long DOUBLE_CLICK_TIME_DELTA = 300; // миллисекунды
    private long lastClickTime = 0;

   // private GestureDetector gestureDetector;
    // Таймаут соединения
    private Handler timeoutHandler = new Handler();
    private Runnable timeoutRunnable;
    private static final long TIMEOUT_DELAY = 10000;
    ConstraintLayout constraintLayout;
    private ExecutorService commandExecutor;
    private boolean isCommandInProgress = false;


    private int countTimer = 0; // Счетчик
    private TextView stopwatchTextView; // Текстовое поле для отображения времени
    private Handler handler = new Handler(); // Обработчик для обновления UI
    private Runnable runnable; // Задача для таймера


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        settingsViewModel = new SettingsViewModel();
        commandExecutor = Executors.newSingleThreadExecutor();
    }

    @SuppressLint("ClickableViewAccessibility")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @NonNull ViewGroup container,
                             @NonNull Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.fragment_kbk, container, false);
        btnKBK_OnOff = view.findViewById(R.id.btnKBK_OnOff_Id);
        txtDataKBK = view.findViewById(R.id.txtDataKBK);
        txtDataWinch = view.findViewById(R.id.txtDataWinch);
        kbkFrClosed = view.findViewById(R.id.kbkFrClosed);
        checkBoxKbk = view.findViewById(R.id.checkBoxKbk);
        winchUp = view.findViewById(R.id.btnUp);
        winchDown = view.findViewById(R.id.btnDown);
        winchStop = view.findViewById(R.id.btnStop);
        stopwatchTextView = view.findViewById(R.id.stopwatchTextView);
     //   btnKBK_OnOff.setBackgroundColor(Color.GRAY);
        txtDataKBK.setTextColor(Color.RED);
        txtDataKBK.setText("");
        constraintLayout = view.findViewById(R.id.idCL);
        viewModel = new ViewModelProvider(requireActivity()).get(ByteDataViewModel.class);
        viewModel.getReceivedData().observe(getViewLifecycleOwner(), data -> {
            if (data != null) {
                updateDataFromActivity(data);
            }
        });

// После findViewById в onCreateView
        if (checkBoxKbk == null) {
            android.util.Log.e("KBK_Fragment", "checkBoxKbk is null!");
        }
        if (stopwatchTextView == null) {
            android.util.Log.e("KBK_Fragment", "stopwatchTextView is null!");
        }
        if (txtDataWinch == null) {
            android.util.Log.e("KBK_Fragment", "txtDataWinch is null!");
        }

        // Внутри onCreateView, после установки слушателя
        checkBoxKbk.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                android.util.Log.d("KBK_Fragment", "CheckBox changed: isChecked = " + isChecked);
                if (isChecked) {
                    stopwatchTextView.setVisibility(View.GONE);
                    txtDataWinch.setVisibility(View.GONE);
                    android.util.Log.d("KBK_Fragment", "TextViews hidden");
                } else {
                    stopwatchTextView.setVisibility(View.VISIBLE);
                    txtDataWinch.setVisibility(View.VISIBLE);
                    android.util.Log.d("KBK_Fragment", "TextViews shown");
                }
            }
        });

        // Улучшенная подписка на настройки КБК
        kbkIp = settingsViewModel.getKbkIp();
        lebIp = settingsViewModel.getLebIp();
        kbkPortOut = settingsViewModel.getPortKBKon();
        lebPortOut = settingsViewModel.getPortLebOn();

        kbk_comands = new KBK_Comands();
       // Улучшенный обработчик кнопки
        btnKBK_OnOff.setOnClickListener(v -> {
            SharedPreferences prefs = requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE);
            kbkIp = prefs.getString("kbkIp", "");
            kbkPortOut = prefs.getInt("portKbkOn", 0);
            lebIp = prefs.getString("lebIp", "");
            lebPortOut =  prefs.getInt("portLebOn", 0);
            if (isCommandInProgress) {
                showMessage("Команда уже выполняется");
                return;
            }

            count++;
            if (count > 2) count = 1;

            kbk_OnOff();
        });
        // Обработка клика по кнопке крестик — закрываем фрагмент
        kbkFrClosed.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .remove(this)
                    .commit();
            Context context = requireContext();
            Intent serviceIntent = new Intent(context, OverlayService.class);
            context.stopService(serviceIntent);
        });

        SharedPreferences prefs = requireContext().getSharedPreferences("settings", Context.MODE_PRIVATE);
        kbkIp = prefs.getString("kbkIp", "");
        kbkPortOut = prefs.getInt("portKbkOn", 0);
        lebIp = prefs.getString("lebIp", "");
        lebPortOut =  prefs.getInt("portLebOn", 0);

        winchUp.setOnClickListener(v -> {
            new Thread(() -> {
                try {
                    kbk_comands.CMD_KBK_OFF(lebIp, lebPortOut, (byte)31);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        });
        winchDown.setOnClickListener(v -> {
            new Thread(() -> {
                try {
                    kbk_comands.CMD_KBK_OFF(lebIp, lebPortOut, (byte)30);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        });
        winchStop.setOnClickListener(v -> {
            new Thread(() -> {
                try {
                    kbk_comands.CMD_KBK_OFF(lebIp, lebPortOut, (byte)32);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        });


        gestureDetector = new GestureDetectorCompat(requireContext(), new GestureDetector.SimpleOnGestureListener() {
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

        // Задача, которая будет выполняться каждую секунду
        runnable = new Runnable() {
            @Override
            public void run() {
                if (countTimer < 999) {
                    countTimer++;
                    stopwatchTextView.setText(String.format("%03d", countTimer)); // Обновляем текст
                    handler.postDelayed(this, 1000); // Запланировать следующий запуск через 1 секунду
                }
            }
        };





        return view;
    }

    private void showMessage(String message) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                txtDataKBK.setTextColor(Color.BLUE);
                txtDataKBK.setText(message);
            });
        }
    }

    //отправка на кбк
    private void kbk_OnOff() {
        kbk_comands = new KBK_Comands();
        new Thread(() -> {
            try {
                if (count == 1) {
                    kbk_comands.CMD_KBK_OFF(kbkIp, kbkPortOut, (byte)1);
                    handler.post(runnable); // Запускаем таймер
                } else if (count == 2) {
                    kbk_comands.CMD_KBK_OFF(kbkIp, kbkPortOut, (byte)2);
                    handler.removeCallbacks(runnable); // Останавливаем таймер при уничтожении активности
                    countTimer = 0;
                    count = 0;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    //обновление данных из сети
    public void updateDataFromActivity(byte[] data) {
        this.dataFromActivity = data;

        timeoutHandler.removeCallbacks(timeoutRunnable);

        if (getActivity() == null) return;

        getActivity().runOnUiThread(() -> {
        //    btnKBK_OnOff.setBackgroundColor(Color.GRAY);
//  txtDataWinch.setTextColor(Color.RED);
         //   txtDataWinch.setText("  нет соединения");

            if (dataFromActivity.length == 14) {
                txtDataKBK.setTextColor(Color.BLACK);
          //      btnKBK_OnOff.setBackgroundColor(Color.GREEN);
                int a = dataFromActivity[9] & 0xFF;
                int aa = dataFromActivity[10] & 0xFF;
                int c = dataFromActivity[11] & 0xFF;
                int d = dataFromActivity[12] & 0xFF;
                int e = dataFromActivity[13] & 0xFF;
                txtDataWinch.setText(String.format(" %d, %d, %d, %d, %d", a, aa, c, d, e));
                int b = 77;

                for (int i = 9; i< 14; i++){
                    if (dataFromActivity[i] == 65 && i !=13) {
                        b = dataFromActivity[i + 1] & 0x7F;
                        c = dataFromActivity[i + 4] & 0x7F;
                    }
                    if (dataFromActivity[13] == 65) {
                        b = dataFromActivity[9] & 0x7F;
                        c = dataFromActivity[12] & 0x7F;
                    }
                        if(b == 0){
                            txtDataKBK.setText("Питание ниже нормы");
                        } else if (b==1) {
                            txtDataKBK.setText("НЕИСПРАВЕН");
                        } else if (b==2) {
                            txtDataKBK.setText("АНТРАЦЕН");
                        }else if (b==3) {
                            txtDataKBK.setText("Группы определены");
                            updateDataFromActivity5byte(b, (byte) c);
                        }else if (b==4) {
                            txtDataKBK.setText("Определение групп");
                        }else if (b==5) {
                            txtDataKBK.setText("ОПАСНО");
                        }else if (b==6) {
                            txtDataKBK.setText("РАБОТА");
                            updateDataFromActivity5byte(b, (byte) c);
                        }else if (b==7) {
                            txtDataKBK.setText("ПРОВЕРКА");
                        }else if (b==8) {
                            txtDataKBK.setText("Замена фильтров");
                        }else if (b==9) {
                            txtDataKBK.setText("ПРОБООТБОР");
                        }else if (b==10) {
                            txtDataKBK.setText("Нет информации");
                        }

                    }



            } else if (dataFromActivity.length == 10) {
                byte state = dataFromActivity[9];
                if (state == (byte) 1) {
            //        btnKBK_OnOff.setBackgroundColor(Color.GREEN);
                 ///   txtDataWinch.setTextColor(Color.BLACK);
                 //   txtDataWinch.setText( "Включено");
                } else if (state == (byte) 2) {
              //      btnKBK_OnOff.setBackgroundColor(Color.GRAY);
                 //   txtDataWinch.setTextColor(Color.RED);
                 //   txtDataWinch.setText(" КБК выключен");
                } else {
              //      btnKBK_OnOff.setBackgroundColor(Color.GRAY);
                 //   txtDataWinch.setTextColor(Color.RED);
                  //  txtDataWinch.setText(" неизвестно");
                }

            } else if (dataFromActivity.length == 9) {
                if (dataFromActivity[7] == (byte) 6) {
                //    btnKBK_OnOff.setBackgroundColor(Color.GRAY);
                //    txtDataWinch.setTextColor(Color.RED);
                //    txtDataWinch.setText( " КБК выключен");
                } else if (dataFromActivity[7] == (byte) 5) {
                //    btnKBK_OnOff.setBackgroundColor(Color.GREEN);
                  //  txtDataWinch.setTextColor(Color.RED);
                 //   txtDataWinch.setText( " нет сигнала от прибора");
                }
            }
        });

        timeoutRunnable = () -> {
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                 //   btnKBK_OnOff.setBackgroundColor(Color.GRAY);
                //    txtDataWinch.setTextColor(Color.RED);
                //    txtDataWinch.setText(countTimer + " нет связи с КБК (таймаут)");
                });
            }
        };
        timeoutHandler.postDelayed(timeoutRunnable, TIMEOUT_DELAY);
    }
   int countTimerForBit5 =0;
    public void updateDataFromActivity5byte(int b, byte c){
        System.out.println("cccccccccccccccccccccccccccccccccccccccccccc " + c);
        int bit5 =0;
        int bit0 = (c >> 0) & 1;
        int bit1 = (c >> 1) & 1;
        bit5 = (c >> 5) & 1;

        if (c==3 && bit0 == 0 && bit1 == 0) {
            txtDataKBK.setText("Группы определены");
        }else
            if (c==3 && bit0 == 1 && bit1 == 0) {
            txtDataKBK.setText("Группы определены 1");
        }else
            if (c==3 && bit0 == 0 && bit1 == 1) {
            txtDataKBK.setText("Группы определены 2");
        }else
            if (c==6) {
                bit5++;
                // Задача, которая будет выполняться каждую секунду
                int finalBit = bit5;
                runnable = new Runnable() {
                    @Override
                    public void run() {
                        if (countTimerForBit5 < 21) {
                            countTimerForBit5++;
                            float W = (100 * finalBit / countTimerForBit5);
                            txtDataKBK.setText(String.format("%.2f %%", W)); // %.2f - два знака после запятой, %% - символ %

                            handler.postDelayed(this, 1000); // Запланировать следующий запуск через 1 секунду
                        }
                    }
                };



        }

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        timeoutHandler.removeCallbacks(timeoutRunnable);

        // Завершаем все выполняющиеся команды
        if (commandExecutor != null) {
            commandExecutor.shutdownNow();
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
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
    }


*/

}
