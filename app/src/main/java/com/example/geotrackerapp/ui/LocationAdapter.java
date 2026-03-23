package com.example.geotrackerapp.ui;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrackerapp.R;
import com.example.geotrackerapp.data.SavedLocation;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class LocationAdapter extends RecyclerView.Adapter<LocationAdapter.LocationViewHolder> {

    private List<SavedLocation> locations = new ArrayList<>();
    private final OnLocationDeleteListener deleteListener;

    public interface OnLocationDeleteListener {
        void onDelete(SavedLocation location);
    }

    public LocationAdapter(OnLocationDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void setLocations(List<SavedLocation> locations) {
        this.locations = locations;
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
        SavedLocation location = locations.get(position);
        holder.textName.setText(location.getName());
        holder.textCoords.setText(String.format("Lat: %.4f, Lon: %.4f", location.getLatitude(), location.getLongitude()));

        holder.btnNavigate.setOnClickListener(v -> {
            Uri gmmIntentUri = Uri.parse("google.navigation:q=" + location.getLatitude() + "," + location.getLongitude());
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(v.getContext().getPackageManager()) != null) {
                v.getContext().startActivity(mapIntent);
            } else {
                // Fallback to browser
                v.getContext().startActivity(new Intent(Intent.ACTION_VIEW, 
                    Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + location.getLatitude() + "," + location.getLongitude())));
            }
        });

        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(location));
    }

    @Override
    public int getItemCount() {
        return locations.size();
    }

    static class LocationViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textCoords;
        MaterialButton btnNavigate;
        ImageButton btnDelete;

        public LocationViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.text_location_name);
            textCoords = itemView.findViewById(R.id.text_coordinates);
            btnNavigate = itemView.findViewById(R.id.btn_navigate);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}