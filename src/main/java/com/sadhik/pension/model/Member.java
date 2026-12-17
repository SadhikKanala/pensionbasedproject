package com.sadhik.pension.model;
import jakarta.persistence.*;
import com.sadhik.pension.auth.Account;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "members")
public class Member {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Account owner;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false)
    private LocalDate birthDate;
    @Column(nullable = false)
    private int yearsOfService;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monthlySalary;
    protected Member() {} // JPA uses this constructor.
    public Member(Account owner, String name, LocalDate birthDate, int yearsOfService, BigDecimal monthlySalary) {
        this.owner = owner;
        this.name = name; this.birthDate = birthDate;
        this.yearsOfService = yearsOfService; this.monthlySalary = monthlySalary;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public LocalDate getBirthDate() { return birthDate; }
    public int getYearsOfService() { return yearsOfService; }
    public BigDecimal getMonthlySalary() { return monthlySalary; }
}
