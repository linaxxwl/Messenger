package com.example.messenger;

import static com.example.messenger.UserStaticInfo.POSITION;
import static com.example.messenger.UserStaticInfo.users;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class UserActivity extends AppCompatActivity {

    User activeUser;
    EditText NameTextView, StateTextView, AgeTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);
        // получаем переданную позицию
        int position = getIntent().getIntExtra(POSITION, 0);
        activeUser = users.get(position);
        Init();
        setUserInfo();
    }

    private void Init() {
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);
    }

    // Показываем данные пользователя в полях ввода
    private void setUserInfo() {
        NameTextView.setText(activeUser.getName());
        StateTextView.setText(activeUser.getState());
        AgeTextView.setText(String.valueOf(activeUser.getAge()));
    }

    public void Back(View view) {
        finish();
    }

    public void Save(View view) {
        // изменяем параметры пользователя
        activeUser.setName(NameTextView.getText().toString());
        activeUser.setState(StateTextView.getText().toString());
        // проверяем, можно ли перевести строку в число
        try {
            activeUser.setAge(Integer.parseInt(AgeTextView.getText().toString()));
        } catch (NumberFormatException e) {
            // если ввели не число, возраст остается прежним
        }
        // обновляем список и панель
        MainActivity.UpdateListAndUserPanel(activeUser);
        // закрываем активность
        finish();
    }
}