package com.iesazarquiel.trabajofinalgrado.principal;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.iesazarquiel.trabajofinalgrado.R;
import com.iesazarquiel.trabajofinalgrado.toolbar.FuncionToolbar;

public class Contacto extends FuncionToolbar {

    private FrameLayout btnEmail, btnLinkedin, btnGithub, btnTelefono;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentLayout(R.layout.activity_contacto);

        btnEmail = findViewById(R.id.card_email);
        btnLinkedin = findViewById(R.id.card_linkedin);
        btnGithub = findViewById(R.id.card_github);
        btnTelefono = findViewById(R.id.card_telefono);

        funcionbotones();

    }

    private void funcionbotones() {


        btnEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:"));
                intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"victor.alavi94@gmail.com"});
                intent.putExtra(Intent.EXTRA_SUBJECT, "Consulta");
                intent.putExtra(Intent.EXTRA_TEXT, "Hola Victor. Estaba utilizando la aplicación móvil que has desarrollado y me gustaría ponerme en contacto con usted.");
                try {
                    startActivity(Intent.createChooser(intent, "Enviar email con..."));
                } catch (android.content.ActivityNotFoundException ex) {
                    Toast.makeText(Contacto.this, "No se encontró ninguna app para enviar e-mails.", Toast.LENGTH_SHORT).show();
                }

            }
        });

        btnLinkedin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri web = Uri.parse("https://www.linkedin.com/in/victor-alameda-villalba");
                Intent webIntent = new Intent(Intent.ACTION_VIEW, web);
                try {
                    startActivity(Intent.createChooser(webIntent, "Abrir enlace con:"));
                } catch (android.content.ActivityNotFoundException ex) {
                    Toast.makeText(Contacto.this, "No se encontró ninguna app para abrir este enlace.", Toast.LENGTH_SHORT).show();
                }
            }
        });


        btnGithub.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Uri web = Uri.parse("https://www.github.com/VictorAlameda");
                Intent webIntent = new Intent(Intent.ACTION_VIEW, web);

                try {
                    startActivity(Intent.createChooser(webIntent, "Abrir enlace con:"));
                } catch (android.content.ActivityNotFoundException ex) {
                    Toast.makeText(Contacto.this, "No se encontró ninguna app para abrir este enlace.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnTelefono.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String telefono = "123456789";
                Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + telefono));

                try {
                    startActivity(Intent.createChooser(dialIntent, "Abrir teléfono con:"));
                } catch (android.content.ActivityNotFoundException ex) {
                    Toast.makeText(Contacto.this, "No se encontró ninguna app para realizar llamadas.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}