package dev.elapsed.tcg.database.data;

import dev.elapsed.tcg.database.data.fields.price.PriceField;
import dev.elapsed.tcg.database.data.fields.product.CardExtendedInfo;
import dev.elapsed.tcg.database.data.fields.product.PresaleInfo;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter @Setter
public class TCGProduct {

    private int productId, groupId, categoryId, imageCount;
    private String name, cleanName, imageUrl, url, modifiedOn;

    private PresaleInfo presaleInfo;
    private List<CardExtendedInfo> extendedInfo;

    // SubTypeName / Price Info
    private Map<String, CardPriceInfo> prices = new HashMap<>();

    public void registerSubType(String subtype, PriceField field) {

        CardPriceInfo priceInfo = new CardPriceInfo();
        priceInfo.setProductId(field.productId());
        priceInfo.setLowPrice(field.lowPrice());
        priceInfo.setMidPrice(field.midPrice());
        priceInfo.setHighPrice(field.highPrice());
        priceInfo.setMarketPrice(field.marketPrice());
        priceInfo.setDirectLowPrice(field.directLowPrice());

        this.prices.put(subtype, priceInfo);
    }

    public String toString() {
        return "TCGProduct{" +
                "productId=" + productId +
                ", groupId=" + groupId +
                ", categoryId=" + categoryId +
                ", imageCount=" + imageCount +
                ", name='" + name + '\'' +
                ", cleanName='" + cleanName + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", url='" + url + '\'' +
                ", modifiedOn='" + modifiedOn + '\'' +
                ", presaleInfo='" + presaleInfo + '\'' +
                ", extendedInfo=" + extendedInfo +
                ", prices=" + prices +
                '}';
    }

}
