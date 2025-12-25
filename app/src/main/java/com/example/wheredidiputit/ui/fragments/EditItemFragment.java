package com.example.wheredidiputit.ui.fragments;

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
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import com.example.wheredidiputit.R;
import com.example.wheredidiputit.data.entity.Item;
import com.example.wheredidiputit.data.entity.Location;
import com.example.wheredidiputit.repository.AppRepository;
import com.example.wheredidiputit.repository.ItemRepository;
import com.example.wheredidiputit.repository.LocationRepository;
import com.example.wheredidiputit.viewmodel.ItemViewModel;
import com.google.android.material.appbar.MaterialToolbar;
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

public class EditItemFragment extends Fragment {

    private ItemViewModel viewModel;
    private EditText nameEditText;
    private EditText descriptionEditText;
    private EditText quantityEditText;
    private Button saveButton;
    private ImageView imagePreview;
    private PhotoPicker photoPicker;
    private LocationPicker locationPicker;
    private long itemId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_item, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ItemViewModel.class);
        AppRepository appRepository = AppRepository.getInstance(requireActivity().getApplication());

        if (getArguments() != null) {
            itemId = getArguments().getLong("itemId");
            viewModel.loadItem(itemId); 
        }

    
        photoPicker = new PhotoPicker(this, "item_");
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
        setupLocationPicker(view);
        setupSaveButton();
    }

    private void initializeViews(View view) {
        nameEditText = view.findViewById(R.id.edit_name);
        descriptionEditText = view.findViewById(R.id.edit_description);
        quantityEditText = view.findViewById(R.id.edit_quantity);
        saveButton = view.findViewById(R.id.button_save);
        imagePreview = view.findViewById(R.id.image_preview);

        imagePreview.setOnClickListener(v -> photoPicker.showImagePickerDialog());
    }

    private void setupToolbar(View view) {
        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        if (toolbar != null) {
            NavigationUI.setupWithNavController(toolbar, Navigation.findNavController(view));
            toolbar.setTitle("Редактировать вещь");
        }
    }

    private void setupDataBinding() {
        viewModel.getCurrentItem().observe(getViewLifecycleOwner(), item -> {
            if (item != null) {
                nameEditText.setText(item.getName());
                descriptionEditText.setText(item.getDescription() != null ? item.getDescription() : "");
                quantityEditText.setText(String.valueOf(item.getQuantity()));

                locationPicker.setSelectedLocation(item.getLocationId());
            }
        });

        viewModel.getPhotoPath().observe(getViewLifecycleOwner(), path -> {
            if (path != null && !path.isEmpty()) {
                imagePreview.setImageURI(Uri.fromFile(new File(path)));
            } else {
                imagePreview.setImageResource(R.drawable.ic_item_placeholder);
            }
        });

        viewModel.getNameError().observe(getViewLifecycleOwner(), error -> {
            nameEditText.setError(error);
        });

        viewModel.getLocationError().observe(getViewLifecycleOwner(), error -> {
            MaterialAutoCompleteTextView locationPicker = requireView().findViewById(R.id.location_picker);
            locationPicker.setError(error);
        });
    }

    private void setupLocationPicker(View view) {
        MaterialAutoCompleteTextView locationPickerXml = view.findViewById(R.id.location_picker);

        locationPicker.setup(locationPickerXml, 0,
                new LocationPicker.OnLocationSelectedListener() {
                    @Override
                    public void onLocationSelected(long locationId, String locationName) {
                        viewModel.getLocationId().setValue(locationId);
                    }
                });
    }

    private void setupSaveButton() {
        saveButton.setOnClickListener(v -> {
            viewModel.getName().setValue(nameEditText.getText().toString());
            viewModel.getDescription().setValue(descriptionEditText.getText().toString());

            try {
                int quantity = Integer.parseInt(quantityEditText.getText().toString());
                viewModel.getQuantity().setValue(quantity);
            } catch (NumberFormatException e) {
                viewModel.getQuantity().setValue(1);
            }

            saveButton.setEnabled(false);

            viewModel.updateItem(new ItemRepository.OnItemOperationCallback() {
                @Override
                public void onSuccess(long itemId) {
                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(requireContext(), "Изменения сохранены", Toast.LENGTH_SHORT).show();
                        Navigation.findNavController(requireView()).navigateUp();
                    });
                }

                @Override
                public void onError(Exception e) {
                    requireActivity().runOnUiThread(() -> {
                        saveButton.setEnabled(true);
                        Toast.makeText(requireContext(), "Ошибка сохранения", Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });
    }
}


