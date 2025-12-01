package com.example.gamestore;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {

    private List<Game> gameList;
    private Context context;
    private boolean isUserView;
    private DatabaseHelper dbHelper;
    private SessionManager session;

    public GameAdapter(List<Game> gameList, Context context, boolean isUserView) {
        this.gameList = gameList;
        this.context = context;
        this.isUserView = isUserView;
        this.dbHelper = new DatabaseHelper(context);
        this.session = new SessionManager(context);
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        Game game = gameList.get(position);

        holder.tvTitle.setText(game.getTitle());
        holder.tvDeveloper.setText("Developer: " + game.getDeveloper());
        holder.tvGenre.setText("Genre: " + game.getGenre());
        holder.tvPrice.setText("Rp " + String.format("%,.0f", game.getPrice()));

        // 🔥 Set Gambar Game
        int imageResource = getImageResource(game.getImage());
        holder.ivGameImage.setImageResource(imageResource);

        if (isUserView) {
            holder.btnAction1.setText("BUY");
            holder.btnAction1.setBackgroundColor(context.getResources().getColor(android.R.color.holo_green_dark));
            holder.btnAction1.setOnClickListener(v -> purchaseGame(game));

            holder.btnAction2.setVisibility(View.GONE);

        } else {
            holder.btnAction1.setText("EDIT");
            holder.btnAction1.setBackgroundColor(context.getResources().getColor(android.R.color.holo_blue_dark));
            holder.btnAction1.setOnClickListener(v -> editGame(game));

            holder.btnAction2.setText("DELETE");
            holder.btnAction2.setBackgroundColor(context.getResources().getColor(android.R.color.holo_red_dark));
            holder.btnAction2.setOnClickListener(v -> deleteGame(game));
            holder.btnAction2.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public int getItemCount() {
        return gameList.size();
    }

    public void updateData(List<Game> newGameList) {
        gameList = newGameList;
        notifyDataSetChanged();
    }

    // ==============================
    // 🔥 Helper untuk gambar
    // ==============================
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

    // ==============================
    // BUY
    // ==============================
    private void purchaseGame(Game game) {
        User user = session.getCurrentUser();
        if (user != null) {
            double userBalance = dbHelper.getUserBalance(user.getUserId());

            if (userBalance < game.getPrice()) {
                Toast.makeText(context, "Insufficient balance!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.addTransaction(user.getUserId(), game.getGameId(), game.getPrice())) {
                Toast.makeText(context, "Game purchased successfully!", Toast.LENGTH_SHORT).show();

                // Update saldo
                double newBalance = dbHelper.getUserBalance(user.getUserId());
                session.updateBalance(newBalance);
            } else {
                Toast.makeText(context, "Purchase failed!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ==============================
    // EDIT
    // ==============================
    private void editGame(Game game) {
        Intent intent = new Intent(context, EditGameActivity.class);
        intent.putExtra("game_id", game.getGameId());
        intent.putExtra("title", game.getTitle());
        intent.putExtra("description", game.getDescription());
        intent.putExtra("price", game.getPrice());
        intent.putExtra("developer", game.getDeveloper());
        intent.putExtra("genre", game.getGenre());
        intent.putExtra("image", game.getImage());
        context.startActivity(intent);
    }

    // ==============================
    // DELETE
    // ==============================
    private void deleteGame(Game game) {
        if (dbHelper.deleteGame(game.getGameId())) {
            Toast.makeText(context, "Game deleted successfully!", Toast.LENGTH_SHORT).show();
            gameList.remove(game);
            notifyDataSetChanged();
        } else {
            Toast.makeText(context, "Failed to delete game!", Toast.LENGTH_SHORT).show();
        }
    }

    // ==============================
    // 🔥 ViewHolder dengan ImageView
    // ==============================
    static class GameViewHolder extends RecyclerView.ViewHolder {
        ImageView ivGameImage;
        TextView tvTitle, tvDeveloper, tvGenre, tvPrice;
        Button btnAction1, btnAction2;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            ivGameImage = itemView.findViewById(R.id.ivGameImage);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDeveloper = itemView.findViewById(R.id.tvDeveloper);
            tvGenre = itemView.findViewById(R.id.tvGenre);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnAction1 = itemView.findViewById(R.id.btnAction1);
            btnAction2 = itemView.findViewById(R.id.btnAction2);
        }
    }
}
