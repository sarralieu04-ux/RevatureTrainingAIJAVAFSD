export {};



//initalizing the default numbering 
enum Direction {
  Up,
  Down,
  Left,
  Right,
}

console.log(
  "1.",
  Direction.Up,
  Direction.Down,
  Direction.Left,
  Direction.Right
);

// setting my own numers (task 2)
enum Priority {
  Low = 1,
  Medium,
  High,
}

enum HttpStatus {
  OK = 200,
  NotFound = 404,
  ServerError = 500,
}

console.log(
  "2.",
  Priority.Low,
  Priority.Medium,
  Priority.High,
  "|",
  HttpStatus.NotFound
);

// reverse the mapping (task 3)
console.log("3.", Direction[2]);

const savedPriorityFromDb = 3;
console.log(`3. Saved value ${savedPriorityFromDb} means:`, Priority[savedPriorityFromDb]);

// utilzing the numeric enum in a fucntion (task 4)
function isUrgent(priority: Priority): boolean {
  return priority >= Priority.High;
}

console.log("4.", isUrgent(Priority.Low), isUrgent(Priority.High));



// Part B: String enums

// Task 5: A string enum
enum OrderStatus {
  Pending = "PENDING",
  Shipped = "SHIPPED",
  Delivered = "DELIVERED",
}

let status: OrderStatus = OrderStatus.Pending;
status = OrderStatus.Shipped;
console.log("5.", status);

// switch over a string enum (task 6)
function getMessage(s: OrderStatus): string {
  switch (s) {
    case OrderStatus.Pending:
      return "Your order is being prepared";
    case OrderStatus.Shipped:
      return "Your order is on the way";
    case OrderStatus.Delivered:
      return "Your order has arrived";
  }
}

console.log("6.", getMessage(OrderStatus.Shipped));

// listen the values
console.log("7.", Object.values(OrderStatus));
console.log("7.", Object.keys(Direction));

const directionNames = Object.keys(Direction).filter((key) =>
  isNaN(Number(key))
);
console.log("7.", directionNames);

// Task 8: Checking a plain string
function toOrderStatus(input: string): OrderStatus | undefined {
  const values = Object.values(OrderStatus) as string[];
  if (values.includes(input)) {
    return input as OrderStatus;
  }
  return undefined;
}

console.log("8.", toOrderStatus("DELIVERED"), toOrderStatus("LOST"));

/* THINK ABOUT IT:

I would choose an numeric enum when I have to order or rank a certain variable. 
Its also useful in circumstances where mathematical operations are needed, or reverse mapping or other built in functions.

I would choose a string enum when readability is more important. For example debugging properties or if I want to tag certain instances of an object (but not all of them). Operations cannot be done to string enums but they work better for logically seperating veriabkes and debugging.
*/