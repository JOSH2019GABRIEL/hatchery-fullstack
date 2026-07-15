package com.yusbarix.hatchery.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Mirrors every column present on the monthly incubation sheets of the
 * original workbook template ("MAY 2026", "JUNE 2026", "JULY 2026", ...):
 * SN | NAME | EGG CODE | DATE OF INCUBATION | NUMBERS OF EGG | ENGINE NUMBER |
 * EGGS TYPE | Phone Number | FERTILE | INFERTAIL | Lockdown Date |
 * SUCCESSFULLY HATCHED | DATE HATCHED | DEPOSIT | MODE OF PAYMENT |
 * DATE BALANCE | BALANCE
 */
@Entity
@Table(name = "incubation_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IncubationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer sn;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "egg_code")
    private String eggCode;

    @Column(name = "date_of_incubation", nullable = false)
    private LocalDate dateOfIncubation;

    @Column(name = "number_of_eggs", nullable = false)
    private Integer numberOfEggs;

    @Column(name = "engine_number")
    private String engineNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "egg_type_id")
    private EggType eggType;

    @Column(name = "phone_number")
    private String phoneNumber;

    private Integer fertile;

    private Integer infertile;

    @Column(name = "lockdown_date")
    private LocalDate lockdownDate;

    @Column(name = "successfully_hatched")
    private Integer successfullyHatched;

    @Column(name = "date_hatched")
    private LocalDate dateHatched;

    @Column(precision = 12, scale = 2)
    private BigDecimal deposit;

    @Column(name = "mode_of_payment")
    private String modeOfPayment;

    @Column(name = "balance_date")
    private LocalDate balanceDate;

    @Column(precision = 12, scale = 2)
    private BigDecimal balance;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
    }

    /** Hatch rate as a percentage of number of eggs, or null when not applicable. */
    @Transient
    public Double getHatchRatePercent() {
        if (numberOfEggs == null || numberOfEggs <= 0 || successfullyHatched == null) return null;
        return (successfullyHatched * 100.0) / numberOfEggs;
    }
}
