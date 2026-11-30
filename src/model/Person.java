package model;
 
/** Base class for any person known to the system. */
public abstract class Person {
    private final int id;
    private final String name;
 
    protected Person(int id, String name) {
        this.id = id;
        this.name = name;
    }
 
    public int getId() {
        return id;
    }
 
    public String getName() {
        return name;
    }
}
