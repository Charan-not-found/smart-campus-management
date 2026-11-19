package com.campus.model;

import java.io.Serializable;
import java.util.Objects;

public class ClassroomId implements Serializable {

    private String roomNumber;
    private String buildingName;
    private Integer floorNumber;

    public ClassroomId() {
    }

    public ClassroomId(String roomNumber, String buildingName, Integer floorNumber) {
        this.roomNumber = roomNumber;
        this.buildingName = buildingName;
        this.floorNumber = floorNumber;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public Integer getFloorNumber() {
        return floorNumber;
    }

    public void setFloorNumber(Integer floorNumber) {
        this.floorNumber = floorNumber;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ClassroomId that)) {
            return false;
        }
        return Objects.equals(roomNumber, that.roomNumber)
                && Objects.equals(buildingName, that.buildingName)
                && Objects.equals(floorNumber, that.floorNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomNumber, buildingName, floorNumber);
    }
}
