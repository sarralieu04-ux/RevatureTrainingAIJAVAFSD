function display<T>(value : T) {
    return value;
}

const res1 = display(1);
// console.log(`res1: ${res1}`)
// console.log(`res1 type: ${typeof res1}`)

const res2 = display("2");
// console.log(`res2: ${res2}`)
// console.log(`res2 type: ${typeof res2}`)

const res3 = display(true);
// console.log(`res3: ${res3}`)
// console.log(`res3 type: ${typeof res3}`)

function getFirst<T>(items : T[]) : T | undefined {
    return items[0];
}

// console.log(`${getFirst([1, 2, 3])}`)
// console.log(`${getFirst(["Z", "Y", "X"])}`)
// console.log(`${getFirst([false, true, true])}`)
// console.log(`${getFirst([])}`)

function combine<A, B>(first : A, second : B) : [A, B] {
    return [first, second];
}

const student = combine<string, number>("StudentID", 420);
const employee = combine<number, string>(69, "Test");
// console.log(student);
// console.log(employee);

function getLength<T>(array : T[]) : number {
    return array.length;
}

console.log(`${getLength([4,6,2,7,8,0])}`);