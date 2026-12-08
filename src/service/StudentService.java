package service;

import model.Student;
import strategy.SortStrategy;

import java.util.*;

// Хранит студентов в коллекциях и оповещает подписчиков об изменениях
public class StudentService {

    private final List<Student> students = new ArrayList<>();      // все студенты по порядку
    private final Map<Integer, Student> byId = new HashMap<>();    // быстрый поиск по id
    private final Set<String> groups = new HashSet<>();            // уникальные группы
    private final List<StudentObserver> observers = new ArrayList<>();

    // ---------- Observer ----------
    public void addObserver(StudentObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(StudentObserver observer) {
        observers.remove(observer);
    }

    private void notifyChanged() {
        for (StudentObserver o : observers) {
            o.onStudentsChanged();
        }
    }

    public void notifyStatus(String message) {
        for (StudentObserver o : observers) {
            o.onStatus(message);
        }
    }

    // ---------- Работа с коллекциями ----------
    public void setAll(List<Student> list) {
        students.clear();
        byId.clear();
        groups.clear();
        for (Student s : list) {
            students.add(s);
            byId.put(s.getId(), s);
            addGroup(s);
        }
        notifyChanged();
    }

    public void add(Student s) {
        students.add(s);
        byId.put(s.getId(), s);
        addGroup(s);
        notifyChanged();
    }

    public void update(Student updated) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == updated.getId()) {
                students.set(i, updated);
                break;
            }
        }
        byId.put(updated.getId(), updated);
        rebuildGroups();
        notifyChanged();
    }

    public void remove(int id) {
        Iterator<Student> it = students.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
                break;
            }
        }
        byId.remove(id);
        rebuildGroups();
        notifyChanged();
    }

    public Student findById(int id) {
        return byId.get(id);
    }

    public boolean emailExists(String email, int exceptId) {
        for (Student s : students) {
            if (s.getId() != exceptId && s.getEmail() != null
                    && s.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    // Поиск по ФИО/email, фильтр по группе и сортировка выбранной стратегией
    public List<Student> search(String query, String group, SortStrategy sortStrategy) {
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

    public List<Student> getAll() {
        return new ArrayList<>(students);
    }

    public Set<String> getGroups() {
        return new TreeSet<>(groups);
    }

    public Map<String, Integer> getCountByGroup() {
        Map<String, Integer> counts = new TreeMap<>();
        for (Student s : students) {
            String g = s.getGroupName() == null || s.getGroupName().isEmpty() ? "без группы" : s.getGroupName();
            counts.put(g, counts.getOrDefault(g, 0) + 1);
        }
        return counts;
    }

    public Map<Integer, Integer> getCountByCourse() {
        Map<Integer, Integer> counts = new TreeMap<>();
        for (Student s : students) {
            counts.put(s.getCourse(), counts.getOrDefault(s.getCourse(), 0) + 1);
        }
        return counts;
    }

    public int size() {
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
