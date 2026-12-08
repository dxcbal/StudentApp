package com.studentapp.application.usecase;

import com.studentapp.application.observer.StudentObserver;
import com.studentapp.application.sort.SortStrategy;
import com.studentapp.domain.entity.Student;
import com.studentapp.domain.exception.DomainException;
import com.studentapp.domain.repository.StudentRepository;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;

// Бизнес-логика работы со студентами.
// Работает через интерфейс StudentRepository и хранит копию данных в коллекциях.
// Методы вызываются из фоновых потоков и из потока GUI, поэтому доступ к коллекциям — synchronized.
public class StudentService implements StudentUseCase {

    private final StudentRepository repository;
    private final Executor uiExecutor; // куда отправлять оповещения (в Swing — поток GUI)

    private final List<Student> students = new ArrayList<>();      // все студенты по порядку
    private final Map<Integer, Student> byId = new HashMap<>();    // быстрый поиск по id
    private final Set<String> groups = new HashSet<>();            // уникальные группы
    private final List<StudentObserver> observers = new CopyOnWriteArrayList<>(); // потокобезопасный список

    public StudentService(StudentRepository repository, Executor uiExecutor) {
        this.repository = repository;
        this.uiExecutor = uiExecutor;
    }

    // ---------- Сценарии (use cases) ----------
    @Override
    public void reload() throws Exception {
        List<Student> list = repository.findAll();
        setAll(list);
    }

    @Override
    public Student add(Student s) throws Exception {
        s.validate();
        checkEmailUnique(s);
        repository.insert(s);
        synchronized (this) {
            students.add(s);
            byId.put(s.getId(), s);
            addGroup(s);
        }
        notifyChanged();
        notifyStatus("Добавлен: " + s.getName());
        return s;
    }

    @Override
    public Student edit(Student s) throws Exception {
        if (findById(s.getId()) == null) {
            throw new DomainException("Студент не найден");
        }
        s.validate();
        checkEmailUnique(s);
        repository.update(s);
        reload(); // берём свежие данные из БД (в т.ч. сумму оплат)
        notifyStatus("Изменён: " + s.getName());
        return s;
    }

    @Override
    public void delete(int id) throws Exception {
        Student s = findById(id);
        repository.delete(id);
        synchronized (this) {
            Iterator<Student> it = students.iterator();
            while (it.hasNext()) {
                if (it.next().getId() == id) {
                    it.remove();
                    break;
                }
            }
            byId.remove(id);
            rebuildGroups();
        }
        notifyChanged();
        notifyStatus("Удалён: " + (s != null ? s.getName() : "id " + id));
    }

    @Override
    public int promoteGroup(String groupName) throws Exception {
        if (groupName == null || groupName.isBlank()) {
            throw new DomainException("Выберите группу в фильтре");
        }
        int count;
        try {
            count = repository.promoteGroup(groupName);
        } finally {
            reload(); // и при успехе, и при откате показываем реальное состояние БД
        }
        notifyStatus("Группа " + groupName + " переведена на следующий курс (" + count + " студ.)");
        return count;
    }

    private void checkEmailUnique(Student s) throws DomainException {
        if (s.getEmail() != null && !s.getEmail().isEmpty() && emailExists(s.getEmail(), s.getId())) {
            throw new DomainException("Такой email уже есть");
        }
    }

    // ---------- Observer ----------
    @Override
    public void addObserver(StudentObserver observer) {
        observers.add(observer);
    }

    private void notifyChanged() {
        uiExecutor.execute(() -> {
            for (StudentObserver o : observers) {
                o.onStudentsChanged();
            }
        });
    }

    @Override
    public void notifyStatus(String message) {
        uiExecutor.execute(() -> {
            for (StudentObserver o : observers) {
                o.onStatus(message);
            }
        });
    }

    // ---------- Работа с коллекциями ----------
    private void setAll(List<Student> list) {
        synchronized (this) {
            students.clear();
            byId.clear();
            groups.clear();
            for (Student s : list) {
                students.add(s);
                byId.put(s.getId(), s);
                addGroup(s);
            }
        }
        notifyChanged();
    }

    @Override
    public synchronized Student findById(int id) {
        return byId.get(id);
    }

    private synchronized boolean emailExists(String email, int exceptId) {
        for (Student s : students) {
            if (s.getId() != exceptId && s.getEmail() != null
                    && s.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    // Поиск по ФИО/email, фильтр по группе и сортировка выбранной стратегией
    @Override
    public synchronized List<Student> search(String query, String group, SortStrategy sortStrategy) {
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Student> result = new ArrayList<>();
        for (Student s : students) {
            boolean matchText = q.isEmpty()
                    || s.getName().toLowerCase().contains(q)
                    || (s.getEmail() != null && s.getEmail().toLowerCase().contains(q));
            boolean matchGroup = group == null || group.equals(s.getGroupName());
            if (matchText && matchGroup) {
                result.add(s);
            }
        }
        if (sortStrategy != null) {
            sortStrategy.sort(result);
        }
        return result;
    }

    @Override
    public synchronized List<Student> getAll() {
        return new ArrayList<>(students);
    }

    @Override
    public synchronized Set<String> getGroups() {
        return new TreeSet<>(groups);
    }

    @Override
    public synchronized Map<String, Integer> getCountByGroup() {
        Map<String, Integer> counts = new TreeMap<>();
        for (Student s : students) {
            String g = s.getGroupName() == null || s.getGroupName().isEmpty() ? "без группы" : s.getGroupName();
            counts.put(g, counts.getOrDefault(g, 0) + 1);
        }
        return counts;
    }

    @Override
    public synchronized Map<Integer, Integer> getCountByCourse() {
        Map<Integer, Integer> counts = new TreeMap<>();
        for (Student s : students) {
            counts.put(s.getCourse(), counts.getOrDefault(s.getCourse(), 0) + 1);
        }
        return counts;
    }

    @Override
    public synchronized double getPaidTotal() {
        double sum = 0;
        for (Student s : students) {
            sum += s.getPaidTotal();
        }
        return sum;
    }

    @Override
    public synchronized int size() {
        return students.size();
    }

    private void addGroup(Student s) {
        if (s.getGroupName() != null && !s.getGroupName().isEmpty()) {
            groups.add(s.getGroupName());
        }
    }

    private void rebuildGroups() {
        groups.clear();
        for (Student s : students) {
            addGroup(s);
        }
    }
}
