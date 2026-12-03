package br.com.bkd.apiprinterapp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(nullable = false, updatable = false)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "printer_id")
    private Printer printer;
    @Column(nullable = false, length = 255)
    private String description;
    @Column(name = "model_url", length = 500)
    private String modelUrl;
    @Column(name = "weight_grams", precision = 10, scale = 2)
    private BigDecimal weightGrams;
    @Column(name = "print_time_minutes")
    private Integer printTimeMinutes;
    @Column(name = "material_cost", precision = 12, scale = 2)
    private BigDecimal materialCost;
    @Column(name = "energy_cost", precision = 12, scale = 2)
    private BigDecimal energyCost;
    @Column(name = "printer_cost", precision = 12, scale = 2)
    private BigDecimal printerCost;
    @Column(precision = 12, scale = 2)
    private BigDecimal subtotal;

    public OrderItem() {
    }

    public boolean isQuoted() {
        return subtotal != null;
    }

    public UUID getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public Printer getPrinter() {
        return printer;
    }

    public void setPrinter(Printer printer) {
        this.printer = printer;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getModelUrl() {
        return modelUrl;
    }

    public void setModelUrl(String modelUrl) {
        this.modelUrl = modelUrl;
    }

    public BigDecimal getWeightGrams() {
        return weightGrams;
    }

    public void setWeightGrams(BigDecimal weightGrams) {
        this.weightGrams = weightGrams;
    }

    public Integer getPrintTimeMinutes() {
        return printTimeMinutes;
    }

    public void setPrintTimeMinutes(Integer printTimeMinutes) {
        this.printTimeMinutes = printTimeMinutes;
    }

    public BigDecimal getMaterialCost() {
        return materialCost;
    }

    public void setMaterialCost(BigDecimal materialCost) {
        this.materialCost = materialCost;
    }

    public BigDecimal getEnergyCost() {
        return energyCost;
    }

    public void setEnergyCost(BigDecimal energyCost) {
        this.energyCost = energyCost;
    }

    public BigDecimal getPrinterCost() {
        return printerCost;
    }

    public void setPrinterCost(BigDecimal printerCost) {
        this.printerCost = printerCost;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
