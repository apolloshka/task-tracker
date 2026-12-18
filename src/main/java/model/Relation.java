package model;

import enums.RelationTypeEnum;

public class Relation {
    private int id;
    private RelationTypeEnum type;
    //TODO подумать над названиями полей
    private int mainId;
    private int subId;

    public Relation(RelationTypeEnum type, int mainId, int subId) {
        this.type = type;
        this.mainId = mainId;
        this.subId = subId;
    }

    public Relation() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public RelationTypeEnum getType() {
        return type;
    }

    public int getMainId() {
        return mainId;
    }

    public int getSubId() {
        return subId;
    }

    public void setMainId(int mainId) {
        this.mainId = mainId;
    }

    public void setSubId(int subId) {
        this.subId = subId;
    }
}
