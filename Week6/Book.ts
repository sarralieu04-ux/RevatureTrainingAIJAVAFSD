class Book {
  title: string;
  author: string;

  constructor(title: string, author: string) {
    this.title = title;
    this.author = author; //simple book class with variables title and author
  }

  getInfo(): string { //simple method that returns title and author printed
    return `${this.title} by ${this.author}`;
  }
}

const myBook = new Book("TypeScript Basics", "Asha");
console.log(`1. ${myBook.getInfo()}`);
