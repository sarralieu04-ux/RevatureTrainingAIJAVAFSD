class IdGenerator {
    static nextId: number = 1;

    static generate(): string {
        const id = `EMP-${IdGenerator.nextId}`;
        IdGenerator.nextId++; // initializing the instance variable based off the static variable
        return id;
    }
}

console.log(`5. ${IdGenerator.generate()}`);
console.log(`5. ${IdGenerator.generate()}`);
console.log(`5. ${IdGenerator.generate()}`);