class Employee {
    constructor(public name: string, public salary: number) {}

    describe(): string {
        return `${this.name} earns ₹${this.salary}`;
    }
}

class Manager extends Employee {
    constructor(name: string, salary: number, public teamSize: number) {
        super(name, salary);
    }

    override describe(): string {
        return `${super.describe()} and manages ${this.teamSize} people`;
    }
}

const emp = new Employee("Ravi", 40000);
const mgr = new Manager("Meera", 90000, 5);

console.log(`6. ${emp.describe()}`);
console.log(`6. ${mgr.describe()}`);