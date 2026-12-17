class Laptop {
  constructor(public brand: string, private price: number) {}

  priceAfterDiscount(percent: number): number {
    const discountAmount = (this.price * percent) / 100;
    return this.price - discountAmount;
  }
}

const dellLaptop = new Laptop("Dell", 50000);
const discountedPrice = dellLaptop.priceAfterDiscount(10);

console.log(`3. ${dellLaptop.brand} after 10% discount: ${discountedPrice}`);
