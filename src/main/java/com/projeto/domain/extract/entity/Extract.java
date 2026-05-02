package com.projeto.domain.extract.entity;

import com.projeto.domain.user.entity.User;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "tb_extract")
public class Extract {

    @Id
    @Tsid
    @GeneratedValue
    private Long id;
    @Column(nullable = false, unique = true)
    private String name;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    @Column(nullable = false)
    private String status = ExtractStatus.PROCESSING.name();
    private String bankName;
    private LocalDate date;
    private LocalDate start;
    private LocalDate end;

    public Extract() {
    }

    public Extract(Long id, String name, User user, String status, String bankName, LocalDate date, LocalDate start, LocalDate end) {
        this.id = id;
        this.name = name;
        this.user = user;
        this.status = status;
        this.bankName = bankName;
        this.date = date;
        this.start = start;
        this.end = end;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalDate getStart() {
        return start;
    }

    public void setStart(LocalDate start) {
        this.start = start;
    }

    public LocalDate getEnd() {
        return end;
    }

    public void setEnd(LocalDate end) {
        this.end = end;
    }
}
