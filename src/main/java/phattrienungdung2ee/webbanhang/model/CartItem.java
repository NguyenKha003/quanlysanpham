package phattrienungdung2ee.webbanhang.model;

import lombok.Data;
import java.io.Serializable;

@Data
public class CartItem implements Serializable {
    private Integer productId;
    private String productName;
    private Long price;
    private String image;
    private int quantity;

    public long getSubtotal() {
        return price * quantity;
    }
}
