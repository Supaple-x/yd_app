package com.torhristis.astacopter.map;

import android.animation.ObjectAnimator;
import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import com.torhristis.astacopter.R;
import com.torhristis.astacopter.mission.MissionCreateFragment;

public class MapFragment extends Fragment {

    View view;
    ImageButton btnMapFr1, btnMapFr2, btnMapFr3, btnMapFr4;
    MapFragmentModel mapFragment;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_map, container, false);

        mapFragment = new ViewModelProvider(requireActivity()).get(MapFragmentModel.class);

        btnMapFr1 = view.findViewById(R.id.btnMapFr1);
        btnMapFr2 = view.findViewById(R.id.btnMapFr2);
        btnMapFr3 = view.findViewById(R.id.btnMapFr3);
        btnMapFr4 = view.findViewById(R.id.btnMapFr4);
        FragmentManager fragmentManager = getParentFragmentManager();

        btnMapFr1.setOnClickListener(btn ->{
            mapFragment.setBtnNumber(1);
            btnMapFr1.setBackgroundResource(R.drawable.button_border_yellow);
            btnMapFr2.setBackgroundResource(R.drawable.button_border);
            btnMapFr3.setBackgroundResource(R.drawable.button_border);
            btnMapFr4.setBackgroundResource(R.drawable.button_border);

            fragmentManager.popBackStack();
        });
        btnMapFr2.setOnClickListener(btn ->{
            mapFragment.setBtnNumber(2);
            btnMapFr1.setBackgroundResource(R.drawable.button_border);
            btnMapFr2.setBackgroundResource(R.drawable.button_border_yellow);
            btnMapFr3.setBackgroundResource(R.drawable.button_border);
            btnMapFr4.setBackgroundResource(R.drawable.button_border);

            fragmentManager.popBackStack();
        });
        btnMapFr3.setOnClickListener(btn ->{
            mapFragment.setBtnNumber(3);
            btnMapFr1.setBackgroundResource(R.drawable.button_border);
            btnMapFr2.setBackgroundResource(R.drawable.button_border);
            btnMapFr3.setBackgroundResource(R.drawable.button_border_yellow);
            btnMapFr4.setBackgroundResource(R.drawable.button_border);

            fragmentManager.popBackStack();
        });
        btnMapFr4.setOnClickListener(btn ->{
            mapFragment.setBtnNumber(4);
            btnMapFr1.setBackgroundResource(R.drawable.button_border);
            btnMapFr2.setBackgroundResource(R.drawable.button_border);
            btnMapFr3.setBackgroundResource(R.drawable.button_border);
            btnMapFr4.setBackgroundResource(R.drawable.button_border_yellow);

            fragmentManager.popBackStack();


        });
        return view;
    }
}