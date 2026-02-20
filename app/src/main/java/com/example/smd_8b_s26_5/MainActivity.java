package com.example.smd_8b_s26_5;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.provider.MediaStore;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    ImageView ivProfilepic;
    Button btnSetProfilePic, btnSendMessage;
    final int CAMERA_REQUEST_CODE = 1;
    final int SMS_REQUEST_CODE = 2;

    ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        init();

        btnSetProfilePic.setOnClickListener((v)->{
            checkCameraPermission();
        });
        btnSendMessage.setOnClickListener((v)->{
            checkSmsPermission();
        });

    }

    private void checkSmsPermission() {
        if(ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED)
        {
            openSmsDialog();
        }
        else
        {
            ActivityCompat.requestPermissions(
                    this, new String[]{Manifest.permission.SEND_SMS}
                    ,SMS_REQUEST_CODE
            );
        }


    }

    private void checkCameraPermission() {

        if(ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED)
        {
            openPhoneCamera();
        }
        else
        {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_REQUEST_CODE
            );
        }
    }

    private void openPhoneCamera() {
        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(i);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(requestCode == CAMERA_REQUEST_CODE)
        {
            if(grantResults.length>0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)
            {
                openPhoneCamera();
            }
            else
            {
                Toast.makeText(this, "Give Camera Permission to set profile picture", Toast.LENGTH_SHORT).show();
            }
        }

        if(requestCode == SMS_REQUEST_CODE)
        {
            if(grantResults.length>0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)
            {
                openSmsDialog();
            }
            else
            {
                Toast.makeText(this, "Give Sms Permission to send message", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openSmsDialog() {
        View v = LayoutInflater.from(this).inflate(R.layout.sms_dialog_design, null);
        EditText etPhone = v.findViewById(R.id.etPhoneDialog);
        EditText etMessage = v.findViewById(R.id.etMessageDialog);


        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Send Message")
                .setView(v)
                .setPositiveButton("Send", (a, b)->{
                    String phone = etPhone.getText().toString().trim();
                    String sms = etMessage.getText().toString().trim();
                    if(phone.isEmpty() || sms.isEmpty())
                    {
                        Toast.makeText(this, "Something is empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    SmsManager.getDefault()
                            .sendTextMessage(phone, null, sms, null, null);
                    Toast.makeText(this, "Message Sent", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", (a, b)->{});
        builder.create().show();

    }

    private void init()
    {
        ivProfilepic = findViewById(R.id.ivProfilePic);
        btnSetProfilePic = findViewById(R.id.btnSetProfilePic);
        btnSendMessage = findViewById(R.id.btnSendMessage);
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                (result)->{
                    Bitmap bitImage = (Bitmap) result.getData().getExtras().get("data");
                    ivProfilepic.setImageBitmap(bitImage);
                }
        );
    }
}