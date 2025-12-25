package com.example.wheredidiputit.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.wheredidiputit.data.dao.ItemDao;
import com.example.wheredidiputit.data.database.AppDatabase;
import com.example.wheredidiputit.data.entity.Item;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ItemRepository {
    
    private final ItemDao itemDao;
    private final ExecutorService executor;
    
    public ItemRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        itemDao = database.itemDao();
        executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Item>> getAllItems() {
        return itemDao.getAllItems();
    }
    
    public LiveData<List<Item>> getItemsByLocation(long locationId) {
        return itemDao.getItemsByLocation(locationId);
    }
    
    public LiveData<List<Item>> getItemsInLocationTree(long rootLocationId) {
        return itemDao.getItemsInLocationTree(rootLocationId);
    }
    
    public LiveData<Item> getItemById(long itemId) {
        return itemDao.getItemById(itemId);
    }
    
    public LiveData<List<Item>> searchItems(String query) {
        return itemDao.searchItems(query);
    }
    
    public LiveData<List<Item>> searchItemsByName(String query) {
        return itemDao.searchItemsByName(query);
    }
    
    public LiveData<List<Item>> searchItemsByDescription(String query) {
        return itemDao.searchItemsByDescription(query);
    }
    
    public LiveData<List<ItemDao.ItemWithLocation>> searchItemsWithLocation(String query) {
        return itemDao.searchItemsWithLocation(query);
    }
    
    public LiveData<List<Item>> getItemsWithQuantityGreaterThan(int minQuantity) {
        return itemDao.getItemsWithQuantityGreaterThan(minQuantity);
    }

    public void insertItem(Item item, OnItemOperationCallback callback) {
        executor.execute(() -> {
            try {
                long id = itemDao.insert(item);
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
    
    public void updateItem(Item item, OnItemOperationCallback callback) {
        executor.execute(() -> {
            try {
                itemDao.update(item);
                if (callback != null) {
                    callback.onSuccess(item.getId());
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }
    
    public void deleteItem(Item item, OnItemOperationCallback callback) {
        executor.execute(() -> {
            try {
                itemDao.delete(item);
                if (callback != null) {
                    callback.onSuccess(item.getId());
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }
    
    public void deleteItemById(long itemId, OnItemOperationCallback callback) {
        executor.execute(() -> {
            try {
                itemDao.deleteById(itemId);
                if (callback != null) {
                    callback.onSuccess(itemId);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }
    
    public void updateItemLocation(long itemId, long newLocationId, OnItemOperationCallback callback) {
        executor.execute(() -> {
            try {
                itemDao.updateItemLocation(itemId, newLocationId);
                if (callback != null) {
                    callback.onSuccess(itemId);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void checkItemExists(long itemId, OnItemCheckCallback callback) {
        executor.execute(() -> {
            try {
                int count = itemDao.itemExists(itemId);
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
    
    public void getItemsCountInLocation(long locationId, OnItemCountCallback callback) {
        executor.execute(() -> {
            try {
                int count = itemDao.getItemsCountInLocation(locationId);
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

    public interface OnItemOperationCallback {
        void onSuccess(long itemId);
        void onError(Exception e);
    }
    
    public interface OnItemCheckCallback {
        void onResult(boolean exists);
        void onError(Exception e);
    }
    
    public interface OnItemCountCallback {
        void onResult(int count);
        void onError(Exception e);
    }
}

