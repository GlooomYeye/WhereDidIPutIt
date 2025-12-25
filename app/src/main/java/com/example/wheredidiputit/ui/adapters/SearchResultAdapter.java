package com.example.wheredidiputit.ui.adapters;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wheredidiputit.R;
import com.example.wheredidiputit.data.dao.ItemDao;

import java.util.ArrayList;
import java.util.List;

public class SearchResultAdapter extends RecyclerView.Adapter<SearchResultAdapter.SearchResultViewHolder> {
    
    private List<ItemDao.ItemWithLocation> searchResults;
    private OnSearchResultClickListener clickListener;
    
    public interface OnSearchResultClickListener {
        void onSearchResultClick(ItemDao.ItemWithLocation searchResult);
    }
    
    public SearchResultAdapter(List<ItemDao.ItemWithLocation> searchResults, OnSearchResultClickListener clickListener) {
        this.searchResults = searchResults != null ? searchResults : new ArrayList<>();
        this.clickListener = clickListener;
    }
    
    @NonNull
    @Override
    public SearchResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_result, parent, false);
        return new SearchResultViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull SearchResultViewHolder holder, int position) {
        ItemDao.ItemWithLocation searchResult = searchResults.get(position);
        holder.bind(searchResult);
    }
    
    @Override
    public int getItemCount() {
        return searchResults.size();
    }
    
    public void updateResults(List<ItemDao.ItemWithLocation> newResults) {
        this.searchResults = newResults != null ? newResults : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    class SearchResultViewHolder extends RecyclerView.ViewHolder {
        private TextView nameTextView;
        private TextView descriptionTextView;
        private TextView locationTextView;
        private TextView quantityTextView;
        private ImageView photoImageView;
        
        public SearchResultViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.item_name);
            descriptionTextView = itemView.findViewById(R.id.item_description);
            locationTextView = itemView.findViewById(R.id.item_location);
            quantityTextView = itemView.findViewById(R.id.item_quantity);
            photoImageView = itemView.findViewById(R.id.item_photo);
            
            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        clickListener.onSearchResultClick(searchResults.get(position));
                    }
                }
            });
        }

        public void bind(ItemDao.ItemWithLocation searchResult) {
            nameTextView.setText(searchResult.name);

            if (searchResult.description != null && !searchResult.description.isEmpty()) {
                descriptionTextView.setText(searchResult.description);
                descriptionTextView.setVisibility(View.VISIBLE);
            } else {
                descriptionTextView.setVisibility(View.GONE);
            }

            if (searchResult.locationName != null && !searchResult.locationName.isEmpty()) {
                locationTextView.setText("Место: " + searchResult.locationName);
                locationTextView.setVisibility(View.VISIBLE);
            } else {
                locationTextView.setVisibility(View.GONE);
            }

            if (searchResult.quantity > 1) {
                quantityTextView.setText("Количество: " + searchResult.quantity);
                quantityTextView.setVisibility(View.VISIBLE);
            } else {
                quantityTextView.setVisibility(View.GONE);
            }

            if (searchResult.photoPath != null && !searchResult.photoPath.isEmpty()) {
                Uri photoUri = Uri.parse(searchResult.photoPath);
                photoImageView.setImageURI(photoUri);

                photoImageView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                    @Override
                    public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                               int oldLeft, int oldTop, int oldRight, int oldBottom) {
                        photoImageView.removeOnLayoutChangeListener(this);
                        if (photoImageView.getDrawable() == null) {
                            photoImageView.setImageResource(R.drawable.ic_item_placeholder);
                        }
                    }
                });
            } else {
                photoImageView.setImageResource(R.drawable.ic_item_placeholder);
            }

            photoImageView.setVisibility(View.VISIBLE);
        }
    }
}







