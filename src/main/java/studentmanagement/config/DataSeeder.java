package com.example.studentmanagement.config;

import com.example.studentmanagement.entity.Admin;
import com.example.studentmanagement.entity.Attendance;
import com.example.studentmanagement.entity.AttendanceStatus;
import com.example.studentmanagement.entity.Course;
import com.example.studentmanagement.entity.Department;
import com.example.studentmanagement.entity.Fee;
import com.example.studentmanagement.entity.Marks;
import com.example.studentmanagement.entity.PaymentMode;
import com.example.studentmanagement.entity.Role;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.entity.User;
import com.example.studentmanagement.repository.AdminRepository;
import com.example.studentmanagement.repository.AttendanceRepository;
import com.example.studentmanagement.repository.CourseRepository;
import com.example.studentmanagement.repository.DepartmentRepository;
import com.example.studentmanagement.repository.FeeRepository;
import com.example.studentmanagement.repository.MarksRepository;
import com.example.studentmanagement.repository.RoleRepository;
import com.example.studentmanagement.repository.StudentRepository;
import com.example.studentmanagement.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private final boolean enabled;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final AttendanceRepository attendanceRepository;
    private final MarksRepository marksRepository;
    private final FeeRepository feeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(@Value("${app.seed.enabled:true}") boolean enabled,
                      RoleRepository roleRepository,
                      UserRepository userRepository,
                      AdminRepository adminRepository,
                      DepartmentRepository departmentRepository,
                      CourseRepository courseRepository,
                      StudentRepository studentRepository,
                      AttendanceRepository attendanceRepository,
                      MarksRepository marksRepository,
                      FeeRepository feeRepository,
                      PasswordEncoder passwordEncoder) {
        this.enabled = enabled;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.attendanceRepository = attendanceRepository;
        this.marksRepository = marksRepository;
        this.feeRepository = feeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled) {
            return;
        }

        Role role = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> {
            Role newRole = new Role();
            newRole.setName("ROLE_ADMIN");
            return roleRepository.save(newRole);
        });

        User user = userRepository.findByUsername("admin").orElseGet(() -> {
            User newUser = new User();
            newUser.setUsername("admin");
            newUser.setPassword(passwordEncoder.encode("admin123"));
            newUser.setRoles(Set.of(role));
            return userRepository.save(newUser);
        });
        if (user.getRoles().stream().noneMatch(existingRole -> "ROLE_ADMIN".equals(existingRole.getName()))) {
            user.getRoles().add(role);
            userRepository.save(user);
        }

        if (adminRepository.count() == 0) {
            Admin admin = new Admin();
            admin.setFullName("System Administrator");
            admin.setEmail("admin@example.com");
            admin.setUser(user);
            adminRepository.save(admin);
        }

        if (departmentRepository.count() > 0 || studentRepository.count() > 0) {
            return;
        }

        Department cse = department("Computer Science", "CSE", "Software engineering, algorithms, and systems.");
        Department bba = department("Business Administration", "BBA", "Management, accounting, and entrepreneurship.");
        departmentRepository.save(cse);
        departmentRepository.save(bba);

        Course java = course("Java Full Stack Development", "CSE401", 4, cse);
        Course dbms = course("Database Management Systems", "CSE302", 3, cse);
        Course analytics = course("Business Analytics", "BBA201", 3, bba);
        courseRepository.save(java);
        courseRepository.save(dbms);
        courseRepository.save(analytics);

        Student aarav = student("ADM2026001", "Aarav", "Sharma", "aarav.sharma@example.com", "9876543210", "Male", cse);
        Student meera = student("ADM2026002", "Meera", "Iyer", "meera.iyer@example.com", "9876543211", "Female", bba);
        studentRepository.save(aarav);
        studentRepository.save(meera);

        attendanceRepository.save(attendance(aarav, java, AttendanceStatus.PRESENT));
        attendanceRepository.save(attendance(aarav, dbms, AttendanceStatus.PRESENT));
        attendanceRepository.save(attendance(meera, analytics, AttendanceStatus.ABSENT));

        marksRepository.save(marks(aarav, java, "Mid Term", "86", "100"));
        marksRepository.save(marks(meera, analytics, "Mid Term", "74", "100"));

        feeRepository.save(fee(aarav, "75000", "50000", PaymentMode.UPI));
        feeRepository.save(fee(meera, "65000", "65000", PaymentMode.CARD));
    }

    private Department department(String name, String code, String description) {
        Department department = new Department();
        department.setName(name);
        department.setCode(code);
        department.setDescription(description);
        return department;
    }

    private Course course(String title, String code, int credits, Department department) {
        Course course = new Course();
        course.setTitle(title);
        course.setCode(code);
        course.setCredits(credits);
        course.setDepartment(department);
        return course;
    }

    private Student student(String admission, String first, String last, String email, String phone, String gender, Department department) {
        Student student = new Student();
        student.setAdmissionNumber(admission);
        student.setFirstName(first);
        student.setLastName(last);
        student.setEmail(email);
        student.setPhone(phone);
        student.setGender(gender);
        student.setDateOfBirth(LocalDate.of(2005, 4, 12));
        student.setEnrollmentDate(LocalDate.now());
        student.setAddress("Sample address");
        student.setDepartment(department);
        return student;
    }

    private Attendance attendance(Student student, Course course, AttendanceStatus status) {
        Attendance attendance = new Attendance();
        attendance.setStudent(student);
        attendance.setCourse(course);
        attendance.setAttendanceDate(LocalDate.now());
        attendance.setStatus(status);
        return attendance;
    }

    private Marks marks(Student student, Course course, String exam, String obtained, String max) {
        Marks marks = new Marks();
        marks.setStudent(student);
        marks.setCourse(course);
        marks.setExamName(exam);
        marks.setMarksObtained(new BigDecimal(obtained));
        marks.setMaxMarks(new BigDecimal(max));
        marks.setGrade(grade(marks.getPercentage().doubleValue()));
        return marks;
    }

    private Fee fee(Student student, String total, String paid, PaymentMode mode) {
        Fee fee = new Fee();
        fee.setStudent(student);
        fee.setTotalAmount(new BigDecimal(total));
        fee.setPaidAmount(new BigDecimal(paid));
        fee.setPaymentDate(LocalDate.now());
        fee.setPaymentMode(mode);
        fee.calculateBalance();
        return fee;
    }

    private String grade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "F";
    }
}
