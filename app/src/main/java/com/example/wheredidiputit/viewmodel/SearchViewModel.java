package com.example.wheredidiputit.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.wheredidiputit.data.dao.ItemDao;
import com.example.wheredidiputit.repository.AppRepository;
import com.example.wheredidiputit.repository.ItemRepository;

import java.util.ArrayList;
import java.util.List;

public class SearchViewModel extends AndroidViewModel{
    
    private AppRepository appRepository;
    private ItemRepository itemRepository;

    private MutableLiveData<List<ItemDao.ItemWithLocation>> searchResults = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public SearchViewModel(@NonNull Application application) {
        super(application);
    }

    public void init(Application application) {
        this.appRepository = AppRepository.getInstance(application);
        this.itemRepository = appRepository.getItemRepository();

        searchResults.setValue(new ArrayList<>());
        isLoading.setValue(false);
    }
    
    public void searchItems(String query) {
        if (query == null || query.trim().isEmpty()) {
            clearSearch();
            return;
        }
        
        isLoading.setValue(true);

        itemRepository.searchItemsWithLocation(query).observeForever(results -> {
            if (results != null) {
                searchResults.setValue(results);
            } else {
                searchResults.setValue(new ArrayList<>());
            }
            isLoading.setValue(false);
        });
    }
    
    public void clearSearch() {
        searchResults.setValue(new ArrayList<>());
        isLoading.setValue(false);
    }

    public LiveData<List<ItemDao.ItemWithLocation>> getSearchResults() {
        return searchResults;
    }
    
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
}







