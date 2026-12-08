package model;

public class Student {
    private int id;
    private String name;
    private String groupName;
    private int course;
    private String email;

    public Student(int id, String name, String groupName, int course, String email) {
        this.id = id;
        this.name = name;
        this.groupName = groupName;
        this.course = course;
        this.email = email;
    }

    public Student(String name, String groupName, int course, String email) {
        this(0, name, groupName, course, email);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getGroupName() { return groupName; }
    public int getCourse() { return course; }
    public String getEmail() { return email; }

    public void setId(int id) { this.id = id; }
}
