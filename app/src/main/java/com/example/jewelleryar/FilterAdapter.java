package com.example.jewelleryar;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class FilterAdapter extends RecyclerView.Adapter<FilterAdapter.FilterViewHolder> {

    private List<JewelleryItem> items;
    private OnItemClickListener listener;
    private int selectedPosition = -1;

    public interface OnItemClickListener {
        void onItemClick(JewelleryItem item);
    }

    public FilterAdapter(List<JewelleryItem> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FilterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_filter, parent, false);
        return new FilterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FilterViewHolder holder, int position) {
        JewelleryItem item = items.get(position);
        holder.itemName.setText(item.getName());
        holder.itemImage.setImageResource(item.getImageResId());

        // Card selection styling (Gold Theme)
        if (position == selectedPosition) {
            holder.itemView.setBackgroundResource(R.drawable.bg_filter_card_selected);
            holder.itemName.setTextColor(0xFF8B6914);
            holder.itemView.setScaleX(1.05f);
            holder.itemView.setScaleY(1.05f);
        } else {
            holder.itemView.setBackgroundResource(R.drawable.bg_card_white_gold);
            holder.itemName.setTextColor(0xFF8B6914);
            holder.itemView.setScaleX(1.0f);
            holder.itemView.setScaleY(1.0f);
        }

        holder.itemView.setOnClickListener(v -> {
            int oldSelected = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            if (oldSelected >= 0) notifyItemChanged(oldSelected);
            notifyItemChanged(selectedPosition);

            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class FilterViewHolder extends RecyclerView.ViewHolder {
        ImageView itemImage;
        TextView itemName;

        public FilterViewHolder(@NonNull View itemView) {
            super(itemView);
            itemImage = itemView.findViewById(R.id.itemImage);
            itemName = itemView.findViewById(R.id.itemName);
        }
    }
}
