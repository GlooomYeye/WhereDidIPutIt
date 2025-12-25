package com.example.wheredidiputit.repository;

import android.app.Application;

public class AppRepository {

    private static volatile AppRepository INSTANCE;

    private final Application application;
    private ItemRepository itemRepository;
    private LocationRepository locationRepository;

    private AppRepository(Application application) {
        this.application = application;
    }

    public static AppRepository getInstance(Application application) {
        if (INSTANCE == null) {
            synchronized (AppRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new AppRepository(application);
                }
            }
        }
        return INSTANCE;
    }

    public ItemRepository getItemRepository() {
        if (itemRepository == null) {
            itemRepository = new ItemRepository(application);
        }
        return itemRepository;
    }

    public LocationRepository getLocationRepository() {
        if (locationRepository == null) {
            locationRepository = new LocationRepository(application);
        }
        return locationRepository;
    }
}






