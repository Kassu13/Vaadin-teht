package com.example.application.data;

//package com.example.koulu.data;

import com.example.application.data.entity.Course;
import com.example.application.data.entity.Office;
import com.example.application.data.entity.Student;
import com.example.application.data.entity.Teacher;
import com.example.application.data.repository.CourseRepository;
import com.example.application.data.repository.OfficeRepository;
import com.example.application.data.repository.StudentRepository;
import com.example.application.data.repository.TeacherRepository;
import com.example.application.data.entity.*;
import com.example.application.data.repository.*;
import com.vaadin.flow.spring.annotation.SpringComponent;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.*;

@SpringComponent
public class DataGenerator {

    @Bean
    public CommandLineRunner loadData(
            TeacherRepository teacherRepository,
            CourseRepository courseRepository,
            StudentRepository studentRepository,
            OfficeRepository officeRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (teacherRepository.count() > 0) return; // Älä luo tupladataa

            Random r = new Random();

            // 1. Luodaan 10 opettajaa ja heille 1:1 Työhuoneet
            List<Teacher> teachers = new ArrayList<>();
            for (int i = 1; i <= 10; i++) {
                Office office = new Office();
                office.setRoomNumber("A" + (100 + i));
                office.setFloor(i % 3 + 1);
                office.setBuildingName(i < 6 ? "Päärakennus" : "Teknologiakylä");
                office.setSquareMeters(15.0 + i);
                office.setHasWindow(i % 2 == 0);

                Teacher teacher = new Teacher();
                teacher.setFirstName("Opettaja " + i);
                teacher.setLastName("Sukunimi " + i);
                teacher.setEmail("ope" + i + "@koulu.fi");
                teacher.setHireDate(LocalDate.now().minusYears(r.nextInt(10)).minusMonths(r.nextInt(12)));
                teacher.setPhoneNumber("040 123456" + i);

                // Asetetaan 1:1 suhde molemmin päin
                teacher.setOffice(office);
                // office.setTeacher(teacher); // Jos lisäsit tämän metodin Office-luokkaan

                teachers.add(teacherRepository.save(teacher));
            }

            // 2. Luodaan 10 kurssia (1:N suhde opettajiin)
            List<Course> courses = new ArrayList<>();
            String[] courseNames = {"Java-perusteet", "Web-kehitys", "Tietokannat", "UI-suunnittelu", "Matematiikka 1",
                    "Projektinhallinta", "Pilvipalvelut", "Mobiiliohjelmointi", "Tietoturva", "Testaus"};

            for (int i = 0; i < 10; i++) {
                Course course = new Course();
                course.setCourseName(courseNames[i]);
                course.setCourseCode("KURS-" + (1000 + i));
                course.setCredits(r.nextInt(5) + 1);
                course.setStartDate(LocalDate.now().plusMonths(r.nextInt(6)));
                course.setDescription("Tämä on kuvaus kurssille " + courseNames[i]);

                // Liitetään satunnainen opettaja (1:N)
                course.setTeacher(teachers.get(r.nextInt(teachers.size())));
                courses.add(courseRepository.save(course));
            }

            // DataGenerator.java (opiskelija-osion kohdalla)
            for (int i = 1; i <= 10; i++) {
                Student student = new Student();
                student.setFirstName("Oppilas " + i);
                student.setLastName("Testaaja " + i);
                student.setStudentEmail("student" + i + "@edu.koulu.fi");
                student.setDateOfBirth(LocalDate.of(2000 + r.nextInt(5), 1, 1).plusDays(i * 10));
                student.setEnrollmentYear(2020 + r.nextInt(4));

                // Valitaan 2-3 kurssia listalta
                Set<Course> studentCourses = new HashSet<>();
                studentCourses.add(courses.get(r.nextInt(5)));
                studentCourses.add(courses.get(5 + r.nextInt(5)));

                // TÄRKEÄÄ: Asetetaan kurssit opiskelijalle
                student.setCourses(studentCourses);

                // Tallennetaan opiskelija
                studentRepository.save(student);
            }

            // 4. Luodaan käyttäjätunnukset (Admin, Super, User)
            if (userRepository.count() == 0) {
                // Admin: admin / admin123
                User admin = new User();
                admin.setUsername("admin");
                admin.setName("Admin Käyttäjä");
                admin.setHashedPassword(passwordEncoder.encode("admin123"));
                admin.setRoles(Set.of(Role.ADMIN));
                userRepository.save(admin);

                // User: user / user123
                User user = new User();
                user.setUsername("user");
                user.setName("Peruskäyttäjä");
                user.setHashedPassword(passwordEncoder.encode("user123"));
                user.setRoles(Set.of(Role.USER));
                userRepository.save(user);

                // Super: super / super123
                User superUser = new User();
                superUser.setUsername("super");
                superUser.setName("Superkäyttäjä");
                superUser.setHashedPassword(passwordEncoder.encode("super123"));
                superUser.setRoles(Set.of(Role.SUPER, Role.USER));
                userRepository.save(superUser);

                System.out.println("Käyttäjätunnukset luotu!");
            }

            System.out.println("Seed data luotu onnistuneesti!");
        };
    }
}
