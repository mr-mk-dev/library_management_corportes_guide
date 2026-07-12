package model;

import java.sql.Date;

public class BorrowRecord {

    private int recordId;
    private int bookId;
    private int memberId;
    private Date borrowDate;
    private Date dueDate;
    private Date returnDate;
    private double fineAmount;
    private String status;
    private String bookTitle;
    private String memberName;

    public BorrowRecord() {
    }

    public BorrowRecord(int bookId, int memberId, Date borrowDate,
                        Date dueDate, String status) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.status = status;
    }

    public BorrowRecord(int recordId, int bookId, int memberId, Date borrowDate,
                        Date dueDate, Date returnDate, double fineAmount, String status) {
        this.recordId = recordId;
        this.bookId = bookId;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
        this.status = status;
    }

    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    public Date getBorrowDate() { return borrowDate; }
    public void setBorrowDate(Date borrowDate) { this.borrowDate = borrowDate; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public Date getReturnDate() { return returnDate; }
    public void setReturnDate(Date returnDate) { this.returnDate = returnDate; }

    public double getFineAmount() { return fineAmount; }
    public void setFineAmount(double fineAmount) { this.fineAmount = fineAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    @Override
    public String toString() {
        return String.format(
            "BorrowRecord[ID=%d | Book=%s(ID:%d) | Member=%s(ID:%d) | Borrowed=%s | Due=%s | Returned=%s | Fine=%.2f | Status=%s]",
            recordId,
            bookTitle != null ? bookTitle : "?", bookId,
            memberName != null ? memberName : "?", memberId,
            borrowDate != null ? borrowDate.toString() : "N/A",
            dueDate != null ? dueDate.toString() : "N/A",
            returnDate != null ? returnDate.toString() : "Not returned",
            fineAmount,
            status != null ? status : "N/A"
        );
    }
}
