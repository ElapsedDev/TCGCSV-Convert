package dev.elapsed.tcg.database.data;

import lombok.Data;

@Data
public class TCGGroup {

    private int groupID, categoryID;

    private String name, abbreviation, publishedOn, modifiedOn;

    private boolean isSupplemental;

    public String toString() {
        return "TCGGroup{" +
                "groupID=" + groupID +
                ", categoryID=" + categoryID +
                ", name='" + name + '\'' +
                ", abbreviation='" + abbreviation + '\'' +
                ", publishedOn='" + publishedOn + '\'' +
                ", modifiedOn='" + modifiedOn + '\'' +
                ", isSupplemental=" + isSupplemental +
                '}';
    }

}
