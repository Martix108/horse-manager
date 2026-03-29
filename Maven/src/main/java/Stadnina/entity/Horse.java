package Stadnina.entity;

import Stadnina.HorseCondition;
import Stadnina.util.NotEmpty;

import javax.persistence.*;
import java.io.Serial;
import java.util.ArrayList;
import java.util.Comparator;
import java.io.Serializable;
import java.util.List;

@Entity
@Table(name = "horse")
public class Horse implements Comparable<Horse>, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotEmpty
    private String name;

    @NotEmpty
    private String breed;

    @Enumerated(EnumType.STRING)
    private HorseType type;

    @Enumerated(EnumType.STRING)
    private HorseStatus status;

    private int age;
    private double price;
    private double weight;

    @Enumerated(EnumType.STRING)
    private HorseCondition condition;

    @ManyToOne
    @JoinColumn(name = "stable_id")
    private Stable stable;

    @OneToMany(mappedBy = "horse", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Rating> ratings = new ArrayList<>();

    public List<Rating> getRatings() {
        return ratings;
    }

    public enum HorseType {
        ZIMNOKRWISTY,
        GORĄCOKRWISTY
    }

    public enum HorseStatus {
        AKTYWNY,
        W_STADNINIE
    }

    public Horse() {}

    public Horse(String name, String breed, HorseType type, HorseStatus status, int age, double price, double weight, HorseCondition condition) {
        this.name = name;
        this.breed = breed;
        this.type = type;
        this.status = status;
        this.age = age;
        this.price = price;
        this.weight = weight;
        this.condition = condition;
        this.ratings = new ArrayList<>();
    }

    public Stable getStable() {
        return stable;
    }

    public void setStable(Stable stable) {
        this.stable = stable;
    }

    public void setRatings(List<Rating> ratings) {
        this.ratings = ratings;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBreed() {
        return breed;
    }

    public HorseType getType() {
        return type;
    }

    public HorseStatus getStatus() {
        return status;
    }

    public int getAge() {
        return age;
    }

    public double getPrice() {
        return price;
    }

    public double getWeight() {
        return weight;
    }

    public HorseCondition getCondition() {
        return condition;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public void setType(HorseType type) {
        this.type = type;
    }

    public void setStatus(HorseStatus status) {
        this.status = status;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setCondition(HorseCondition condition) {
        this.condition = condition;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    @Override
    public int compareTo(Horse other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    public static final Comparator<Horse> BY_NAME = (h1, h2) -> h1.name.compareToIgnoreCase(h2.name);
    public static final Comparator<Horse> BY_BREED = (h1, h2) -> h1.breed.compareToIgnoreCase(h2.breed);
    public static final Comparator<Horse> BY_AGE = Comparator.comparingInt(h -> h.age);
}