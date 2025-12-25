package com.example.wheredidiputit.ui.fragments;

import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import com.example.wheredidiputit.R;
import com.example.wheredidiputit.data.entity.Item;
import com.example.wheredidiputit.data.entity.Location;
import com.example.wheredidiputit.repository.AppRepository;
import com.example.wheredidiputit.repository.ItemRepository;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;


public class ItemDetailFragment extends Fragment {

    private AppRepository appRepository;
    private long itemId;
    private long locationId;

    private ImageView imageView;
    private TextView nameText;
    private TextView descriptionText;
    private TextView quantityText;
    private MaterialButton editButton;
    private MaterialButton deleteButton;
    private ChipGroup breadcrumbsChipGroup;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_item_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        appRepository = AppRepository.getInstance(requireActivity().getApplication());

        if (getArguments() != null) {
            itemId = getArguments().getLong("itemId");
        }

        imageView = view.findViewById(R.id.item_image);
        nameText = view.findViewById(R.id.item_name);
        descriptionText = view.findViewById(R.id.item_description);
        quantityText = view.findViewById(R.id.item_quantity);
        editButton = view.findViewById(R.id.button_edit);
        deleteButton = view.findViewById(R.id.button_delete);
        breadcrumbsChipGroup = view.findViewById(R.id.breadcrumbs_chip_group);

        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        if (toolbar != null) {
            NavController nav = Navigation.findNavController(view);
            NavigationUI.setupWithNavController(toolbar, nav);
        }

        appRepository.getItemRepository().getItemById(itemId).observe(getViewLifecycleOwner(), item -> {
            if (item == null) return;

            locationId = item.getLocationId();

            nameText.setText(item.getName());
            if (item.getDescription() != null && !item.getDescription().isEmpty()) {
                descriptionText.setText(item.getDescription());
                descriptionText.setVisibility(View.VISIBLE);
            } else {
                descriptionText.setVisibility(View.GONE);
            }
            if (item.getQuantity() > 1) {
                quantityText.setText("Количество: " + item.getQuantity());
                quantityText.setVisibility(View.VISIBLE);
            } else {
                quantityText.setVisibility(View.GONE);
            }
            updateItemImage(item);

            loadBreadcrumbs();
        });

        editButton.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putLong("itemId", itemId);
            Navigation.findNavController(view).navigate(R.id.action_itemDetail_to_editItem, args);
        });

        deleteButton.setOnClickListener(v -> {
            AlertDialog dialog = new AlertDialog.Builder(requireContext(), R.style.RoundedDialog)
                    .setTitle("Удалить вещь?")
                    .setMessage("Действие нельзя отменить")
                    .setPositiveButton("Удалить", (d, w) -> {
                        appRepository.getItemRepository().deleteItemById(itemId, new ItemRepository.OnItemOperationCallback() {
                            @Override public void onSuccess(long id) {
                                requireActivity().runOnUiThread(() -> {
                                    Toast.makeText(requireContext(), "Вещь удалена", Toast.LENGTH_SHORT).show();
                                    Navigation.findNavController(requireView()).navigateUp();
                                });
                            }
                            @Override public void onError(Exception e) {
                                requireActivity().runOnUiThread(() -> {
                                    Snackbar.make(requireView(), "Ошибка удаления", Snackbar.LENGTH_LONG).show();
                                });
                            }
                        });
                    })
                    .setNegativeButton("Отмена", null)
                    .create();

            dialog.show();

            Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button negative = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            if (positive != null) positive.setTextColor(ContextCompat.getColor(requireContext(), R.color.error));
            if (negative != null) negative.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface));
        });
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

        Log.d("Breadcrumbs", "Updating with path size: " + (locationPath != null ? locationPath.size() : "null")); // Для отладки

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
        NavController navController = Navigation.findNavController(requireView());
        if (targetLocationId == 1L) {
            navController.navigate(R.id.action_itemDetail_to_mainFragment);
        } else {
            Bundle args = new Bundle();
            args.putLong("locationId", targetLocationId);
            navController.navigate(R.id.action_itemDetail_to_locationDetail, args);
        }
    }

    private void updateItemImage(Item item) {
        try {
            if (item.getPhotoPath() != null && !item.getPhotoPath().isEmpty()) {
                Uri imageUri = Uri.parse(item.getPhotoPath());
                imageView.setImageURI(imageUri);

                imageView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                    @Override
                    public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                               int oldLeft, int oldTop, int oldRight, int oldBottom) {
                        imageView.removeOnLayoutChangeListener(this);
                        if (imageView.getDrawable() == null) {
                            imageView.setImageResource(R.drawable.ic_item_placeholder);
                        }
                    }
                });
            } else {
                imageView.setImageResource(R.drawable.ic_item_placeholder);
            }
        } catch (Exception e) {
            imageView.setImageResource(R.drawable.ic_item_placeholder);
        }
    }
}

