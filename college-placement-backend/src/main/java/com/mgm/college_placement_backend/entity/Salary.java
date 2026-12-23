package com.mgm.college_placement_backend.entity;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//@Embeddable means that this class does not create its own table. Its fields are stored inside the table of the entity that uses it.
@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class Salary {

    private Double min;

    private Double max;

    private String currency = "INR";
}

