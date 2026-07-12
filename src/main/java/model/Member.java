package model;

import java.sql.Date;
import java.sql.Timestamp;

public class Member {

    private int memberId;
    private String name;
    private String email;
    private String phone;
    private Date membershipDate;
    private Timestamp createdAt;

    public Member() {
    }

    public Member(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public Member(int memberId, String name, String email, String phone,
                  Date membershipDate, Timestamp createdAt) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.membershipDate = membershipDate;
        this.createdAt = createdAt;
    }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Date getMembershipDate() { return membershipDate; }
    public void setMembershipDate(Date membershipDate) { this.membershipDate = membershipDate; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return String.format(
            "Member[ID=%d | Name='%s' | Email='%s' | Phone='%s' | Membership=%s | Created=%s]",
            memberId, name, email, phone,
            membershipDate != null ? membershipDate.toString() : "N/A",
            createdAt != null ? createdAt.toString() : "N/A"
        );
    }
}
