package com.example.application.views.courses;

import com.example.application.data.entity.Course;
import com.example.application.data.repository.CourseRepository;
import com.example.application.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import com.vaadin.flow.theme.lumo.LumoUtility.Margin;
import jakarta.annotation.security.PermitAll;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Kurssit")
@Route(value="courses", layout= MainLayout.class)
@Menu(order = 2, icon = LineAwesomeIconUrl.BOOK_SOLID)
@PermitAll
public class CourseView extends VerticalLayout {

    private final CourseRepository courseRepository;
    private Grid<Course> grid = new Grid<>(Course.class, false);

    public CourseView(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
        setSizeFull();

        // Tyylitelty yläpalkki (Lumo Utility)
        HorizontalLayout toolbar = new HorizontalLayout();
        toolbar.addClassNames(LumoUtility.Padding.MEDIUM, LumoUtility.Background.CONTRAST_5);
        toolbar.setWidthFull();

        // Tyylitelty nappi (3 eri tapaa)
        Button addCourseButton = new Button("Lisää uusi kurssi");
        addCourseButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY); // 1. Teema
        addCourseButton.addClassName("my-save-button");              // 2. Luokka
        addCourseButton.getStyle().set("cursor", "pointer");         // 3. Suora tyyli

        toolbar.add(addCourseButton);

        configureGrid();
        add(toolbar, grid);
        updateList();
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addColumn(Course::getCourseName).setHeader("Nimi");
        grid.addColumn(Course::getCourseCode).setHeader("Koodi");

        // Näytetään opettaja jos se on olemassa
        grid.addColumn(c -> c.getTeacher() != null ? c.getTeacher().getLastName() : "-")
                .setHeader("Opettaja");

        // TÄMÄ EI ENÄÄ KAADU, kunhan vaihdoit FetchType.EAGER
        grid.addColumn(c -> c.getStudents().size()).setHeader("Oppilaita");
    }

    private void updateList() {
        grid.setItems(courseRepository.findAll());
    }
}
