package com.example.wheredidiputit.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wheredidiputit.R;
import com.example.wheredidiputit.data.entity.Item;

import java.util.ArrayList;
import java.util.List;

public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {
    
    private List<Item> items;
    private final OnItemClickListener clickListener;
    
    public interface OnItemClickListener {
        void onItemClick(Item item);
    }
    
    public ItemAdapter(List<Item> items, OnItemClickListener clickListener) {
        this.items = items != null ? items : new ArrayList<>();
        this.clickListener = clickListener;
    }
    
    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_item, parent, false);
        return new ItemViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        Item item = items.get(position);
        holder.bind(item);
    }
    
    @Override
    public int getItemCount() {
        return items.size();
    }
    
    public void updateItems(List<Item> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    class ItemViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameTextView;
        private final TextView descriptionTextView;
        private final TextView quantityTextView;
        private final ImageView photoImageView;
        
        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.item_name);
            descriptionTextView = itemView.findViewById(R.id.item_description);
            quantityTextView = itemView.findViewById(R.id.item_quantity);
            photoImageView = itemView.findViewById(R.id.item_photo);
            
            itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        clickListener.onItemClick(items.get(position));
                    }
                }
            });
        }
        
        public void bind(Item item) {
            nameTextView.setText(item.getName());
            
            if (item.getDescription() != null && !item.getDescription().isEmpty()) {
                descriptionTextView.setText(item.getDescription());
                descriptionTextView.setVisibility(View.VISIBLE);
            } else {
                descriptionTextView.setVisibility(View.GONE);
            }

            if (item.getQuantity() > 1) {
                quantityTextView.setText("Количество: " + item.getQuantity());
                quantityTextView.setVisibility(View.VISIBLE);
            } else {
                quantityTextView.setVisibility(View.GONE);
            }
            
            if (item.getPhotoPath() != null && !item.getPhotoPath().isEmpty()) {
                try {
                    photoImageView.setImageURI(android.net.Uri.fromFile(new java.io.File(item.getPhotoPath())));
                } catch (Exception ignored) {
                    photoImageView.setImageResource(R.drawable.ic_item_placeholder);
                }
                photoImageView.setVisibility(View.VISIBLE);
            } else {

                photoImageView.setImageResource(R.drawable.ic_item_placeholder);
                photoImageView.setVisibility(View.VISIBLE);
            }
        }
    }
}



