package dev.elapsed.tcg.database.data;

import lombok.Data;

@Data
public class CardPriceInfo {

    private int productId;
    private double lowPrice, midPrice, highPrice, marketPrice, directLowPrice;


    public String toString() {
        return "CardPriceInfo{" +
                "productId=" + productId +
                ", lowPrice=" + lowPrice +
                ", midPrice=" + midPrice +
                ", highPrice=" + highPrice +
                ", marketPrice=" + marketPrice +
                ", directLowPrice=" + directLowPrice +
                '}';
    }
}
