package com.campus.model;

import java.io.Serializable;
import java.util.Objects;

public class ClubMemberId implements Serializable {

    private Long clubId;
    private String usn;

    public ClubMemberId() {
    }

    public ClubMemberId(Long clubId, String usn) {
        this.clubId = clubId;
        this.usn = usn;
    }

    public Long getClubId() {
        return clubId;
    }

    public void setClubId(Long clubId) {
        this.clubId = clubId;
    }

    public String getUsn() {
        return usn;
    }

    public void setUsn(String usn) {
        this.usn = usn;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ClubMemberId that)) {
            return false;
        }
        return Objects.equals(clubId, that.clubId)
                && Objects.equals(usn, that.usn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(clubId, usn);
    }
}
