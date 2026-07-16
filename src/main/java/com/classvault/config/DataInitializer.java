package com.classvault.config;

import com.classvault.entity.*;
import com.classvault.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.time.LocalDate;
import java.util.Arrays;

@Component
@ConditionalOnProperty(name = "app.data.init", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private FacultyService facultyService;

    @Autowired
    private HODService hodService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        createDefaultUsers();
        createSampleData();
    }

    private void createDefaultUsers() {
        // Create Admin User
        if (userService.findByUsername("admin").isEmpty()) {
            User adminUser = new User("admin", "admin123", UserRole.ADMIN);
            adminUser.setEnabled(true);
            User savedAdminUser = userService.saveUser(adminUser);

            Admin admin = new Admin(savedAdminUser, "System Administrator");
            adminService.saveAdmin(admin);
            System.out.println("Default admin user created: admin/admin123");
        }

        // Create HOD User
        if (userService.findByUsername("hod_cse").isEmpty()) {
            User hodUser = new User("hod_cse", "hod123", UserRole.HOD);
            hodUser.setEnabled(true);
            User savedHodUser = userService.saveUser(hodUser);

            HOD hod = new HOD(savedHodUser, "Computer Science");
            hodService.saveHOD(hod);
            System.out.println("HOD user created: hod_cse/hod123");
        }

        // Create Faculty User
        if (userService.findByUsername("faculty1").isEmpty()) {
            User facultyUser = new User("faculty1", "faculty123", UserRole.FACULTY);
            facultyUser.setEnabled(true);
            User savedFacultyUser = userService.saveUser(facultyUser);

            Faculty faculty = new Faculty(savedFacultyUser, "Dr. Smith", "Computer Science");
            faculty.setClassName("CS-A");
            faculty.setDesignation("Assistant Professor");
            facultyService.saveFaculty(faculty);
            System.out.println("Faculty user created: faculty1/faculty123");
        }

        // Create Student User
        if (userService.findByUsername("student1").isEmpty()) {
            User studentUser = new User("student1", "student123", UserRole.STUDENT);
            studentUser.setEnabled(true);
            User savedStudentUser = userService.saveUser(studentUser);

            Student student = new Student(savedStudentUser, "John Doe", "CS-A", "Computer Science");
            student.setDob(LocalDate.of(2000, 5, 15));
            student.setEmail("john.doe@college.edu");
            student.setContact("+1234567890");
            student.setYear("Third Year");
            student.setCourse("B.Tech Computer Science");
            studentService.saveStudent(student);
            System.out.println("Student user created: student1/student123");
        }

        // Create additional sample students
        createSampleStudents();
    }

    private void createSampleStudents() {
        String[] studentNames = {"Alice Johnson", "Bob Wilson", "Carol Davis", "David Brown", "Eva Miller"};
        String[] classes = {"CS-A", "CS-B", "IT-A", "IT-B"};

        for (int i = 0; i < studentNames.length; i++) {
            String username = "student" + (i + 2);
            if (userService.findByUsername(username).isEmpty()) {
                User studentUser = new User(username, "password123", UserRole.STUDENT);
                studentUser.setEnabled(true);
                User savedStudentUser = userService.saveUser(studentUser);

                Student student = new Student(
                        savedStudentUser,
                        studentNames[i],
                        classes[i % classes.length],
                        "Computer Science"
                );
                student.setDob(LocalDate.of(2000 + i, (i % 12) + 1, 15));
                student.setEmail(studentNames[i].toLowerCase().replace(" ", ".") + "@college.edu");
                student.setContact("+123456789" + i);
                student.setYear(i < 2 ? "Second Year" : "Third Year");
                student.setCourse("B.Tech Computer Science");
                studentService.saveStudent(student);

                System.out.println("Sample student created: " + username + "/password123");
            }
        }
    }

    private void createSampleData() {
        // You can add more sample data here:
        // - Sample marks
        // - Sample attendance records
        // - Sample co-curricular activities
        System.out.println("Sample data initialization completed!");
    }
}