package com.utn.apirestdemo2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvLoginError;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        if (sessionManager.getToken() != null) {
            irAMainActivity();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvLoginError = findViewById(R.id.tvLoginError);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                tvLoginError.setText("Por favor, llena todos los campos.");
                return;
            }

            tvLoginError.setText("Iniciando sesión...");
            iniciarSesion(email, password);
        });
    }

    private void iniciarSesion(String email, String password) {
        new Thread(() -> {
            try {
                OkHttpClient client = new OkHttpClient();
                MediaType JSON = MediaType.parse("application/json");

                JSONObject jsonCredenciales = new JSONObject();
                jsonCredenciales.put("email", email);
                jsonCredenciales.put("password", password);

                Request request = new Request.Builder()
                        .url("https://app-m-tbzo.onrender.com/api/auth/login")
                        .post(RequestBody.create(jsonCredenciales.toString(), JSON))
                        .build();

                try (Response response = client.newCall(request).execute()) {
                    String respuestaCuerpo = response.body().string();

                    if (response.isSuccessful()) {
                        JSONObject jsonObject = new JSONObject(respuestaCuerpo);
                        String token = jsonObject.getString("token");
                        sessionManager.saveToken(token);
                        runOnUiThread(this::irAMainActivity);
                    } else {
                        runOnUiThread(() -> tvLoginError.setText("Error: Credenciales incorrectas (401)"));
                    }
                }
            } catch (Exception e) {
                runOnUiThread(() -> tvLoginError.setText("Error de red: " + e.getMessage()));
            }
        }).start();
    }

    private void irAMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MenuActivity.class);
        startActivity(intent);
        finish();
    }
}