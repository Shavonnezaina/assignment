package com.example.geotrackerapp.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.geotrackerapp.R;
import com.example.geotrackerapp.data.AppDatabase;

import java.util.concurrent.Executors;

public class LocationListFragment extends Fragment {

    private LocationAdapter adapter;
    private TextView emptyText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_location_list, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_view_locations);
        emptyText = view.findViewById(R.id.text_empty_list);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new LocationAdapter(location -> {
            Executors.newSingleThreadExecutor().execute(() -> {
                AppDatabase.getInstance(requireContext()).locationDao().delete(location);
                // Note: LiveData will automatically update the UI
            });
        });
        recyclerView.setAdapter(adapter);

        AppDatabase.getInstance(requireContext()).locationDao().getAllLocations().observe(getViewLifecycleOwner(), locations -> {
            if (locations == null || locations.isEmpty()) {
                emptyText.setVisibility(View.VISIBLE);
                adapter.setLocations(new java.util.ArrayList<>());
            } else {
                emptyText.setVisibility(View.GONE);
                adapter.setLocations(locations);
            }
        });

        return view;
    }
}