package com.example.wheredidiputit.viewmodel;

import android.app.Application;

import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import com.example.wheredidiputit.data.entity.Location;
import com.example.wheredidiputit.repository.AppRepository;
import com.example.wheredidiputit.repository.LocationRepository;

import java.util.List;

public class LocationViewModel extends AndroidViewModel {

    private final AppRepository appRepository;

    private final MutableLiveData<String> name = new MutableLiveData<>("");
    private final MutableLiveData<String> description = new MutableLiveData<>("");
    private final MutableLiveData<Long> parentId = new MutableLiveData<>();
    private final MutableLiveData<String> photoPath = new MutableLiveData<>(null);
    private final MutableLiveData<String> nameError = new MutableLiveData<>(null);

    private final MutableLiveData<Location> currentLocation = new MutableLiveData<>(null);

    private final LiveData<List<Location>> allLocations;

    public LocationViewModel(Application application) {
        super(application);
        this.appRepository = AppRepository.getInstance(application);
        this.allLocations = appRepository.getLocationRepository().getAllLocations();
    }

    public void loadLocation(long locationId) {
        appRepository.getLocationRepository().getLocationById(locationId).observeForever(new Observer<Location>() {
            @Override
            public void onChanged(Location location) {
                if (location != null) {
                    currentLocation.setValue(location);
                    name.setValue(location.getName());
                    description.setValue(location.getDescription());
                    parentId.setValue(location.getParentId());
                    photoPath.setValue(location.getPhotoPath());

                    appRepository.getLocationRepository().getLocationById(locationId).removeObserver(this);
                }
            }
        });
    }
    private boolean validate() {
        String value = name.getValue();
        if (value == null || value.trim().isEmpty()) {
            nameError.setValue("Введите название");
            return false;
        }
        nameError.setValue(null);
        return true;
    }

    public void createLocation(@Nullable LocationRepository.OnLocationOperationCallback callback) {
        if (!validate()) {
            if (callback != null) callback.onError(new IllegalArgumentException("Валидация не пройдена"));
            return;
        }

        Location location = new Location();
        location.setName(name.getValue().trim());
        location.setDescription(description.getValue() != null ? description.getValue().trim() : null);
        location.setPhotoPath(photoPath.getValue());
        location.setParentId(parentId.getValue() != null ? parentId.getValue() : 1L);

        appRepository.getLocationRepository().insertLocation(location, callback);
    }

    public void updateLocation(@Nullable LocationRepository.OnLocationOperationCallback callback) {
        Location existing = currentLocation.getValue();
        if (existing == null) {
            if (callback != null) callback.onError(new IllegalStateException("Место не загружено"));
            return;
        }

        if (!validate()) {
            if (callback != null) callback.onError(new IllegalArgumentException("Валидация не пройдена"));
            return;
        }

        existing.setName(name.getValue().trim());
        existing.setDescription(description.getValue() != null ? description.getValue().trim() : null);
        existing.setParentId(parentId.getValue());
        existing.setPhotoPath(photoPath.getValue());

        appRepository.getLocationRepository().updateLocation(existing, callback);
    }

    public void deleteLocation(@Nullable LocationRepository.OnLocationOperationCallback callback) {
        Location existing = currentLocation.getValue();
        if (existing == null) {
            if (callback != null) callback.onError(new IllegalStateException("Место не загружено"));
            return;
        }
        appRepository.getLocationRepository().deleteLocation(existing, callback);
    }

    public LiveData<List<Location>> getAllLocations() { return allLocations; }
    public MutableLiveData<String> getName() { return name; }
    public MutableLiveData<String> getDescription() { return description; }
    public MutableLiveData<Long> getParentId() { return parentId; }
    public MutableLiveData<String> getPhotoPath() { return photoPath; }
    public LiveData<String> getNameError() { return nameError; }
    public LiveData<Location> getCurrentLocation() { return currentLocation; }
}