abstract class Vehicle {
    constructor(public name: string) {}

    abstract wheels(): number;

    info(): string {
        return `${this.name} has ${this.wheels()} wheels`;
    }
}

class Car extends Vehicle {
    wheels(): number {
        return 4;
    }
}

class Bike extends Vehicle {
    wheels(): number {
        return 2;
    }
}

const vehicles: Vehicle[] = [new Car("Swift"), new Bike("Pulsar")];
for (const v of vehicles) {
    console.log(`7. ${v.info()}`);
}