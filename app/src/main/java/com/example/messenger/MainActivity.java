package com.example.messenger;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // ListView
    ListView listView;
    // список пользователей
    List<User> users = new ArrayList<>();
    // контекст
    Context context;
    LayoutInflater layoutInflater;
    // адаптер для отображения
    UserListAdapter userListAdapter;

    // Панель профиля пользователя
    FrameLayout UserPanel;
    TextView NameTextView, StateTextView, AgeTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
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
        // наполняем список пользователями
        AddUsersInList();
        // инициализируем адаптер
        userListAdapter = new UserListAdapter();
        // устанавливаем адаптер
        listView.setAdapter(userListAdapter);
    }

    /** Наполнение списка данными */
    private void AddUsersInList() {
        users.add(new User("Анна Соколова", "Работаю над проектом", 21, 1));
        users.add(new User("Мария Лебедева", "Скоро вернусь", 20, 2));
        users.add(new User("Екатерина Иванова", "Не беспокоить", 22, 0));
        users.add(new User("Дарья Кузнецова", "Всем привет!", 19, 1));
        users.add(new User("Иван Петров", "На паре", 23, 0));
        users.add(new User("Ольга Смирнова", "Гуляю с собакой", 24, 2));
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
    private void InitPanel(User item) {
        NameTextView.setText(item.getName());
        StateTextView.setText(item.getState());
        AgeTextView.setText(String.valueOf(item.getAge()));
    }

    /** Системная кнопка "назад": сначала закрываем панель пользователя */
    @Override
    public void onBackPressed() {
        if (UserPanel.getVisibility() == View.VISIBLE)
            UserVisibility(false);
        else
            super.onBackPressed();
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
                InitPanel(getItem(position));
                UserVisibility(true);
            });

            return currentView;
        }
    }
}