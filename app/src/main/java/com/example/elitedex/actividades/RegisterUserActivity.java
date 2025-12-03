package com.example.elitedex.actividades;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.elitedex.R;
import com.example.elitedex.api.RetrofitClient;
import com.example.elitedex.api.UserApi;
import com.example.elitedex.data.dto.RegistroDTO;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.Map;

public class RegisterUserActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etContrasena;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_user);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etUsername = findViewById(R.id.etUsernameRegistro);
        etEmail = findViewById(R.id.etEmailRegistro);
        etContrasena = findViewById(R.id.etContrasenaRegistro);
        btnRegister = findViewById(R.id.idBtnRegisterRegistro);
        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String contrasena = etContrasena.getText().toString();

        if (username.isEmpty() || email.isEmpty() || contrasena.isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios.", Toast.LENGTH_SHORT).show();
            return;
        }

        RegistroDTO newUser = new RegistroDTO(username, email, contrasena);
        sendRegistrationRequest(newUser);
    }

    private void sendRegistrationRequest(RegistroDTO newUser) {
        UserApi userApi = RetrofitClient.getUserApi();
        Call<Map<String, Object>> call = userApi.registerUser(newUser);

        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(RegisterUserActivity.this, "¡Registro exitoso! Ya puede iniciar sesión.", Toast.LENGTH_LONG).show();
                } else {
                    String errorMsg = "Error de registro.";
                    if (response.code() == 409) {
                        errorMsg = "Error: El usuario o correo ya está en uso.";
                    }
                    Log.e("API_ERROR", "Respuesta fallida: " + response.code());
                    Toast.makeText(RegisterUserActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Log.e("API_FAIL", "Fallo de conexión: " + t.getMessage());
                Toast.makeText(RegisterUserActivity.this, "Error de conexión. Verifique su API.", Toast.LENGTH_LONG).show();
            }
        });
    }
}