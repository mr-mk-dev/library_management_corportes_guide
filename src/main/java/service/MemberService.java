package service;

import dao.BorrowDAO;
import dao.MemberDAO;
import exception.InvalidInputException;
import exception.MemberNotFoundException;
import model.Member;
import util.InputValidator;

import java.sql.SQLException;
import java.util.List;

public class MemberService {

    private final MemberDAO memberDAO;
    private final BorrowDAO borrowDAO;

    public MemberService() {
        this.memberDAO = new MemberDAO();
        this.borrowDAO = new BorrowDAO();
    }

    public void addMember(String name, String email, String phone)
            throws InvalidInputException, SQLException {

        if (!InputValidator.isNonEmpty(name)) {
            throw new InvalidInputException("Member name cannot be empty.");
        }

        if (!InputValidator.isNonEmpty(email)) {
            throw new InvalidInputException("Email cannot be empty.");
        }
        if (!InputValidator.isValidEmail(email)) {
            throw new InvalidInputException("Invalid email format: " + email);
        }

        if (phone != null && !phone.trim().isEmpty()) {
            if (!InputValidator.isValidPhone(phone)) {
                throw new InvalidInputException("Invalid phone number format: " + phone);
            }
        }

        if (memberDAO.getMemberByEmail(email) != null) {
            throw new InvalidInputException("A member with email '" + email + "' already exists.");
        }

        Member member = new Member();
        member.setName(name);
        member.setEmail(email);
        member.setPhone(phone);

        memberDAO.addMember(member);
    }

    public List<Member> getAllMembers() throws SQLException {
        return memberDAO.getAllMembers();
    }

    public Member getMemberById(int memberId) throws MemberNotFoundException, SQLException {
        Member member = memberDAO.getMemberById(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Member with ID " + memberId + " not found.");
        }
        return member;
    }

    public List<Member> searchMembers(String keyword) throws InvalidInputException, SQLException {
        if (!InputValidator.isNonEmpty(keyword)) {
            throw new InvalidInputException("Search keyword cannot be empty.");
        }
        return memberDAO.searchMembers(keyword);
    }

    public void updateMember(int memberId, String name, String email, String phone)
            throws MemberNotFoundException, InvalidInputException, SQLException {

        Member existingMember = memberDAO.getMemberById(memberId);
        if (existingMember == null) {
            throw new MemberNotFoundException("Member with ID " + memberId + " not found.");
        }

        if (!InputValidator.isNonEmpty(name)) {
            throw new InvalidInputException("Member name cannot be empty.");
        }

        if (!InputValidator.isNonEmpty(email)) {
            throw new InvalidInputException("Email cannot be empty.");
        }
        if (!InputValidator.isValidEmail(email)) {
            throw new InvalidInputException("Invalid email format: " + email);
        }

        if (phone != null && !phone.trim().isEmpty()) {
            if (!InputValidator.isValidPhone(phone)) {
                throw new InvalidInputException("Invalid phone number format: " + phone);
            }
        }

        if (!email.equals(existingMember.getEmail())) {
            Member emailMember = memberDAO.getMemberByEmail(email);
            if (emailMember != null) {
                throw new InvalidInputException(
                        "A member with email '" + email + "' already exists.");
            }
        }

        existingMember.setName(name);
        existingMember.setEmail(email);
        existingMember.setPhone(phone);

        memberDAO.updateMember(existingMember);
    }

    public void deleteMember(int memberId)
            throws MemberNotFoundException, InvalidInputException, SQLException {

        Member member = memberDAO.getMemberById(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Member with ID " + memberId + " not found.");
        }

        if (borrowDAO.hasActiveBorrows(memberId)) {
            throw new InvalidInputException(
                    "Cannot delete member '" + member.getName()
                            + "' because they have active borrow records.");
        }

        memberDAO.deleteMember(memberId);
    }

    public int getTotalMembers() throws SQLException {
        return memberDAO.getTotalMemberCount();
    }
}
