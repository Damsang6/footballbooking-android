package com.example.footballbooking.adapters;

import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.footballbooking.R;
import com.example.footballbooking.models.Service;

import java.util.List;

public class AdminServiceAdapter
        extends RecyclerView.Adapter<AdminServiceAdapter.VH> {

    // 🔥 1 listener – chứa cả edit & delete
    public interface Listener {
        void onEdit(Service s);
        void onDelete(Service s);
    }

    private List<Service> list;
    private Listener listener;

    public AdminServiceAdapter(List<Service> list, Listener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_service, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        Service s = list.get(i);

        h.tvName.setText(s.getName());
        h.tvPrice.setText(String.format("%,.0f VND", s.getPrice()));

        h.btnEdit.setOnClickListener(v -> listener.onEdit(s));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(s));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice;
        Button btnEdit, btnDelete;

        VH(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvPrice = v.findViewById(R.id.tvPrice);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
