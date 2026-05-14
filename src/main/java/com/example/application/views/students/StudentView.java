package com.example.application.views.students;

import com.example.application.data.entity.Student;
import com.example.application.data.repository.CourseRepository;
import com.example.application.data.repository.StudentRepository;
import com.example.application.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.stereotype.Component;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Opiskelijat")
@Route(value = "students", layout = MainLayout.class)
@Menu(order = 3, icon = LineAwesomeIconUrl.BOOK_READER_SOLID)
@RolesAllowed({"USER", "SUPER", "ADMIN"})
public class StudentView extends VerticalLayout {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    private Grid<Student> grid = new Grid<>(Student.class, false);
    private StudentForm form;

    public StudentView(StudentRepository studentRepository, CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;

        setSizeFull();
        configureGrid();
        configureForm();

        add(getToolbar(), getContent());
        updateList();
        closeEditor();
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addColumn(Student::getFirstName).setHeader("Etunimi");
        grid.addColumn(Student::getLastName).setHeader("Sukunimi");
        grid.addColumn(Student::getStudentEmail).setHeader("Sähköposti");

        // Näytetään kurssien määrä
        grid.addColumn(s -> s.getCourses().size()).setHeader("Kursseja");

        grid.asSingleSelect().addValueChangeListener(event -> editStudent(event.getValue()));
    }

    private void configureForm() {
        // Haetaan kaikki mahdolliset kurssit lomakkeen valintalistaa varten
        form = new StudentForm(courseRepository.findAll());
        form.addSaveListener(this::saveStudent);
        form.addDeleteListener(this::deleteStudent);
        form.addCloseListener(e -> closeEditor());
    }

    private com.vaadin.flow.component.Component getContent() {
        HorizontalLayout content = new HorizontalLayout(grid, form);
        content.setFlexGrow(2, grid);
        content.setFlexGrow(1, form);
        content.setSizeFull();
        return content;
    }

    private com.vaadin.flow.component.Component getToolbar() {
        Button addStudentButton = new Button("Lisää opiskelija");
        addStudentButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addStudentButton.addClickListener(click -> addStudent());

        var toolbar = new HorizontalLayout(addStudentButton);
        toolbar.addClassName("toolbar");
        return toolbar;
    }

    // --- Logiikkamenetelmät ---

    private void updateList() {
        grid.setItems(studentRepository.findAll());
    }

    private void addStudent() {
        grid.asSingleSelect().clear();
        editStudent(new Student());
    }

    private void editStudent(Student student) {
        if (student == null) {
            closeEditor();
        } else {
            form.setStudent(student);
            form.setVisible(true);
            addClassName("editing");
        }
    }

    private void closeEditor() {
        form.setStudent(null);
        form.setVisible(false);
        removeClassName("editing");
    }

    private void saveStudent(StudentForm.SaveEvent event) {
        studentRepository.save(event.getStudent());
        updateList();
        closeEditor();
    }

    private void deleteStudent(StudentForm.DeleteEvent event) {
        studentRepository.delete(event.getStudent());
        updateList();
        closeEditor();
    }
}

