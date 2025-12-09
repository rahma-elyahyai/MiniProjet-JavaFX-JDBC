package ginf.atelierjdbcjavafx.model;

public class Student {
    private String id;
    private String name;
    private double moyenne;
    private String formationId;

    public Student(String id, String name, double moyenne, String formationId) {
        this.id = id;
        this.name = name;
        this.moyenne = moyenne;
        this.formationId = formationId;
    }
    public void setName(String name) { this.name = name; }
    public void setMoyenne(double moyenne) { this.moyenne = moyenne; }
    public void setFormationId(String formationId) { this.formationId = formationId; }

    // getters / setters
    public String getId() { return id; }
    public String getName() { return name; }
    public double getMoyenne() { return moyenne; }
    public String getFormationId() { return formationId; }
}

