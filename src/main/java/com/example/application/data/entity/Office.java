package com.example.application.data.entity;
import com.example.application.data.AbstractEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.*;


@Entity
public class Office extends AbstractEntity { // AbstractEntity tulee Vaadin-pohjan mukana

    @NotNull
    @Size(min = 2, max = 10)
    private String roomNumber;

    @NotNull
    @Min(1)
    @Max(10)
    private Integer floor;

    @Positive
    private Double squareMeters;

    private boolean hasWindow;

    @NotBlank
    private String buildingName;

    @OneToOne(mappedBy = "office")
    private Teacher teacher;

    // Getterit ja setterit

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public Integer getFloor() {
        return floor;
    }

    public void setFloor(Integer floor) {
        this.floor = floor;
    }

    public Double getSquareMeters() {
        return squareMeters;
    }

    public void setSquareMeters(Double squareMeters) {
        this.squareMeters = squareMeters;
    }

    public boolean isHasWindow() {
        return hasWindow;
    }

    public void setHasWindow(boolean hasWindow) {
        this.hasWindow = hasWindow;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }
}