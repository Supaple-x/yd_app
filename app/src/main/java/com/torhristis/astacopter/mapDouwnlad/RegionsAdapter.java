package com.torhristis.astacopter.mapDouwnlad;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.mapbox.common.TileRegion;
import com.torhristis.astacopter.R;

import java.util.ArrayList;
import java.util.List;

public class RegionsAdapter extends RecyclerView.Adapter<RegionsAdapter.RegionViewHolder> {

    private List<TileRegion> regions = new ArrayList<>();
    private int selectedPosition = -1;
    private OnRegionClickListener listener;

    public interface OnRegionClickListener {
        void onRegionClick(TileRegion region);
    }

    public RegionsAdapter() {}

    public RegionsAdapter(OnRegionClickListener listener) {
        this.listener = listener;
    }

    public void setRegions(List<TileRegion> regions) {
        this.regions = regions != null ? regions : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setSelectedPosition(int position) {
        int oldPosition = selectedPosition;
        selectedPosition = position;
        if (oldPosition >= 0) notifyItemChanged(oldPosition);
        if (selectedPosition >= 0) notifyItemChanged(selectedPosition);
    }

    @NonNull
    @Override
    public RegionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        @SuppressLint("ResourceType") View view = LayoutInflater.from(parent.getContext())
                .inflate(R.xml.item_region, parent, false);
        return new RegionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RegionViewHolder holder, int position) {
        TileRegion region = regions.get(position);

        holder.regionName.setText(region.getId());
        holder.regionSize.setText(formatFileSize(region.getCompletedResourceSize()));

        // Подсветка выбранного элемента
        holder.itemView.setBackgroundColor(
                position == selectedPosition ?
                        0xFFE3F2FD : // Голубой для выбранного
                        0xFFFFFFFF   // Белый для невыбранного
        );

        holder.itemView.setOnClickListener(v -> {
            setSelectedPosition(position);
            if (listener != null) {
                listener.onRegionClick(region);
            }
        });
    }

    @Override
    public int getItemCount() {
        return regions.size();
    }

    static class RegionViewHolder extends RecyclerView.ViewHolder {
        TextView regionName;
        TextView regionSize;

        public RegionViewHolder(@NonNull View itemView) {
            super(itemView);
            regionName = itemView.findViewById(R.id.regionName);
            regionSize = itemView.findViewById(R.id.regionSize);
        }
    }

    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        else if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        else if (size < 1024 * 1024 * 1024) return String.format("%.1f MB", size / (1024.0 * 1024.0));
        else return String.format("%.1f GB", size / (1024.0 * 1024.0 * 1024.0));
    }
}