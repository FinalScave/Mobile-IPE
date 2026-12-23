package com.qiplat.open.ui.widget;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public abstract class ListAdapterBase<T> extends RecyclerView.Adapter<ListAdapterBase.ViewHolderBase<T>> {
    protected List<T> dataList;
    protected boolean itemClickEnabled = true;
    protected boolean itemLongClickEnabled = false;
    private OnItemClickListener<T> onItemClickListener;
    private OnItemLongClickListener<T> onItemLongClickListener;

    @Override
    public void onBindViewHolder(@NonNull ListAdapterBase.ViewHolderBase<T> holder, int position) {
        T data = dataList.get(position);
        holder.bindItem(data, position);
        if (itemClickEnabled) {
            holder.itemView.setOnClickListener(v -> {
                if (onItemClickListener != null) {
                    onItemClickListener.onItemClick(v, data, position);
                }
            });
        } else {
            holder.itemView.setOnClickListener(null);
        }
        if (itemLongClickEnabled) {
            holder.itemView.setOnLongClickListener(v -> {
                if (onItemLongClickListener != null) {
                    onItemLongClickListener.onItemLongClick(v, data, position);
                }
                return true;
            });
        } else {
            holder.itemView.setOnLongClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return dataList == null ? 0 : dataList.size();
    }

    public void setOnItemClickListener(OnItemClickListener<T> listener) {
        this.onItemClickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener<T> listener) {
        this.onItemLongClickListener = listener;
    }

    public void updateDataList(List<T> newDataList) {
        DiffCallback<T> callback = createDiffCallback(dataList, newDataList);
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(callback);
        this.dataList = newDataList;
        diffResult.dispatchUpdatesTo(this);
    }

    public void addItem(T item) {
        dataList.add(item);
        notifyItemInserted(dataList.size() - 1);
    }

    public void removeItem(int position) {
        dataList.remove(position);
        notifyItemRemoved(position);
    }

    public void updateItem(int position, T item) {
        dataList.set(position, item);
        notifyItemChanged(position);
    }

    public void moveItem(int fromPosition, int toPosition) {
        T item = dataList.remove(fromPosition);
        dataList.add(toPosition, item);
        notifyItemMoved(fromPosition, toPosition);
    }

    public void setItemClickEnabled(boolean enabled) {
        this.itemClickEnabled = enabled;
    }

    public void setItemLongClickEnabled(boolean enabled) {
        this.itemLongClickEnabled = enabled;
    }

    protected abstract DiffCallback<T> createDiffCallback(List<T> oldList, List<T> newList);

    public interface OnItemClickListener<T> {
        void onItemClick(View itemView, T data, int position);
    }

    public interface OnItemLongClickListener<T> {
        void onItemLongClick(View itemView, T data, int position);
    }

    public static abstract class ViewHolderBase<T> extends RecyclerView.ViewHolder {
        public ViewHolderBase(@NonNull View itemView) {
            super(itemView);
        }

        public abstract void bindItem(T data, int position);
    }

    public static class DiffCallback<T> extends DiffUtil.Callback {
        private final List<T> oldList;
        private final List<T> newList;

        public DiffCallback(List<T> oldList, List<T> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override
        public int getOldListSize() {
            return oldList == null ? 0 : oldList.size();
        }

        @Override
        public int getNewListSize() {
            return newList == null ? 0 : newList.size();
        }

        @Override
        public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
            T oldItem = oldList.get(oldItemPosition);
            T newItem = oldList.get(newItemPosition);
            return oldItem == newItem;
        }

        @Override
        public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
            T oldItem = oldList.get(oldItemPosition);
            T newItem = oldList.get(newItemPosition);
            return oldItem.equals(newItem);
        }
    }
}
