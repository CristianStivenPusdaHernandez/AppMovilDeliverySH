package com.utn.apirestdemo2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class ProductsActivity extends AppCompatActivity {

    private EditText etProdRestaurantId, etProdName, etProdDescription, etProdPrice, etProdImageUrl;
    private Button btnCrearProducto, btnVerProductos;
    private TextView tvProdResultados;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        sessionManager = new SessionManager(this);

        etProdRestaurantId = findViewById(R.id.etProdRestaurantId);
        etProdName = findViewById(R.id.etProdName);
        etProdDescription = findViewById(R.id.etProdDescription);
        etProdPrice = findViewById(R.id.etProdPrice);
        etProdImageUrl = findViewById(R.id.etProdImageUrl);
        btnCrearProducto = findViewById(R.id.btnCrearProducto);
        btnVerProductos = findViewById(R.id.btnVerProductos);
        tvProdResultados = findViewById(R.id.tvProdResultados);

        btnCrearProducto.setOnClickListener(v -> {
            String restIdStr = etProdRestaurantId.getText().toString().trim();
            String name = etProdName.getText().toString().trim();
            String priceStr = etProdPrice.getText().toString().trim();

            if (restIdStr.isEmpty() || name.isEmpty() || priceStr.isEmpty()) {
                tvProdResultados.setText("Faltan campos obligatorios: ID Restaurante, Nombre y Precio.");
                return;
            }

            tvProdResultados.setText("Creando producto...");
            new Thread(() -> {
                try {
                    Product p = new Product();
                    p.restaurant_id = Integer.parseInt(restIdStr);
                    p.name = name;
                    p.description = etProdDescription.getText().toString().trim();
                    p.price = Double.parseDouble(priceStr);
                    p.image_url = etProdImageUrl.getText().toString().trim();

                    String token = sessionManager.getToken();
                    Product creado = ApiClient.createProduct(p, token);

                    runOnUiThread(() -> tvProdResultados.setText(
                            "Producto creado con exito!\nID: " + creado.id + "\nNombre: " + creado.name + "\nPrecio: $" + creado.price
                    ));
                } catch (Exception e) {
                    runOnUiThread(() -> tvProdResultados.setText("Error: " + e.getMessage()));
                }
            }).start();
        });

        btnVerProductos.setOnClickListener(v -> {
            String restIdStr = etProdRestaurantId.getText().toString().trim();
            if (restIdStr.isEmpty()) {
                tvProdResultados.setText("Ingresa el ID del restaurante para ver sus productos.");
                return;
            }

            tvProdResultados.setText("Cargando productos...");
            new Thread(() -> {
                try {
                    int restId = Integer.parseInt(restIdStr);
                    List<Product> productos = ApiClient.getRestaurantProducts(restId);

                    StringBuilder sb = new StringBuilder();
                    for (Product p : productos) {
                        sb.append("[ID: ").append(p.id).append("] ")
                          .append(p.name).append(" - $").append(p.price).append("\n");
                    }

                    runOnUiThread(() -> tvProdResultados.setText(
                            productos.isEmpty() ? "No hay productos para este restaurante." : sb.toString()
                    ));
                } catch (Exception e) {
                    runOnUiThread(() -> tvProdResultados.setText("Error: " + e.getMessage()));
                }
            }).start();
        });
    }
}
