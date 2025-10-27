import React from 'react';
import { Route } from 'react-router-dom';
import Loadable from 'react-loadable';

// Auth Components
import Login from './modules/auth/Login';
import Register from './modules/auth/Register';
import ForgotPassword from './modules/auth/ForgotPassword';

// Dashboard & Courses
import Dashboard from './modules/dashboard/Dashboard';
import BookLessons from './modules/courses/BookLessons';
import ReadingLesson from './modules/courses/ReadingLesson';
import VocabularyList from './modules/courses/VocabularyList';

// Shared Components
import PrivateRoute from './shared/auth/private-route';
import ErrorBoundaryRoutes from './shared/error/error-boundary-routes';
import PageNotFound from './shared/error/page-not-found';
import { AUTHORITIES } from './config/constants';

const loading = <div className="flex items-center justify-center min-h-screen">
  <div className="text-gray-600">Loading...</div>
</div>;

// Lazy load components for better performance
const EntitiesRoutes = Loadable({
  loader: () => import(/* webpackChunkName: "entities" */ './entities/routes'),
  loading: () => loading,
});

// Logout.tsx component
const Logout = () => {
  React.useEffect(() => {
    localStorage.removeItem('authToken');
    sessionStorage.removeItem('jhi-authenticationToken');
    window.location.href = '/login';
  }, []);

  return loading;
};

const AppRoutes = () => {
  return (
    <div className="view-routes">
      <ErrorBoundaryRoutes>
        {/* Public Routes */}
        <Route index element={<Login />} />
        <Route path="login" element={<Login />} />
        <Route path="register" element={<Register />} />
        <Route path="forgot-password" element={<ForgotPassword />} />
        <Route path="logout" element={<Logout />} />

        {/* Protected Routes - Dashboard */}
        <Route
          path="dashboard"
          element={
            <PrivateRoute hasAnyAuthorities={[AUTHORITIES.ADMIN, AUTHORITIES.USER]}>
              <Dashboard />
            </PrivateRoute>
          }
        />

        {/* Protected Routes - Courses */}
        <Route
          path="dashboard/courses"
          element={
            <PrivateRoute hasAnyAuthorities={[AUTHORITIES.ADMIN, AUTHORITIES.USER]}>
              <BookLessons />
            </PrivateRoute>
          }
        />

        <Route
          path="dashboard/lesson/:id"
          element={
            <PrivateRoute hasAnyAuthorities={[AUTHORITIES.ADMIN, AUTHORITIES.USER]}>
              <ReadingLesson />
            </PrivateRoute>
          }
        />

        <Route
          path="dashboard/vocabulary/:lessonId"
          element={
            <PrivateRoute hasAnyAuthorities={[AUTHORITIES.ADMIN, AUTHORITIES.USER]}>
              <VocabularyList />
            </PrivateRoute>
          }
        />

        {/* Protected Routes - Entities */}
        <Route
          path="entities/*"
          element={
            <PrivateRoute hasAnyAuthorities={[AUTHORITIES.USER]}>
              <EntitiesRoutes />
            </PrivateRoute>
          }
        />

        {/* 404 Page */}
        <Route path="*" element={<PageNotFound />} />
      </ErrorBoundaryRoutes>
    </div>
  );
};

export default AppRoutes;
