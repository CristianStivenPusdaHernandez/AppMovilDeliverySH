package com.utn.apirestdemo2;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView rvOrders;
    private OrderAdapter adapter;
    private ProgressBar progressBar;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        rvOrders = findViewById(R.id.rvOrders);
        progressBar = findViewById(R.id.progressBar);
        sessionManager = new SessionManager(this);

        rvOrders.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarHistorial();
    }

    private void cargarHistorial() {
        progressBar.setVisibility(View.VISIBLE);
        new Thread(() -> {
            try {
                String token = sessionManager.getToken();
                List<Order> orders = ApiClient.getMyOrders(token);

                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    adapter = new OrderAdapter(orders, order -> {
                        android.content.Intent intent = new android.content.Intent(HistoryActivity.this, OrderDetailActivity.class);
                        intent.putExtra("ORDER_DATA", new com.google.gson.Gson().toJson(order));
                        startActivity(intent);
                    });
                    rvOrders.setAdapter(adapter);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }
}
