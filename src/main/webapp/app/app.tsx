import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import React from 'react';
import Home from './modules/Home';
import Login from './modules/auth/Login';
import Register from './modules/auth/Register';
import ForgotPassword from './modules/auth/ForgotPassword';
import DashboardLayout from './layouts/DashboardLayout';
import Dashboard from './modules/dashboard/Dashboard';
import BookLessons from './modules/courses/BookLessons';
import VocabularyList from './modules/courses/VocabularyList';
import ReadingLesson from './modules/courses/ReadingLesson';

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />

        {/* Dashboard Routes */}
        <Route path="/dashboard" element={<DashboardLayout />}>
          <Route index element={<Dashboard />} />
          <Route path="profile" element={<div style={{ padding: '24px' }}>Profile Page (Coming Soon)</div>} />
          <Route path="courses" element={<BookLessons />} />
          <Route path="vocabulary" element={<VocabularyList />} />
          <Route path="lesson/:id" element={<ReadingLesson />} />
          <Route path="settings" element={<div style={{ padding: '24px' }}>Settings Page (Coming Soon)</div>} />
        </Route>

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
