package com.example.footballbooking.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.*;
import androidx.recyclerview.widget.*;

import com.example.footballbooking.R;
import com.example.footballbooking.adapters.AdminServiceAdapter;
import com.example.footballbooking.models.*;
import com.example.footballbooking.network.*;
import com.example.footballbooking.utils.SharedPrefManager;

import java.util.*;
import retrofit2.*;

public class AdminServiceActivity extends AppCompatActivity {

    RecyclerView rv;
    Button btnAdd;

    ApiService api;
    SharedPrefManager pref;

    List<Service> services = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_admin_service);

        rv = findViewById(R.id.rvServices);
        btnAdd = findViewById(R.id.btnAdd);

        api = RetrofitClient.getApiService(this);
        pref = SharedPrefManager.getInstance(this);

        rv.setLayoutManager(new LinearLayoutManager(this));

        btnAdd.setOnClickListener(v -> showForm(null));

        loadServices();
    }

    private void loadServices() {
        api.getAllServices("Bearer " + pref.getToken())
                .enqueue(new Callback<List<Service>>() {
                    @Override
                    public void onResponse(Call<List<Service>> c,
                                           Response<List<Service>> r) {
                        services = r.body();
                        rv.setAdapter(new AdminServiceAdapter(
                                services,
                                new AdminServiceAdapter.Listener() {
                                    @Override
                                    public void onEdit(Service s) {
                                        showForm(s);
                                    }

                                    @Override
                                    public void onDelete(Service s) {
                                        deleteService(s);
                                    }
                                }
                        ));

                    }

                    @Override
                    public void onFailure(Call<List<Service>> c, Throwable t) {
                        toast("Lỗi tải dịch vụ");
                    }
                });
    }

    // ================= FORM =================
    private void showForm(Service s) {
        View v = getLayoutInflater()
                .inflate(R.layout.dialog_service_form, null);

        EditText etName = v.findViewById(R.id.etName);
        EditText etPrice = v.findViewById(R.id.etPrice);
        EditText etDesc = v.findViewById(R.id.etDesc);

        if (s != null) {
            etName.setText(s.getName());
            etPrice.setText(String.valueOf(s.getPrice()));
            etDesc.setText(s.getDescription());
        }

        new AlertDialog.Builder(this)
                .setTitle(s == null ? "Thêm dịch vụ" : "Sửa dịch vụ")
                .setView(v)
                .setPositiveButton("Lưu", (d,w) -> {
                    Service x = new Service();
                    x.setName(etName.getText().toString());
                    x.setPrice(Double.parseDouble(etPrice.getText().toString()));
                    x.setDescription(etDesc.getText().toString());
                    x.setStatus("active");

                    if (s == null) createService(x);
                    else updateService(s.getId(), x);
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void createService(Service s) {
        api.createService("Bearer "+pref.getToken(), s)
                .enqueue(new SimpleCallback("Tạo thành công"));
    }

    private void updateService(int id, Service s) {
        api.updateService("Bearer "+pref.getToken(), id, s)
                .enqueue(new SimpleCallback("Cập nhật thành công"));
    }

    private void deleteService(Service s) {
        new AlertDialog.Builder(this)
                .setMessage("Xoá dịch vụ này?")
                .setPositiveButton("Xoá", (d,w) ->
                        api.deleteService(
                                "Bearer "+pref.getToken(), s.getId()
                        ).enqueue(new SimpleCallback("Đã xoá"))
                )
                .setNegativeButton("Huỷ", null)
                .show();
    }

    class SimpleCallback implements Callback<ApiResponse> {
        String msg;
        SimpleCallback(String m){ msg=m; }

        @Override
        public void onResponse(Call<ApiResponse> c,
                               Response<ApiResponse> r) {
            toast(msg);
            loadServices();
        }

        @Override
        public void onFailure(Call<ApiResponse> c, Throwable t) {
            toast("Lỗi server");
        }
    }

    private void toast(String m){
        Toast.makeText(this,m,Toast.LENGTH_SHORT).show();
    }
}
