package com.utn.apirestdemo2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import java.util.List;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etId, etOwnerId, etName, etAddress, etPhone, etImageUrl;
    private Button btnCrear, btnVerTodos, btnBuscar;
    private TextView tvResultados;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        sessionManager = new SessionManager(this);

        etId = findViewById(R.id.etId);
        etOwnerId = findViewById(R.id.etOwnerId);
        etName = findViewById(R.id.etName);
        etAddress = findViewById(R.id.etAddress);
        etPhone = findViewById(R.id.etPhone);
        etImageUrl = findViewById(R.id.etImageUrl);

        btnCrear = findViewById(R.id.btnCrear);
        btnVerTodos = findViewById(R.id.btnVerTodos);
        btnBuscar = findViewById(R.id.btnBuscar);
        tvResultados = findViewById(R.id.tvResultados);

        btnCrear.setOnClickListener(v -> {
            tvResultados.setText("Enviando a la nube...");
            new Thread(() -> {
                try {
                    Restaurant r = new Restaurant();
                    r.owner_id = etOwnerId.getText().toString().isEmpty() ? 1 : Integer.parseInt(etOwnerId.getText().toString());
                    r.name = etName.getText().toString().trim();
                    r.address = etAddress.getText().toString().trim();
                    r.phone = etPhone.getText().toString().trim();
                    r.image_url = etImageUrl.getText().toString().trim();

                    String miToken = sessionManager.getToken();
                    Restaurant creado = ApiClient.createRestaurant(r, miToken);

                    runOnUiThread(() -> tvResultados.setText("Restaurante creado con éxito.\nID: " + creado.id));
                } catch (Exception e) {
                    runOnUiThread(() -> tvResultados.setText("Error al crear:\n" + e.getMessage()));
                }
            }).start();
        });

        btnVerTodos.setOnClickListener(v -> {
            tvResultados.setText("Cargando lista...");
            new Thread(() -> {
                try {
                    List<Restaurant> lista = ApiClient.getRestaurants();
                    StringBuilder sb = new StringBuilder("RESTAURANTES:\n\n");
                    for (Restaurant r : lista) {
                        sb.append("[").append(r.id).append("] ").append(r.name).append("\n");
                    }
                    runOnUiThread(() -> tvResultados.setText(sb.toString()));
                } catch (Exception e) {
                    runOnUiThread(() -> tvResultados.setText("Error de carga:\n" + e.getMessage()));
                }
            }).start();
        });

        btnBuscar.setOnClickListener(v -> {
            String idStr = etId.getText().toString().trim();
            if (idStr.isEmpty()) return;
            tvResultados.setText("Buscando ID " + idStr + "...");
            new Thread(() -> {
                try {
                    Restaurant r = ApiClient.getRestaurant(Integer.parseInt(idStr));
                    runOnUiThread(() -> {
                        etOwnerId.setText(String.valueOf(r.owner_id));
                        etName.setText(r.name);
                        etAddress.setText(r.address);
                        etPhone.setText(r.phone);
                        etImageUrl.setText(r.image_url);
                        tvResultados.setText("Restaurante encontrado.");
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> tvResultados.setText("No existe ese restaurante."));
                }
            }).start();
        });

    }
}