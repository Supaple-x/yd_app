package com.torhristis.astacopter.video;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.torhristis.astacopter.R;

import java.util.ArrayList;
import java.util.List;

public class VideoSettingsFragment extends Fragment {
    private VideoFragmentModel viewModel;
    private EditText[] urlInputs = new EditText[3];
    private Spinner[] resolutionSpinners = new Spinner[3];

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(VideoFragmentModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_video_settings, container, false);

        urlInputs[0] = view.findViewById(R.id.editTextText);
        urlInputs[1] = view.findViewById(R.id.editTextText2);
        urlInputs[2] = view.findViewById(R.id.editTextText3);

        resolutionSpinners[0] = view.findViewById(R.id.spinner);
        resolutionSpinners[1] = view.findViewById(R.id.spinner2);
        resolutionSpinners[2] = view.findViewById(R.id.spinner3);

        loadCurrentSettings();
        setupResolutionSpinners();

        view.findViewById(R.id.imageButton).setOnClickListener(v -> saveAndClose());

        return view;
    }

    private void loadCurrentSettings() {
        urlInputs[0].setText(viewModel.getCamera1Url().getValue());
        urlInputs[1].setText(viewModel.getCamera2Url().getValue());
        urlInputs[2].setText(viewModel.getCamera3Url().getValue());
    }

    private void setupResolutionSpinners() {
        List<String> resolutions = new ArrayList<>();
        for (int[] res : VideoFragmentModel.RESOLUTIONS) {
            resolutions.add(res[0] + "x" + res[1]);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, resolutions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        for (int i = 0; i < 3; i++) {
            resolutionSpinners[i].setAdapter(adapter);

            int[] currentRes = viewModel.getResolutionForCamera(i + 1);
            for (int j = 0; j < VideoFragmentModel.RESOLUTIONS.length; j++) {
                if (VideoFragmentModel.RESOLUTIONS[j][0] == currentRes[0] &&
                        VideoFragmentModel.RESOLUTIONS[j][1] == currentRes[1]) {
                    resolutionSpinners[i].setSelection(j);
                    break;
                }
            }

            final int camIndex = i;
            resolutionSpinners[i].setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                    int[] res = VideoFragmentModel.RESOLUTIONS[position];
                    viewModel.setCameraResolution(camIndex + 1, res[0], res[1]);
                }

                @Override
                public void onNothingSelected(android.widget.AdapterView<?> parent) {}
            });
        }
    }

    private void saveAndClose() {
        for (int i = 0; i < 3; i++) {
            String url = urlInputs[i].getText().toString().trim();
            if (!url.isEmpty()) {
                viewModel.setCameraUrl(i + 1, url);
            }
        }
        viewModel.saveSettings();
        Toast.makeText(requireContext(), "Настройки сохранены", Toast.LENGTH_SHORT).show();

        if (getActivity() != null) {
            getActivity().getSupportFragmentManager().popBackStack();
        }
    }
}