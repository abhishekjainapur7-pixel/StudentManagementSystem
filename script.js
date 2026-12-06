const API_URL = "/api/students";

const studentForm = document.getElementById("studentForm");
const studentList = document.getElementById("studentList");
const searchInput = document.getElementById("searchInput");
const totalStudents = document.getElementById("totalStudents");

let students = [];

// Load students from Java backend
async function loadStudents() {
    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Unable to load students");
        }

        students = await response.json();

        displayStudents(students);

    } catch (error) {
        studentList.innerHTML =
            '<p class="empty-message">Unable to connect to Java server.</p>';

        totalStudents.textContent = "0";
    }
}

// Display students
function displayStudents(list) {

    totalStudents.textContent = students.length;

    if (list.length === 0) {
        studentList.innerHTML =
            '<p class="empty-message">No student records found.</p>';
        return;
    }

    let table = `
        <table class="student-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Age</th>
                    <th>Course</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
    `;

    list.forEach(student => {
        table += `
            <tr>
                <td>${escapeHTML(student.id)}</td>
                <td>${escapeHTML(student.name)}</td>
                <td>${escapeHTML(student.age)}</td>
                <td>${escapeHTML(student.course)}</td>
                <td>
                    <button onclick="editStudent(${Number(student.id)})">
                        Edit
                    </button>

                    <button onclick="deleteStudent(${Number(student.id)})">
                        Delete
                    </button>
                </td>
            </tr>
        `;
    });

    table += `
            </tbody>
        </table>
    `;

    studentList.innerHTML = table;
}

// Escape text before displaying it
function escapeHTML(value) {
    return String(value).replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

// Add student
studentForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const student = {
        id: Number(document.getElementById("studentId").value),
        name: document.getElementById("studentName").value.trim(),
        age: Number(document.getElementById("studentAge").value),
        course: document.getElementById("studentCourse").value.trim()
    };

    if (
        student.id <= 0 ||
        student.age <= 0 ||
        !student.name ||
        !student.course
    ) {
        alert("Please enter valid student details.");
        return;
    }

    try {
        const response = await fetch(API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(student)
        });

        const result = await response.json();

        if (!response.ok) {
            alert(result.message || "Unable to add student.");
            return;
        }

        alert("Student added successfully!");

        studentForm.reset();
        loadStudents();

    } catch (error) {
        alert("Java server is not connected.");
    }
});

// Search students
searchInput.addEventListener("input", function() {

    const searchText = searchInput.value.toLowerCase();

    const filteredStudents = students.filter(student =>
        String(student.id).includes(searchText) ||
        student.name.toLowerCase().includes(searchText) ||
        student.course.toLowerCase().includes(searchText)
    );

    displayStudents(filteredStudents);
});

// Edit student
async function editStudent(id) {

    const student = students.find(s => Number(s.id) === id);

    if (!student) return;

    const name = prompt("Enter new name:", student.name);
    if (name === null) return;

    const age = prompt("Enter new age:", student.age);
    if (age === null) return;

    const course = prompt("Enter new course:", student.course);
    if (course === null) return;

    const updatedStudent = {
        id: id,
        name: name.trim(),
        age: Number(age),
        course: course.trim()
    };

    if (
        !updatedStudent.name ||
        updatedStudent.age <= 0 ||
        !updatedStudent.course
    ) {
        alert("Please enter valid details.");
        return;
    }

    try {
        const response = await fetch(`${API_URL}/${id}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(updatedStudent)
        });

        const result = await response.json();

        if (!response.ok) {
            alert(result.message || "Unable to update student.");
            return;
        }

        alert("Student updated successfully!");
        loadStudents();

    } catch (error) {
        alert("Java server is not connected.");
    }
}

// Delete student
async function deleteStudent(id) {

    const confirmDelete = confirm(
        "Are you sure you want to delete this student?"
    );

    if (!confirmDelete) return;

    try {
        const response = await fetch(`${API_URL}/${id}`, {
            method: "DELETE"
        });

        const result = await response.json();

        if (!response.ok) {
            alert(result.message || "Unable to delete student.");
            return;
        }

        alert("Student deleted successfully!");
        loadStudents();

    } catch (error) {
        alert("Java server is not connected.");
    }
}

// Initial loading
loadStudents();