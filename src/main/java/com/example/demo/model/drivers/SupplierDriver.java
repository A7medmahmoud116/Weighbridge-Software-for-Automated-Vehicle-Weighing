package com.example.demo.model.drivers;

import com.example.demo.model.Supplier;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("SUPPLIER")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SupplierDriver extends Driver {

    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;
}