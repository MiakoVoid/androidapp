package com.example.greenfinance.presentation.keyword.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.greenfinance.data.model.CategoryKeyword;
import com.example.greenfinance.databinding.ItemCategoryKeywordBinding;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CategoryKeywordAdapter extends RecyclerView.Adapter<CategoryKeywordAdapter.VH> {
    public interface Listener {
        void onRequestEdit(CategoryKeyword item);
        void onRequestDelete(CategoryKeyword item);
        void onSelectionChanged(int count);
    }

    private final Listener listener;
    private List<CategoryKeyword> items = new ArrayList<>();
    private boolean selectionMode = false;
    private final Set<Long> selectedIds = new HashSet<>();

    public CategoryKeywordAdapter(Listener listener) {
        this.listener = listener;
        setHasStableIds(true);
    }

    public void submitList(List<CategoryKeyword> list) {
        items = list != null ? list : new ArrayList<>();
        if (!selectionMode) {
            selectedIds.clear();
        } else {
            pruneSelected();
        }
        if (listener != null) {
            listener.onSelectionChanged(selectedIds.size());
        }
        notifyDataSetChanged();
    }

    public void setSelectionMode(boolean enable) {
        if (selectionMode == enable) {
            return;
        }
        selectionMode = enable;
        if (!selectionMode) {
            selectedIds.clear();
        }
        if (listener != null) {
            listener.onSelectionChanged(selectedIds.size());
        }
        notifyDataSetChanged();
    }

    public boolean isSelectionMode() {
        return selectionMode;
    }

    public Set<Long> getSelectedIds() {
        return new HashSet<>(selectedIds);
    }

    @Override
    public long getItemId(int position) {
        CategoryKeyword it = items.get(position);
        return it != null && it.getId() != null ? it.getId() : RecyclerView.NO_ID;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryKeywordBinding binding = ItemCategoryKeywordBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        CategoryKeyword item = items.get(position);
        holder.bind(item, position);
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    private void pruneSelected() {
        Set<Long> keep = new HashSet<>();
        for (CategoryKeyword it : items) {
            if (it != null && it.getId() != null && selectedIds.contains(it.getId())) {
                keep.add(it.getId());
            }
        }
        selectedIds.clear();
        selectedIds.addAll(keep);
    }

    class VH extends RecyclerView.ViewHolder {
        private final ItemCategoryKeywordBinding binding;

        VH(ItemCategoryKeywordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(CategoryKeyword item, int position) {
            String keyword = item != null ? item.getKeyword() : null;
            binding.etKeyword.setText(keyword != null ? keyword : "");
            binding.etKeyword.setEnabled(false);
            binding.tilKeyword.setError(null);
            String mv = item != null ? item.getMatchValue() : null;
            if (mv != null) {
                mv = mv.trim();
            }
            binding.tvMatchValue.setText("match-value：" + (mv == null || mv.isEmpty() ? "-" : mv));
            String related = item != null ? item.getCategoryDisplay() : null;
            if (related != null) {
                related = related.trim();
            }
            String type = item != null ? item.getTypeDisplay() : null;
            if (type != null) {
                type = type.trim();
            }
            String prefix = (type == null || type.isEmpty()) ? "相关分类" : ("相关分类（" + type + "）");
            binding.tvCategoryRelated.setText(prefix + "：" + (related == null || related.isEmpty() ? "-" : related));

            Integer weight = item != null ? item.getWeight() : null;
            binding.tvWeight.setText("匹配权重：" + (weight != null ? weight : "50"));

            binding.cbSelect.setVisibility(selectionMode ? View.VISIBLE : View.GONE);
            binding.cbSelect.setChecked(item != null && item.getId() != null && selectedIds.contains(item.getId()));

            binding.btnEdit.setVisibility(selectionMode ? View.GONE : View.VISIBLE);
            binding.btnDelete.setVisibility(selectionMode ? View.GONE : View.VISIBLE);

            binding.getRoot().setOnLongClickListener(v -> {
                if (!selectionMode) {
                    setSelectionMode(true);
                }
                toggleSelection(item);
                return true;
            });

            binding.getRoot().setOnClickListener(v -> {
                if (selectionMode) {
                    toggleSelection(item);
                }
            });

            binding.btnEdit.setOnClickListener(v -> {
                if (selectionMode) {
                    return;
                }
                if (listener != null) {
                    listener.onRequestEdit(item);
                }
            });

            binding.btnDelete.setOnClickListener(v -> {
                if (selectionMode) {
                    return;
                }
                if (listener != null) {
                    listener.onRequestDelete(item);
                }
            });
        }

        private void toggleSelection(CategoryKeyword item) {
            if (item == null || item.getId() == null) {
                return;
            }
            Long id = item.getId();
            if (selectedIds.contains(id)) {
                selectedIds.remove(id);
            } else {
                selectedIds.add(id);
            }
            if (listener != null) {
                listener.onSelectionChanged(selectedIds.size());
            }
            int pos = getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                notifyItemChanged(pos);
            } else {
                notifyDataSetChanged();
            }
            if (selectionMode && selectedIds.isEmpty()) {
                setSelectionMode(false);
            }
        }
    }
}
