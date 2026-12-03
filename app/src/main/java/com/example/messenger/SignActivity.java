package com.example.messenger;

import static com.example.messenger.Transform.StringNoNull;
import static com.example.messenger.Transform.Vibrate;
import static com.example.messenger.UserStaticInfo.PASSWORD;
import static com.example.messenger.UserStaticInfo.PROFILE_ID;
import static com.example.messenger.UserStaticInfo.USERS_SIGN_IN_INFO;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SignActivity extends AppCompatActivity {

    private EditText LoginTextView, PasswordTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign);
        Init();
    }

    private void Init() {
        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);
    }

    //Кнопка "Войти"
    public void SignIn(View view) {
        // проверяем, что поля не пустые
        if (StringNoNull(getPassword()) && StringNoNull(getLogin())) {
            // получаем доступ к базе данных и к ветке с данными для входа
            FirebaseDatabase database = FirebaseDatabase.getInstance();
            DatabaseReference myRef = database.getReference(USERS_SIGN_IN_INFO);
            // однократно читаем данные
            myRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    String login = getLogin();
                    // ищем пароль введенного логина
                    Object value = dataSnapshot.child(login).child(PASSWORD).getValue();
                    if (value != null) {
                        if (value.toString().equals(getPassword())) {
                            goNext(dataSnapshot.child(login).child(PROFILE_ID).getValue().toString());
                        } else CantSignIn();
                    } else CantSignIn();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        } else {
            // поля пустые: вибрация и сообщение
            Vibrate(SignActivity.this);
            Toast.makeText(SignActivity.this,
                    getResources().getText(R.string.NullParametersMessage),
                    Toast.LENGTH_SHORT).show();
        }
    }

    //Успешный вход: запоминаем id профиля
    private void goNext(String profileId) {
        UserStaticInfo.profileId = profileId;
        // временное сообщение для проверки
        Toast.makeText(SignActivity.this, "Вход выполнен", Toast.LENGTH_SHORT).show();
    }

    //Неверный логин или пароль
    private void CantSignIn() {
        Toast.makeText(SignActivity.this,
                getResources().getText(R.string.CantSignInMessage),
                Toast.LENGTH_SHORT).show();
    }

    private String getPassword() {
        return PasswordTextView.getText().toString();
    }

    private String getLogin() {
        return LoginTextView.getText().toString();
    }
}