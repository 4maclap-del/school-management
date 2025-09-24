import java.util.Scanner;

// Base User class
abstract class User {
    protected String id;
    protected String name;
    protected String password;

    public User(String id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    public boolean checkPassword(String pw) {
        return password.equals(pw);
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public abstract void showDashboard(Scanner sc, SchoolSystem system);
}

// Admin class
class Admin extends User {

    public Admin(String id, String name, String password) {
        super(id, name, password);
    }

    public void showDashboard(Scanner sc, SchoolSystem system) {
        while (true) {
            System.out.println("\nAdmin Dashboard:");
            System.out.println("1. Add Teacher");
            System.out.println("2. Add Student");
            System.out.println("3. Create Course");
            System.out.println("4. Logout");
            System.out.print("Choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            if (ch == 1) {
                if(system.teacherCount >= system.MAX_USERS){
                    System.out.println("Teacher limit reached.");
                    continue;
                }
                System.out.print("Teacher ID: ");
                String tid = sc.nextLine();
                System.out.print("Teacher Name: ");
                String tname = sc.nextLine();
                System.out.print("Password: ");
                String tpw = sc.nextLine();
                system.teachers[system.teacherCount++] = new Teacher(tid, tname, tpw);
                System.out.println("Teacher added.");


            } 
            
            else if (ch == 2) {
                if(system.studentCount >= system.MAX_USERS){
                    System.out.println("Student limit reached.");
                    continue;
                }
                System.out.print("Student ID: ");
                String sid = sc.nextLine();
                System.out.print("Student Name: ");
                String sname = sc.nextLine();
                System.out.print("Password: ");
                String spw = sc.nextLine();
                system.students[system.studentCount++] = new Student(sid, sname, spw);
                System.out.println("Student added.");
            }
            
            
            else if (ch == 3) {
                if(system.courseCount >= system.MAX_COURSES){
                    System.out.println("Course limit reached.");
                    continue;
                }
                System.out.print("Course ID: ");
                String cid = sc.nextLine();
                System.out.print("Course Name: ");
                String cname = sc.nextLine();
                system.courses[system.courseCount++] = new Course(cid, cname);
                System.out.println("Course created.");
            } 
            
            else if (ch == 4) {
                System.out.println("Logging out.");
                break;
            } 
            
            else {
                System.out.println("Invalid option.");
            }
        }
    }
}

// Teacher class
class Teacher extends User {
    public Teacher(String id, String name, String password) {
        super(id, name, password);
    }

    public void showDashboard(Scanner sc, SchoolSystem system) {
        while (true) {
            System.out.println("\nTeacher Dashboard:");
            System.out.println("1. View Courses");
            System.out.println("2. Assign Grades");
            System.out.println("3. Logout");
            System.out.print("Choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            if (ch == 1) {
                system.printCourses();
            } 
            
            else if (ch == 2) {
                System.out.print("Course ID: ");
                String cid = sc.nextLine();
                Course c = system.findCourseById(cid);
                if (c == null) {
                    System.out.println("Course not found.");
                    continue;
                }
                c.printEnrolledStudents();
                System.out.print("Student ID to grade: ");
                String sid = sc.nextLine();
                int index = c.findStudentIndexById(sid);
                if (index == -1) {
                    System.out.println("Student not enrolled.");
                    continue;
                }
                System.out.print("Enter grade: ");
                int grade = sc.nextInt();
                sc.nextLine();
                c.grades[index] = grade;
                System.out.println("Grade assigned.");
            } else if (ch == 3) {
                System.out.println("Logging out.");
                break;
            } else {
                System.out.println("Invalid option.");
            }
        }
    }
}

// Student class
class Student extends User {
    public Student(String id, String name, String password) {
        super(id, name, password);
    }

    public void showDashboard(Scanner sc, SchoolSystem system) {
        while (true) {
            System.out.println("\nStudent Dashboard:");
            System.out.println("1. Enroll in Course");
            System.out.println("2. View Grades");
            System.out.println("3. Logout");
            System.out.print("Choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            if (ch == 1) {
                system.printCourses();
                System.out.print("Enter Course ID to enroll: ");
                String cid = sc.nextLine();
                Course c = system.findCourseById(cid);
                if (c == null) {
                    System.out.println("Course not found.");
                    continue;
                }
                if (c.enrollStudent(this)) {
                    System.out.println("Enrolled successfully.");
                } else {
                    System.out.println("Course full or already enrolled.");
                }
            } else if (ch == 2) {
                boolean hasGrades = false;
                for(int i=0; i < system.courseCount; i++){
                    Course c = system.courses[i];
                    int idx = c.findStudentIndexById(this.id);
                    if(idx != -1){
                        System.out.print(c.courseName + ": ");
                        int grade = c.grades[idx];
                        if(grade == -1) {
                            System.out.println("No grade assigned.");
                        } else {
                            System.out.println(grade);
                            hasGrades = true;
                        }
                    }
                }
                if(!hasGrades) System.out.println("No grades available.");
            } else if (ch == 3) {
                System.out.println("Logging out.");
                break;
            } else {
                System.out.println("Invalid option.");
            }
        }
    }
}

// Course class
class Course {
    String courseId;
    String courseName;
    Student[] enrolledStudents;
    int[] grades;
    int maxStudents = 5;
    int enrolledCount = 0;

    public Course(String id, String name) {
        this.courseId = id;
        this.courseName = name;
        enrolledStudents = new Student[maxStudents];
        grades = new int[maxStudents];
        for(int i=0; i<maxStudents; i++) grades[i] = -1; // -1 means no grade yet
    }

    public boolean enrollStudent(Student s) {
        if(enrolledCount >= maxStudents) return false;
        for(int i=0; i<enrolledCount; i++) {
            if(enrolledStudents[i].getId().equals(s.getId())) return false; // already enrolled
        }
        enrolledStudents[enrolledCount] = s;
        grades[enrolledCount] = -1;
        enrolledCount++;
        return true;
    }

    public void printEnrolledStudents() {
        if(enrolledCount == 0) {
            System.out.println("No students enrolled.");
            return;
        }
        System.out.println("Students in " + courseName + ":");
        for(int i=0; i<enrolledCount; i++) {
            System.out.println(enrolledStudents[i].getId() + " - " + enrolledStudents[i].getName());
        }
    }

    public int findStudentIndexById(String sid) {
        for(int i=0; i<enrolledCount; i++) {
            if(enrolledStudents[i].getId().equals(sid)) return i;
        }
        return -1;
    }
}

// Main system manager
class SchoolSystem {
    final int MAX_USERS = 10;
    final int MAX_COURSES = 5;

    Admin admin;
    Teacher[] teachers = new Teacher[MAX_USERS];
    Student[] students = new Student[MAX_USERS];
    Course[] courses = new Course[MAX_COURSES];

    int teacherCount = 0;
    int studentCount = 0;
    int courseCount = 0;

    public SchoolSystem() {
        admin = new Admin("admin", "Admin", "admin");
    }

    public User login(String id, String pw) {
        if(admin.getId().equals(id) && admin.checkPassword(pw)) return admin;

        for(int i=0; i<teacherCount; i++) {
            if(teachers[i].getId().equals(id) && teachers[i].checkPassword(pw))
                return teachers[i];
        }
        for(int i=0; i<studentCount; i++) {
            if(students[i].getId().equals(id) && students[i].checkPassword(pw))
                return students[i];
        }
        return null;
    }

    public void printCourses() {
        if(courseCount == 0) {
            System.out.println("No courses available.");
            return;
        }
        for(int i=0; i<courseCount; i++) {
            System.out.println(courses[i].courseId + ": " + courses[i].courseName);
        }
    }

    public Course findCourseById(String cid) {
        for(int i=0; i<courseCount; i++) {
            if(courses[i].courseId.equals(cid)) return courses[i];
        }
        return null;
    }
}

// Main driver class
public class schl {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        SchoolSystem system = new SchoolSystem();

        System.out.println("Welcome! Login with ID and password.");

        while(true) {
            System.out.print("\nUser ID: ");
            String id = sc.nextLine();
            System.out.print("Password: ");
            String pw = sc.nextLine();

            User user = system.login(id, pw);
            if(user == null) {
                System.out.println("Invalid credentials, try again.");
            } else {
                System.out.println("Welcome, " + user.getName() + "!");
                user.showDashboard(sc, system);
            }
        }
    }
}
