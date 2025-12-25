package com.example.wheredidiputit.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wheredidiputit.R;
import com.example.wheredidiputit.data.dao.ItemDao;
import com.example.wheredidiputit.data.entity.Item;
import com.example.wheredidiputit.ui.adapters.SearchResultAdapter;
import com.example.wheredidiputit.viewmodel.SearchViewModel;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {
    
    private SearchViewModel viewModel;
    private NavController navController;

    private EditText searchEditText;
    private RecyclerView resultsRecyclerView;
    private View emptyStateView;
    private View progressBar;

    private SearchResultAdapter searchResultAdapter;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        if (toolbar != null) {
            NavController nav = Navigation.findNavController(view);
            NavigationUI.setupWithNavController(toolbar, nav);
            toolbar.setTitle("Поиск");
        }

        initViews(view);
        setupViewModel();
        setupRecyclerView();
        setupSearchListener();
    }
    
    private void initViews(View view) {
        searchEditText = view.findViewById(R.id.search_edit_text);
        resultsRecyclerView = view.findViewById(R.id.results_recycler_view);
        emptyStateView = view.findViewById(R.id.empty_state);
        progressBar = view.findViewById(R.id.progress);
        
        navController = Navigation.findNavController(view);
    }
    
    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        viewModel.init(requireActivity().getApplication());
    }
    
    private void setupRecyclerView() {
        searchResultAdapter = new SearchResultAdapter(new ArrayList<>(), this::onSearchResultClick);
        resultsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        resultsRecyclerView.setAdapter(searchResultAdapter);
    }
    
    private void setupSearchListener() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }
            
            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                if (query.length() >= 2) {
                    viewModel.searchItems(query);
                } else {
                    viewModel.clearSearch();
                }
            }
        });

        searchEditText.requestFocus();
    }
    
    private void observeData() {
        viewModel.getSearchResults().observe(getViewLifecycleOwner(), results -> {
            searchResultAdapter.updateResults(results);
            boolean empty = results == null || results.isEmpty();
            emptyStateView.setVisibility(empty ? View.VISIBLE : View.GONE);
            resultsRecyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (progressBar != null) progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
    }
    
    private void onSearchResultClick(ItemDao.ItemWithLocation searchResult) {
        Bundle args = new Bundle();
        args.putLong("itemId", searchResult.id);
        navController.navigate(R.id.action_search_to_itemDetail, args);
    }
    
    @Override
    public void onResume() {
        super.onResume();
        observeData();
    }
    
    @Override
    public void onPause() {
        super.onPause();
        viewModel.clearSearch();
    }
}



