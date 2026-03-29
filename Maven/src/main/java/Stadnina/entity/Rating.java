package Stadnina.entity;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "rating")
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private int id;

    @Column(nullable = false)
    private int score;

    @ManyToOne
    @JoinColumn(name = "horse_id", nullable = false)
    private Horse horse;

    private LocalDate date;

    @Column(nullable = false)
    private String description;

    public Rating() {}

    public Rating(int value, Horse horse, String description) {
        this.score = value;
        this.horse = horse;
        this.description = description;
        this.date = LocalDate.now();
    }

    public int getId() {
        return id;
    }

    public int getScore() {
        return score;
    }

    public Horse getHorse() {
        return horse;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public void setValue(int value) {
        this.score = value;
    }

    public void setHorse(Horse horse) {
        this.horse = horse;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
