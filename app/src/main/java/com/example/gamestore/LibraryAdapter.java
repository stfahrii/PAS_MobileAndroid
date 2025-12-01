package com.example.gamestore;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class LibraryAdapter extends RecyclerView.Adapter<LibraryAdapter.LibraryViewHolder> {
    private List<Game> libraryGames;
    private Context context;

    public LibraryAdapter(List<Game> libraryGames, Context context) {
        this.libraryGames = libraryGames;
        this.context = context;
    }

    @NonNull
    @Override
    public LibraryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_library, parent, false);
        return new LibraryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LibraryViewHolder holder, int position) {
        Game game = libraryGames.get(position);

        holder.tvTitle.setText(game.getTitle());
        holder.tvDeveloper.setText("Developer: " + game.getDeveloper());
        holder.tvGenre.setText("Genre: " + game.getGenre());

        // 🔥 Set game image
        int imageResource = getImageResource(game.getImage());
        holder.ivGameImage.setImageResource(imageResource);

        // 🔥 Status FREE or PURCHASED
        if (game.getPrice() == 0) {
            holder.tvStatus.setText("FREE");
            holder.tvStatus.setBackgroundColor(context.getResources().getColor(android.R.color.holo_green_dark));
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.white));
        } else {
            holder.tvStatus.setText("PURCHASED");
            holder.tvStatus.setBackgroundColor(context.getResources().getColor(android.R.color.holo_blue_dark));
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.white));
        }
    }

    @Override
    public int getItemCount() {
        return libraryGames.size();
    }

    // 🔥 Helper: Mapping image names to drawable resources
    private int getImageResource(String imageName) {
        if (imageName == null || imageName.isEmpty()) {
            return R.drawable.game_default;
        }

        switch (imageName) {
            case "cyberpunk":
                return R.drawable.game_cyberpunk;
            case "witcher":
                return R.drawable.game_witcher;
            case "cs2":
                return R.drawable.game_cs2;
            case "dota2":
                return R.drawable.game_dota2;
            case "gta5":
                return R.drawable.game_gta5;
            default:
                return R.drawable.game_default;
        }
    }

    static class LibraryViewHolder extends RecyclerView.ViewHolder {
        ImageView ivGameImage;
        TextView tvTitle, tvDeveloper, tvGenre, tvStatus;

        public LibraryViewHolder(@NonNull View itemView) {
            super(itemView);

            ivGameImage = itemView.findViewById(R.id.ivGameImage);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDeveloper = itemView.findViewById(R.id.tvDeveloper);
            tvGenre = itemView.findViewById(R.id.tvGenre);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
