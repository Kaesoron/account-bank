package ru.iteco.accountbank.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExternalInfo {
    Integer id;
    String info;

    public ExternalInfo(Integer id, String info) {
        this.id = id;
        this.info = info;
    }

    @Override
    public String toString() {
        return "ExternalInfo{id="+id+", info="+info+"'}\n";
    }
}
