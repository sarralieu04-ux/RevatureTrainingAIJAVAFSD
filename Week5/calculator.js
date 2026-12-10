function add(a, b) { return a + b; }
function sub(a, b) { return a - b; }
function mul(a, b) { return a * b; }
function div(a, b) { return a / b; }

function calculate(a, b, op) {
    return op(a, b);
}

console.log(calculate(10, 20, add));
console.log(calculate(10, 20, sub));
console.log(calculate(10, 20, mul));
console.log(calculate(10, 20, div));