// my DOM elements
const taskInput = document.getElementById("task-input");
const addBtn = document.getElementById("add-btn");
const taskList = document.getElementById("task-list");
const messageBox = document.getElementById("message-box");


let tasks = []; //array to store the takss
 
//function to display event messages
function showMessage(text, type) {
  messageBox.textContent = text;
  messageBox.className = `message ${type}`;
}

//function to render/display all tasks in the DOM
function displayTasks() {
  // Clear current list before re-rendering
  taskList.innerHTML = "";

  tasks.forEach((task, index) => {
    const li = document.createElement("li");
    if (task.completed) {
      li.classList.add("completed");
    }

    // Task text span (click to toggle complete)
    const span = document.createElement("span");
    span.textContent = task.text;
    span.addEventListener("click", () => toggleComplete(index));

    // Delete button
    const deleteBtn = document.createElement("button");
    deleteBtn.textContent = "Delete";
    deleteBtn.className = "delete-btn";
    deleteBtn.addEventListener("click", () => deleteTask(index));

    li.appendChild(span);
    li.appendChild(deleteBtn);
    taskList.appendChild(li);
  });
}

//function to add a new task with validation
function addTask() {
  const taskText = taskInput.value.trim();

  // dont allow empty strings to become tasks
  if (taskText === "") {
    showMessage("Error: Task cannot be empty!", "error");
    return;
  }

  // dont allow tasks longer than 25 characters
  if (taskText.length > 25) {
    showMessage(`Error: Max 25 chars allowed (Current: ${taskText.length}).`, "error");
    return;
  }

  // Add task object to array
  tasks.push({
    text: taskText,
    completed: false
  });

  // Clear input field
  taskInput.value = "";

  // Update UI and show message
  displayTasks();
  showMessage("Task added successfully!", "success");
}

//function to mark a task as completed/incomplete
function toggleComplete(index) {
  tasks[index].completed = !tasks[index].completed;
  displayTasks();

  const status = tasks[index].completed ? "completed" : "incomplete";
  showMessage(`Task marked as ${status}.`, "info");
}

// function to delete a task
function deleteTask(index) {
  tasks.splice(index, 1);
  displayTasks();
  showMessage("Task deleted!", "error");
}

// Event Listeners
addBtn.addEventListener("click", addTask);

// Allow pressing "Enter" key to add a task
taskInput.addEventListener("keypress", (event) => {
  if (event.key === "Enter") {
    addTask();
  }
});
