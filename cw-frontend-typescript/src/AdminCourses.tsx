import React, { useEffect, useState } from "react";
import axios from "axios";
import { API_ENDPOINT } from "./config";
import { Button, TextField, Alert } from "@mui/material";
import { showError } from "./Error";

interface Course {
  id: number;
  courseName: string;
}

const AdminCourses = () => {
  const [courses, setCourses] = useState<Course[]>([]);
  const [newCourseName, setNewCourseName] = useState("");
  const [error, setError] = useState<string | null>(null);
  const adminId = sessionStorage.getItem("adminId");

  useEffect(() => {
    const fetchCourses = async () => {
      try {
        const response = await axios.get(`${API_ENDPOINT}/course/all`, {
          params: { adminId },
        });
        setCourses(response.data);
      } catch (error) {
        showError(error, setError, "Error fetching courses");
        console.error("Error fetching courses:", error);
      }
    };

    fetchCourses();
  }, [adminId]);

  const handleAddCourse = async () => {
    try {
      const response = await axios.post(
        `${API_ENDPOINT}/course/add?adminId=${adminId}`,
        { courseName: newCourseName }
      );
      setCourses([...courses, response.data]);
      setNewCourseName("");
    } catch (error) {
      showError(error, setError, "Error adding course");
      console.error("Error adding course:", error);
    }
  };

  const handleDeleteCourse = async (courseName: string) => {
    try {
      await axios.delete(
        `${API_ENDPOINT}/course/delete?adminId=${adminId}&courseName=${encodeURIComponent(courseName)}`
      );
      setCourses(courses.filter((course) => course.courseName !== courseName));
    } catch (error) {
      showError(error, setError, "Error deleting course");
      console.error("Error deleting course:", error);
    }
  };

  return (
    <div>
      <h2>Admin Courses Page</h2>
      {error && <Alert severity="error">{error}</Alert>}
      <ul>
        {courses.map((course) => (
          <li
            key={course.id}
            style={{
              display: "flex",
              alignItems: "center",
              justifyContent: "space-between",
            }}
          >
            <span>{course.courseName}</span>
            <span>
              <button onClick={() => handleDeleteCourse(course.courseName)}>Delete</button>
            </span>
          </li>
        ))}
      </ul>
      <TextField
        label="New Course Name"
        value={newCourseName}
        onChange={(e) => setNewCourseName(e.target.value)}
      />
      <Button onClick={handleAddCourse}>Add Course</Button>
    </div>
  );
};

export default AdminCourses;