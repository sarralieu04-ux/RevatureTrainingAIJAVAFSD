public class Employee {
    
    
    int id;
    String name;
    double salary;
    
    static int number = 100;
    
    @Override
    public String toString() {
        System.out.println("I'm toString() in Employee class");
        return this.id + this.name + this.salary;
    }
    
    public Employee() {
        this.id = number++;
        this.name = "Alice";
        this.salary = 110000d;
    }
    
    public Employee(int id, String name, double salary) {
        this.id = number++;
        this.name = name;
        this.salary = salary;
    }
    
    
    
    
}