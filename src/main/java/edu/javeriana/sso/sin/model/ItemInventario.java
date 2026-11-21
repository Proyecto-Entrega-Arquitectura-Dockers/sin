package edu.javeriana.sso.sin.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class ItemInventario {
    @Id
    private String idBien;
    private int stock;

    protected ItemInventario() {}

    public ItemInventario(String idBien, int stock) {
        this.idBien = idBien;
        this.stock = stock;
    }

    public String getIdBien() { return idBien; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}
