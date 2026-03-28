package com.example.fitnessapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitnessapp.model.FoodItem;

import java.util.ArrayList;
import java.util.List;



public class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.ViewHolder> {
    private List<FoodItem> originalFoods; // ← оригинал
    private List<FoodItem> filteredFoods; // ← отфильтрованный

    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(FoodItem item);
    }

    public FoodAdapter(List<FoodItem> foods, OnItemClickListener listener) {
        this.originalFoods = new ArrayList<>(foods); // сохраняем копию
        this.filteredFoods = new ArrayList<>(foods);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FoodItem item = filteredFoods.get(position);
        holder.textViewName.setText(item.name);
        holder.textViewCalories.setText(item.caloriesPer100g + " ккал");
        holder.imageView.setImageResource(item.imageResId);

        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return filteredFoods.size();
    }

    // ✅ Исправленный метод фильтрации
    public void filter(String query) {
        filteredFoods.clear();
        if (query.isEmpty()) {
            // Если поиск пустой — показываем всё
            filteredFoods.addAll(originalFoods);
        } else {
            String lowerQuery = query.toLowerCase();
            for (FoodItem item : originalFoods) {
                if (item.name.toLowerCase().contains(lowerQuery)) {
                    filteredFoods.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView textViewName, textViewCalories;

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageFood);
            textViewName = itemView.findViewById(R.id.textName);
            textViewCalories = itemView.findViewById(R.id.textCalories);
        }
    }
}