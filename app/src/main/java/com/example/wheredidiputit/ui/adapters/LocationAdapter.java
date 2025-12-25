package com.example.wheredidiputit.ui.adapters;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wheredidiputit.R;
import com.example.wheredidiputit.data.entity.Location;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class    LocationAdapter extends RecyclerView.Adapter<LocationAdapter.LocationViewHolder> {

    public interface OnLocationClickListener {
        void onLocationClick(Location location);
        void onLocationLongClick(Location location);
    }

    private List<Location> locations;
    private final OnLocationClickListener clickListener;

    public LocationAdapter(List<Location> locations, OnLocationClickListener clickListener) {
        this.locations = locations != null ? locations : new ArrayList<>();
        this.clickListener = clickListener;
    }

    public void updateLocations(List<Location> newLocations) {
        this.locations = newLocations != null ? newLocations : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LocationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_location, parent, false);
        return new LocationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LocationViewHolder holder, int position) {
        holder.bind(locations.get(position));
    }

    @Override
    public int getItemCount() {
        return locations.size();
    }

    class LocationViewHolder extends RecyclerView.ViewHolder {
        ImageView photoImageView;
        TextView nameTextView;
        TextView descriptionTextView;

        LocationViewHolder(@NonNull View itemView) {
            super(itemView);
            photoImageView = itemView.findViewById(R.id.location_photo);
            nameTextView = itemView.findViewById(R.id.location_name);
            descriptionTextView = itemView.findViewById(R.id.location_description);
        }

        void bind(Location location) {
            nameTextView.setText(location.getName());
            if (location.getDescription() != null && !location.getDescription().isEmpty()) {
                descriptionTextView.setText(location.getDescription());
                descriptionTextView.setVisibility(View.VISIBLE);
            } else {
                descriptionTextView.setVisibility(View.GONE);
            }


            if (location.getPhotoPath() != null && !location.getPhotoPath().isEmpty()) {
                photoImageView.setImageURI(Uri.fromFile(new File(location.getPhotoPath())));
            } else {
                photoImageView.setImageResource(R.drawable.ic_location_placeholder);
            }

            itemView.setOnClickListener(v -> {
                if (clickListener != null) clickListener.onLocationClick(location);
            });
        }
    }
}




