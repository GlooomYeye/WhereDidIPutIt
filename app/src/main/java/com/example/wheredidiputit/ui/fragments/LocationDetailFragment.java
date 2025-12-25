package com.example.wheredidiputit.ui.fragments;

import android.annotation.SuppressLint;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.navigation.NavController;
import androidx.navigation.ui.NavigationUI;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wheredidiputit.R;
import com.example.wheredidiputit.data.entity.Item;
import com.example.wheredidiputit.data.entity.Location;
import com.example.wheredidiputit.repository.AppRepository;
import com.example.wheredidiputit.ui.adapters.ItemAdapter;
import com.example.wheredidiputit.ui.adapters.LocationAdapter;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class LocationDetailFragment extends Fragment {

    private AppRepository appRepository;
    private ImageView locationImageView;
    private ChipGroup breadcrumbsChipGroup;
    private RecyclerView locationsRecyclerView;
    private RecyclerView itemsRecyclerView;
    private TextView locationDescription;
    private LocationAdapter locationAdapter;
    private ItemAdapter itemAdapter;
    private long locationId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_location_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        final NavController navController = Navigation.findNavController(view);

        appRepository = AppRepository.getInstance(requireActivity().getApplication());


        if (getArguments() != null) {
            locationId = getArguments().getLong("locationId");
        } else {
            locationId = 1L;
        }

        initializeViews(view);
        setupAdapters(navController);
        setupToolbar(view, navController);
        loadData();
        setupClickListeners(view, navController);
        loadBreadcrumbs();
    }

    private void initializeViews(View view) {
        locationImageView = view.findViewById(R.id.location_image);
        locationsRecyclerView = view.findViewById(R.id.locations_recycler_view);
        itemsRecyclerView = view.findViewById(R.id.items_recycler_view);
        breadcrumbsChipGroup = view.findViewById(R.id.breadcrumbs_chip_group);
        locationDescription = view.findViewById(R.id.location_description);

        locationsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        itemsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
    }

    private void setupAdapters(NavController navController) {
        locationAdapter = new LocationAdapter(new ArrayList<>(), new LocationAdapter.OnLocationClickListener() {
            @Override
            public void onLocationClick(Location location) {
                Bundle args = new Bundle();
                args.putLong("locationId", location.getId());
                navController.navigate(R.id.action_locationDetail_self, args);
            }

            @Override
            public void onLocationLongClick(Location location) {
                showLocationActionsDialog(location);
            }
        });

        itemAdapter = new ItemAdapter(new ArrayList<>(), new ItemAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Item item) {
                Bundle args = new Bundle();
                args.putLong("itemId", item.getId());
                navController.navigate(R.id.action_locationDetail_to_itemDetail, args);
            }
        });

        locationsRecyclerView.setAdapter(locationAdapter);
        itemsRecyclerView.setAdapter(itemAdapter);
    }

    @SuppressLint("ResourceAsColor")
    private void setupToolbar(View view, NavController navController) {
        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        if (toolbar != null) {
            NavigationUI.setupWithNavController(toolbar, navController);

            appRepository.getLocationRepository().getLocationById(locationId)
                    .observe(getViewLifecycleOwner(), location -> {
                        if (location != null) {
                            toolbar.setTitle(location.getName());
                            toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white));
                            updateLocationImage(location);
                            updateDescription(location.getDescription());
                        }
                    });
            MenuItem searchItem = toolbar.getMenu().findItem(R.id.action_search);
            if (searchItem != null) {
                ColorStateList whiteColor = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.white));
                searchItem.setIconTintList(whiteColor);
            }
            MenuItem editItem = toolbar.getMenu().findItem(R.id.action_edit_location);
            if (editItem != null) {
                ColorStateList whiteColor = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.white));
                editItem.setIconTintList(whiteColor);
            }


            toolbar.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_search) {
                    navController.navigate(R.id.action_locationDetail_to_search);
                    return true;
                } else if (item.getItemId() == R.id.action_edit_location) {
                    Bundle args = new Bundle();
                    args.putLong("locationId", locationId);
                    navController.navigate(R.id.action_locationDetail_to_editLocation, args);
                    return true;
                }
                return false;
            });
        }
    }

    private void loadData() {
        appRepository.getLocationRepository().getChildLocations(locationId)
                .observe(getViewLifecycleOwner(), locations -> {
                    if (locations != null) {
                        locationAdapter.updateLocations(locations);
                    } else {
                        locationAdapter.updateLocations(new ArrayList<>());
                    }
                });

        appRepository.getItemRepository().getItemsByLocation(locationId)
                .observe(getViewLifecycleOwner(), items -> {
                    if (items != null) {
                        itemAdapter.updateItems(items);
                    } else {
                        itemAdapter.updateItems(new ArrayList<>());
                    }
                });
    }

    private void setupClickListeners(View view, NavController navController) {
        View addLocationHeader = view.findViewById(R.id.button_add_location_header);
        if (addLocationHeader != null) {
            addLocationHeader.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putLong("parentLocationId", locationId);
                navController.navigate(R.id.action_locationDetail_to_addLocation, args);
            });
        }

        View addItemHeader = view.findViewById(R.id.button_add_item_header);
        if (addItemHeader != null) {
            addItemHeader.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putLong("locationId", locationId);
                navController.navigate(R.id.action_locationDetail_to_addItem, args);
            });
        }
    }

    private void loadBreadcrumbs() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                List<Location> locationPath = appRepository.getLocationRepository()
                        .getLocationPath(locationId);

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        updateBreadcrumbs(locationPath);
                    });
                }
            } catch (Exception e) {
                Log.e("Breadcrumbs", "load", e);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        updateBreadcrumbs(new ArrayList<>());
                    });
                }
            }
        });
    }

    private void updateBreadcrumbs(List<Location> locationPath) {
        breadcrumbsChipGroup.removeAllViews();

        if (locationPath == null || locationPath.isEmpty()) {
            appRepository.getLocationRepository().getLocationById(locationId)
                    .observe(getViewLifecycleOwner(), location -> {
                        if (location != null) {
                            Chip chip = createBreadcrumbChip(location, 0, 1);
                            breadcrumbsChipGroup.addView(chip);
                        }
                    });
            return;
        }

        for (int i = 0; i < locationPath.size(); i++) {
            Location location = locationPath.get(i);
            Chip chip = createBreadcrumbChip(location, i, locationPath.size());
            breadcrumbsChipGroup.addView(chip);
        }
    }

    private void updateDescription(String description) {
        if (description != null && !description.trim().isEmpty()) {
            locationDescription.setText(description.trim());
            locationDescription.setVisibility(View.VISIBLE);
        } else {
            locationDescription.setVisibility(View.GONE);
        }
    }

    private Chip createBreadcrumbChip(Location location, int position, int totalSize) {
        Chip chip = new Chip(requireContext());
        chip.setText(location.getName());

        boolean isCurrentLocation = (position == totalSize - 1);
        chip.setClickable(!isCurrentLocation);

        if (isCurrentLocation) {
            chip.setChipBackgroundColorResource(R.color.primary_container);
            chip.setTextColor(ResourcesCompat.getColorStateList(getResources(), R.color.on_primary_container, null));
        } else {
            chip.setChipBackgroundColorResource(R.color.surface_variant);
            chip.setTextColor(ResourcesCompat.getColorStateList(getResources(), R.color.on_surface_variant, null));
        }

        if (!isCurrentLocation) {
            chip.setOnClickListener(v -> {
                navigateToBreadcrumbLocation(location.getId());
            });
        }

        return chip;
    }

    private void navigateToBreadcrumbLocation(long targetLocationId) {
        if (targetLocationId == 1L) {
            Navigation.findNavController(requireView()).navigate(R.id.action_locationDetail_to_main);
        } else {
            Bundle args = new Bundle();
            args.putLong("locationId", targetLocationId);
            Navigation.findNavController(requireView()).navigate(R.id.action_locationDetail_self, args);
        }
    }

    private void updateLocationImage(Location location) {
        if (location.getPhotoPath() != null && !location.getPhotoPath().isEmpty()) {
            try {
                File photoFile = new File(location.getPhotoPath());
                if (photoFile.exists()) {
                    locationImageView.setImageURI(Uri.fromFile(photoFile));
                } else {
                    locationImageView.setImageResource(R.drawable.ic_location_placeholder);
                }
            } catch (Exception e) {
                locationImageView.setImageResource(R.drawable.ic_location_placeholder);
            }
        } else {
            locationImageView.setImageResource(R.drawable.ic_location_placeholder);
        }
    }

    private void showLocationActionsDialog(Location location) {

    }
}
