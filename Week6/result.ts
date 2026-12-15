class Result {
    private _score: number = 0;

    set score(value: number) {
        if (value < 0 || value > 100) {
            console.log(`4. Invalid score: ${value}`);
            return;
        }
        this._score = value;
    }

    get grade(): string {
        if (this._score >= 90) return "A";
        if (this._score >= 75) return "B";
        if (this._score >= 50) return "C";
        return "F";
    }
}

const result = new Result();
result.score = 120;
result.score = 82;
console.log(`4. Grade: ${result.grade}`);