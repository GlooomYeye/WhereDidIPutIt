package com.example.wheredidiputit.ui.fragments;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.wheredidiputit.R;
import com.example.wheredidiputit.data.entity.Item;
import com.example.wheredidiputit.data.entity.Location;
import com.example.wheredidiputit.repository.AppRepository;
import com.example.wheredidiputit.ui.adapters.ItemAdapter;
import com.example.wheredidiputit.ui.adapters.LocationAdapter;
import com.google.android.material.appbar.MaterialToolbar;
import java.util.List;

public class MainFragment extends Fragment {

    private AppRepository appRepository;
    private LocationAdapter locationAdapter;
    private ItemAdapter itemAdapter;
    private long locationId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_main, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        appRepository = AppRepository.getInstance(requireActivity().getApplication());

        RecyclerView locationsRecyclerView = view.findViewById(R.id.locations_recycler_view);
        RecyclerView itemsRecyclerView = view.findViewById(R.id.items_recycler_view);

        locationAdapter = new LocationAdapter(null, new LocationAdapter.OnLocationClickListener() {
            @Override
            public void onLocationClick(Location location) {
                Bundle args = new Bundle();
                args.putLong("locationId", location.getId());
                Navigation.findNavController(view).navigate(R.id.action_main_to_locationDetail, args);
            }

            @Override
            public void onLocationLongClick(Location location) {
            }
        });
        locationsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        locationsRecyclerView.setAdapter(locationAdapter);

        itemAdapter = new ItemAdapter(null, new ItemAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Item item) {
                Bundle args = new Bundle();
                args.putLong("itemId", item.getId());
                Navigation.findNavController(view).navigate(R.id.action_main_to_itemDetail, args);
            }
        });
        itemsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        itemsRecyclerView.setAdapter(itemAdapter);

        loadRootLocation(view);
    }

    private void loadRootLocation(View view) {
        appRepository.getLocationRepository().getRootLocation().observe(getViewLifecycleOwner(), new Observer<Location>() {
            @Override
            public void onChanged(Location rootLocation) {
                if (rootLocation != null) {
                    locationId = rootLocation.getId();
                    setupToolbar(view);
                    loadLocationData();
                    setupClickListeners(view);
                }
            }
        });
    }

    private void setupToolbar(View view) {
        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        if (toolbar != null) {
            appRepository.getLocationRepository().getLocationById(locationId).observe(getViewLifecycleOwner(), new Observer<Location>() {
                @Override
                public void onChanged(Location location) {
                    if (location != null) {
                        toolbar.setTitle(location.getName());
                        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white));
                    }
                }
            });

            MenuItem searchItem = toolbar.getMenu().findItem(R.id.action_search);
            if (searchItem != null) {
                ColorStateList whiteColor = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.white));
                searchItem.setIconTintList(whiteColor);
            }
            toolbar.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_search) {
                    Navigation.findNavController(view).navigate(R.id.action_main_to_search);
                    return true;
                }
                return false;
            });
        }
    }
    private void loadLocationData() {
        appRepository.getLocationRepository().getChildLocations(locationId).observe(getViewLifecycleOwner(), new Observer<List<Location>>() {
            @Override
            public void onChanged(List<Location> locations) {
                locationAdapter.updateLocations(locations);
            }
        });

        appRepository.getItemRepository().getItemsByLocation(locationId).observe(getViewLifecycleOwner(), new Observer<List<Item>>() {
            @Override
            public void onChanged(List<Item> items) {
                itemAdapter.updateItems(items);
            }
        });
    }

    private void setupClickListeners(View view) {
        View addLocationHeader = view.findViewById(R.id.button_add_location_header);
        if (addLocationHeader != null) {
            addLocationHeader.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putLong("parentLocationId", locationId);
                Navigation.findNavController(view).navigate(R.id.action_main_to_addLocation, args);
            });
        }

        View addItemHeader = view.findViewById(R.id.button_add_item_header);
        if (addItemHeader != null) {
            addItemHeader.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putLong("locationId", locationId);
                Navigation.findNavController(view).navigate(R.id.action_main_to_addItem, args);
            });
        }
    }
}
