package ru.tsj.client;

public final class Session {
    private Session() {}

    public static String baseUrl = "http://localhost:8080";
    public static String username;
    public static String password;

    public static boolean isAuthed() {
        return username != null && password != null;
    }

    public static void clear() {
        username = null;
        password = null;
    }
}
