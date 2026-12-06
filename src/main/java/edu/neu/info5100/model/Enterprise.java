package edu.neu.info5100.model;

public class Enterprise {
    private final int id;
    private String name;
    private final EnterpriseType type;

    public Enterprise(int id, String name, EnterpriseType type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public EnterpriseType getType() { return type; }

    @Override
    public String toString() { return name; }
}
