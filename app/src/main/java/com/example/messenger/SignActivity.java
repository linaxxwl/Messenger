package com.example.messenger;

import static com.example.messenger.Transform.StringNoNull;
import static com.example.messenger.Transform.Vibrate;
import static com.example.messenger.UserStaticInfo.AGE;
import static com.example.messenger.UserStaticInfo.NAME;
import static com.example.messenger.UserStaticInfo.PASSWORD;
import static com.example.messenger.UserStaticInfo.PROFILE_ID;
import static com.example.messenger.UserStaticInfo.STATE;
import static com.example.messenger.UserStaticInfo.USERS_PROFILE_INFO;
import static com.example.messenger.UserStaticInfo.USERS_SIGN_IN_INFO;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import static com.example.messenger.Transform.APP_PREFERENCES;
import static com.example.messenger.Transform.SaveUser;
import static com.example.messenger.UserStaticInfo.LOGIN;
import android.content.Intent;

import android.content.Context;
import android.content.SharedPreferences;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TabHost;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SignActivity extends AppCompatActivity {

    // поля вкладки "Вход"
    private EditText LoginTextView, PasswordTextView;
    // поля вкладки "Регистрация"
    private EditText NewLoginTextView, NewPasswordTextView, NewAgeTextView,
            NewNameTextView, NewStateTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign);
        Init();
        CheckSignInInfo();
    }
    private void Init() {
        // вкладки
        TabHost tabHost = findViewById(R.id.tabHost);
        // обязательный вызов перед добавлением вкладок
        tabHost.setup();

        // вкладка "Вход"
        TabHost.TabSpec tabSpec = tabHost.newTabSpec("tag1");
        tabSpec.setContent(R.id.tabSignIn);
        tabSpec.setIndicator(getResources().getString(R.string.signIn));
        tabHost.addTab(tabSpec);

        // вкладка "Регистрация"
        tabSpec = tabHost.newTabSpec("tag2");
        tabSpec.setContent(R.id.tabSignUp);
        tabSpec.setIndicator(getResources().getString(R.string.signUp));
        tabHost.addTab(tabSpec);

        // устанавливаем первую вкладку активной
        tabHost.setCurrentTab(0);

        // цвет вкладки
        for (int i = 0; i < tabHost.getTabWidget().getChildCount(); i++) {
            View tab = tabHost.getTabWidget().getChildAt(i);
            tab.setBackgroundResource(R.drawable.tab_selector);
            TextView title = tab.findViewById(android.R.id.title);
            title.setTextColor(getResources().getColor(R.color.colorTextDark, getTheme()));
        }

        //поля
        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);
        NewLoginTextView = findViewById(R.id.NewLoginTextView);
        NewPasswordTextView = findViewById(R.id.NewPasswordTextView);
        NewAgeTextView = findViewById(R.id.NewAgeTextView);
        NewNameTextView = findViewById(R.id.NewNameTextView);
        NewStateTextView = findViewById(R.id.NewStateTextView);
    }

    // Подставляет сохраненные данные и, если они есть, сразу входит
    private void CheckSignInInfo() {
        SharedPreferences sp = getSharedPreferences(APP_PREFERENCES, Context.MODE_PRIVATE);
        String login = sp.getString(LOGIN, "");
        String password = sp.getString(PASSWORD, "");
        LoginTextView.setText(login);
        PasswordTextView.setText(password);
        // автоматический вход, только если данные уже сохранены
        if (StringNoNull(login) && StringNoNull(password)) {
            SignIn();
        }
    }
    //Кнопка "Войти"
    // Кнопка "Войти"
    public void SignIn(View view) {
        SignIn();
    }

    // Сам вход, параметр View не нужен
    public void SignIn() {
        // проверяем, что поля не пустые
        if (EditTextNoNullWithAnimation(PasswordTextView) & EditTextNoNullWithAnimation(LoginTextView)) {
            FirebaseDatabase database = FirebaseDatabase.getInstance();
            DatabaseReference myRef = database.getReference(USERS_SIGN_IN_INFO);
            // однократно читаем данные
            myRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    String login = getLogin();
                    Object value = dataSnapshot.child(login).child(PASSWORD).getValue();
                    if (value != null) {
                        if (value.toString().equals(getPassword())) {
                            goNext(dataSnapshot.child(login).child(PROFILE_ID).getValue().toString(), login, getPassword());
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
    // Кнопка "Зарегистрироваться"
    public void SignUp(View view) {
        // getNewAge по умолчанию = 0, поэтому возраст можно не проверять
        if (EditTextNoNullWithAnimation(NewLoginTextView)
                & EditTextNoNullWithAnimation(NewPasswordTextView)
                & EditTextNoNullWithAnimation(NewNameTextView)
                & EditTextNoNullWithAnimation(NewStateTextView)) {

            FirebaseDatabase database1 = FirebaseDatabase.getInstance();
            // ссылка на узел именно этого логина
            DatabaseReference myRef = database1.getReference(USERS_SIGN_IN_INFO).child(getNewLogin());
            myRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    // если у логина нет пароля, значит, такого пользователя еще нет
                    if (!dataSnapshot.child(PASSWORD).exists()) {
                        FirebaseDatabase database = FirebaseDatabase.getInstance();
                        // id для профиля пользователя формирует сам Firebase
                        String id = database.getReference(USERS_PROFILE_INFO).push().getKey();
                        String login = getNewLogin();

                        // добавляем данные для входа
                        database.getReference(USERS_SIGN_IN_INFO).child(login).child(PASSWORD).setValue(getNewPassword());
                        database.getReference(USERS_SIGN_IN_INFO).child(login).child(PROFILE_ID).setValue(id);

                        // добавляем профиль пользователя
                        database.getReference(USERS_PROFILE_INFO).child(id).child(AGE).setValue(getNewAge());
                        database.getReference(USERS_PROFILE_INFO).child(id).child(NAME).setValue(getNewName());
                        database.getReference(USERS_PROFILE_INFO).child(id).child(STATE).setValue(getNewState());

                        goNext(id, login, getNewPassword());
                    } else {
                        // такой логин уже занят
                        Toast.makeText(SignActivity.this,
                                getResources().getText(R.string.UserExistMessage),
                                Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                }
            });
        } else {
            Vibrate(SignActivity.this);
            Toast.makeText(SignActivity.this,
                    getResources().getText(R.string.NullParametersMessage),
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Успешный вход/регистрация: сохраняем пользователя и переходим дальше
    private void goNext(String profileId, String login, String password) {
        SaveUser(getSharedPreferences(APP_PREFERENCES, Context.MODE_PRIVATE), login, password);
        UserStaticInfo.profileId = profileId;
        // переходим к LoadedUserDataActivity
        Intent intent = new Intent(this, LoadedUserDataActivity.class);
        startActivity(intent);
        // закрываем окно входа, чтобы пользователь не мог вернуться кнопкой «назад»
        finish();
    }

    //Неверный логин или пароль
    private void CantSignIn() {
        Toast.makeText(SignActivity.this,
                getResources().getText(R.string.CantSignInMessage),
                Toast.LENGTH_SHORT).show();
    }

    // значения полей входа
    private String getPassword() {
        return PasswordTextView.getText().toString();
    }

    private String getLogin() {
        return LoginTextView.getText().toString();
    }

    // Проверяет поле на пустоту. Возвращает true, если в поле что-то есть
    private boolean EditTextNoNullWithAnimation(EditText animationTextView) {
        boolean NoNullText = StringNoNull(animationTextView.getText().toString());
        Animation animation = AnimationUtils.loadAnimation(
                SignActivity.this, R.anim.error_edit);
        if (!NoNullText)
            animationTextView.startAnimation(animation);
        return NoNullText;
    }

    // значения полей регистрации
    private String getNewLogin() {
        return NewLoginTextView.getText().toString();
    }

    private String getNewPassword() {
        return NewPasswordTextView.getText().toString();
    }

    private int getNewAge() {
        // если введено не число, вернется 0
        return Transform.parseIntOrDefault(NewAgeTextView.getText().toString(), 0);
    }

    private String getNewName() {
        return NewNameTextView.getText().toString();
    }

    private String getNewState() {
        return NewStateTextView.getText().toString();
    }
}