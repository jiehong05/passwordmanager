package my.edu.utar.passwordmanager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class PasswordAdapter extends RecyclerView.Adapter<PasswordAdapter.PasswordViewHolder> {

    public interface OnItemActionListener {
        void onRevealClick(PasswordEntry entry);
        void onCopyClick(PasswordEntry entry);
        void onEditClick(PasswordEntry entry);
        void onDeleteClick(PasswordEntry entry);
    }

    private ArrayList<PasswordEntry> list;
    private final OnItemActionListener listener;
    private int revealedEntryId = -1;

    public PasswordAdapter(ArrayList<PasswordEntry> list, OnItemActionListener listener) {
        this.list = list;
        this.listener = listener;
    }

    public void setList(ArrayList<PasswordEntry> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    public void setRevealedEntryId(int revealedEntryId) {
        this.revealedEntryId = revealedEntryId;
        notifyDataSetChanged();
    }

    public void hideRevealedPassword() {
        this.revealedEntryId = -1;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PasswordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_password, parent, false);
        return new PasswordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PasswordViewHolder holder, int position) {
        PasswordEntry entry = list.get(position);

        holder.tvInitial.setText(entry.getSiteName().substring(0, 1).toUpperCase());
        holder.tvSiteName.setText(entry.getSiteName());
        holder.tvUsername.setText(entry.getUsername());

        if (entry.getFavorite() == 1) {
            holder.tvFavorite.setVisibility(View.VISIBLE);
        } else {
            holder.tvFavorite.setVisibility(View.GONE);
        }

        if (entry.getId() == revealedEntryId) {
            holder.tvPassword.setText(entry.getPassword());
            holder.btnReveal.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
        } else {
            holder.tvPassword.setText("••••••••");
            holder.btnReveal.setImageResource(android.R.drawable.ic_menu_view);
        }

        holder.btnReveal.setOnClickListener(v -> listener.onRevealClick(entry));
        holder.btnCopy.setOnClickListener(v -> listener.onCopyClick(entry));
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(entry));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(entry));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class PasswordViewHolder extends RecyclerView.ViewHolder {
        TextView tvInitial, tvSiteName, tvUsername, tvPassword, tvFavorite;
        ImageButton btnReveal, btnCopy, btnEdit, btnDelete;

        public PasswordViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            tvSiteName = itemView.findViewById(R.id.tvSiteName);
            tvUsername = itemView.findViewById(R.id.tvUsername);
            tvPassword = itemView.findViewById(R.id.tvPassword);
            tvFavorite = itemView.findViewById(R.id.tvFavorite);

            btnReveal = itemView.findViewById(R.id.btnReveal);
            btnCopy = itemView.findViewById(R.id.btnCopy);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}