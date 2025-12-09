package ginf.atelierjdbcjavafx.model;

public class Formation {
    private String id;
    private String name;

    public Formation(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // getters / setters
    public String getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return name; // pour afficher le "name" dans la ComboBox
    }
}

