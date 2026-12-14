package com.example.demo.model.vehicle;

import com.example.demo.model.Project;
import com.example.demo.model.Supplier;
import com.example.demo.model.WeighingDetail;
import com.example.demo.model.WeighingTransaction;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long vehicleId;

    private String plateNumber;

    private String vehicleCode;


    @ManyToOne
    @JoinColumn(name = "vehicle_type_id", nullable = true)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private VehicleType vehicleType;

    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    private boolean active = true;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private Owner owner;

    @OneToMany(mappedBy = "vehicle",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH, CascadeType.DETACH})
    private List<WeighingDetail> transactions = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;

}
