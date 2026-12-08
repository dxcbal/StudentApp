package com.studentapp.application.observer;

// Observer: экраны подписываются на изменения данных и обновляются сами
public interface StudentObserver {
    void onStudentsChanged();

    default void onStatus(String message) {
    }
}
