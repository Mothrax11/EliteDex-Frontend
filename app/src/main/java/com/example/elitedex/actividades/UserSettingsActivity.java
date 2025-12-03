package com.example.elitedex.actividades;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.elitedex.R;
import com.example.elitedex.api.RetrofitClient;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserSettingsActivity extends AppCompatActivity {

    private ImageView ivProfile;
    private Button btnUpload;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_settings);

        ivProfile = findViewById(R.id.ivProfileSettings);
        btnUpload = findViewById(R.id.btnUploadImage);

        userId = getIntent().getIntExtra("EXTRA_USER_ID", -1);
        if (userId == -1) {
            SharedPreferences prefs = getSharedPreferences("UserSessionPrefs", MODE_PRIVATE);
            userId = prefs.getInt("CURRENT_USER_ID", -1);
        }

        ActivityResultLauncher<Intent> imagePicker = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            ivProfile.setImageURI(uri);
                            subirImagenAlServidor(uri);
                        }
                    }
                }
        );

        btnUpload.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePicker.launch(intent);
        });
    }

    private void subirImagenAlServidor(Uri uri) {
        try {
            File file = new File(getCacheDir(), "upload_temp.jpg");
            try (InputStream inputStream = getContentResolver().openInputStream(uri);
                 FileOutputStream outputStream = new FileOutputStream(file)) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }
            }

            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
            MultipartBody.Part body = MultipartBody.Part.createFormData("file", file.getName(), requestFile);

            RetrofitClient.getUserApi().uploadLogo(userId, body).enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String nuevaUrl = response.body().get("url");

                        SharedPreferences prefs = getSharedPreferences("UserSessionPrefs", MODE_PRIVATE);
                        prefs.edit().putString("CURRENT_LOGO_URL", nuevaUrl).apply();

                        Toast.makeText(UserSettingsActivity.this, "Foto actualizada con éxito", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(UserSettingsActivity.this, "No se puede subir esta imagen, pruebe con otra o espere. Error " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Map<String, String>> call, Throwable t) {
                    Toast.makeText(UserSettingsActivity.this, "Fallo de conexión", Toast.LENGTH_SHORT).show();
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "Error procesando el archivo", Toast.LENGTH_SHORT).show();
        }
    }
}