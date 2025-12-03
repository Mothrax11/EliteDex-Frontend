package com.example.elitedex;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.elitedex.actividades.PostLoginActivity;
import com.example.elitedex.actividades.RegisterUserActivity;
import com.example.elitedex.api.RetrofitClient;
import com.example.elitedex.api.UserApi;
import com.example.elitedex.data.dto.LoginDTO;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private EditText etUserCorreo, etContrasena;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etUserCorreo = findViewById(R.id.etUserCorreoLogin);
        etContrasena = findViewById(R.id.etContrasenaLogin);
        btnLogin = findViewById(R.id.btnLoginLogin);
        Button botonRegistro = findViewById(R.id.btnRegisterLogin);

        btnLogin.setOnClickListener(v -> attemptLogin());


        botonRegistro.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegisterUserActivity.class);
            startActivity(intent);
        });
    }

    private void attemptLogin() {
        String userOrEmail = etUserCorreo.getText().toString().trim();
        String password = etContrasena.getText().toString();

        if (userOrEmail.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Debe ingresar usuario/correo y contraseña.", Toast.LENGTH_SHORT).show();
            return;
        }

        LoginDTO credentials = new LoginDTO(userOrEmail, password);
        sendLoginRequest(credentials);
    }

    private void sendLoginRequest(LoginDTO credentials) {
        UserApi userApi = RetrofitClient.getUserApi();
        Call<Map<String, Object>> call = userApi.loginUser(credentials);

        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful()) {

                    Map<String, Object> body = response.body();
                    String username = (String) body.get("username");
                    Double idDouble= (Double) body.get("id_usuario");
                    int userId = idDouble != null ? idDouble.intValue() : -1;
                    String logoUrl = (String) body.get("logo_url");

                    Toast.makeText(MainActivity.this, "Bienvenido, " + username + "!", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(MainActivity.this, PostLoginActivity.class);
                    intent.putExtra("EXTRA_USERNAME", username);
                    intent.putExtra("EXTRA_USER_ID", userId);
                    intent.putExtra("EXTRA_LOGO_URL", logoUrl);
                    startActivity(intent);
                    finish();
                } else {

                    String errorMsg = "Credenciales inválidas o error de servidor.";
                    if (response.code() == 401) {
                        errorMsg = "Usuario o contraseña incorrectos.";
                    }
                    Log.e("API_LOGIN", "Respuesta fallida: " + response.code());
                    Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Log.e("API_LOGIN", "Fallo de conexión: " + t.getMessage());
                Toast.makeText(MainActivity.this, "Error de conexión con el servidor.", Toast.LENGTH_LONG).show();
            }
        });
    }
}