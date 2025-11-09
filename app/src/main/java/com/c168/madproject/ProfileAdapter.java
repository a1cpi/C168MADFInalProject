package com.c168.madproject;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProfileAdapter extends RecyclerView.Adapter<ProfileAdapter.ViewHolder> {

    private final Context context;
    private final List<Profile> profiles;
    private final ProfileDao profileDao;

    public ProfileAdapter(Context context, List<Profile> profiles, ProfileDao profileDao) {
        this.context = context;
        this.profiles = profiles;
        this.profileDao = profileDao;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_profile, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Profile profile = profiles.get(position);
        holder.profileName.setText(profile.name);

        holder.itemView.setOnClickListener(v -> {
            SharedPreferences prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("SELECTED_PROFILE_NAME", profile.name);
            editor.apply();

            ((Activity) context).finish(); // Close the activity
        });

        holder.editButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditProfileActivity.class);
            intent.putExtra("PROFILE_ID", profile.id);
            context.startActivity(intent);
        });

        holder.deleteButton.setOnClickListener(v -> {
            new Thread(() -> {
                profileDao.delete(profile);
                ((Activity) context).runOnUiThread(() -> {
                    profiles.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, profiles.size());
                });
            }).start();
        });
    }

    @Override
    public int getItemCount() {
        return profiles.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView profileName;
        ImageButton editButton;
        ImageButton deleteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            profileName = itemView.findViewById(R.id.tv_profile_name);
            editButton = itemView.findViewById(R.id.btn_edit_profile);
            deleteButton = itemView.findViewById(R.id.btn_delete_profile);
        }
    }
}
