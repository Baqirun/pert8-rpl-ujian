package com.gunadarma.rpl.models;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class ProdukModels {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nama;
    private Double harga;
    private Integer stok;
}