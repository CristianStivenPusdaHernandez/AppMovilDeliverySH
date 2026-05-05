package com.utn.apirestdemo2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import java.util.ArrayList;
import java.util.List;

public class OrdersActivity extends AppCompatActivity {
    private EditText etOrderRestaurantId, etDeliveryAddress, etProductId, etQuantity;
    private Button btnCrearPedido, btnVerMisPedidos;
    private TextView tvOrderResultados;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        sessionManager = new SessionManager(this);

        etOrderRestaurantId = findViewById(R.id.etOrderRestaurantId);
        etDeliveryAddress = findViewById(R.id.etDeliveryAddress);
        etProductId = findViewById(R.id.etProductId);
        etQuantity = findViewById(R.id.etQuantity);
        btnCrearPedido = findViewById(R.id.btnCrearPedido);
        btnVerMisPedidos = findViewById(R.id.btnVerMisPedidos);
        tvOrderResultados = findViewById(R.id.tvOrderResultados);

        btnCrearPedido.setOnClickListener(v -> {
            tvOrderResultados.setText("Enviando pedido...");
            new Thread(() -> {
                try {
                    String restIdStr = etOrderRestaurantId.getText().toString().trim();
                    String prodIdStr = etProductId.getText().toString().trim();
                    String qtyStr = etQuantity.getText().toString().trim();

                    if (restIdStr.isEmpty() || prodIdStr.isEmpty() || qtyStr.isEmpty()) {
                        runOnUiThread(() -> tvOrderResultados.setText("Llena todos los campos numéricos."));
                        return;
                    }

                    Order nuevoPedido = new Order();
                    nuevoPedido.restaurant_id = Integer.parseInt(restIdStr);
                    nuevoPedido.delivery_address = etDeliveryAddress.getText().toString().trim();

                    nuevoPedido.items = new ArrayList<>();
                    int prodId = Integer.parseInt(prodIdStr);
                    int qty = Integer.parseInt(qtyStr);
                    nuevoPedido.items.add(new OrderItem(prodId, qty));

                    String miToken = sessionManager.getToken();
                    Order creado = ApiClient.createOrder(nuevoPedido, miToken);

                    runOnUiThread(() -> tvOrderResultados.setText("Pedido Creado!\nID del Pedido: " + creado.id + "\nTotal a pagar: $" + creado.total_amount));
                } catch (Exception e) {
                    runOnUiThread(() -> tvOrderResultados.setText("Error:\n" + e.getMessage()));
                }
            }).start();
        });

        btnVerMisPedidos.setOnClickListener(v -> {
            Intent intent = new Intent(OrdersActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
    }
}