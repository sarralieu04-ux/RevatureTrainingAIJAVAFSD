class LibraryMember {
  readonly memberId: string;
  private borrowedCount = 0;

  constructor(memberId: string) {
    this.memberId = memberId;
  }

  borrow(): void {
    if (this.borrowedCount >= 3) {
      console.log("2. Limit reached: you can borrow only 3 books");
      return;
    }
    this.borrowedCount++;
  }

  getBorrowedCount(): number {
    return this.borrowedCount;
  }
}

const member = new LibraryMember("M-101");

member.borrow();
member.borrow();
member.borrow();
member.borrow(); // This line will trigger the limit message

console.log(`2. ${member.memberId} has borrowed ${member.getBorrowedCount()}`);


// member.memberId = "M-102";
// This will cause an error because MemberID is a read only property

// console.log(member.borrowedCount);
// This will cause an error because borrowed count is private
