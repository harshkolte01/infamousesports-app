package com.infesports.infamousesports;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.infesports.infamousesports.models.Tournament;

import java.util.List;

public class TournamentAdapter extends RecyclerView.Adapter<TournamentAdapter.TournamentViewHolder> {
    private Context context;
    private List<Tournament> tournaments;

    public TournamentAdapter(Context context, List<Tournament> tournaments) {
        this.context = context;
        this.tournaments = tournaments;
    }

    @NonNull
    @Override
    public TournamentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tournament_home, parent, false);
        return new TournamentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TournamentViewHolder holder, int position) {
        Tournament tournament = tournaments.get(position);

        // Set tournament data
        holder.tournamentName.setText(tournament.getTournamentName() != null ?
            tournament.getTournamentName() : "Unknown Tournament");

        // Display game and game type together
        String gameDisplay = tournament.getGame() != null ? tournament.getGame() : "Unknown Game";
        if (tournament.getGameType() != null && !tournament.getGameType().isEmpty()) {
            gameDisplay += " (" + tournament.getGameType() + ")";
        }
        holder.gameName.setText(gameDisplay);

        holder.prizePool.setText("₹" + String.format("%.0f", tournament.getPrizePool()));

        holder.entryType.setText(tournament.isPaidEntry() ?
            "Paid Entry - ₹" + String.format("%.0f", tournament.getEntryFee()) : "Free Entry");

        // Load tournament banner
        if (tournament.getTournamentBanner() != null && !tournament.getTournamentBanner().isEmpty()) {
            Glide.with(context)
                    .load(tournament.getTournamentBanner())
                    .placeholder(R.drawable.logo_infamous_esports)
                    .error(R.drawable.logo_infamous_esports)
                    .into(holder.tournamentBanner);
        } else {
            holder.tournamentBanner.setImageResource(R.drawable.logo_infamous_esports);
        }

        // Set click listener
        holder.tournamentCard.setOnClickListener(v -> {
            Intent intent = new Intent(context, TournamentDetailViewActivity.class);
            intent.putExtra("tournamentId", tournament.getTournamentId());
            intent.putExtra("tournamentName", tournament.getTournamentName());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return tournaments.size();
    }

    public void updateTournaments(List<Tournament> newTournaments) {
        this.tournaments.clear();
        this.tournaments.addAll(newTournaments);
        notifyDataSetChanged();
    }

    public static class TournamentViewHolder extends RecyclerView.ViewHolder {
        CardView tournamentCard;
        ImageView tournamentBanner;
        TextView tournamentName, gameName, prizePool, entryType;

        public TournamentViewHolder(@NonNull View itemView) {
            super(itemView);
            tournamentCard = itemView.findViewById(R.id.tournament_card);
            tournamentBanner = itemView.findViewById(R.id.tournament_banner);
            tournamentName = itemView.findViewById(R.id.tournament_name);
            gameName = itemView.findViewById(R.id.game_name);
            prizePool = itemView.findViewById(R.id.prize_pool);
            entryType = itemView.findViewById(R.id.entry_type);
        }
    }
}
