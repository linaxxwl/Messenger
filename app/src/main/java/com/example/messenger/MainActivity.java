package com.example.messenger;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import androidx.activity.OnBackPressedCallback;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import static com.example.messenger.UserStaticInfo.POSITION;
import static com.example.messenger.UserStaticInfo.users;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // ListView
    ListView listView;

    // контекст
    Context context;
    LayoutInflater layoutInflater;
    // адаптер для отображения
    static UserListAdapter userListAdapter;

    // Панель профиля пользователя
    static FrameLayout UserPanel;
    static TextView NameTextView, StateTextView, AgeTextView;

    // позиция выбранного пользователя
    int positionActiveUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        new UserStaticInfo();
        Init();
    }

    private void Init() {
        // инициализируем UserPanel и её поля
        UserPanel = findViewById(R.id.userPanel);
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);
        // получаем ListView
        listView = findViewById(R.id.listView);
        // инициализируем контекст
        context = this;
        // инициализируем LayoutInflater
        layoutInflater = LayoutInflater.from(context);
        // инициализируем адаптер
        userListAdapter = new UserListAdapter();
        // устанавливаем адаптер
        listView.setAdapter(userListAdapter);

        // системная кнопка/жест назад: сначала закрываем панель пользователя
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (UserPanel.getVisibility() == View.VISIBLE) {
                    UserVisibility(false);
                } else {
                    // панель закрыта: отключаем обработчик и закрываем экран как обычно
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    /** Кнопка "назад" на панели пользователя */
    public void BackToList(View view) {
        UserVisibility(false);
    }

    /**
     * Отображение/скрытие панели
     * @param visible true - показать, false - скрыть
     */
    private void UserVisibility(boolean visible) {
        if (visible)
            UserPanel.setVisibility(View.VISIBLE);
        else
            UserPanel.setVisibility(View.GONE);
    }

    /**
     * Инициализация информации на панели
     * @param item пользователь, по которому кликнули
     */
    private static void InitPanel(User item) {
        NameTextView.setText(item.getName());
        StateTextView.setText(item.getState());
        AgeTextView.setText(String.valueOf(item.getAge()));
    }

    public static void UpdateListAndUserPanel(User user) {
        userListAdapter.notifyDataSetChanged();
        InitPanel(user);
    }

    /** Кнопка "редактировать" на панели пользователя */
    public void EditUser(View view) {
        GoToUserProfile(positionActiveUser);
    }

    // Открытие UserActivity
    public void GoToUserProfile(int position) {
        // намерение открытия UserActivity
        Intent intent = new Intent(context, UserActivity.class);
        // передаём в активность позицию элемента списка
        intent.putExtra(POSITION, position);
        startActivity(intent);
    }
    // Кнопка "Написать" на панели пользователя
    public void OpenChat(View view) {
        Intent intent = new Intent(context, ChatActivity.class);
        // передаем позицию выбранного контакта
        intent.putExtra(POSITION, positionActiveUser);
        startActivity(intent);
    }

    private class UserListAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return users.size();
        }

        @Override
        public User getItem(int position) {
            return users.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @SuppressLint("ViewHolder")
        @Override
        public View getView(final int position, View currentView, ViewGroup parent) {
            User currentUser = getItem(position);
            currentView = layoutInflater.inflate(R.layout.item_user, parent, false);

            TextView nameView = currentView.findViewById(R.id.NameTextView);
            TextView stateView = currentView.findViewById(R.id.StateTextView);

            nameView.setText(currentUser.getName());
            stateView.setText(currentUser.getState());

            // получаем StateRound из currentView (разметка item_user)
            FrameLayout StateRound = currentView.findViewById(R.id.StateRound);
            // установка отображения статуса сигнала
            switch (currentUser.getStateSignal()) {
                case 0:
                    StateRound.setBackgroundResource(R.drawable.back_offline);
                    break;
                case 1:
                    StateRound.setBackgroundResource(R.drawable.back_online);
                    break;
                case 2:
                    StateRound.setBackgroundResource(R.drawable.back_departed);
                    break;
            }

            // назначаем событие при клике на элемент списка
            currentView.setOnClickListener((view) -> {
                positionActiveUser = position;
                InitPanel(getItem(position));
                UserVisibility(true);
            });
            return currentView;
        }
    }
}