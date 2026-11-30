package com.example.messenger;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Init();
    }

    private void Init() {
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
    private void AddUsersInList() {
        users.add(new User("Анна Соколова", "Работаю над проектом"));
        users.add(new User("Мария Лебедева", "Скоро вернусь"));
        users.add(new User("Екатерина Иванова", "Не беспокоить"));
        users.add(new User("Дарья Кузнецова", "Всем привет!"));
        users.add(new User("Иван Петров", "На паре"));
        users.add(new User("Ольга Смирнова", "Гуляю с собакой"));
    }

    private class UserListAdapter extends BaseAdapter {
        // возвращает длину списка пользователей
        @Override
        public int getCount() {
            return users.size();
        }

        // Возвращает объект из списка пользователей
        @Override
        public User getItem(int position) {
            return users.get(position);
        }

        // Возвращает позицию объекта в списке пользователей
        @Override
        public long getItemId(int position) {
            return position;
        }
        // отображаемый элемент списка
        @SuppressLint("ViewHolder")
        @Override
        public View getView(final int position, View currentView, ViewGroup parent) {
            // пользователь из списка
            User currentUser = getItem(position);
            // наполняем view разметкой item_user
            currentView = layoutInflater.inflate(R.layout.item_user, parent, false);

            // получаем текстовые поля
            TextView nameView = currentView.findViewById(R.id.NameTextView);
            TextView stateView = currentView.findViewById(R.id.StateTextView);

            // устанавливаем текст
            nameView.setText(currentUser.getName());
            stateView.setText(currentUser.getState());

            return currentView;
        }
    }
}