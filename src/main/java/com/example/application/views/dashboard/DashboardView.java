package com.example.application.views.dashboard;

import com.example.application.data.entity.Course;
import com.example.application.data.repository.CourseRepository;
import com.example.application.data.repository.StudentRepository;
import com.example.application.data.repository.TeacherRepository;
import com.example.application.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;
import com.vaadin.flow.theme.lumo.LumoUtility.Margin;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.util.List;
import java.util.stream.Collectors;

@PageTitle("Etusivu")
@Route(value = "", layout = MainLayout.class)
@Menu(order = 0, icon = LineAwesomeIconUrl.HOME_SOLID)
@AnonymousAllowed
public class DashboardView extends VerticalLayout {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;

    public DashboardView(StudentRepository studentRepository,
                         CourseRepository courseRepository,
                         TeacherRepository teacherRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;

        addClassName("dashboard-view");
        setSpacing(true);
        setPadding(true);
        setAlignItems(Alignment.STRETCH); // Levittää sisällön paremmin

        add(getStatsLayout(), getPopularCoursesCard());
    }

    private Component getStatsLayout() {
        HorizontalLayout stats = new HorizontalLayout();
        stats.setWidthFull();
        stats.setJustifyContentMode(JustifyContentMode.START);
        stats.addClassName(LumoUtility.FlexWrap.WRAP); // Rivittää kortit pienemmillä näytöillä

        stats.add(createStatCard("Opiskelijoita", studentRepository.count(), LumoUtility.TextColor.PRIMARY));
        stats.add(createStatCard("Kursseja", courseRepository.count(), LumoUtility.TextColor.SUCCESS));
        stats.add(createStatCard("Opettajia", teacherRepository.count(), LumoUtility.TextColor.TERTIARY));

        return stats;
    }

    private Component createStatCard(String label, long value, String colorClass) {
        VerticalLayout card = new VerticalLayout();
        card.setSpacing(false);
        card.setPadding(true);
        card.setWidth("250px");

        // Lisätään visuaaliset tyylit
        card.addClassNames(
                LumoUtility.Background.BASE,
                LumoUtility.Border.ALL,
                LumoUtility.BorderColor.CONTRAST_10,
                LumoUtility.BorderRadius.MEDIUM,
                LumoUtility.BoxShadow.SMALL,
                LumoUtility.Margin.SMALL
        );

        Span labelText = new Span(label);
        labelText.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY, LumoUtility.FontWeight.BOLD);

        Span valueText = new Span(String.valueOf(value));
        valueText.addClassNames(LumoUtility.FontSize.XXXLARGE, LumoUtility.FontWeight.BOLD, colorClass);

        card.add(labelText, valueText);
        return card;
    }

    private Component getPopularCoursesCard() {
        VerticalLayout card = new VerticalLayout();
        card.addClassNames(
                LumoUtility.Background.BASE,
                LumoUtility.Border.ALL,
                LumoUtility.BorderColor.CONTRAST_10,
                LumoUtility.BorderRadius.MEDIUM,
                LumoUtility.BoxShadow.SMALL,
                LumoUtility.Padding.MEDIUM,
                LumoUtility.Margin.SMALL
        );

        H3 title = new H3("Suosituimmat kurssit (Top 3)");
        title.addClassNames(LumoUtility.Margin.NONE, LumoUtility.FontSize.MEDIUM);
        card.add(title);

        // Haetaan kurssit ja järjestetään opiskelijamäärän mukaan
        List<Course> topCourses = courseRepository.findAll().stream()
                .sorted((c1, c2) -> Integer.compare(c2.getStudents().size(), c1.getStudents().size()))
                .limit(3)
                .collect(Collectors.toList());

        if (topCourses.isEmpty()) {
            card.add(new Span("Ei vielä kursseja"));
        } else {
            topCourses.forEach(course -> {
                HorizontalLayout row = new HorizontalLayout();
                row.setWidthFull();
                row.setJustifyContentMode(JustifyContentMode.BETWEEN);
                row.addClassNames(LumoUtility.Border.BOTTOM, LumoUtility.BorderColor.CONTRAST_5, LumoUtility.Padding.Vertical.SMALL);

                Span name = new Span(course.getCourseName());
                Span count = new Span(course.getStudents().size() + " opiskelijaa");
                count.getElement().getThemeList().add("badge success");

                row.add(name, count);
                card.add(row);
            });
        }

        return card;
    }
}
