package com.example.fitnessapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fitnessapp.model.Exercise;
import com.example.fitnessapp.model.UserExercise;

import java.util.List;

public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ViewHolder> {
    private List<Exercise> exercises;
    private long userId;
    private OnExerciseEditListener editListener;

    public interface OnExerciseEditListener {
        void onEditExercise(UserExercise exercise);
    }


    public ExerciseAdapter(List<Exercise> exercises, long userId, OnExerciseEditListener editListener) {
        this.exercises = exercises;
        this.userId = userId;
        this.editListener = editListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_exercise, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Exercise ex = exercises.get(position);
        holder.name.setText(ex.getName());
        holder.desc.setText(ex.getDescription());
        holder.detail.setText(ex.getSets() + "×" + (ex.getReps() == 60 ? "60 сек" : ex.getReps()));

        // 🔥 Используем templateId для иконки
        Context context = holder.itemView.getContext();
        String imageName = "exercise_" + ex.getTemplateId(); // ← templateId, а не id!
        int imageResId = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());

        if (imageResId != 0) {
            holder.imageView.setImageResource(imageResId);
        } else {
            holder.imageView.setImageResource(R.drawable.exercise_1);
        }

        holder.itemView.setOnClickListener(v -> {
            if (ex.isCustom()) {
                UserExercise userExercise = new UserExercise(
                        ex.getId(),
                        userId,
                        null,
                        ex.getName(),
                        ex.getDescription(),
                        "",
                        ex.getSets(),
                        ex.getReps(),
                        null
                );
                editListener.onEditExercise(userExercise);
            }
        });
    }

    @Override
    public int getItemCount() {
        return exercises.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView name, desc, detail;

        ViewHolder(View v) {
            super(v);
            imageView = v.findViewById(R.id.imageExercise);
            name = v.findViewById(R.id.textName);
            desc = v.findViewById(R.id.textDesc);
            detail = v.findViewById(R.id.textDetail);
        }
    }
}