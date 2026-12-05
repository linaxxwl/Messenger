package com.example.messenger;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {

    // ключ параметра позиция
    public final static String POSITION = "position";
    //ключ списка данных для входа
    public final static String USERS_SIGN_IN_INFO = "UsersSignInInfo";
    //ключ списка профилей пользователей
    public final static String USERS_PROFILE_INFO = "UsersProfileInfo";
    //ключ пароля
    public final static String PASSWORD = "password";
    // ключ параметра login
    public final static String LOGIN = "login";
    //ключ id профиля
    public final static String PROFILE_ID = "profileId";
    //ключ имени пользователя
    public final static String NAME = "name";
    //ключ возраста пользователя
    public final static String AGE = "age";
    //ключ статуса пользователя
    public final static String STATE = "state";
    //профиля вошедшего пользователя
    public static String profileId;
    //ключ списка сообщений
    public final static String MESSAGES = "Messages";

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