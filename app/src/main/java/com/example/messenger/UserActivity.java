package com.example.messenger;

import static com.example.messenger.UserStaticInfo.POSITION;
import static com.example.messenger.UserStaticInfo.users;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class UserActivity extends AppCompatActivity {

    User activeUser;
    EditText NameTextView, StateTextView;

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
    }

    // Показываем данные пользователя в полях ввода
    private void setUserInfo() {
        NameTextView.setText(activeUser.getName());
        StateTextView.setText(activeUser.getState());
    }

    public void Back(View view) {
        finish();
    }

    public void Save(View view) {
        // изменяем параметры пользователя
        activeUser.setName(NameTextView.getText().toString());
        activeUser.setState(StateTextView.getText().toString());
        // обновляем список
        MainActivity.UpdateList();
        // закрываем активность
        finish();
    }
}