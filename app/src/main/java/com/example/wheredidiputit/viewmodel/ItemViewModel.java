package com.example.wheredidiputit.viewmodel;

import android.app.Application;

import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import com.example.wheredidiputit.data.entity.Item;
import com.example.wheredidiputit.data.entity.Location;
import com.example.wheredidiputit.repository.AppRepository;
import com.example.wheredidiputit.repository.ItemRepository;

import java.util.List;

public class ItemViewModel extends AndroidViewModel {

    private final AppRepository appRepository;

    private final MutableLiveData<String> name = new MutableLiveData<>("");
    private final MutableLiveData<String> description = new MutableLiveData<>("");
    private final MutableLiveData<Integer> quantity = new MutableLiveData<>(1);
    private final MutableLiveData<Long> locationId = new MutableLiveData<>(0L);
    private final MutableLiveData<String> photoPath = new MutableLiveData<>(null);
    private final MutableLiveData<String> nameError = new MutableLiveData<>(null);
    private final MutableLiveData<String> locationError = new MutableLiveData<>(null);

    private final MutableLiveData<Item> currentItem = new MutableLiveData<>(null);

    private final LiveData<List<Location>> allLocations;

    public ItemViewModel(Application application) {
        super(application);
        this.appRepository = AppRepository.getInstance(application);
        this.allLocations = appRepository.getLocationRepository().getAllLocations();
    }


    private boolean validate() {
        boolean isValid = true;

        String nameValue = name.getValue();
        if (nameValue == null || nameValue.trim().isEmpty()) {
            nameError.setValue("Введите название");
            isValid = false;
        } else {
            nameError.setValue(null);
        }

        Long locationValue = locationId.getValue();
        if (locationValue == null || locationValue == 0L) {
            locationError.setValue("Выберите местоположение");
            isValid = false;
        } else {
            locationError.setValue(null);
        }

        return isValid;
    }

    public void createItem(@Nullable ItemRepository.OnItemOperationCallback callback) {
        if (!validate()) {
            if (callback != null) callback.onError(new IllegalArgumentException("Валидация не пройдена"));
            return;
        }

        Item item = new Item();
        item.setName(name.getValue().trim());
        item.setDescription(description.getValue() != null ? description.getValue().trim() : null);
        item.setPhotoPath(photoPath.getValue());
        item.setQuantity(quantity.getValue() != null ? quantity.getValue() : 1);
        item.setLocationId(locationId.getValue());

        appRepository.getItemRepository().insertItem(item, callback);
    }

    public void loadItem(long itemId) {
        appRepository.getItemRepository().getItemById(itemId).observeForever(new Observer<Item>() {
            @Override
            public void onChanged(Item item) {
                if (item != null) {
                    currentItem.setValue(item);
                    name.setValue(item.getName());
                    description.setValue(item.getDescription());
                    quantity.setValue(item.getQuantity());
                    locationId.setValue(item.getLocationId());
                    photoPath.setValue(item.getPhotoPath());

                    appRepository.getItemRepository().getItemById(itemId).removeObserver(this);
                }
            }
        });
    }

    public void updateItem(@Nullable ItemRepository.OnItemOperationCallback callback) {
        Item existing = currentItem.getValue();
        if (existing == null) {
            if (callback != null) callback.onError(new IllegalStateException("Вещь не загружена"));
            return;
        }

        if (!validate()) {
            if (callback != null) callback.onError(new IllegalArgumentException("Валидация не пройдена"));
            return;
        }

        existing.setName(name.getValue().trim());
        existing.setDescription(description.getValue() != null ? description.getValue().trim() : null);
        existing.setQuantity(quantity.getValue() != null ? quantity.getValue() : 1);
        existing.setLocationId(locationId.getValue());
        existing.setPhotoPath(photoPath.getValue());

        appRepository.getItemRepository().updateItem(existing, callback);
    }

    public LiveData<List<Location>> getAllLocations() { return allLocations; }
    public MutableLiveData<String> getName() { return name; }
    public MutableLiveData<String> getDescription() { return description; }
    public MutableLiveData<Integer> getQuantity() { return quantity; }
    public MutableLiveData<Long> getLocationId() { return locationId; }
    public MutableLiveData<String> getPhotoPath() { return photoPath; }
    public LiveData<String> getNameError() { return nameError; }
    public LiveData<String> getLocationError() { return locationError; }
    public LiveData<Item> getCurrentItem() { return currentItem; }
}
