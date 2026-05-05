package com.utn.apirestdemo2;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.gson.Gson;

public class OrderDetailActivity extends AppCompatActivity {

    private TextView tvDetalleID, tvDetalleStatus, tvDetalleAddress, tvDetalleProductos, tvDetalleTotal;
    private Spinner spOrderStatus;
    private Button btnUpdateStatus, btnCancelarPedido;
    private SessionManager sessionManager;
    private Order currentOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        tvDetalleID = findViewById(R.id.tvDetalleID);
        tvDetalleStatus = findViewById(R.id.tvDetalleStatus);
        tvDetalleAddress = findViewById(R.id.tvDetalleAddress);
        tvDetalleProductos = findViewById(R.id.tvDetalleProductos);
        tvDetalleTotal = findViewById(R.id.tvDetalleTotal);
        spOrderStatus = findViewById(R.id.spOrderStatus);
        btnUpdateStatus = findViewById(R.id.btnUpdateStatus);
        btnCancelarPedido = findViewById(R.id.btnCancelarPedido);

        sessionManager = new SessionManager(this);

        String[] statuses = {"pending", "confirmed", "preparing", "ready", "picked_up", "delivered", "cancelled"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spOrderStatus.setAdapter(adapter);

        String orderJson = getIntent().getStringExtra("ORDER_DATA");
        if (orderJson != null) {
            currentOrder = new Gson().fromJson(orderJson, Order.class);
            mostrarDatos(currentOrder);

            if (currentOrder.status != null) {
                for (int i = 0; i < statuses.length; i++) {
                    if (statuses[i].equalsIgnoreCase(currentOrder.status)) {
                        spOrderStatus.setSelection(i);
                        break;
                    }
                }
            }
        }

        btnUpdateStatus.setOnClickListener(v -> {
            String selectedStatus = spOrderStatus.getSelectedItem().toString();
            actualizarEstado(selectedStatus);
        });

        btnCancelarPedido.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(this)
                    .setTitle("Cancelar Pedido")
                    .setMessage("¿Estás seguro que deseas cancelar el pedido #" + currentOrder.id + "? Esta acción no se puede deshacer.")
                    .setPositiveButton("Sí, cancelar", (dialog, which) -> actualizarEstadoYCerrar("cancelled"))
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    private void actualizarEstado(String newStatus) {
        btnUpdateStatus.setEnabled(false);
        new Thread(() -> {
            try {
                String token = sessionManager.getToken();
                Order updatedOrder = ApiClient.updateOrderStatus(currentOrder.id, newStatus, token);
                
                runOnUiThread(() -> {
                    btnUpdateStatus.setEnabled(true);
                    currentOrder = updatedOrder;
                    mostrarDatos(currentOrder);
                    Toast.makeText(this, "Estado actualizado con éxito", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnUpdateStatus.setEnabled(true);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void mostrarDatos(Order order) {
        tvDetalleID.setText("Resumen del Pedido #" + order.id);
        String statusText = (order.status != null) ? order.status.toUpperCase() : "PENDIENTE";
        tvDetalleStatus.setText("Estado: " + statusText);
        tvDetalleAddress.setText("Dirección: " + order.delivery_address);
        tvDetalleTotal.setText("Total pagado: $" + String.format("%.2f", order.total_amount));

        StringBuilder sb = new StringBuilder();
        if (order.items != null) {
            for (OrderItem item : order.items) {
                sb.append("• Producto ID: ").append(item.product_id)
                        .append(" | Cantidad: ").append(item.quantity)
                        .append(" | Precio: $").append(item.price_at_time)
                        .append("\n\n");
            }
        } else {
            sb.append("No hay detalles de productos.");
        }
        tvDetalleProductos.setText(sb.toString());
    }
    private void actualizarEstadoYCerrar(String newStatus) {
        btnCancelarPedido.setEnabled(false);
        new Thread(() -> {
            try {
                String token = sessionManager.getToken();
                ApiClient.updateOrderStatus(currentOrder.id, newStatus, token);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Pedido #" + currentOrder.id + " cancelado.", Toast.LENGTH_SHORT).show();
                    finish();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnCancelarPedido.setEnabled(true);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }
}