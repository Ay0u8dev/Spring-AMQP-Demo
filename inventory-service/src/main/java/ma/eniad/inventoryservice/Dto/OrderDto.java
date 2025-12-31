package ma.eniad.inventoryservice.Dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderDto implements Serializable {
    private int id;
    private int productId;
    private String customerUsername;
    private double price;

    @Override
    public String toString() {
        return "Order id : " + id + " Product id : " + productId + " Customer username : " + customerUsername + " Price : " + price;
    }
}