package com.example.fitnessapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitnessapp.model.DrinkItem;

import java.util.ArrayList;
import java.util.List;

public class DrinkAdapter extends RecyclerView.Adapter<DrinkAdapter.ViewHolder> {

    private List<DrinkItem> drinks = new ArrayList<>();
    private OnDrinkClickListener listener;

    public interface OnDrinkClickListener {
        void onDrinkClick(DrinkItem drink);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textMl;
        ImageView imageDrink; // ← добавлено

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textName);
            textMl = itemView.findViewById(R.id.textMl);
            imageDrink = itemView.findViewById(R.id.imageDrink); // ← добавлено
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_drink, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DrinkItem drink = drinks.get(position);
        holder.textName.setText(drink.getDrinkName());
        holder.textMl.setText(drink.getMl() + " мл");

        // Устанавливаем изображение
        holder.imageDrink.setImageResource(drink.getImageResId());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDrinkClick(drink);
            }
        });
    }

    @Override
    public int getItemCount() {
        return drinks.size();
    }

    public void setDrinks(List<DrinkItem> drinks) {
        this.drinks = drinks;
        notifyDataSetChanged();
    }

    public void setOnDrinkClickListener(OnDrinkClickListener listener) {
        this.listener = listener;
    }
}