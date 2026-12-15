class Stack<T> { //basic push, pop and display functions for our stack
  private items: T[] = []; //array to stack more elements
  // private to protect the elements inside from being modified directly from outside the class

  // Add an element to the top of the stack
  push(item: T): void {
    this.items.push(item);
  }

  // Remove and return the topmost element, or undefined if empty
  pop(): T | undefined {
    return this.items.pop();
  }
  // Return all elements that are currently stored in the stack
  display(): T[] {
    return [...this.items];
  }
}

// Mock stack for numbers
const numberStack = new Stack<number>();
numberStack.push(10);
numberStack.push(20);
numberStack.push(30);

console.log("Number Stack:", numberStack.display());

// Mock string stack
const stringStack = new Stack<string>();
stringStack.push("Nissan");
stringStack.push("Toyota");
stringStack.push("Tesla");

console.log("String Stack:", stringStack.display());

// removing from the number stack
const poppedNumber = numberStack.pop();
console.log("Popped from Number Stack:", poppedNumber);
console.log("Number Stack after pop:", numberStack.display());
