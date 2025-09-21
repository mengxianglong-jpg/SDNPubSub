package edu.bupt.wangfu.info.device;

import lombok.Data;
import org.python.antlr.ast.Str;

import java.util.HashSet;
import java.util.Set;

@Data
public class Table {
    //流表项
    private Set<Flow> entries = new HashSet<>();
    //表名
    private String table_name;
    //父级流表
    private Table parent_table;
    //父级流表名
    private String parent_name;

    private Set<String> allChildTables = new HashSet<>();

    public Table(String name){
        this.table_name = name;
    }
    public Table(String name, String parent_name){
        this.table_name = name;
        this.parent_name = parent_name;
    }
}
