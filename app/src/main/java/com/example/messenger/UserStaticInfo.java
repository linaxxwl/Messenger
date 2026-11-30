package com.example.messenger;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {

    // ключ параметра позиция
    public final static String POSITION = "position";

    // список пользователей
    public static List<User> users = new ArrayList<>();

    public UserStaticInfo() {
        if (users.size() == 0)
            AddUsersInList();
    }

    // Наполнение списка данными
    private void AddUsersInList() {
        users.add(new User("Анна Соколова", "Работаю над проектом", 21, 1));
        users.add(new User("Мария Лебедева", "Скоро вернусь", 20, 2));
        users.add(new User("Екатерина Иванова", "Не беспокоить", 22, 0));
        users.add(new User("Дарья Кузнецова", "Всем привет!", 19, 1));
        users.add(new User("Иван Петров", "На паре", 23, 0));
        users.add(new User("Ольга Смирнова", "Гуляю с собакой", 24, 2));
    }
}