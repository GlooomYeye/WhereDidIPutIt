package com.example.wheredidiputit.repository;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import com.example.wheredidiputit.data.dao.LocationDao;
import com.example.wheredidiputit.data.database.AppDatabase;
import com.example.wheredidiputit.data.entity.Location;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LocationRepository {
    
    private final LocationDao locationDao;
    private final ExecutorService executor;
    
    public LocationRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        locationDao = database.locationDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Location>> getAllLocations() {
        return locationDao.getAllLocations();
    }

    public LiveData<List<Location>> getChildLocations(long parentId) {
        return locationDao.getChildLocations(parentId);
    }
    
    public LiveData<Location> getLocationById(long locationId) {
        return locationDao.getLocationById(locationId);
    }

    public LiveData<Location> getRootLocation() {
        return locationDao.getRootLocation();
    }
    
    public LiveData<List<Location>> searchLocationsByName(String query) {
        return locationDao.searchLocationsByName(query);
    }

    public List<Location> getLocationPath(long locationId) {
        return locationDao.getLocationPath(locationId);
    }

    
    public List<Location> getLocationTree(long rootLocationId) {
        return locationDao.getLocationTree(rootLocationId);
    }
    

    public void insertLocation(Location location, OnLocationOperationCallback callback) {
        executor.execute(() -> {
            try {
                long id = locationDao.insert(location);
                if (callback != null) {
                    callback.onSuccess(id);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }
    
    public void updateLocation(Location location, OnLocationOperationCallback callback) {
        executor.execute(() -> {
            try {
                locationDao.update(location);
                if (callback != null) {
                    callback.onSuccess(location.getId());
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }
    
    public void deleteLocation(Location location, OnLocationOperationCallback callback) {
        executor.execute(() -> {
            try {
                locationDao.delete(location);
                if (callback != null) {
                    callback.onSuccess(location.getId());
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }
    
    public void deleteLocationById(long locationId, OnLocationOperationCallback callback) {
        executor.execute(() -> {
            try {
                locationDao.deleteById(locationId);
                if (callback != null) {
                    callback.onSuccess(locationId);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void checkLocationExists(long locationId, OnLocationCheckCallback callback) {
        executor.execute(() -> {
            try {
                int count = locationDao.locationExists(locationId);
                if (callback != null) {
                    callback.onResult(count > 0);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }
    
    public void getChildLocationsCount(long parentId, OnLocationCountCallback callback) {
        executor.execute(() -> {
            try {
                int count = locationDao.getChildLocationsCount(parentId);
                if (callback != null) {
                    callback.onResult(count);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }
    
    public void getItemsCount(long locationId, OnLocationCountCallback callback) {
        executor.execute(() -> {
            try {
                int count = locationDao.getItemsCount(locationId);
                if (callback != null) {
                    callback.onResult(count);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public List<Location> getLocationTreeSync(Long forbiddenSubtreeRootId) {
        return locationDao.getLocationTreeSync(forbiddenSubtreeRootId);
    }

    public LiveData<List<Location>> getLocationTreeLiveData(Long forbiddenSubtreeRootId) {
        return locationDao.getLocationTreeLiveData(forbiddenSubtreeRootId);
    }

    public interface OnLocationOperationCallback {
        void onSuccess(long locationId);
        void onError(Exception e);
    }
    
    public interface OnLocationCheckCallback {
        void onResult(boolean exists);
        void onError(Exception e);
    }
    
    public interface OnLocationCountCallback {
        void onResult(int count);
        void onError(Exception e);
    }
}

