package service;

// Observer: экраны подписываются на изменения списка студентов
public interface StudentObserver {
    void onStudentsChanged();

    default void onStatus(String message) {
    }
}
