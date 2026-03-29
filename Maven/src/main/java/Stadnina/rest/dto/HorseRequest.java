package Stadnina.rest.dto;

import Stadnina.HorseCondition;
import Stadnina.entity.Horse;

public class HorseRequest {
    public String name;
    public String breed;
    public Horse.HorseType type;
    public Horse.HorseStatus status;
    public int age;
    public double price;
    public double weight;
    public HorseCondition condition;
    public Long stableId;
}
