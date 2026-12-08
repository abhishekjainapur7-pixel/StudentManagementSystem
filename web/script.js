const API_URL = "/api/students";

const studentForm = document.getElementById("studentForm");
const studentList = document.getElementById("studentList");
const searchInput = document.getElementById("searchInput");
const totalStudents = document.getElementById("totalStudents");
const courseCount = document.getElementById("courseCount");
const averageAge = document.getElementById("averageAge");
const recordsCount = document.getElementById("recordsCount");

const courseFilter = document.getElementById("courseFilter");
const sortSelect = document.getElementById("sortSelect");
const exportCsvBtn = document.getElementById("exportCsvBtn");

let students = [];

// Load students from Java backend
async function loadStudents() {
    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Unable to load students");
        }

        students = await response.json();

        updateDashboard();
        updateCourseFilter();
        displayStudents();

    } catch (error) {
        console.error(error);
        studentList.innerHTML =
            `<tr><td colspan="5">Unable to connect to Java server.</td></tr>`;
    }
}

// Escape HTML to safely display student information
function escapeHTML(value) {
    return String(value).replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

// Update dashboard statistics
function updateDashboard() {
    totalStudents.textContent = students.length;

    const courses = [...new Set(
        students.map(student => student.course.trim().toLowerCase())
    )];

    courseCount.textContent = courses.length;

    const totalAge = students.reduce(
        (sum, student) => sum + Number(student.age), 0
    );

    averageAge.textContent = students.length
        ? (totalAge / students.length).toFixed(1)
        : "0";
}

// Update course dropdown
function updateCourseFilter() {
    const selectedCourse = courseFilter.value;

    const courses = [...new Set(
        students.map(student => student.course.trim())
    )].sort((a, b) => a.localeCompare(b));

    courseFilter.innerHTML = '<option value="all">All Courses</option>';

    courses.forEach(course => {
        const option = document.createElement("option");
        option.value = course;
        option.textContent = course;
        courseFilter.appendChild(option);
    });

    if (courses.includes(selectedCourse)) {
        courseFilter.value = selectedCourse;
    }
}

// Search, filter and sort students
function getVisibleStudents() {
    let result = [...students];

    const searchText = searchInput.value.trim().toLowerCase();
    const selectedCourse = courseFilter.value;
    const sortValue = sortSelect.value;

    if (searchText) {
        result = result.filter(student =>
            String(student.id).toLowerCase().includes(searchText) ||
            student.name.toLowerCase().includes(searchText) ||
            student.course.toLowerCase().includes(searchText)
        );
    }

    if (selectedCourse !== "all") {
        result = result.filter(student =>
            student.course === selectedCourse
        );
    }

    switch (sortValue) {
        case "idAsc":
            result.sort((a, b) => Number(a.id) - Number(b.id));
            break;

        case "idDesc":
            result.sort((a, b) => Number(b.id) - Number(a.id));
            break;

        case "nameAsc":
            result.sort((a, b) => a.name.localeCompare(b.name));
            break;

        case "nameDesc":
            result.sort((a, b) => b.name.localeCompare(a.name));
            break;

        case "ageAsc":
            result.sort((a, b) => Number(a.age) - Number(b.age));
            break;

        case "ageDesc":
            result.sort((a, b) => Number(b.age) - Number(a.age));
            break;
    }

    return result;
}

// Display students in table
function displayStudents() {
    const visibleStudents = getVisibleStudents();

    recordsCount.textContent = visibleStudents.length;

    if (visibleStudents.length === 0) {
        studentList.innerHTML = `
            <tr>
                <td colspan="5">No student records found.</td>
            </tr>
        `;
        return;
    }

    studentList.innerHTML = visibleStudents.map(student => `
        <tr>
            <td>${escapeHTML(student.id)}</td>
            <td>${escapeHTML(student.name)}</td>
            <td>${escapeHTML(student.age)}</td>
            <td>${escapeHTML(student.course)}</td>
            <td>
                <button class="details-btn"
                    onclick="viewStudent(${Number(student.id)})">
                    View
                </button>

                <button class="edit-btn"
                    onclick="editStudent(${Number(student.id)})">
                    Edit
                </button>

                <button class="delete-btn"
                    onclick="deleteStudent(${Number(student.id)})">
                    Delete
                </button>
            </td>
        </tr>
    `).join("");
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
        !Number.isInteger(student.id) || student.id <= 0 ||
        !student.name ||
        !Number.isInteger(student.age) || student.age <= 0 ||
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

        if (!response.ok) {
            const message = await response.text();
            throw new Error(message || "Unable to add student");
        }

        alert("Student added successfully!");
        studentForm.reset();
        await loadStudents();

    } catch (error) {
        alert(error.message);
    }
});

// View student details
function viewStudent(id) {
    const student = students.find(item => Number(item.id) === id);

    if (!student) {
        alert("Student not found.");
        return;
    }

    alert(
        "STUDENT DETAILS\n\n" +
        "ID: " + student.id + "\n" +
        "Name: " + student.name + "\n" +
        "Age: " + student.age + "\n" +
        "Course: " + student.course
    );
}

// Edit student
async function editStudent(id) {
    const student = students.find(item => Number(item.id) === id);

    if (!student) {
        alert("Student not found.");
        return;
    }

    const name = prompt("Enter student name:", student.name);
    if (name === null) return;

    const ageText = prompt("Enter student age:", student.age);
    if (ageText === null) return;

    const course = prompt("Enter student course:", student.course);
    if (course === null) return;

    const updatedStudent = {
        id: Number(student.id),
        name: name.trim(),
        age: Number(ageText),
        course: course.trim()
    };

    if (
        !updatedStudent.name ||
        !Number.isInteger(updatedStudent.age) ||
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

        if (!response.ok) {
            const message = await response.text();
            throw new Error(message || "Unable to update student");
        }

        alert("Student updated successfully!");
        await loadStudents();

    } catch (error) {
        alert(error.message);
    }
}

// Delete student
async function deleteStudent(id) {
    const confirmed = confirm(
        "Are you sure you want to delete this student?"
    );

    if (!confirmed) return;

    try {
        const response = await fetch(`${API_URL}/${id}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            const message = await response.text();
            throw new Error(message || "Unable to delete student");
        }

        alert("Student deleted successfully!");
        await loadStudents();

    } catch (error) {
        alert(error.message);
    }
}

// Export students to CSV
function exportCSV() {
    if (students.length === 0) {
        alert("No student records available to export.");
        return;
    }

    const headers = ["Student ID", "Name", "Age", "Course"];

    const rows = students.map(student => [
        student.id,
        student.name,
        student.age,
        student.course
    ]);

    function escapeCSV(value) {
        return `"${String(value).replace(/"/g, '""')}"`;
    }

    const csvContent = [
        headers.map(escapeCSV).join(","),
        ...rows.map(row => row.map(escapeCSV).join(","))
    ].join("\n");

    const blob = new Blob(
        ["\uFEFF" + csvContent],
        { type: "text/csv;charset=utf-8;" }
    );

    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");

    link.href = url;
    link.download = "StudentHub_Records.csv";
    link.click();

    URL.revokeObjectURL(url);
}

// Event listeners
searchInput.addEventListener("input", displayStudents);
courseFilter.addEventListener("change", displayStudents);
sortSelect.addEventListener("change", displayStudents);
exportCsvBtn.addEventListener("click", exportCSV);

// Start application
loadStudents();