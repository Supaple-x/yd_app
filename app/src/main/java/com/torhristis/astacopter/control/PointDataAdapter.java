package com.torhristis.astacopter.control;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.torhristis.astacopter.MainActivity;
import com.torhristis.astacopter.R;
import com.torhristis.astacopter.SystemCommands;
import com.torhristis.astacopter.SettingsViewModel;

import java.util.List;

public class PointDataAdapter extends RecyclerView.Adapter<PointDataAdapter.ViewHolder> {

    private List<MainActivity.PointData> pointDataList;
    private OnItemClickListener listener;
    SystemCommands systemCommands;
    SettingsViewModel settingsViewModel;
    private String copterIp;
    private Context context;
    private int copterPortOut; // Порт для отправки команд
    public PointDataAdapter(List<MainActivity.PointData> pointDataList, OnItemClickListener listener, Context context) {
        this.pointDataList = pointDataList;
        this.listener = listener;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_point_data, parent, false);

        return new ViewHolder(view);
    }


    private int selectedPosition = -1; // Ни один элемент не выбран по умолчанию



    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MainActivity.PointData current = pointDataList.get(position);
        holder.fileNameTextView.setText(current.getName());

        // Set color based on selection
        holder.fileNameTextView.setTextColor(position == selectedPosition ? Color.RED : Color.BLACK);

        // Handle item click
        holder.itemView.setOnClickListener(v -> {
            int previousSelected = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(previousSelected);
            notifyItemChanged(selectedPosition);

            // Notify the listener with the selected PointData
            if (listener != null) {
                listener.onItemClick(current);
            }
        });
    }

    @Override
    public int getItemCount() {
        return pointDataList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView fileNameTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            fileNameTextView = itemView.findViewById(R.id.fileNameTextView); // Убедитесь, что у вас есть этот TextView в вашем макете
        }
    }

    public interface OnItemClickListener {
        void onItemClick(MainActivity.PointData pointData);
    }
}
