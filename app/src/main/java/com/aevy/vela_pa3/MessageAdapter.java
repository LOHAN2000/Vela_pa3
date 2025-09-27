package com.aevy.vela_pa3;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.Holder> {

    private List<Message> items;

    public MessageAdapter(List<Message> items) {
        this.items = items;
    }

    public void setItems(List<Message> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Message m = items.get(position);
        holder.tvName.setText(m.getName());
        holder.tvEmail.setText(m.getEmail());
        holder.tvMessageContent.setText(m.getMessage());

        // formatear timestamp a readable
        if (m.getTimestamp() > 0) {
            String formatted = new SimpleDateFormat("dd/MM/yyyy HH:mm")
                    .format(new Date(m.getTimestamp()));
            holder.tvDate.setText(formatted);
        } else {
            holder.tvDate.setText("");
        }
    }

    @Override
    public int getItemCount() {
        return items == null ? 0 : items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvMessageContent, tvDate;
        Holder(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvEmail = v.findViewById(R.id.tvEmail);
            tvMessageContent = v.findViewById(R.id.tvMessageContent);
            tvDate = v.findViewById(R.id.tvDate);
        }
    }
}
