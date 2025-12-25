package com.example.wheredidiputit.ui.fragments;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import com.example.wheredidiputit.R;
import com.example.wheredidiputit.data.entity.Location;
import com.example.wheredidiputit.repository.AppRepository;
import com.example.wheredidiputit.repository.LocationRepository;
import com.example.wheredidiputit.viewmodel.LocationViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import utils.LocationPicker;
import utils.PhotoPicker;

public class EditLocationFragment extends Fragment {

    private LocationViewModel viewModel;
    private EditText nameEditText;
    private EditText descriptionEditText;
    private Button updateButton;
    private Button deleteButton;
    private ImageView imagePreview;
    private PhotoPicker photoPicker;
    private LocationPicker locationPicker;
    private long locationId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_location, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(LocationViewModel.class);
        AppRepository appRepository = AppRepository.getInstance(requireActivity().getApplication());

        locationId = getArguments() != null ? getArguments().getLong("locationId", -1L) : -1L;
        if (locationId > 0) {
            viewModel.loadLocation(locationId);
        }

        
        photoPicker = new PhotoPicker(this, "location_");
        photoPicker.setOnPhotoPickedListener(new PhotoPicker.OnPhotoPickedListener() {
            @Override
            public void onPhotoPicked(String photoPath) {
                viewModel.getPhotoPath().setValue(photoPath);
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(requireContext(), "Ошибка загрузки фото", Toast.LENGTH_SHORT).show();
            }
        });

       
        locationPicker = new LocationPicker(appRepository, getViewLifecycleOwner());

        initializeViews(view);
        setupToolbar(view);
        setupDataBinding();
        setupParentPicker(view);
        setupButtons();
    }

    private void initializeViews(View view) {
        nameEditText = view.findViewById(R.id.edit_name);
        descriptionEditText = view.findViewById(R.id.edit_description);
        updateButton = view.findViewById(R.id.button_update);
        deleteButton = view.findViewById(R.id.button_delete);
        imagePreview = view.findViewById(R.id.image_preview);

        imagePreview.setOnClickListener(v -> photoPicker.showImagePickerDialog());
    }

    private void setupToolbar(View view) {
        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        if (toolbar != null) {
            NavigationUI.setupWithNavController(toolbar, Navigation.findNavController(view));
            toolbar.setTitle("Редактировать место");
        }
    }

    private void setupDataBinding() {
        viewModel.getCurrentLocation().observe(getViewLifecycleOwner(), location -> {
            if (location != null) {
                nameEditText.setText(location.getName());
                descriptionEditText.setText(location.getDescription() != null ? location.getDescription() : "");

                locationPicker.setSelectedLocation(location.getParentId() != null ? location.getParentId() : 1L);
            }
        });

        viewModel.getPhotoPath().observe(getViewLifecycleOwner(), path -> {
            if (path != null && !path.isEmpty()) {
                imagePreview.setImageURI(Uri.fromFile(new File(path)));
            } else {
                imagePreview.setImageResource(R.drawable.ic_location_placeholder);
            }
        });

        viewModel.getNameError().observe(getViewLifecycleOwner(), error -> {
            nameEditText.setError(error);
        });
    }

    private void setupParentPicker(View view) {
        MaterialAutoCompleteTextView parentPicker = view.findViewById(R.id.parent_picker);
        long editingLocationId = locationId;
        locationPicker.setup(
                parentPicker,
                0L,
                editingLocationId,
                (locationId, locationName) -> viewModel.getParentId().setValue(locationId > 0 ? locationId : null)
        );
        viewModel.getCurrentLocation().observe(getViewLifecycleOwner(), location -> {
            if (location != null) {
                long parentId = location.getParentId() != null ? location.getParentId() : 0L;
                locationPicker.setSelectedLocation(parentId);
            }
        });
    }

    private void setupButtons() {
        updateButton.setOnClickListener(v -> {
            viewModel.getName().setValue(nameEditText.getText().toString());
            viewModel.getDescription().setValue(descriptionEditText.getText().toString());

            updateButton.setEnabled(false);

            viewModel.updateLocation(new LocationRepository.OnLocationOperationCallback() {
                @Override
                public void onSuccess(long id) {
                    requireActivity().runOnUiThread(() -> {
                        Navigation.findNavController(requireView()).navigateUp();
                    });
                }

                @Override
                public void onError(Exception e) {
                    requireActivity().runOnUiThread(() -> {
                        updateButton.setEnabled(true);
                        Toast.makeText(requireContext(), "Ошибка обновления", Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });

        deleteButton.setOnClickListener(v -> {
            AlertDialog dialog = new AlertDialog.Builder(requireContext(), R.style.RoundedDialog)
                    .setTitle("Удалить место?")
                    .setMessage("Действие нельзя отменить. Все вложенные места и вещи будут удалены.")
                    .setNegativeButton("Отмена", (d, w) -> d.dismiss())
                    .setPositiveButton("Удалить", (d, w) -> {
                        deleteButton.setEnabled(false);
                        viewModel.deleteLocation(new LocationRepository.OnLocationOperationCallback() {
                            @Override public void onSuccess(long id) {
                                requireActivity().runOnUiThread(() -> {
                                    Navigation.findNavController(requireView())
                                            .popBackStack(R.id.locationDetailFragment, true);
                                });
                            }
                            @Override public void onError(Exception e) {
                                requireActivity().runOnUiThread(() -> {
                                    deleteButton.setEnabled(true);
                                    Toast.makeText(requireContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show();
                                });
                            }
                        });
                    })
                    .create();

            dialog.show();

            
            Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            if (positiveButton != null) {
                positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.error));
            }
            if (negativeButton != null) {
                negativeButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.on_surface)); 
            }
        });
    }
}
