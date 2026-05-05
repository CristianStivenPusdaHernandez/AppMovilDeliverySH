package com.utn.apirestdemo2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    private Button btnIrRestaurantes, btnIrPedidos, btnIrProductos, btnCerrarSesionMenu;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        sessionManager = new SessionManager(this);

        btnIrRestaurantes = findViewById(R.id.btnIrRestaurantes);
        btnIrPedidos = findViewById(R.id.btnIrPedidos);
        btnIrProductos = findViewById(R.id.btnIrProductos);
        btnCerrarSesionMenu = findViewById(R.id.btnCerrarSesionMenu);

        btnIrRestaurantes.setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, MainActivity.class);
            startActivity(intent);
        });

        btnIrPedidos.setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, OrdersActivity.class);
            startActivity(intent);
        });

        btnIrProductos.setOnClickListener(v -> {
            Intent intent = new Intent(MenuActivity.this, ProductsActivity.class);
            startActivity(intent);
        });

        btnCerrarSesionMenu.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(MenuActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }
}