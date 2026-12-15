interface Payable {
    pay(amount: number): string;
}

class UpiPayment implements Payable {
    constructor(private upiId: string) {}

    pay(amount: number): string {
        return `Paid ₹${amount} using UPI (${this.upiId})`;
    }
}

class CardPayment implements Payable {
    constructor(private lastFourDigits: string) {}

    pay(amount: number): string {
        return `Paid ₹${amount} using card ending ${this.lastFourDigits}`;
    }
}

const payments: Payable[] = [
    new UpiPayment("asha@okbank"),
    new CardPayment("4321")
];

for (const payment of payments) {
    console.log(`8. ${payment.pay(500)}`);
}


// 
// Think about it writing section:
// 
/*
 * Difference between an abstract class and an interface:
 * The Implementation is quite different. An abstract class can contain both implemented 
 *    methods with real code and abstract methods without 
 *    code, as well as fields with state. An interface only defines method/property 
 *    signatures (a contract) and cannot contain real method implementations.
 * 
 *    Inheritance also has its limits: A class can extend only ONE abstract class (single 
 *    inheritance), whereas a class can implement MULTIPLE interfaces at the same 
 *    time.
 */