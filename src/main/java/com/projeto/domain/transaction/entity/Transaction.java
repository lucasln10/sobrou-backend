package com.projeto.domain.transaction.entity;

import com.projeto.domain.extract.entity.Extract;
import com.projeto.domain.user.entity.User;
import io.hypersistence.utils.hibernate.id.Tsid;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(
        name = "tb_transactions",
        indexes = {
                @Index(name = "idx_tx_user_date", columnList = "user_id, date"),
                @Index(name = "idx_tx_user_extract", columnList = "user_id, extract_id"),
                @Index(name = "idx_tx_user_extract_date", columnList = "user_id, extract_id, date")
        }
)
public class Transaction {

    @Id
    @Tsid
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String localTransfer;

    private LocalDate date;

    private LocalDate startDate;

    private LocalDate endDate;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "extract_id")
    private Extract extract;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "method_transfer")
    private String methodTransfer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(name = "category")
    private String category;

    public Transaction() {
    }

    public Transaction(Long id, String localTransfer, LocalDate date, LocalDate startDate, LocalDate endDate, BigDecimal amount, Extract extract, User user, Instant createdAt, String methodTransfer, TransactionType type, String category) {
        this.id = id;
        this.localTransfer = localTransfer;
        this.date = date;
        this.startDate = startDate;
        this.endDate = endDate;
        this.amount = amount;
        this.extract = extract;
        this.user = user;
        this.createdAt = createdAt;
        this.methodTransfer = methodTransfer;
        this.type = type;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLocalTransfer() {
        return localTransfer;
    }

    public void setLocalTransfer(String localTransfer) {
        this.localTransfer = localTransfer;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Extract getExtract() {
        return extract;
    }

    public void setExtract(Extract extract) {
        this.extract = extract;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getMethodTransfer() {
        return methodTransfer;
    }

    public void setMethodTransfer(String methodTransfer) {
        this.methodTransfer = methodTransfer;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
