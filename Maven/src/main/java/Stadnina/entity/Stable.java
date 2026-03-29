package Stadnina.entity;

import Stadnina.util.CsvColumn;
import Stadnina.util.NotEmpty;

import javax.persistence.*;
import java.io.Serial;
import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;


@Entity
@Table(name = "stable")
public class Stable implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @CsvColumn(name = "id")
    private Long id;

    @NotEmpty
    @CsvColumn(name = "StableName")
    private String stableName;

    @NotEmpty
    @CsvColumn(name = "MaxCapacity")
    private int maxCapacity;

    @OneToMany(mappedBy = "stable", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private final List<Horse> horseList = new ArrayList<>();

    public Stable() {}

    public Stable(String stableName, int maxCapacity) {
        this.stableName = stableName;
        this.maxCapacity = maxCapacity;
    }


    public Long getId() { return id; }
    public void setId(Long id) {
        this.id = id;
    }
    public String getStableName() { return stableName; }
    public void setStableName(String stableName) { this.stableName = stableName; }
    public int getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }
    public List<Horse> getHorseList() { return horseList; }



    public void addHorse(Horse horse) {
        horse.setStable(this);
        horseList.add(horse);
    }

    public void removeHorse(Horse horse) {
        horseList.remove(horse);
        horse.setStable(null);
    }

    public void setHorseList(List<Horse> horseList) {
        this.horseList.clear();
    }
}