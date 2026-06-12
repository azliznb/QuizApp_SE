package com.example.quizapp_azzalizainab;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FriendAdapter extends RecyclerView.Adapter<FriendAdapter.ViewHolder> {

    private List<SocialActivity.UserNearby> friends;
    private OnInviteClickListener listener;

    public interface OnInviteClickListener {
        void onInviteClick(SocialActivity.UserNearby user);
    }

    public FriendAdapter(List<SocialActivity.UserNearby> friends, OnInviteClickListener listener) {
        this.friends = friends;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_friend, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SocialActivity.UserNearby friend = friends.get(position);
        holder.tvEmail.setText(friend.getEmail());
        holder.tvDistance.setText("à " + friend.getDistance());
        holder.btnInvite.setOnClickListener(v -> listener.onInviteClick(friend));
    }

    @Override
    public int getItemCount() {
        return friends.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmail, tvDistance;
        Button btnInvite;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmail = itemView.findViewById(R.id.tvFriendEmail);
            tvDistance = itemView.findViewById(R.id.tvFriendDistance);
            btnInvite = itemView.findViewById(R.id.btnInvite);
        }
    }
}
