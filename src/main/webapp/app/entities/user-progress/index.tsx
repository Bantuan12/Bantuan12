import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import UserProgress from './user-progress';
import UserProgressDetail from './user-progress-detail';
import UserProgressUpdate from './user-progress-update';
import UserProgressDeleteDialog from './user-progress-delete-dialog';

const UserProgressRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<UserProgress />} />
    <Route path="new" element={<UserProgressUpdate />} />
    <Route path=":id">
      <Route index element={<UserProgressDetail />} />
      <Route path="edit" element={<UserProgressUpdate />} />
      <Route path="delete" element={<UserProgressDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default UserProgressRoutes;
